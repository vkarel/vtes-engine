package net.vekn.vtes.cards.library.modifier;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Modifier library card registrations (76 cards, alphabetical).
 */
public final class ModifierCardsStoZ {

    private ModifierCardsStoZ() {
    }

    /**
     * Registers part 1 of ModifierCardsStoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, ModifierShard3StubHelpers.safePassage("101673"));

        add(cards, CardBuilder.create("101686")
                .name("Scalpel Tongue")
                .type("Action Modifier / Reaction")
                .disciplines("cel pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) ->
                                        StandardGameActions.resolveScalpelTongue(game, action, effect, false)))
                        .argument(StandardGameActions.referendumVotedVampireTargetArgument())
                        .assignable(vampireWithAll("cel", "pre"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> ModifierCardHelpers.inPoliticalPollingReferendum(game),
                                hasReferendumVotedVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) ->
                                        StandardGameActions.resolveScalpelTongue(game, action, effect, false)))
                        .argument(StandardGameActions.referendumVotedVampireTargetArgument())
                        .assignable(vampireWithAll("cel", "pre"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                (game, subject) -> ModifierCardHelpers.inPoliticalPollingReferendum(game),
                                hasReferendumVotedVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) ->
                                        StandardGameActions.resolveScalpelTongue(game, action, effect, true)))
                        .argument(StandardGameActions.referendumVotedVampireTargetArgument())
                        .assignable(vampireWithAllSuperior("cel", "pre"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> ModifierCardHelpers.inPoliticalPollingReferendum(game),
                                hasReferendumVotedVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, effect) ->
                                        StandardGameActions.resolveScalpelTongue(game, action, effect, true)))
                        .argument(StandardGameActions.referendumVotedVampireTargetArgument())
                        .assignable(vampireWithAllSuperior("cel", "pre"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                (game, subject) -> ModifierCardHelpers.inPoliticalPollingReferendum(game),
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
                        .assignable(vampireOfClan(Clan.TOREADOR))
                        .usable(allOf(
                                isReady(),
                                isPoliticalAction(),
                                (game, subject) -> ModifierCardHelpers.inPoliticalPollingReferendum(game)))));

        add(cards, ModifierShard3StubHelpers.scryingOfSecrets("101702"));

        add(cards, CardBuilder.create("101712")
                .name("Seduction")
                .type("Action Modifier")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(
                                isReady(),
                                asActionIsAnnounced(),
                                (game, subject) -> {
                                    if (game == null || subject == null) {
                                        return false;
                                    }
                                    int actorCap = subject.integerValue(Attributes.CAPACITY, 0).value();
                                    return game.views().anyMatch(v -> isVampire().test(game, v)
                                            && isReady().test(game, v)
                                            && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap);
                                }))
                        .argument(StandardGameActions.youngerReadyVampireTargetArgument(Attributes.TARGET_MINION)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(isReady(), asActionIsAnnounced()))
                        .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))));

        add(cards, CardBuilder.create("102338")
                .name("Seeds of Terror")
                .type("Action Modifier")
                .path("Cathari")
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

        add(cards, senseTheSin("101718"));

        add(cards, seraphsSecond("101724"));

        add(cards, serenadingTheKami("101725"));

        add(cards, shadowBoxing("101736"));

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
                                ModifierCardHelpers.outcomeIs(ActionOutcome.SUCCESSFUL),
                                (game, subject) -> game != null && subject != null && game.view().currentAction()
                                        .filter(ActionView::isDirected)
                                        .flatMap(ActionView::effectiveTargetPlayerId)
                                        .filter(pid -> !pid.equals(subject.controllerId()))
                                        .isPresent()))
                        .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                .providedGameAction(GameActionDefinitionBuilder.create(StandardGameActions.SHADOW_CAST_STEALTH)
                        .name("Shadow Cast: Burn for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shadow Cast")
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                        .map(game::getView)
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
                                .flatMap(ActionView::effectiveTargetPlayerId)
                                .filter(tp -> !tp.equals(subject.controllerId()))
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
                        .usable(allOf(isReady(), ModifierCardHelpers.outcomeIs(ActionOutcome.SUCCESSFUL)))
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

        add(cards, ModifierShard3StubHelpers.shellGame("101764"));

        add(cards, ModifierShard3StubHelpers.shroudMastery("101773"));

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
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud of Absence")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "101774:sce")))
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

        add(cards, ModifierShard3StubHelpers.shroudsight("101776"));

        add(cards, ModifierShard3StubHelpers.sirensLure("101786"));

        add(cards, ModifierShard3StubHelpers.skinOfTheChameleon("101794"));

        add(cards, slakeTheThirst("101797"));

        add(cards, ModifierShard3StubHelpers.sleepUnseen("101804"));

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

        add(cards, smokeAndMirrors("101813"));

        add(cards, CardBuilder.create("101818")
                .name("Soar")
                .type("Action Modifier")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Soar"))
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(allOf(isReady(), isUndirectedAction(), canGainStealth()))));

        add(cards, soulStealing("101836"));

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

        add(cards, spoilsOfWar("101854"));

        add(cards, CardBuilder.create("101857")
                .name("Spying Mission")
                .type("Action Modifier")
                .disciplines("obf")
                .burnAttachedForTargetBleedBonus(2)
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

        add(cards, ModifierShard3StubHelpers.squirrelBalance("101858"));

        add(cards, stealthRitus("101867"));

        add(cards, ModifierShard3StubHelpers.stiffContempt("101870"));

        add(cards, ModifierShard3StubHelpers.stoneTravel("101875"));

        add(cards, ModifierShard3StubHelpers.strangeDay("101880"));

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
                                hasRawBlood(1),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion()))));
    }

    /**
     * Registers part 2 of ModifierCardsStoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102341")
                .name("Subversion")
                .type("Action Modifier")
                .path("Cathari")
                .disciplines("cel pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[cel] +1 stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Subversion"))
                        .assignable(allOf(vampireWith("cel"), hasPath("Cathari")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[pre] +1 stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Subversion"))
                        .assignable(allOf(vampireWith("pre"), hasPath("Cathari")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[CEL] +1 bleed (limited)")
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Subversion"))
                        .assignable(allOf(vampireWithSuperior("cel"), hasPath("Cathari")))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[PRE] +1 bleed (limited)")
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Subversion"))
                        .assignable(allOf(vampireWithSuperior("pre"), hasPath("Cathari")))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[CEL] +1 stealth and +1 bleed (limited)")
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Subversion")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Subversion"))
                        .assignable(allOf(vampireWithSuperior("cel"), hasPath("Cathari")))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[PRE] +1 stealth and +1 bleed (limited)")
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Subversion")
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Subversion"))
                        .assignable(allOf(vampireWithSuperior("pre"), hasPath("Cathari")))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, ModifierShard3StubHelpers.succulentVitae("101894"));

        add(cards, ModifierShard3StubHelpers.suppressingFire("101907"));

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
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("obf"))));

        add(cards, CardBuilder.create("102342")
                .name("Swift Cover")
                .type("Action Modifier / Combat")
                .path("Cathari")
                .disciplines("cel obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[cel] Strike: dodge")
                        .combat(CombatEffectDefinition.builder("102342:dodge_cel")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102342:dodge_cel", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(allOf(vampireWith("cel"), hasPath("Cathari"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[obf] Strike: dodge")
                        .combat(CombatEffectDefinition.builder("102342:dodge_obf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102342:dodge_obf", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(allOf(vampireWith("obf"), hasPath("Cathari"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[CEL] +1 stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Swift Cover"))
                        .assignable(allOf(vampireWithSuperior("cel"), hasPath("Cathari")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[OBF] +1 stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Swift Cover"))
                        .assignable(allOf(vampireWithSuperior("obf"), hasPath("Cathari")))
                        .usable(isReady())));

        add(cards, swiftnessOfTheStag("101916"));

        add(cards, ModifierShard3StubHelpers.taintedSpring("101925"));

        add(cards, takingTheSkinMinion("101928"));

        add(cards, ModifierShard3StubHelpers.tangleAtroposHand("101935"));

        add(cards, CardBuilder.create("101951")
                .name("Telepathic Vote Counting")
                .type("Action Modifier")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.cancel(action.actingPlayerId(), false))))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(
                                isReady(),
                                isPoliticalAction(),
                                (game, subject) -> ModifierCardHelpers.inPoliticalPollingReferendum(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(vid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(vid, "Telepathic Vote Counting")))))
                        .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(
                                isReady(),
                                isPoliticalAction(),
                                (game, subject) -> ModifierCardHelpers.inPoliticalPollingReferendum(game),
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
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Tenebrous Form")
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD_NO_OBT:1")))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, ModifierShard3StubHelpers.thoseWhoEndureJudge("101975"));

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

        add(cards, touchOfClarity("101998"));

        add(cards, ModifierShard3StubHelpers.transfusion("102011"));

        add(cards, ModifierShard3StubHelpers.trochomancy("102026"));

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
                                .onAttach(StandardGameActions.failCurrentBlockOnAttach())
                                .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                        .assignable(vampireWithAllSuperior("obf", "pre"))
                        .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion()))));

        add(cards, truthOfAThousandLies("102044"));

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

        add(cards, ModifierShard3StubHelpers.uncontrolledImpulse("102059"));

        add(cards, underMySkin("102062"));

        add(cards, ModifierShard3StubHelpers.underTheSkin("102064"));

        add(cards, unexpectedCoalition("102070"));

        add(cards, unholyRadiance("102073"));

        add(cards, ModifierShard3StubHelpers.unleashTheHounds("102077"));

        add(cards, CardBuilder.create("102263")
                .name("Unleashing the Bestial Soul")
                .type("Action Modifier")
                .clan("Salubri")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                        .map(game::getView)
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
                        .assignable(allOf(vampireWith("dom"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                asActionIsAnnounced(),
                                hasNoBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                        .map(game::getView)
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
                                    if (ctx.sourceCardView() != null) {
                                        Region region = ctx.sourceCardView()
                                                .optionalEnum(Attributes.REGION, Region.class, null);
                                        if (region == Region.IN_PLAY
                                                || region == Region.READY
                                                || region == Region.TORPOR) {
                                            return CostModifier.CostDelta.ZERO;
                                        }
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
                        .assignable(allOf(vampireWithSuperior("dom"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                asActionIsAnnounced(),
                                hasNoBlockingMinion()))));

        add(cards, CardBuilder.create("102346")
                .name("Unthinkable Humiliation")
                .type("Action Modifier")
                .path("Power and the Inner Voice")
                .disciplines("pot pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[pot] Block costs 1 blood/life")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD_OR_LIFE:1")))
                        .assignable(allOf(vampireWith("pot"), hasPath("Power and the Inner Voice")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[pre] Block costs 1 blood/life")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD_OR_LIFE:1")))
                        .assignable(allOf(vampireWith("pre"), hasPath("Power and the Inner Voice")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[POT] Block costs 1 blood/life and -1 intercept")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.INTERCEPT, -1, "-1 intercept from Unthinkable Humiliation")
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD_OR_LIFE:1")))
                        .assignable(allOf(vampireWithSuperior("pot"), hasPath("Power and the Inner Voice")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("[PRE] Block costs 1 blood/life and -1 intercept")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.INTERCEPT, -1, "-1 intercept from Unthinkable Humiliation")
                                .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                        game, action, "BLOOD_OR_LIFE:1")))
                        .assignable(allOf(vampireWithSuperior("pre"), hasPath("Power and the Inner Voice")))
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
                                (g, s) -> g.view().currentAction()
                                        .map(a -> !a.hasPlayedCardInAction("102097") && a.intercept() >= a.stealth())
                                        .orElse(false))))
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
                                (g, s) -> !g.view().optionalBoolean(VEIL_LEGIONS_SUP_PLAYED_THIS_TURN, false),
                                (g, s) -> g.view().currentAction()
                                        .map(a -> !a.hasPlayedCardInAction("102097") && a.intercept() >= a.stealth())
                                        .orElse(false)))
                        .evaluate((game, av) -> {
                            game.view().set(VEIL_LEGIONS_SUP_PLAYED_THIS_TURN, true);
                            int requested = av.optionalInteger(Attributes.AMOUNT, 0);
                            if (requested > 0) {
                                av.subject().ifPresent(s -> {
                                    int burn = Math.min(requested, s.optionalInteger(Attributes.BLOOD, 0));
                                    if (burn > 0) {
                                        StandardGameActions.payBlood(s, burn);
                                        View ctrl = s.controller();
                                        if (ctrl != null) {
                                            ctrl.set(Attributes.FUTURE_ACTION_STEALTH_CHARGES,
                                                    ctrl.optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0) + burn);
                                        }
                                    }
                                });
                            }
                        })));

        add(cards, velvetTongue("102100"));

        add(cards, ModifierShard3StubHelpers.venenation("102104"));

        add(cards, virtuosa("102124"));

        add(cards, CardBuilder.create("102264")
                .name("Visions of Gehenna")
                .type("Action Modifier")
                .clan("Ravnos")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((game, action, effect, blocker) ->
                                        CardRequirements.isAlly().test(game, blocker)))
                        .assignable(allOf(vampireWith("pre"), hasClan(Clan.RAVNOS)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((game, action, effect, blocker) ->
                                        CardRequirements.isAlly().test(game, blocker))
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Visions of Gehenna")
                                .limitedBleed())
                        .assignable(allOf(vampireWithSuperior("pre"), hasClan(Clan.RAVNOS)))
                        .usable(allOf(isReady(), isBleedAction()))));

        add(cards, voterCaptivation("102131"));

        add(cards, ModifierShard3StubHelpers.walkOfCaine("102138"));

        add(cards, ModifierShard3StubHelpers.walkThroughArcadia("102140"));
    }

    /**
     * Registers part 3 of ModifierCardsStoZ (6 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, wanderersCounsel("102143"));

        add(cards, ModifierShard3StubHelpers.weighTheHeart("102168"));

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

        add(cards, ModifierShard3StubHelpers.willOTheWisp("102183"));

        add(cards, ModifierShard3StubHelpers.zapaderin("102204"));

        add(cards, zephyr("102205"));
    }

    private static final String BLOOD_BROTHERS_CLAN = "Blood Brother";

    private static final String BRUJAH_ANTITRIBU = "Brujah antitribu";

    private static final String VEIL_LEGIONS_SUP_PLAYED_THIS_TURN =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("veilLegionsSupPlayedThisTurn");

    private static BiPredicate<Game, View> actingMinionIsYoungerVampire() {
        return (game, subject) -> game.view().currentAction()
                .map(ActionView::actingMinion)
                .map(a -> LibraryCardSupport.isYoungerVampire(game, a, subject))
                .orElse(false);
    }

    private static void applySlakeTheThirst(Game game, View subject, UUID targetId) {
        if (game == null || subject == null || targetId == null || !game.hasView(targetId)) {
            return;
        }
        int gained = subject.optionalInteger(Attributes.LAST_BLOOD_GAINED, 0);
        if (gained > 0) {
            StandardGameActions.gainBloodCapped(game.getView(targetId), gained);
        }
    }

    private static void applyVelvetTongueInf(Game game, View eff) {
        if (game == null || eff == null) {
            return;
        }
        UUID subjectCtrl = eff.optionalId(Attributes.SUBJECT)
                .filter(game::hasView)
                .map(id -> game.getView(id).controllerId())
                .orElse(null);
        UUID targetId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (subjectCtrl != null && targetId != null && game.hasView(targetId)) {
            StandardGameActions.addCorruptionCounter(game.getView(targetId), subjectCtrl, 1);
        }
    }

    private static void attachSkinMinion(Game game, View subject, View card) {
        if (game == null || subject == null || card == null) {
            return;
        }
        card.set(Attributes.CONTROLLER, subject.controllerId());
        card.moveTo(Region.IN_PLAY);
        subject.attachView(card);
        subject.set(Attributes.LOCKED, false);
        subject.set(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN,
                subject.optionalInteger(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN, 0) + 1);
        String prohibited = subject.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        if (!prohibited.isBlank()) {
            String filtered = Arrays.stream(prohibited.split(","))
                    .map(String::trim)
                    .filter(tok -> !tok.isEmpty() && !StandardGameActions.BLEED.equals(tok))
                    .collect(Collectors.joining(","));
            subject.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, filtered.isEmpty() ? null : filtered);
        }
        game.reconcile();
    }

    private static BiPredicate<Game, View> blockingMinionIsVampire() {
        return (game, subject) -> game != null
                && game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .filter(b -> isVampire().test(game, b))
                .isPresent();
    }

    private static boolean hasCorruptionCounters(View v) {
        String raw = v.optionalString(Attributes.CORRUPTION_COUNTERS).orElse("");
        return !raw.isBlank() && !"0".equals(raw.trim());
    }

    private static BiPredicate<Game, View> notBleedOrPolitical() {
        return (game, subject) -> game != null
                && game.view().currentAction()
                .map(a -> a.actionKind() != ActionKind.BLEED && a.actionKind() != ActionKind.POLITICAL)
                .orElse(false);
    }

    private static List<View> otherReadyCircleBloodBrothers(Game game, View subject) {
        if (game == null || subject == null || !hasClan(Clan.BLOOD_BROTHER).test(game, subject)) {
            return List.of();
        }
        return game.views()
                .filter(v -> !v.id().equals(subject.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> hasClan(Clan.BLOOD_BROTHER).test(game, v))
                .filter(v -> net.vekn.vtes.effects.ActionModifier.sameBloodBrotherCircleForSanguinus(subject, v))
                .toList();
    }

    private static void resolveTouchOfClarity(Game game, GameActionView av, boolean lockSubject) {
        if (lockSubject) {
            av.subject().ifPresent(s -> {
                s.set(Attributes.LOCKED, true);
                game.view().currentAction().ifPresent(action -> {
                    if (Optional.of(s.id()).equals(action.blockingMinionId())
                            && !action.isAwakeForAction(s.id())) {
                        action.failCurrentBlock();
                    }
                });
            });
        }
        av.cancelParent();
    }

    /**
     * Builds {@code Sense the Sin} ({@code 101718}): {@code [aus]} Reaction +1 intercept if
     * younger vampire acting; {@code [dai]} Reaction +1 intercept (+2 if acting minion has
     * corruption counters); {@code [DAI]} AM bleed +2 (limited) and minions with corruption
     * counters get -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder senseTheSin(String id) {
        return CardBuilder.create(id)
                .name("Sense the Sin")
                .type(ModifierCardHelpers.AM_REACT_TYPE)
                .disciplines("dai aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Sense the Sin"))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReadyToReact(), canGainIntercept(), actingMinionIsYoungerVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    boolean corrupted = ModifierCardsStoZ.hasCorruptionCounters(action.actingMinion());
                                    int bonus = corrupted ? 2 : 1;
                                    action.set(Attributes.INTERCEPT,
                                            action.optionalInteger(Attributes.INTERCEPT, 0) + bonus);
                                }))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReadyToReact(), canGainIntercept())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Sense the Sin")
                                .limitedBleed()
                                .conditionalDelta(Attributes.INTERCEPT, -1,
                                        "-1 intercept for corrupted blocker from Sense the Sin",
                                        (game, action, eff) -> action.blockingMinion()
                                                .map(ModifierCardsStoZ::hasCorruptionCounters)
                                                .orElse(false)))
                        .assignable(vampireWithSuperior("dai"))
                        .usable(allOf(isReady(), isActingMinion(), isBleedAction(), notPlayedLimitedBleedModifier())));
    }

    /**
     * Builds {@code Seraph's Second} ({@code 101724}): requires ready Seraph, post-action when a
     * non-Seraph Black Hand vampire acted, max 1/turn: unlock the acting Black Hand vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder seraphsSecond(String id) {
        BiPredicate<Game, View> actingIsNonSeraphBlackHand = (game, subject) -> game != null
                && game.view().currentAction()
                .map(ActionView::actingMinion)
                .filter(actor -> isVampire().test(game, actor)
                        && isBlackHand().test(game, actor)
                        && !isSeraph().test(game, actor))
                .isPresent();
        return ModifierCardHelpers.modifierCard(id, "Seraph's Second", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                    effect.subject().ifPresent(seraph -> ModifierCardHelpers.markUsedThisTurn(game, seraph, id));
                                }))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReady(), actingIsNonSeraphBlackHand, ModifierCardHelpers.notUsedThisTurn(id))));
    }

    /**
     * Builds {@code Serenading the Kami} ({@code 101725}): cost 1, as action announced;
     * {@code [tha]} acting vampire gets +1 strength this action; {@code [THA]} +2 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder serenadingTheKami(String id) {
        String str1Id = id + ":str1";
        String str2Id = id + ":str2";
        return CardBuilder.create(id)
                .name("Serenading the Kami")
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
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
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, str1Id)))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.anyCombat(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, str2Id)))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion())));
    }

    /**
     * Builds {@code Shadow Boxing} ({@code 101736}): {@code [obf][pot]} Action Modifier / Combat —
     * {@code [obf][pot]} Combat: maneuver to close range OR press to continue combat;
     * {@code [OBF][POT]} Action Modifier: only usable after a combat resulting from a block when
     * the blocking minion is not ready; burn 1 blood to continue the action as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shadowBoxing(String id) {
        return CardBuilder.create(id)
                .name("Shadow Boxing")
                .type("Action Modifier / Combat")
                .disciplines("obf pot")
                .gameAction(GameActionDefinitionBuilder.create(id + ":maneuver")
                        .name("Shadow Boxing [obf][pot] (Maneuver to Close)")
                        .combat(CombatEffectDefinition.builder(id + ":maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWithAll("obf", "pot")))
                .gameAction(GameActionDefinitionBuilder.create(id + ":press")
                        .name("Shadow Boxing [obf][pot] (Press to Continue)")
                        .combat(CombatEffectDefinition.builder(id + ":press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWithAll("obf", "pot")))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Shadow Boxing [OBF][POT] (Continue Action)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableAfterBlocking()
                                .onAttach(StandardGameActions::applyGoGetterContinue))
                        .assignable(vampireWithAllSuperior("obf", "pot"))
                        .usable(allOf(
                                isReady(),
                                hasRawBlood(1),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .flatMap(ActionView::blockingMinion)
                                        .map(blocker -> blocker.optionalEnum(Attributes.REGION, Region.class, null)
                                                != Region.READY)
                                        .orElse(false))));
    }

    /**
     * Builds {@code Slake the Thirst} ({@code 101797}): {@code [san]} Action Modifier / Combat —
     * only usable after this Blood Brother gains blood. Choose another ready Blood Brother of the
     * same circle to gain the same amount of blood ({@code [san]} combat, {@code [SAN]} modifier).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder slakeTheThirst(String id) {
        BiPredicate<Game, View> eligibleBloodBrother = (game, subject) -> game != null
                && subject != null
                && hasClan(Clan.BLOOD_BROTHER).test(game, subject)
                && subject.optionalInteger(Attributes.LAST_BLOOD_GAINED, 0) > 0
                && !otherReadyCircleBloodBrothers(game, subject).isEmpty();
        GameActionArgument targetArg = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD, EntityType.MINION)
                .candidates(av -> av.subject()
                        .map(s -> otherReadyCircleBloodBrothers(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();

        return CardBuilder.create(id)
                .name("Slake the Thirst")
                .type("Action Modifier / Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Slake the Thirst [san] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.PRESS, CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> applySlakeTheThirst(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.TARGET_MINION).orElse(null)))
                                .build())
                        .argument(targetArg)
                        .assignable(allOf(vampireWith("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(eligibleBloodBrother))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Slake the Thirst [SAN] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> applySlakeTheThirst(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.TARGET_MINION).orElse(null))))
                        .argument(targetArg)
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReady(), eligibleBloodBrother)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod_post")
                        .name("Slake the Thirst [SAN] (Post-Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> applySlakeTheThirst(
                                        game, eff.subject().orElse(null),
                                        eff.optionalId(Attributes.TARGET_MINION).orElse(null))))
                        .argument(targetArg)
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReady(), eligibleBloodBrother)));
    }

    /**
     * Builds {@code Smoke and Mirrors} ({@code 101813}): requires Anarch; {@code [chi]} +1 stealth +
     * optional maneuver if blocked; {@code [obf]} +2 stealth (not bleed/political);
     * {@code [obt]} blocking vampire gets -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder smokeAndMirrors(String id) {
        return ModifierCardHelpers.modifierCard(id, "Smoke and Mirrors", "chi obf obt", 0)
                .sect(Sect.ANARCH)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Smoke and Mirrors")
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, id + ":maneuver")))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("chi")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Smoke and Mirrors"))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("obf")))
                        .usable(allOf(isReady(), canGainStealth(), notBleedOrPolitical())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(Attributes.INTERCEPT, -1, "-1 intercept from Smoke and Mirrors",
                                        StandardGameActions.currentBlockAttemptActive()))
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("obt")))
                        .usable(allOf(
                                isReady(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                blockingMinionIsVampire())));
    }

    /**
     * Builds {@code Soul Stealing} ({@code 101836}): {@code [nec]} Action Modifier / Combat —
     * only usable if this vampire burns a vampire controlled by your prey. Gains blood equal to
     * half the burned vampire's capacity rounded down ({@code [nec]} action modifier,
     * {@code [NEC]} combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder soulStealing(String id) {
        BiPredicate<Game, View> burnedPreyVampInAction = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                .filter(a -> !a.optionalBoolean("burnedInCombat", false))
                .filter(a -> a.optionalBoolean(Attributes.BURNED_MINION_IS_VAMPIRE, false))
                .filter(a -> Optional.of(subject.id()).equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                .filter(a -> ModifierCardHelpers.isPreyPlayer(game, subject.controllerId(),
                        a.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null)))
                .isPresent();
        BiPredicate<Game, View> burnedPreyVampInCombat = (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                .filter(c -> c.optionalBoolean(Attributes.BURNED_MINION_IS_VAMPIRE, false))
                .filter(c -> Optional.of(subject.id()).equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                .filter(c -> ModifierCardHelpers.isPreyPlayer(game, subject.controllerId(),
                        c.optionalId(Attributes.BURNED_MINION_CONTROLLER).orElse(null)))
                .isPresent();

        return CardBuilder.create(id)
                .name("Soul Stealing")
                .type("Action Modifier / Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Soul Stealing [nec] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subject -> {
                                    int gain = action.optionalInteger(Attributes.BURNED_MINION_CAPACITY, 0) / 2;
                                    if (gain > 0) {
                                        StandardGameActions.gainBloodCapped(subject, gain);
                                    }
                                })))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), burnedPreyVampInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Soul Stealing [NEC] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.PRESS, CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(subject -> {
                                    int gain = combat.optionalInteger(Attributes.BURNED_MINION_CAPACITY, 0) / 2;
                                    if (gain > 0) {
                                        StandardGameActions.gainBloodCapped(subject, gain);
                                    }
                                }))
                                .build())
                        .assignable(vampireWithSuperior("nec"))
                        .usable(burnedPreyVampInCombat));
    }

    /**
     * Builds {@code Spoils of War} ({@code 101854}): Brujah antitribu, after successful directed
     * action -> acting vampire gains 1 blood and you gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder spoilsOfWar(String id) {
        return CardBuilder.create(id)
                .name("Spoils of War")
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
                .clan("Brujah antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    StandardGameActions.gainBloodCapped(action.actingMinion(), 1);
                                    StandardGameActions.gainActingPlayerPool(action, 1);
                                }))
                        .assignable(vampireOfClan(Clan.BRUJAH_ANTITRIBU))
                        .usable(allOf(isReady(), isActingMinion(), isDirectedAction(), LibraryCardSupport.isActionSucceeded())));
    }

    /**
     * Builds {@code Stealth Ritus} ({@code 101867}): Sabbat, cost 1, as action announced; choose
     * another ready Sabbat vampire you control who burns 1 blood -> +1 stealth (even if not needed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder stealthRitus(String id) {
        return CardBuilder.create(id)
                .name("Stealth Ritus")
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
                .sect(Sect.SABBAT)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
                                .conditionalDelta(Attributes.STEALTH, 1, "+1 stealth from Stealth Ritus",
                                        (game, action, eff) -> eff.optionalBoolean("stealthRitusPaid", false))
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(helper -> {
                                            if (hasRawBlood(1).test(game, helper)) {
                                                StandardGameActions.payBlood(helper, 1);
                                                eff.set("stealthRitusPaid", true);
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject().map(s -> av.game().views()
                                        .filter(v -> !s.id().equals(v.id())
                                                && s.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), canPayBlood(1), isActingMinion(),
                                (game, s) -> game.views().anyMatch(v -> !s.id().equals(v.id())
                                        && s.controllerId().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampireOfSect(Sect.SABBAT).test(game, v)))));
    }

    /**
     * Builds {@code Swiftness of the Stag} ({@code 101916}): {@code [cel]} Combat press;
     * {@code [spi]} Combat maneuver or press; {@code [SPI]} AM +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder swiftnessOfTheStag(String id) {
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
                                .usableSteps(CombatStep.DETERMINE_RANGE)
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
     * Builds {@code Taking the Skin: Minion} ({@code 101928}): {@code [abo]} Reflex / Skin /
     * Action Modifier / Combat — {@code [abo]} Reflex: cancel a frenzy card played on this
     * vampire; {@code [abo]} Skin: play when this vampire burns a minion (max 1 skin on minion).
     * Attach to this vampire, unlock it, allow an additional bleed this turn, grant +1 bleed and
     * +1 stealth when bleeding, and burn this card during controller's discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder takingTheSkinMinion(String id) {
        BiPredicate<Game, View> noSkinAttached = (game, subject) -> subject != null
                && subject.attachedViews().stream()
                .filter(View::isInPlay)
                .flatMap(v -> v.optionalCard().stream())
                .noneMatch(c -> "Skin".equalsIgnoreCase(c.get(Card.SUBTYPE))
                        || c.name().startsWith("Taking the Skin:"));
        BiPredicate<Game, View> burnedMinionInAction = (game, subject) -> game != null
                && subject != null
                && game.view().currentAction()
                .filter(a -> Optional.of(subject.id()).equals(a.optionalId(Attributes.BURNED_BY_MINION)))
                .isPresent();
        BiPredicate<Game, View> burnedMinionInCombat = (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                .filter(c -> Optional.of(subject.id()).equals(c.optionalId(Attributes.BURNED_BY_MINION)))
                .isPresent();

        return CardBuilder.create(id)
                .name("Taking the Skin: Minion")
                .type("Action Modifier / Combat")
                .subtype("Skin")
                .reflex()
                .disciplines("abo")
                .attributeEffect(ModifierCardHelpers.deltaEffect(
                        Attributes.BLEED_AMOUNT, 1, "+1 bleed from Taking the Skin: Minion"))
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> value) {
                        if (host == null) {
                            return value;
                        }
                        ActionView action = host.game().view().currentAction().orElse(null);
                        if (action == null
                                || action.actionKind() != ActionKind.BLEED
                                || !host.id().equals(action.actingMinionId())) {
                            return value;
                        }
                        int current = Integer.parseInt(value.value());
                        return value.alter(String.valueOf(current + 1),
                                "+1 stealth when bleeding from Taking the Skin: Minion");
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_burn")
                        .onPhaseBegin(Phase.DISCARD)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(source -> {
                            StandardGameActions.burnPermanentToAshHeap(game, source);
                            game.reconcile();
                        }))
                        .build())
                .gameAction(ModifierCardHelpers.cancelFrenzyOnSelfAction(id + ":reflex", "Taking the Skin: Minion [abo] (Cancel Frenzy)"))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Taking the Skin: Minion [abo] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View subject = eff.subject().orElse(null);
                                    View card = eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    attachSkinMinion(game, subject, card);
                                }))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), noSkinAttached, burnedMinionInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Taking the Skin: Minion [abo] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.PRESS, CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> {
                                    View subject = eff.subject().orElse(null);
                                    View card = eff.sourceCardId()
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    attachSkinMinion(game, subject, card);
                                })
                                .build())
                        .assignable(vampireWith("abo"))
                        .usable(allOf(noSkinAttached, burnedMinionInCombat)));
    }

    /**
     * Builds {@code Touch of Clarity} ({@code 101998}): {@code [dem]} Action Modifier / Reaction,
     * cost 1 blood — usable by a ready unlocked vampire other than the acting minion in
     * {@link GameWindow#CANCEL_WINDOW} to cancel a non-combat card requiring {@code dem},
     * {@code dom}, or {@code pre} as it is played (cost not paid). {@code [dem]} locks this
     * vampire; {@code [DEM]} does not lock this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder touchOfClarity(String id) {
        BiPredicate<Game, View> canCancelDemDomPre = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            if (game.view().currentAction()
                    .map(a -> subject.id().equals(a.actingMinionId()))
                    .orElse(false)) {
                return false;
            }
            GameActionView ga = game.view().currentGameAction().orElse(null);
            if (ga == null || ga.definition().type() == GameActionType.COMBAT) {
                return false;
            }
            if (ga.definition().type() == GameActionType.ACTION
                    && Optional.of(subject.id()).equals(ga.subjectId())) {
                return false;
            }
            if (ga.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()) {
                return false;
            }
            Card playedCard = ga.provider().flatMap(View::optionalCard).orElse(null);
            if (playedCard == null) {
                return false;
            }
            String type = playedCard.get(Card.TYPE);
            if (type != null && "Combat".equalsIgnoreCase(type.trim())) {
                return false;
            }
            return CardRequirements.gameActionUsesAnyDiscipline(
                    ga, java.util.Set.of(Disciplines.DEMENTATION, Disciplines.DOMINATE, Disciplines.PRESENCE));
        };
        BiPredicate<Game, View> nonActingPlayer = (game, subject) -> game != null && subject != null
                && (game.view().currentAction().isPresent()
                ? !isActingPlayer().test(game, subject)
                : !isActivePlayer().test(game, subject));

        return CardBuilder.create(id)
                .name("Touch of Clarity")
                .type("Action Modifier / Reaction")
                .disciplines("dem")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf")
                        .name("Touch of Clarity [dem] (Reaction)")
                        .reaction()
                        .cancelWindow()
                        .assignable(vampireWith("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
                                nonActingPlayer,
                                canCancelDemDomPre))
                        .evaluate((game, av) -> resolveTouchOfClarity(game, av, true)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Touch of Clarity [DEM] (Reaction)")
                        .reaction()
                        .cancelWindow()
                        .assignable(vampireWithSuperior("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyToReact(),
                                canPayBlood(1),
                                nonActingPlayer,
                                canCancelDemDomPre))
                        .evaluate((game, av) -> resolveTouchOfClarity(game, av, false)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_mod")
                        .name("Touch of Clarity [dem] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier().usableByNonActingMinion())
                        .cancelWindow()
                        .assignable(vampireWith("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                canPayBlood(1),
                                canCancelDemDomPre))
                        .evaluate((game, av) -> resolveTouchOfClarity(game, av, true)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_mod")
                        .name("Touch of Clarity [DEM] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier().usableByNonActingMinion())
                        .cancelWindow()
                        .assignable(vampireWithSuperior("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                canPayBlood(1),
                                canCancelDemDomPre))
                        .evaluate((game, av) -> resolveTouchOfClarity(game, av, false)));
    }

    /**
     * Builds {@code Truth of a Thousand Lies} ({@code 102044}): cost 2; {@code [ser]} +2 bleed (limited);
     * {@code [SER]} post-action after successful action: unlock this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder truthOfAThousandLies(String id) {
        return ModifierCardHelpers.modifierCard(id, "Truth of a Thousand Lies", "ser", 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Truth of a Thousand Lies")
                                .limitedBleed())
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(2), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(2), ModifierCardHelpers.outcomeIs(ActionOutcome.SUCCESSFUL))));
    }

    /**
     * Builds {@code Under My Skin} ({@code 102062}): cost 1; {@code [obf]} +1 stealth;
     * {@code [thn]} +1 stealth and attach (burn on a later action for +1 stealth);
     * {@code [THN]} +2 stealth and attach.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder underMySkin(String id) {
        return CardBuilder.create(id)
                .name("Under My Skin")
                .type(ModifierCardHelpers.ACTION_MODIFIER_TYPE)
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

    private static ActionEffectDefinition.Builder underMySkinAttach(int stealthBonus) {
        return ActionEffectDefinition.modifier()
                .delta(Attributes.STEALTH, stealthBonus, "+" + stealthBonus + " stealth from Under My Skin")
                .onAttach((game, action, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(card -> {
                            View actor = action.actingMinion();
                            card.set(Attributes.COST_TARGET_ACTION, action.id());
                            card.moveTo(Region.IN_PLAY);
                            actor.attachView(card);
                            card.syncProvidedGameActions();
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Unexpected Coalition} ({@code 102070}): Brujah antitribu Action Modifier /
     * Reaction — polling step of a political action. Each Brujah antitribu gets +1 vote; when
     * tallying results, if this Brujah antitribu abstains or any Brujah antitribu casts votes or
     * ballots in opposition to it, none of the additional votes from this card are counted.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder unexpectedCoalition(String id) {
        BiPredicate<Game, View> pollingPolitical = (game, subject) -> game != null
                && ModifierCardHelpers.inPoliticalPollingReferendum(game);

        return CardBuilder.create(id)
                .name("Unexpected Coalition")
                .type("Action Modifier / Reaction")
                .clan(BRUJAH_ANTITRIBU)
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Unexpected Coalition (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addUnexpectedCoalitionSubject(s.id())))))
                        .assignable(vampireOfClan(Clan.BRUJAH_ANTITRIBU))
                        .usable(allOf(isReady(), pollingPolitical)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("Unexpected Coalition (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addUnexpectedCoalitionSubject(s.id())))))
                        .assignable(vampireOfClan(Clan.BRUJAH_ANTITRIBU))
                        .usable(allOf(isReadyToReact(), pollingPolitical)));
    }

    /**
     * Builds {@code Unholy Radiance} ({@code 102073}): Burn Option, requires a Laibon with 3+ Orun.
     * Only usable during a referendum; usable by a locked Laibon. Gain 4 votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder unholyRadiance(String id) {
        BiPredicate<Game, View> assignableLaibon = allOf(
                vampireOfSect(Sect.LAIBON),
                (game, subject) -> ModifierCardHelpers.countOrunOn(subject) >= 3);
        BiPredicate<Game, View> eligible = (game, subject) -> game != null
                && subject != null
                && ModifierCardHelpers.inActiveNonAutoPassReferendum(game);

        return CardBuilder.create(id)
                .name("Unholy Radiance")
                .type("Action Modifier / Reaction")
                .sect(Sect.LAIBON)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod")
                        .name("Unholy Radiance (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableInStandaloneReferendum()
                                .delta(Attributes.VOTES, 4, "+4 votes from Unholy Radiance"))
                        .assignable(assignableLaibon)
                        .usable(allOf(isReady(), eligible))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                av.subjectId().ifPresent(subId -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.addMinionBonusVotes(subId, 4)));
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":mod_nonacting")
                        .name("Unholy Radiance (Action Modifier, Non-Acting)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .usableInStandaloneReferendum()
                                .delta(Attributes.VOTES, 4, "+4 votes from Unholy Radiance"))
                        .assignable(assignableLaibon)
                        .usable(allOf(isReady(), eligible))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                av.subjectId().ifPresent(subId -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.addMinionBonusVotes(subId, 4)));
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":react")
                        .name("Unholy Radiance (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum()
                                .delta(Attributes.VOTES, 4, "+4 votes from Unholy Radiance"))
                        .assignable(assignableLaibon)
                        .usable(allOf(isReady(), eligible))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                av.subjectId().ifPresent(subId -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.addMinionBonusVotes(subId, 4)));
                            }
                        }));
    }

    /**
     * Builds {@code Velvet Tongue} ({@code 102100}): {@code [ser]} Action Modifier / Reaction —
     * polling step of a political action. {@code [ser]}: put 1 corruption counter on a minion
     * casting votes or ballots in this referendum; {@code [SER]} (before votes and ballots are
     * cast): minions with any corruption counters cannot cast votes or ballots during this
     * referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder velvetTongue(String id) {
        GameActionArgument voterTargetArg = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD, EntityType.MINION)
                .candidates(av -> av.game().view().currentReferendum()
                        .map(ref -> av.game().views()
                                .filter(v -> v.isInPlay() && !v.isContested())
                                .filter(v -> ref.hasMinionCastVotesOrBallots(v.id()))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
        BiPredicate<Game, View> hasCastVoter = (game, subject) -> game != null
                && ModifierCardHelpers.inPoliticalPollingReferendum(game)
                && game.view().currentReferendum()
                .map(ref -> game.views()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .anyMatch(v -> ref.hasMinionCastVotesOrBallots(v.id())))
                .orElse(false);
        BiPredicate<Game, View> beforeVotes = (game, subject) -> game != null
                && ModifierCardHelpers.inPoliticalPollingBeforeVotes(game);

        return CardBuilder.create(id)
                .name("Velvet Tongue")
                .type("Action Modifier / Reaction")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_mod")
                        .name("Velvet Tongue [ser] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> applyVelvetTongueInf(game, eff)))
                        .argument(voterTargetArg)
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), hasCastVoter)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_react")
                        .name("Velvet Tongue [ser] (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> applyVelvetTongueInf(game, eff)))
                        .argument(voterTargetArg)
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReadyToReact(), hasCastVoter)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_mod")
                        .name("Velvet Tongue [SER] (Action Modifier)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.set(Attributes.CORRUPTED_CANNOT_VOTE, true))))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), beforeVotes)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_react")
                        .name("Velvet Tongue [SER] (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.set(Attributes.CORRUPTED_CANNOT_VOTE, true))))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReadyToReact(), beforeVotes)));
    }

    /**
     * Builds {@code Virtuosa} ({@code 102124}): cost 3; {@code [pre]} +1 stealth;
     * {@code [mel]} bleed action: +2 bleed (limited) or +1 stealth and +2 bleed (limited);
     * {@code [MEL]} as action is announced: unblockable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder virtuosa(String id) {
        return ModifierCardHelpers.modifierCard(id, "Virtuosa", "mel pre", 3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Virtuosa"))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(3), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Virtuosa")
                                .limitedBleed())
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReady(), canPayBlood(3), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Virtuosa")
                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Virtuosa")
                                .limitedBleed())
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReady(), canPayBlood(3), isBleedAction(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, effect, blocker) -> true))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReady(), canPayBlood(3))));
    }

    /**
     * Builds {@code Voter Captivation} ({@code 102131}): {@code [pre]} after resolution of a
     * political action whose referendum passed, gain 1 blood per vote passed by; {@code [PRE]}
     * move up to 2 of those blood to pool instead. Supports both
     * {@link ReferendumState#POST_REFERENDUM} and {@link ActionState#POST_ACTION} interleaving.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder voterCaptivation(String id) {
        BiPredicate<Game, View> passedInPostAction = (game, subject) -> game != null
                && game.view().currentAction()
                .filter(a -> a.actionKind() == ActionKind.POLITICAL
                        && a.optionalBoolean("lastReferendumPassed", false))
                .isPresent();
        GameActionArgument postActionPoolArg = NumberRangeArgument.builder(Attributes.AMOUNT)
                .description("Choose pool to gain instead of blood")
                .min(0)
                .max(av -> av.game().view().currentAction()
                        .filter(a -> a.optionalBoolean("lastReferendumPassed", false))
                        .map(a -> Math.min(2, Math.max(0, a.optionalInteger("lastReferendumPassedBy", 0))))
                        .orElse(-1))
                .unit("pool")
                .build();

        return CardBuilder.create(id)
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
                                referendumPassed())))
                .gameAction(GameActionDefinitionBuilder.create(id + ":post_inf")
                        .name("Voter Captivation [pre] (Post-Action)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> resolveVoterCaptivationPostAction(
                                        action, effect, false)))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), passedInPostAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":post_sup")
                        .name("Voter Captivation [PRE] (Post-Action)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> resolveVoterCaptivationPostAction(
                                        action, effect, true)))
                        .argument(postActionPoolArg)
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), passedInPostAction)));
    }

    private static void resolveVoterCaptivationPostAction(
            ActionView action, ActionEffectView effect, boolean superior) {
        if (action == null || !action.optionalBoolean("lastReferendumPassed", false)) {
            return;
        }
        int passedBy = action.optionalInteger("lastReferendumPassedBy", 0);
        if (passedBy <= 0) {
            return;
        }
        int toPool = 0;
        if (superior) {
            int maxPool = Math.min(2, passedBy);
            int requested = effect.optionalInteger(Attributes.AMOUNT, maxPool);
            toPool = Math.max(0, Math.min(maxPool, requested));
            if (toPool > 0) {
                PlayerView caller = action.actingPlayer();
                if (caller != null && !caller.isOusted()) {
                    caller.set(Attributes.POOL, caller.pool() + toPool);
                }
            }
        }
        int toBlood = passedBy - toPool;
        if (toBlood > 0) {
            StandardGameActions.gainBloodCapped(action.actingMinion(), toBlood);
        }
    }

    /**
     * Builds {@code Wanderer's Counsel} ({@code 102143}): Akunanse; referendum (usable locked):
     * +1 vote; or when hunting successfully: +1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wanderersCounsel(String id) {
        BiPredicate<Game, View> referendumEligible = (game, subject) -> game != null
                && subject != null
                && ModifierCardHelpers.inActiveNonAutoPassReferendum(game);

        return CardBuilder.create(id)
                .name("Wanderer's Counsel")
                .type("Action Modifier / Reaction")
                .clan("Akunanse")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) ->
                                        StandardGameActions.gainBloodCapped(action.actingMinion(), 1)))
                        .assignable(vampireOfClan(Clan.AKUNANSE))
                        .usable(allOf(
                                isReady(),
                                isActingMinion(),
                                ModifierCardHelpers.isHuntAction(),
                                ModifierCardHelpers.outcomeIs(ActionOutcome.SUCCESSFUL),
                                (game, s) -> game.view().currentAction()
                                        .map(a -> a.huntAmount() > 0)
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":vote_react")
                        .name("Wanderer's Counsel (Reaction, +1 Vote)")
                        .reaction(ActionEffectDefinition.reaction()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> eff.subjectId().ifPresent(subId ->
                                        game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addMinionBonusVotes(subId, 1)))))
                        .assignable(vampireOfClan(Clan.AKUNANSE))
                        .usable(allOf(isReady(), referendumEligible))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                av.subjectId().ifPresent(subId -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.addMinionBonusVotes(subId, 1)));
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":vote_mod")
                        .name("Wanderer's Counsel (Action Modifier, +1 Vote)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> eff.subjectId().ifPresent(subId ->
                                        game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addMinionBonusVotes(subId, 1)))))
                        .assignable(vampireOfClan(Clan.AKUNANSE))
                        .usable(allOf(isReady(), referendumEligible))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                av.subjectId().ifPresent(subId -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.addMinionBonusVotes(subId, 1)));
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":vote_mod_nonacting")
                        .name("Wanderer's Counsel (Action Modifier Non-Acting, +1 Vote)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> eff.subjectId().ifPresent(subId ->
                                        game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addMinionBonusVotes(subId, 1)))))
                        .assignable(vampireOfClan(Clan.AKUNANSE))
                        .usable(allOf(isReady(), referendumEligible))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                av.subjectId().ifPresent(subId -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.addMinionBonusVotes(subId, 1)));
                            }
                        }));
    }

    /**
     * Builds {@code Zephyr} ({@code 102205}): post-action after unsuccessful (blocked or failed)
     * action (usable from torpor); {@code [cel]} unlock at end of turn; {@code [CEL]} unlock
     * immediately.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder zephyr(String id) {
        BiPredicate<Game, View> unsuccessful = (game, subject) -> game != null
                && game.view().currentAction()
                .flatMap(ActionView::outcome)
                .map(o -> o == ActionOutcome.BLOCKED || o == ActionOutcome.FAILED)
                .orElse(false);

        return ModifierCardHelpers.modifierCard(id, "Zephyr", "cel", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.UNLOCK_AT_END_OF_TURN, true);
                                }))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(anyOf(isReady(), inRegion(Region.TORPOR)), unsuccessful)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, effect) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(anyOf(isReady(), inRegion(Region.TORPOR)), unsuccessful)));
    }
}
