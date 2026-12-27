package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.effects.arguments.OptionTokens;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionHelpers;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.feeStakeCard;
import static net.vekn.vtes.effects.standard.StandardGameActions.*;

/**
 * Standard Action library card registrations (66 cards, alphabetical).
 */
public final class ActionCardsEtoG {

    private static final BiPredicate<Game, View> NOT_ANY_CONTESTED =
            (game, v) -> v != null && !v.isAnyContested();

    private ActionCardsEtoG() {
    }

    /**
     * Registers part 1 of ActionCardsEtoG (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, earthFeeder("100603"));

        add(cards, CardBuilder.create("100611")
                .name("Ecstatic Agony")
                .type("Action")
                .disciplines("aus")
                .combatModifier(LibraryActionModifiers.ecstaticAgonyStrength())
                .combatEffect(CombatEffectDefinition.builder("100611:press")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("100611:press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                        && minion != null
                                        && source != null
                                        && Attributes.EFFECT_LEVEL_SUPERIOR
                                        .equals(source.optionalString(
                                                        Attributes.EFFECT_LEVEL)
                                                .orElse(null))
                                        && cv.damageInflictedThisRound(
                                        minion.id()) > 0)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> LibraryActionHelpers
                                        .resolvePreternaturalStrength(
                                                game,
                                                action,
                                                Attributes.EFFECT_LEVEL_INFERIOR)))
                        .assignable(vampireWith("aus"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> LibraryActionHelpers
                                        .resolvePreternaturalStrength(
                                                game,
                                                action,
                                                Attributes.EFFECT_LEVEL_SUPERIOR)))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked())));

        add(cards, ActionShard3StubHelpersE.edgeVitiation("100614"));

        add(cards, edgedIllusion("100615"));

        add(cards, elementalStoicism("100625"));

        add(cards, theEmbrace("100633"));

        add(cards, emergencyPowers("100635"));

        add(cards, ActionShard3StubHelpersE.emergencyRations("100637"));

        add(cards, CardBuilder.create("100640")
                .name("Enchant Kindred")
                .type("Action")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> resolveBleedAction(
                                        game, action)))
                        .assignable(vampireWith("pre"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game,
                                                action) -> addBloodToUncontrolledTarget(
                                        action, 2)))
                        .argument(StandardGameActions.youngerUncontrolledVampireTargetArgument(
                                Attributes.TARGET_CARD))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                hasYoungerUncontrolledVampire()))));

        add(cards, enforcer("100642"));

        add(cards, englingFury("100643"));

        add(cards, ActionShard3StubHelpersE.enrage("100647"));

        add(cards, ensconced("100648"));

        add(cards, CardBuilder.create("102320")
                .name("Enthrall")
                .type("Action")
                .path("Cathari")
                .disciplines("obf pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("obf"), hasPath("Cathari")))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("pre"), hasPath("Cathari")))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnthrallSuperior))
                        .assignable(allOf(vampireWithSuperior("obf"), hasPath("Cathari")))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnthrallSuperior))
                        .assignable(allOf(vampireWithSuperior("pre"), hasPath("Cathari")))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked())));

        add(cards, enticement("100650"));

        add(cards, CardBuilder.create("100652")
                .name("Entrancement")
                .type("Action")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> resolveBleedAction(
                                        game, action)))
                        .assignable(vampireWith("pre"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action
                                        .optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(ally -> ally.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !ally.isAnyContested()
                                                && isAlly().test(game, ally)
                                                && !action.actingPlayerId().equals(ally.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && !game.wouldSelfContest(action.actingPlayerId(), ally))
                                        .ifPresent(ally -> StandardGameActions
                                                .transferAllyControl(
                                                        game,
                                                        ally,
                                                        action.actingPlayer()))))
                        .argument(StandardGameActions.stealAllyTargetArgument())
                        .assignable(vampireWithSuperior("pre"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                StandardGameActions.hasOtherPlayerAlly()))));

        add(cards, entrenching("100653"));

        add(cards, CardBuilder.create("100655")
                .name("Epiphany")
                .type("Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction(StandardGameActions::resolveEpiphanyAction))
                        .assignable(allOf(isVampire(), not(isAdvanced()), not(isMerged())))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(ActionShard3StubHelpersE.epiphanyChoosePartnerPrompt()));

        add(cards, ActionShard3StubHelpersE.erosion("100658"));

        add(cards, esbat("100660"));

        add(cards, ActionShard3StubHelpersE.espritDeCorps("100663"));

        add(cards, ActionShard3StubHelpersE.theEternalMask("100665"));

        add(cards, eternalVigilance("100666"));

        add(cards, ActionShard3StubHelpersE.exNihilo("100669"));

        add(cards, exile("100673"));

        add(cards, ActionShard3StubHelpersFtoG.fantasyWorld("100701"));

        add(cards, CardBuilder.create("100703")
                .name("Far Mastery")
                .type("Action")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> StandardGameActions
                                        .isTargetControlledByOtherPlayer(
                                                game, action,
                                                Attributes.TARGET_CARD))
                                .resolveAction((game, action) -> action
                                        .optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(retainer -> retainer.isInPlay()
                                                && !retainer.isAnyContested()
                                                && retainer.attachedTo()
                                                .filter(h -> !h.id().equals(action.actingMinionId())
                                                        && !h.isAnyContested()
                                                        && isVampire().test(game, h))
                                                .isPresent()
                                                && !game.wouldSelfContest(action.actingPlayerId(), retainer))
                                        .ifPresent(retainer -> StandardGameActions.transferRetainerControl(
                                                game,
                                                retainer,
                                                action.actingMinion(),
                                                action.actingPlayer()))))
                        .argument(StandardGameActions.stealRetainerTargetArgument())
                        .assignable(vampireWith("dom"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                readyWithBlood(1),
                                StandardGameActions.hasRetainerOnAnotherVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action
                                        .optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(ally -> ally.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                && !ally.isAnyContested()
                                                && isAlly().test(game, ally)
                                                && !action.actingPlayerId().equals(ally.optionalId(Attributes.CONTROLLER).orElse(null))
                                                && !game.wouldSelfContest(action.actingPlayerId(), ally))
                                        .ifPresent(ally -> StandardGameActions
                                                .transferAllyControl(
                                                        game,
                                                        ally,
                                                        action.actingPlayer()))))
                        .argument(StandardGameActions.stealAllyTargetArgument())
                        .assignable(vampireWithSuperior("dom"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                readyWithBlood(1),
                                StandardGameActions.hasOtherPlayerAlly()))));

        add(cards, ActionShard3StubHelpersFtoG.fatuusMastery("100708"));

        add(cards, CardBuilder.create("102248")
                .name("Feast of the Soul's Secrets")
                .type("Action")
                .clan("Salubri")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction((game, action) -> resolveBleedAction(
                                        game, action)))
                        .assignable(allOf(vampireWith("dom"), hasClan(Clan.SALUBRI)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    int dealt = resolveBleedAction(game, action);
                                    if (dealt >= 1) {
                                        View actor = action.actingMinion();
                                        int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                        UUID ctrlId = action.actingPlayerId();
                                        action.optionalId(Attributes.TARGET_CARD)
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                        && !v.isAnyContested()
                                                        && isVampire().test(game, v)
                                                        && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                                                .ifPresent(v -> {
                                                    Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
                                                    if (reg == Region.UNCONTROLLED) {
                                                        gainBlood(v, 2);
                                                    } else if (reg == Region.READY || reg == Region.TORPOR) {
                                                        StandardGameActions.gainBloodCapped(v, 2);
                                                    }
                                                });
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a younger vampire you control or in your uncontrolled region")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.READY, Region.TORPOR, Region.UNCONTROLLED)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    UUID ctrlId = av.controllerId();
                                    return av.game().views()
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && !v.isAnyContested()
                                                    && isVampire().test(av.game(), v)
                                                    && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                                    || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                                    || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                                    && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                                            .map(View::id)
                                            .toList();
                                })
                                .selections(1, 1)
                                .build())
                        .assignable(allOf(vampireWithSuperior("dom"), hasClan(Clan.SALUBRI)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(readyWithBlood(1), (game, actor) -> {
                            if (game == null || actor == null) {
                                return false;
                            }
                            int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                            UUID ctrlId = actor.controllerId();
                            return game.views().anyMatch(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && !v.isAnyContested()
                                    && isVampire().test(game, v)
                                    && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                    || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                    && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap);
                        }))));

        add(cards, feeStakeCard("100712", "Boston")
                .referendumModifier(LibraryActionModifiers.feeStakeCallerVoteBonus(
                        "Toreador", "Toreador antitribu")));

        add(cards, feeStakeCard("100713", "Corte"));

        add(cards, feeStakeCard("100714", "Los Angeles"));

        add(cards, feeStakeCard("100715", "New York")
                .referendumModifier(LibraryActionModifiers.feeStakeCallerVoteBonus(
                        "Brujah", "Brujah antitribu")));

        add(cards, feeStakeCard("100716", "Perth"));

        add(cards, feeStakeCard("100717", "Seattle")
                .referendumModifier(LibraryActionModifiers.feeStakeCallerVoteBonus(
                        "Gangrel", "Gangrel antitribu")));
    }

    /**
     * Registers part 2 of ActionCardsEtoG (31 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, felineSaboteur("100718"));

        add(cards, ActionShard3StubHelpersFtoG.fieldTraining("100725"));

        add(cards, CardBuilder.create("100726")
                .name("Fiendish Tongue")
                .type("Action")
                .sect(Sect.SABBAT)
                .actionModifier(LibraryActionModifiers.actionCardBlockerSectIntercept(
                        Sect.ANARCH, -1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    int dealt = resolveBleedAction(game, action);
                                    boolean successful = dealt > 0
                                            || action.optionalBoolean(
                                            Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false);
                                    if (successful) {
                                        View actor = action.actingMinion();
                                        if (hasClan(Clan.TZIMISCE).test(game, actor)) {
                                            actor.set(Attributes.FIENDISH_TONGUE_UNLOCK_READY, true);
                                        }
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100727")
                .name("Fifth Tradition: Hospitality")
                .type("Action")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action
                                        .optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(t -> {
                                            Region reg = t.optionalEnum(Attributes.REGION, Region.class, null);
                                            return (reg == Region.READY || reg == Region.TORPOR)
                                                    && !t.isAnyContested()
                                                    && isVampire().test(game, t);
                                        })
                                        .ifPresent(target -> StandardGameActions.gainBloodCapped(target, 4))))
                        .argument(StandardGameActions.otherVampireInPlayTargetArgument())
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                readyWithBlood(1),
                                StandardGameActions.hasOtherVampireInPlay()))));

        add(cards, fireDance("100733"));

        add(cards, fireOnTheMountain("100735"));

        add(cards, fleecingTheGaje("100746"));

        add(cards, CardBuilder.create("100747")
                .name("Fleetness")
                .type("Action")
                .disciplines("cel")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder("100747:maneuver")
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> resolveBleedAction(
                                        game, action)))
                        .assignable(vampireWith("cel"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    // [ANK 20210124]: fizzles if target unlocked or left ready before resolution.
                                    View target = action.targetMinion().orElse(null);
                                    if (target == null
                                            || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || target.isAnyContested()
                                            || !target.optionalBoolean(Attributes.LOCKED, false)) {
                                        return;
                                    }
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                })
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                        "100747:maneuver")))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isReady(), NOT_ANY_CONTESTED, isLocked())))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, s) -> game != null && s != null && game.views().anyMatch(
                                        v -> isMinion().test(game, v)
                                                && isReady().test(game, v)
                                                && !v.isAnyContested()
                                                && isLocked().test(game, v)
                                                && !s.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))))));

        add(cards, flurryOfAction("100752"));

        add(cards, CardBuilder.create("100759")
                .name("Force of Will")
                .type("Action")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .locksActingMinion(false)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("for"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), NOT_ANY_CONTESTED, isLocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .locksActingMinion(false)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("for"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), NOT_ANY_CONTESTED, isLocked(), canPayBlood(1))))
                .providedGameAction(GameActionDefinitionBuilder.create("100759:take_damage")
                        .name("Force of Will: Take Resolution Damage")
                        .use()
                        .allowOutOfPlayProvider()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> game != null && subject != null
                                && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.POST_ACTION
                                        && "100759".equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                        && !a.optionalBoolean(Attributes.FORCE_OF_WILL_DAMAGE_APPLIED, false)
                                        && a.actingPlayerId().equals(subject.id())
                                        && a.impulsePlayerId().map(subject.id()::equals).orElse(false))
                                .isPresent())
                        .evaluate((game, av) -> game.view().currentAction().ifPresent(action -> {
                            if (action.optionalBoolean(Attributes.FORCE_OF_WILL_DAMAGE_APPLIED, false)) {
                                return;
                            }
                            action.set(Attributes.FORCE_OF_WILL_DAMAGE_APPLIED, true);
                            int dmg = action.effectLevel()
                                    .filter(l -> "SUPERIOR".equalsIgnoreCase(l))
                                    .isPresent() ? 1 : 2;
                            View actor = action.actingMinion();
                            Region reg = actor.optionalEnum(Attributes.REGION, Region.class, null);
                            if ((reg == Region.READY || reg == Region.TORPOR) && !actor.isAnyContested()) {
                                StandardGameActions.applyNonCombatAggravatedDamage(game, actor, dmg);
                            }
                        }))));

        add(cards, CardBuilder.create("100768")
                .name("Forgery")
                .type("Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    int dealt = resolveBleedAction(game, action);
                                    boolean successful = dealt >= 1
                                            || action.optionalBoolean(
                                            Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false);
                                    View actor = action.actingMinion();
                                    if (successful && actor.isInPlay() && !actor.isAnyContested()) {
                                        StandardGameActions.gainBloodCapped(actor, 1);
                                    }
                                }))
                        .assignable(allOf(isVampire(), hasMinCapacity(5)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked())));

        add(cards, ActionShard3StubHelpersFtoG.formOfCorruption("100770"));

        add(cards, ActionShard3StubHelpersFtoG.foundersOfTheEbonyKingdom("100780"));

        add(cards, CardBuilder.create("100782")
                .name("Fourth Tradition: The Accounting")
                .type("Action")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game,
                                                action) -> addBloodToUncontrolledTarget(
                                        action, 3)))
                        .argument(StandardGameActions.youngerUncontrolledVampireTargetArgument(
                                Attributes.TARGET_CARD))
                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(readyWithBlood(1), hasYoungerUncontrolledVampire()))));

        add(cards, ActionShard3StubHelpersFtoG.theFraming("100786"));

        add(cards, ActionShard3StubHelpersFtoG.frozenObject("100795"));

        add(cards, ActionShard3StubHelpersFtoG.gamesOfInstinct("100801"));

        add(cards, CardBuilder.create("102290")
                .name("The Gate of Acheron")
                .type("Action")
                .clan("Hecata")
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .ifPresent(card -> {
                                            card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            card.moveTo(Region.IN_PLAY);
                                            card.set(Attributes.COUNTERS, 1);
                                            game.checkContest(card);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                        })))
                        .assignable(vampireOfClan(Clan.HECATA))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create("102290:unlock_counter")
                        .name("The Gate of Acheron: Add 1 Counter")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view()
                                        .currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn("unlock_counter")
                                && subject instanceof PlayerView activePlayer
                                && !activePlayer.isOusted()
                                && activePlayer.id().equals(provider.controllerId()))
                        .evaluate((game, actionView) -> actionView.provider()
                                .ifPresent(card -> {
                                    card.markUsedThisTurn("unlock_counter");
                                    card.set(Attributes.COUNTERS,
                                            card.optionalInteger(
                                                    Attributes.COUNTERS,
                                                    0) + 1);
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create("102290:resolve_unlock")
                        .name("The Gate of Acheron: Remove Ash Heap Cards / Burn Pool")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view()
                                        .currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn("resolve_unlock")
                                && subject instanceof PlayerView activePlayer
                                && !activePlayer.isOusted()
                                && activePlayer.id()
                                .equals(game.view().player(
                                                provider.controllerId())
                                        .preyId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(0)
                                .max(av -> {
                                    PlayerView activePlayer = av.game().view()
                                            .player(av.controllerId());
                                    int counters = av.provider()
                                            .map(c -> c.optionalInteger(
                                                    Attributes.COUNTERS,
                                                    0))
                                            .orElse(0);
                                    int libAshCount = (int) av.game().views()
                                            .filter(v -> activePlayer.id()
                                                    .equals(v.optionalId(
                                                                    Attributes.OWNER)
                                                            .orElse(null))
                                                    && v.optionalEnum(
                                                    Attributes.REGION,
                                                    Region.class,
                                                    null) == Region.ASH_HEAP
                                                    && v.optionalCard()
                                                    .map(c -> !c.isCrypt())
                                                    .orElse(false))
                                            .count();
                                    return Math.min(counters, libAshCount);
                                })
                                .split(
                                        av -> av.provider()
                                                .map(c -> c.optionalInteger(
                                                        Attributes.COUNTERS,
                                                        0))
                                                .orElse(0),
                                        "pool",
                                        "cards")
                                .unit("ash heap library cards to remove")
                                .build())
                        .evaluate((game, actionView) -> actionView.provider()
                                .ifPresent(card -> {
                                    PlayerView activePlayer = game.view().player(
                                            actionView.controllerId());
                                    int counters = card.optionalInteger(
                                            Attributes.COUNTERS, 0);
                                    if (counters <= 0 || card.isUsedThisTurn("resolve_unlock")) {
                                        return;
                                    }
                                    card.markUsedThisTurn("resolve_unlock");
                                    int chosenRemove = actionView.optionalInteger(
                                            Attributes.AMOUNT, 0);
                                    List<View> libraryAshHeap = new ArrayList<>(game
                                            .views()
                                            .filter(v -> activePlayer.id()
                                                    .equals(v.optionalId(
                                                                    Attributes.OWNER)
                                                            .orElse(null))
                                                    && v.optionalEnum(
                                                    Attributes.REGION,
                                                    Region.class,
                                                    null) == Region.ASH_HEAP
                                                    && v.optionalCard()
                                                    .map(c -> !c.isCrypt())
                                                    .orElse(false))
                                            .toList());
                                    int actualRemove = Math.min(
                                            Math.max(0, chosenRemove),
                                            Math.min(counters,
                                                    libraryAshHeap.size()));
                                    for (int i = 0; i < actualRemove; i++) {
                                        int idx = ThreadLocalRandom.current()
                                                .nextInt(libraryAshHeap
                                                        .size());
                                        View chosen = libraryAshHeap
                                                .remove(idx);
                                        chosen.moveTo(Region.REMOVED);
                                    }
                                    int poolToBurn = counters - actualRemove;
                                    if (poolToBurn > 0) {
                                        StandardGameActions.payPool(game,
                                                activePlayer,
                                                poolToBurn);
                                    }
                                    activePlayer.reconcile();
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create("102290:add_counter")
                        .name("The Gate of Acheron: Add 1 Counter")
                        .action(ActionDefinition.builder("102290:add_counter")
                                .baseStealth(1)
                                .directed(false)
                                .requiredClan(Clan.HECATA)
                                .requiredMinCapacity(4)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v))
                                        .ifPresent(card -> card.set(
                                                Attributes.COUNTERS,
                                                card.optionalInteger(
                                                        Attributes.COUNTERS,
                                                        0)
                                                        + 1))))
                        .assignable(allOf(vampireOfClan(Clan.HECATA), hasMinCapacity(4)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && provider.controllerId()
                                .equals(subject.controllerId())
                                && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)))
                .providedGameAction(GameActionDefinitionBuilder.create("102290:burn")
                        .name("The Gate of Acheron: Burn")
                        .action(ActionDefinition.builder("102290:burn")
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && isReadyAndUnlocked().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject))));

        add(cards, ActionShard3StubHelpersFtoG.gather("100812"));

        add(cards, gearUp("100813"));

        add(cards, ActionShard3StubHelpersFtoG.ghostEater("100816"));

        add(cards, ActionShard3StubHelpersFtoG.giftOfProteus("100827"));

        add(cards, goAnarch("100840"));

        add(cards, ActionShard3StubHelpersFtoG.goblinism("100841"));

        add(cards, CardBuilder.create("100845")
                .name("Govern the Unaligned")
                .type("Action")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    resolveBleedAction(game, action);
                                }))
                        .assignable(vampireWith("dom"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    addBloodToUncontrolledTarget(action, 3);
                                }))
                        .argument(StandardGameActions.youngerUncontrolledVampireTargetArgument(
                                Attributes.TARGET_CARD))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(readyWithBlood(1), hasYoungerUncontrolledVampire()))));

        add(cards, ActionShard3StubHelpersFtoG.gramle("100846"));

        add(cards, ActionShard3StubHelpersFtoG.graspTheGhostly("100851"));

        add(cards, CardBuilder.create("100852")
                .name("Graverobbing")
                .type("Action")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion()
                                            .orElse(null);
                                    if (target == null
                                            || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                                            || target.isAnyContested()
                                            || action.actingPlayerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                                            || game.wouldSelfContest(action.actingPlayerId(), target)) {
                                        game.view().appendCurrentActionLogDetail(
                                                "target no longer in torpor (fizzled)");
                                        return;
                                    }
                                    StandardGameActions.transferPermanentControl(game, target, action.actingPlayer());
                                    String vampName = target.optionalCard()
                                            .map(Card::name)
                                            .orElse("vampire");
                                    game.view().appendCurrentActionLogDetail(
                                            "stole " + vampName
                                                    + " from torpor");
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(
                                                Attributes.REGION,
                                                Region.class,
                                                null) == Region.TORPOR
                                                && !v.isAnyContested())
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .filter(v -> !av.controllerId().equals(v
                                                .optionalId(Attributes.CONTROLLER)
                                                .orElse(null)))
                                        .filter(v -> !av.game().wouldSelfContest(av.controllerId(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("dom"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && subject != null
                                        && game.views().anyMatch(v -> v
                                        .optionalEnum(Attributes.REGION,
                                                Region.class,
                                                null) == Region.TORPOR
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v)
                                        && !subject.controllerId()
                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && !game.wouldSelfContest(subject.controllerId(), v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(
                                            Attributes.FOLLOWUP_DONE,
                                            false)) {
                                        return;
                                    }
                                    View target = action.targetMinion()
                                            .orElse(null);
                                    if (target == null
                                            || target.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                                            || target.isAnyContested()
                                            || action.actingPlayerId().equals(target.optionalId(Attributes.CONTROLLER).orElse(null))
                                            || game.wouldSelfContest(action.actingPlayerId(), target)) {
                                        game.view().appendCurrentActionLogDetail(
                                                "target no longer in torpor (fizzled)");
                                        return;
                                    }
                                    StandardGameActions.transferPermanentControl(game, target, action.actingPlayer());
                                    String vampName = target.optionalCard()
                                            .map(Card::name)
                                            .orElse("vampire");
                                    game.view().appendCurrentActionLogDetail(
                                            "stole " + vampName
                                                    + " from torpor");
                                    View actor = action.actingMinion();
                                    if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && actor.optionalInteger(Attributes.BLOOD, 0) >= 2
                                            && target.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                            && !target.isAnyContested()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                StandardGameActions.GRAVEROBBING_READY,
                                                action.actingPlayerId(),
                                                actor.id(),
                                                action.id(),
                                                Map.of(Attributes.TARGET_MINION,
                                                        target.id().toString()));
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(
                                                Attributes.REGION,
                                                Region.class,
                                                null) == Region.TORPOR
                                                && !v.isAnyContested())
                                        .filter(v -> isVampire().test(av.game(), v))
                                        .filter(v -> !av.controllerId().equals(v
                                                .optionalId(Attributes.CONTROLLER)
                                                .orElse(null)))
                                        .filter(v -> !av.game().wouldSelfContest(av.controllerId(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && subject != null
                                        && game.views().anyMatch(v -> v
                                        .optionalEnum(Attributes.REGION,
                                                Region.class,
                                                null) == Region.TORPOR
                                        && !v.isAnyContested()
                                        && isVampire().test(game, v)
                                        && !subject.controllerId()
                                        .equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && !game.wouldSelfContest(subject.controllerId(), v))))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionShard3StubHelpersFtoG.greaterCurse("100854"));

        add(cards, gremlins("100856"));

        add(cards, ActionShard3StubHelpersFtoG.guardDuty("100864"));
    }


    private static EntityChoiceArgument anyActivePlayerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .entityTypes(EntityType.PLAYER)
                .candidates(av -> av.game().view().players().stream()
                        .filter(p -> !p.isOusted())
                        .map(View::id)
                        .toList())
                .build();
    }

    private static int countGehennaInPlay(Game game) {
        return (int) game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                        && v.optionalCard().map(Card::isGehenna).orElse(false))
                .count();
    }

    /**
     * Builds {@code Earth-Feeder} ({@code 100603}): +2 stealth hunt action, Laibon; if hunt
     * succeeds, attach to acting Laibon (passive +1 stealth when hunting; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder earthFeeder(String id) {
        return ActionCardHelpers.actionCard(id, "Earth-Feeder", null, null, 0, 0, false, false)
                .sect(Sect.LAIBON)
                .actionModifier(new net.vekn.vtes.effects.ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action != null && source != null && actingMinion != null
                                && action.actionKind() == ActionKind.HUNT
                                && source.attachedToId().map(actingMinion.id()::equals).orElse(false)) {
                            return 1;
                        }
                        return 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveHuntAction(game, action);
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInPlay()
                                            && notHasAttachedCard(id).test(game, actor)) {
                                        ActionCardHelpers.attachActionCardToView(game, action, actor, card -> {
                                        });
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Edged Illusion} ({@code 100615}): 2 blood; {@code [chi]} D lock a ready minion
     * and inflict 1 unpreventable damage; {@code [CHI]} D choose any Methuselah and inflict 1
     * unpreventable damage on each targetable ready minion they control ({@code [RTR 20080808]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder edgedIllusion(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady(), NOT_ANY_CONTESTED);
        return ActionCardHelpers.actionCard(id, "Edged Illusion", "chi", null, 2, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(target -> readyMinion.test(game, target))
                                        .ifPresent(target -> {
                                            target.set(Attributes.LOCKED, true);
                                            ActionCardHelpers.inflictDamage(game, target, 1);
                                        })))
                        .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(readyMinion))
                        .assignable(vampireWith("chi"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(readyWithBlood(2), existsViewMatching(readyMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .ifPresent(pid -> game.views()
                                                .filter(v -> readyMinion.test(game, v)
                                                        && pid.equals(v.controllerId())
                                                        && !isBlockedByTargetingImmunity(action, v))
                                                .toList()
                                                .forEach(m -> ActionCardHelpers.inflictDamage(game, m, 1)))))
                        .argument(anyActivePlayerArgument())
                        .assignable(vampireWithSuperior("chi"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithBlood(2)));
    }

    /**
     * Builds {@code Elemental Stoicism} ({@code 100625}): Action / Combat; {@code [for]} prevent
     * 1 non-aggravated damage; {@code [for][obf]} treat all aggravated damage as normal this
     * combat; {@code [FOR][obf]} +1 stealth action: attach so vampire passively treats aggravated
     * combat damage as normal (burn if vampire goes to torpor).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder elementalStoicism(String id) {
        return CardBuilder.create(id)
                .name("Elemental Stoicism")
                .type(CardTypes.ACTION_COMBAT)
                .disciplines("for obf")
                .combatEffect(CombatEffectDefinition.builder(id + ":attached_agg_passive")
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .treatAggravatedAsNormal(true)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for_obf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.PRESS, CombatStep.END_OF_COMBAT)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(vampireWithAll("for", "obf"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(allOf(vampireWithSuperior("for"), hasDiscipline("obf")))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Emergency Powers} ({@code 100635}): burn option, unique, +1 stealth, requires
     * ready Seraph; attach to acting Seraph for {@code +X} votes during political actions where X
     * is the number of Gehenna cards in play (burns whenever 0 Gehenna remain in play).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder emergencyPowers(String id) {
        return ActionCardHelpers.actionCard(id, "Emergency Powers", null, null, 0, true, true)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View host, Value<String> current) {
                        if (host == null || host.game() == null) {
                            return current;
                        }
                        int gehenna = countGehennaInPlay(host.game());
                        if (gehenna <= 0) {
                            return current;
                        }
                        int base = Integer.parseInt(current.value());
                        return current.alter(String.valueOf(base + gehenna),
                                "Emergency Powers (+" + gehenna + " votes)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (countGehennaInPlay(game) > 0) {
                                        ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    }
                                }))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Enforcer} ({@code 100642}): +1 stealth, Osebo; attach to acting Osebo for
     * +1 strength while Osebo (max 1 Enforcer per minion).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder enforcer(String id) {
        return ActionCardHelpers.actionCard(id, "Enforcer", null, 0)
                .clan("Osebo")
                .attributeEffect(new NumericAttributeEffect(
                        Attributes.STRENGTH, v -> v + 1, "+1 strength from Enforcer",
                        target -> target != null && target.game() != null
                                && hasClan(Clan.OSEBO).test(target.game(), target)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null && notHasAttachedCard(id).test(game, actor)) {
                                        ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.OSEBO))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))));
    }

    /**
     * Builds {@code Engling Fury} ({@code 100643}): +1 stealth; {@code [for]} gain 2 blood;
     * {@code [spi]} gain 2 blood and unlock during next discard phase; {@code [SPI]} gain 2 blood
     * and unlock immediately.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder englingFury(String id) {
        return ActionCardHelpers.actionCard(id, "Engling Fury", "spi for", null, 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    StandardGameActions.gainBloodCapped(a, 2);
                                }))
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    StandardGameActions.gainBloodCapped(a, 2);
                                    a.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                                }))
                        .assignable(vampireWith("spi"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    StandardGameActions.gainBloodCapped(a, 2);
                                    a.set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Ensconced} ({@code 100648}): {@code [vis]} {@code [ACTION]} +1 stealth, put on
     * a location and unlock acting vampire (while ready, controller may burn to fail an action
     * directed at that location and enter combat); {@code [VIS]} {@code [REACTION]} during an
     * action directed at a location, unlock, fail action, and enter combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ensconced(String id) {
        return CardBuilder.create(id)
                .name("Ensconced")
                .type(CardTypes.ACTION_REACTION)
                .disciplines("vis")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View loc = action.targetCard().orElse(null);
                                    View actor = action.actingMinion();
                                    View card = action.sourceCard().orElse(null);
                                    if (loc != null && loc.isInPlay() && !loc.isAnyContested() && card != null) {
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.moveTo(Region.IN_PLAY);
                                        loc.attachView(card);
                                        if (actor != null) {
                                            card.set(Attributes.OPTION, actor.id().toString());
                                            actor.set(Attributes.LOCKED, false);
                                        }
                                        card.syncProvidedGameActions();
                                        game.reconcile();
                                    }
                                }))
                        .argument(locationTargetArgument())
                        .assignable(vampireWith("vis"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                (game, s) -> hasAnyInPlayLocation(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    View reactor = eff.subject().orElse(null);
                                    if (reactor != null) {
                                        reactor.set(Attributes.LOCKED, false);
                                        action.failAndEnterCombat(reactor.id());
                                    } else {
                                        action.failFromEffect();
                                    }
                                }))
                        .usableByLockedMinion()
                        .assignable(vampireWithSuperior("vis"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), NOT_ANY_CONTESTED, hasActiveAction(),
                                (game, s) -> game.view().currentAction()
                                        .filter(a -> (a.state() == ActionState.SELECT_BLOCKERS
                                                || a.state() == ActionState.BLOCKS_DECLINED)
                                                && a.isDirected())
                                        .isPresent(),
                                (game, s) -> isActionDirectedAtAnyLocation(game))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept_combat")
                        .name("Ensconced: Burn to Fail Action and Enter Combat")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isAnyContested()
                                    || net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                    || subject == null) {
                                return false;
                            }
                            UUID hostLocId = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                            UUID boundVampId = parseUuid(provider.optionalString(Attributes.OPTION).orElse(null));
                            if (hostLocId == null || boundVampId == null) {
                                return false;
                            }
                            View boundVamp = LibraryCardSupport.findView_ReactionWave18(game, boundVampId).orElse(null);
                            if (boundVamp == null
                                    || !isReady().test(game, boundVamp)
                                    || boundVamp.isAnyContested()
                                    || !subject.id().equals(boundVamp.optionalId(Attributes.CONTROLLER).orElse(null))) {
                                return false;
                            }
                            return game.view().currentAction()
                                    .filter(a -> (a.state() == ActionState.SELECT_BLOCKERS
                                            || a.state() == ActionState.BLOCKS_DECLINED)
                                            && a.isDirected()
                                            && hostLocId.equals(a.targetCardId().orElse(null))
                                            && a.impulsePlayerId().map(subject.id()::equals).orElse(false))
                                    .isPresent();
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            ActionView action = game.view().mandatoryCurrentAction();
                            if (provider != null && action != null) {
                                UUID boundVampId = parseUuid(provider.optionalString(Attributes.OPTION).orElse(null));
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                                action.failAndEnterCombat(boundVampId);
                            }
                        }));
    }

    /**
     * Builds {@code Enticement} ({@code 100650}): {@code [ser]} D burn the Edge to burn 2 pool
     * from prey (your minions cannot bleed rest of turn, even if Edge lost per {@code [LSJ 20100527]});
     * {@code [SER]} burn 3 pool from prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder enticement(String id) {
        return ActionCardHelpers.actionCard(id, "Enticement", "ser", null, 0, false, false)
                .gameAction(enticementAction(2, vampireWith("ser")))
                .gameAction(enticementAction(3, vampireWithSuperior("ser")));
    }

    private static GameActionDefinitionBuilder enticementAction(int poolBurn, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> {
                            PlayerView ctrl = action.actingPlayer();
                            // [LSJ 20100527]: bleed prohibition applies even if Edge was lost mid-action.
                            ctrl.set(Attributes.PLAYER_CANNOT_BLEED_THIS_TURN, true);
                            if (!game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                return;
                            }
                            game.view().clearEdge();
                            if (ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                StandardGameActions.payPool(game, ctrl.prey(), poolBurn);
                            }
                        }))
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl != null && ctrl.prey() != null && !ctrl.prey().isOusted()) {
                        av.set(Attributes.TARGET_PLAYER, ctrl.prey().id());
                    }
                })
                .assignable(assignable)
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(isReadyAndUnlocked(), hasTheEdge()));
    }

    /**
     * Builds {@code Entrenching} ({@code 100653}): +1 stealth; if acting vampire has 4 or more blood
     * at resolution, gains 4 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder entrenching(String id) {
        return ActionCardHelpers.actionCard(id, "Entrenching", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor.optionalInteger(Attributes.BLOOD, 0) >= 4) {
                                        StandardGameActions.gainBloodCapped(actor, 4);
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Esbat} ({@code 100660}): +1 stealth, requires Sabbat vampire; move 2 blood from
     * the blood bank to an unlocked Sabbat vampire, or move 1 blood to each of two unlocked Sabbat
     * vampires (fizzling per target if locked before resolution per {@code [ANK 20210124]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder esbat(String id) {
        BiPredicate<Game, View> unlockedSabbat = (game, v) -> {
            if (v == null || v.isAnyContested()) {
                return false;
            }
            Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
            return (reg == Region.READY || reg == Region.TORPOR)
                    && isVampire().test(game, v)
                    && isUnlocked().test(game, v)
                    && hasSect(Sect.SABBAT).test(game, v);
        };
        return CardBuilder.create(id)
                .name("Esbat")
                .type(CardTypes.ACTION)
                .sect(Sect.SABBAT)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    List<UUID> targets = LibraryCardSupport.parseUuidCsv(
                                            action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                                    int each = targets.size() == 1 ? 2 : 1;
                                    for (UUID tid : targets) {
                                        LibraryCardSupport.findView_ActionWave14(game, tid)
                                                .filter(v -> unlockedSabbat.test(game, v))
                                                .ifPresent(v -> StandardGameActions.gainBloodCapped(v, each));
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .description("Choose one or two unlocked Sabbat vampires")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .selections(1, 2)
                                .candidates(av -> {
                                    UUID actorId = av.subjectId().orElse(null);
                                    return av.game().views()
                                            .filter(v -> !v.id().equals(actorId)
                                                    && unlockedSabbat.test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), (game, actor) -> actor != null
                                && game.views().anyMatch(
                                v -> !v.id().equals(actor.id()) && unlockedSabbat.test(game, v)))));
    }

    /**
     * Builds {@code Eternal Vigilance} ({@code 100666}): 1 blood, +1 stealth, Sabbat titled;
     * attach to acting vampire (during an action, burn 1 blood to unlock and attempt to block per
     * {@code [LSJ 20010714-2]} / {@code [ANK 20181122-2]}; burn on torpor).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eternalVigilance(String id) {
        return ActionCardHelpers.actionCard(id, "Eternal Vigilance", null, null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    ActionCardHelpers.attachActionCardToView(game, action, a, card -> {
                                    });
                                }))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":wake_block")
                        .name("Eternal Vigilance: Burn 1 Blood to Unlock and Attempt to Block")
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .flatMap(sid -> ActionCardHelpers.findView_Wave20(game, sid))
                                        .ifPresent(s -> {
                                            StandardGameActions.payBlood(s, 1);
                                            s.set(Attributes.LOCKED, false);
                                        })))
                        .usableByLockedMinion()
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(
                                StandardGameActions::canMinionAttemptUnlockBlock,
                                (game, s) -> s != null && s.optionalInteger(Attributes.BLOOD, 0) >= 1))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Exile} ({@code 100673}): 2 blood, +1 stealth; {@code [pre]} D lock an ally
     * or younger vampire and unlock acting vampire; {@code [PRE]} D lock X Orun to send a vampire
     * or imbued with capacity/cost &lt;= 2X to owner's uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder exile(String id) {
        BiPredicate<View, View> exileInfTarget = (actor, v) -> {
            if (actor == null || v == null || v.isAnyContested() || v.id().equals(actor.id())) {
                return false;
            }
            Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
            if (isAlly().test(actor.game(), v)) {
                return reg == Region.READY;
            }
            if (isVampire().test(actor.game(), v)) {
                return (reg == Region.READY || reg == Region.TORPOR)
                        && LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor);
            }
            return false;
        };
        BiPredicate<Game, View> exileSupTarget = (game, v) -> {
            if (v == null || v.isAnyContested()) {
                return false;
            }
            Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
            boolean validReg = reg == Region.READY || reg == Region.TORPOR || reg == Region.INCAPACITATED;
            return validReg && (isVampire().test(game, v) || isImbued().test(game, v));
        };
        return ActionCardHelpers.actionCard(id, "Exile", "pre", null, 2, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .filter(t -> exileInfTarget.test(actor, t))
                                            .ifPresent(t -> t.set(Attributes.LOCKED, true));
                                    if (actor != null && actor.isInPlay()) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(readyWithBlood(2), (game, s) -> s != null
                                && game.views().anyMatch(v -> exileInfTarget.test(s, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an ally or younger vampire")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject()
                                        .map(s -> av.game().views()
                                                .filter(v -> exileInfTarget.test(s, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    int chosenX = action.optionalInteger(Attributes.AMOUNT, 1);
                                    int locked = ActionCardHelpers.lockUnlockedOrun(actor, Math.max(1, chosenX));
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .filter(t -> exileSupTarget.test(game, t)
                                                    && ActionCardHelpers.capacityOf_Wave20(t) <= 2 * locked)
                                            .ifPresent(t -> StandardGameActions.moveVampireOrImbuedToUncontrolled(game, t));
                                }))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(readyWithBlood(2), (game, s) -> {
                            int maxOrun = s != null ? ActionCardHelpers.countUnlockedOrun(s) : 0;
                            return maxOrun > 0 && game.views().anyMatch(v -> exileSupTarget.test(game, v)
                                    && ActionCardHelpers.capacityOf_Wave20(v) <= 2 * maxOrun);
                        }))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many Orun to lock")
                                .min(1)
                                .max(av -> av.subject()
                                        .map(ActionCardHelpers::countUnlockedOrun)
                                        .orElse(1))
                                .unit("Orun")
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire or imbued with capacity or cost at most 2X")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR, Region.INCAPACITATED)
                                .candidates(av -> {
                                    int maxX = av.optionalInteger(Attributes.AMOUNT,
                                            av.subject().map(ActionCardHelpers::countUnlockedOrun).orElse(0));
                                    return av.game().views()
                                            .filter(v -> exileSupTarget.test(av.game(), v)
                                                    && ActionCardHelpers.capacityOf_Wave20(v) <= 2 * maxX)
                                            .map(View::id)
                                            .toList();
                                })
                                .build()));
    }

    /**
     * Builds {@code Feline Saboteur} ({@code 100718}): {@code [ani][obf]} D choose any Methuselah
     * to discard 1 card at random from hand (and replace); {@code [ANI][OBF]} discard, burn top 4
     * cards of library, then replace discarded card ({@code [ANK 20180725]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder felineSaboteur(String id) {
        return ActionCardHelpers.actionCard(id, "Feline Saboteur", "ani obf", null, 0, 0, false)
                .gameAction(felineSaboteurAction(false))
                .gameAction(felineSaboteurAction(true));
    }

    private static GameActionDefinitionBuilder felineSaboteurAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                .map(pid -> game.view().player(pid))
                                .filter(target -> !target.isOusted())
                                .ifPresent(target -> {
                                    List<CardView> hand = new ArrayList<>(target.hand());
                                    boolean discarded = false;
                                    if (!hand.isEmpty()) {
                                        int idx = ThreadLocalRandom.current().nextInt(hand.size());
                                        CardView disc = hand.get(idx);
                                        disc.moveTo(Region.ASH_HEAP);
                                        discarded = true;
                                        game.view().appendCurrentActionLogDetail(
                                                "discarded " + disc.optionalCard().map(Card::name).orElse("1 card"));
                                    }
                                    if (superior) {
                                        List<CardView> lib = new ArrayList<>(target.library());
                                        int burned = Math.min(4, lib.size());
                                        for (int i = 0; i < burned; i++) {
                                            lib.get(i).moveTo(Region.ASH_HEAP);
                                        }
                                        if (burned > 0) {
                                            game.view().appendCurrentActionLogDetail(
                                                    "burned top " + burned + " library cards");
                                        }
                                    }
                                    target.reconcile();
                                    // [ANK 20180725]: replace discarded card AFTER burning 4 library cards.
                                    if (discarded && target.hand().size() < target.effectiveHandSize()) {
                                        game.queue().push(Events.drawToHandsize(target.id()));
                                    }
                                })))
                .argument(anyActivePlayerArgument())
                .assignable(superior ? vampireWithAllSuperior("ani", "obf") : vampireWithAll("ani", "obf"))
                .usable(StandardGameActions.handProviderUsable())
                .usable(isReadyAndUnlocked());
    }

    /**
     * Builds {@code Fire Dance} ({@code 100733}): +1 stealth, Sabbat titled; attach to Sabbat
     * vampire (once each combat may treat 1 aggravated damage as normal; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fireDance(String id) {
        BiPredicate<Game, View> sabbatTarget = (game, v) -> {
            if (v == null || v.isAnyContested()) {
                return false;
            }
            Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
            return (reg == Region.READY || reg == Region.TORPOR)
                    && vampireOfSect(Sect.SABBAT).test(game, v)
                    && notHasAttachedCard(id).test(game, v);
        };
        return ActionCardHelpers.actionCard(id, "Fire Dance", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .filter(t -> sabbatTarget.test(game, t))
                                        .ifPresent(t -> ActionCardHelpers.attachActionCardToView(game, action, t, card -> {
                                        }))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(sabbatTarget)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Sabbat vampire without Fire Dance")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> sabbatTarget.test(av.game(), v))
                                        .map(View::id).toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":treat_normal")
                        .name("Fire Dance: Treat 1 Aggravated Damage as Normal")
                        .combat(CombatEffectDefinition.builder(id + ":agg_normal")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id);
                                    String prev = combat.optionalString(Attributes.DEATH_PACT_AGG_TO_NORMAL).orElse("");
                                    String token = sid + ":1";
                                    combat.set(Attributes.DEATH_PACT_AGG_TO_NORMAL,
                                            prev.isBlank() ? token : prev + "," + token);
                                }))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentCombat()
                                .filter(c -> !c.hasCombatUsedAction(subject.id() + ":" + id)
                                        && c.pendingDamagePackets().stream().anyMatch(p ->
                                        subject.id().equals(p.targetMinionId())
                                                && p.damageType() == DamageType.AGGRAVATED
                                                && p.remaining() > 0))
                                .isPresent()));
    }

    /**
     * Builds {@code Fire on the Mountain} ({@code 100735}): +1 stealth, Laibon; D diablerize a
     * locked vampire in torpor (fizzles if unlocked or no longer in torpor per
     * {@code [ANK 20210124]}); +2 votes in resulting blood hunt referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fireOnTheMountain(String id) {
        return ActionCardHelpers.actionCard(id, "Fire on the Mountain", null, null, 0, 0, false, false)
                .sect(Sect.LAIBON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .diablerie()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View victim = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .orElse(null);
                                    // [ANK 20210124]: fizzles if victim unlocked, left torpor, or contested.
                                    if (victim == null
                                            || victim.optionalEnum(Attributes.REGION, Region.class, null) != Region.TORPOR
                                            || !victim.optionalBoolean(Attributes.LOCKED, false)
                                            || victim.isAnyContested()
                                            || victim.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) > 0) {
                                        return;
                                    }
                                    action.set(Attributes.BLOOD_HUNT_ACTOR_BONUS_VOTES, 2);
                                    net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                                            .resolveDiablerieAction(game, action);
                                }))
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), isNotBloodCursed()))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !lockedTorporVampires(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a locked vampire in torpor to diablerize")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> lockedTorporVampires(av.game()).stream().map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Fleecing the Gaje} ({@code 100746}): Ravnos; D move a retainer, an equipment,
     * or 1 blood from a younger vampire controlled by another Methuselah to this Ravnos.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fleecingTheGaje(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> {
            if (actor == null || v == null || v.isAnyContested()) {
                return false;
            }
            Region reg = v.optionalEnum(Attributes.REGION, Region.class, null);
            return (reg == Region.READY || reg == Region.TORPOR)
                    && isVampire().test(actor.game(), v)
                    && !actor.controllerId().equals(v.controllerId())
                    && LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor)
                    && (v.optionalInteger(Attributes.BLOOD, 0) > 0
                    || !stealableAttachments(actor.game(), actor, v).isEmpty());
        };
        return ActionCardHelpers.actionCard(id, "Fleecing the Gaje", null, "Ravnos", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    String choice = action.optionalString(Attributes.OPTION).orElse("");
                                    if (actor == null || target == null || target.isAnyContested()) {
                                        return;
                                    }
                                    Region reg = target.optionalEnum(Attributes.REGION, Region.class, null);
                                    if ((reg != Region.READY && reg != Region.TORPOR)
                                            || actor.controllerId().equals(target.controllerId())
                                            || LibraryCardSupport.capacityOf(target) >= LibraryCardSupport.capacityOf(actor)) {
                                        return;
                                    }
                                    if (OptionTokens.BLOOD.equalsIgnoreCase(choice)) {
                                        if (target.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(target, 1);
                                            StandardGameActions.gainBloodCapped(actor, 1);
                                        }
                                    } else {
                                        try {
                                            UUID cardId = UUID.fromString(choice);
                                            LibraryCardSupport.findView_ActionWave14(game, cardId)
                                                    .filter(c -> c.isInPlay()
                                                            && !c.isAnyContested()
                                                            && c.attachedToId().map(target.id()::equals).orElse(false)
                                                            && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, c, actor))
                                                    .ifPresent(card -> LibraryCardSupport.transferEquipmentOrRetainer(game, card, actor));
                                        } catch (IllegalArgumentException ignored) {
                                            // Ignore malformed option
                                        }
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a younger vampire controlled by another Methuselah")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> targetFilter.test(actor, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a retainer, equipment, or 1 blood to move")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    View actor = av.subject().orElse(null);
                                    View target = av.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> LibraryCardSupport.findView_ActionWave14(av.game(), tid))
                                            .orElse(null);
                                    if (actor == null || target == null) {
                                        return items;
                                    }
                                    if (target.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        items.add(new ArgumentPromptSpec.OptionItem(OptionTokens.BLOOD, "Move 1 blood"));
                                    }
                                    for (View att : stealableAttachments(av.game(), actor, target)) {
                                        String label = att.optionalCard().map(Card::name).orElse("Card");
                                        items.add(new ArgumentPromptSpec.OptionItem(att.id().toString(), "Steal " + label));
                                    }
                                    return items;
                                })
                                .build())
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), LibraryCardSupport.existsActorScopedView(targetFilter))));
    }

    /**
     * Builds {@code Flurry of Action} ({@code 100752}): {@code [cel]} D bleed + draw 2 cards on
     * success (discard down afterward; draws via pipeline even from empty library per
     * {@code [LSJ 20060620]}); {@code [CEL]} D bleed + unlock on success.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder flurryOfAction(String id) {
        return ActionCardHelpers.actionCard(id, "Flurry of Action", "cel", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    int dealt = StandardGameActions.resolveBleedAction(game, action);
                                    boolean successful = dealt > 0
                                            || action.optionalBoolean(
                                            Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false);
                                    if (successful) {
                                        PlayerView p = action.actingPlayer();
                                        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, p.id(), 2);
                                    }
                                }))
                        .assignable(vampireWith("cel"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    int dealt = StandardGameActions.resolveBleedAction(game, action);
                                    boolean successful = dealt > 0
                                            || action.optionalBoolean(
                                            Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false);
                                    View actor = action.actingMinion();
                                    if (successful
                                            && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !actor.isAnyContested()) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Gear Up} ({@code 100813}): 1 blood, +1 stealth, requires Anarch; {@code [nec]}
     * unlock &amp; move a library card from ash heap to hand; {@code [pre]} unlock &amp; +1 stealth
     * until end of turn; {@code [vic]} unlock &amp; +1 strength until next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gearUp(String id) {
        return ActionCardHelpers.actionCard(id, "Gear Up", "nec pre vic", null, 1, false, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                    PlayerView ctrl = action.actingPlayer();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                    && ctrl.id().equals(c.optionalId(Attributes.OWNER).orElse(null))
                                                    && c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                            .ifPresent(card -> {
                                                card.set(Attributes.CONTROLLER, ctrl.id());
                                                card.set(Attributes.INDEX, ctrl.hand().size());
                                                card.moveTo(Region.HAND);
                                                ctrl.reconcile();
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a library card in your ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(vampireWith("nec"), hasSect(Sect.ANARCH)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> game.view().player(s.controllerId()).ashHeap().stream()
                                        .anyMatch(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                    actor.set(Attributes.GEAR_UP_STEALTH_TURN,
                                            actor.optionalInteger(Attributes.GEAR_UP_STEALTH_TURN, 0) + 1);
                                }))
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.LOCKED, false);
                                    actor.set(Attributes.GEAR_UP_STRENGTH_UNTIL_UNLOCK,
                                            actor.optionalInteger(Attributes.GEAR_UP_STRENGTH_UNTIL_UNLOCK, 0) + 1);
                                }))
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(readyWithBlood(1)));
    }

    /**
     * Builds {@code Go Anarch} ({@code 100840}): +1 stealth, requires ready non-titled, non-Anarch
     * vampire; attach to acting vampire; changes actual sect to Anarch (burns on sect change per
     * {@code [LSJ 20100811]}) and unlocks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder goAnarch(String id) {
        return CardBuilder.create(id)
                .name("Go Anarch")
                .type(CardTypes.ACTION)
                .makesAnarch()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    actor.set(Attributes.SECT, Sect.ANARCH.name());
                                    ActionCardHelpers.attachActionCardToView(game, action, actor,
                                            c -> c.set(Attributes.OPTION, "tracked"));
                                    actor.set(Attributes.LOCKED, false);
                                }))
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isNonTitled()))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Gremlins} ({@code 100856}): {@code [dom]} D bleed +1 bleed;
     * {@code [myt]} +1 stealth D burn non-melee equipment (excluding Equipment-Locations per
     * {@code [LSJ 20080114]}, including {@code ACTS_AS_EQUIPMENT_IN_PLAY});
     * {@code [MYT]} +1 stealth D bleed +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gremlins(String id) {
        BiPredicate<Game, View> nonMeleeEquipment = (game, v) -> ActionCardHelpers.isNonLocationEquipment(v)
                && v.optionalCard()
                .flatMap(Card::weaponDefinition)
                .map(w -> w.weaponType() != WeaponDefinition.WeaponType.MELEE)
                .orElse(true);
        return ActionCardHelpers.actionCard(id, "Gremlins", "myt dom", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("dom"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetCard()
                                        .filter(c -> nonMeleeEquipment.test(game, c))
                                        .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c))))
                        .argument(ActionCardHelpers.inPlayCardArgument(nonMeleeEquipment))
                        .assignable(vampireWith("myt"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(nonMeleeEquipment))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReadyAndUnlocked()));
    }

    private static boolean hasAnyInPlayLocation(Game game) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isAnyContested() && isLocationPermanent().test(game, v));
    }

    private static BiPredicate<Game, View> hasTheEdge() {
        return (game, subject) -> game != null && subject != null
                && game.view().edgeHolderId().map(subject.controllerId()::equals).orElse(false);
    }

    private static boolean isActionDirectedAtAnyLocation(Game game) {
        return game.view().currentAction()
                .filter(ActionView::isDirected)
                .flatMap(ActionView::targetCard)
                .map(c -> isLocationPermanent().test(game, c))
                .orElse(false);
    }

    private static EntityChoiceArgument locationTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an in-play location")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isAnyContested() && isLocationPermanent().test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static List<View> lockedTorporVampires(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                        && isVampire().test(game, v)
                        && isLocked().test(game, v)
                        && v.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0) <= 0)
                .toList();
    }

    private static UUID parseUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static List<View> stealableAttachments(Game game, View actor, View host) {
        return host.attachedViews().stream()
                .filter(a -> a.isInPlay() && !a.isAnyContested()
                        && (ActionCardHelpers.isNonLocationEquipment(a) || ActionCardHelpers.isRetainer(a))
                        && LibraryCardSupport.canReceiveEquipmentOrRetainer(game, a, actor))
                .toList();
    }

    /**
     * Builds {@code The Embrace} ({@code 100633}): 2 blood, +1 stealth, requires non-sterile
     * vampire; enters play as a 1-capacity non-unique vampire of same clan and sect as acting
     * vampire, and must hunt this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theEmbrace(String id) {
        return CardBuilder.create(id)
                .name("The Embrace")
                .type(CardTypes.ACTION)
                .capacity(1)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion();
                                    if (card == null || actor == null) {
                                        return;
                                    }
                                    String clan = evaluatedClan(actor)
                                            .map(Clan::displayName)
                                            .orElseGet(() -> actor.get(Card.CLAN));
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 1);
                                    card.set(Attributes.BLOOD, 0);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.MANDATORY_HUNT_THIS_TURN, true);
                                    card.set(Attributes.SECT, sect.name());
                                    if (clan != null && !clan.isBlank()) {
                                        card.set(Attributes.CLAN, clan);
                                    }
                                    card.moveTo(Region.READY);
                                    action.actingPlayer().set(Attributes.PLAYER_CANNOT_BLEED_THIS_TURN, true);
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                }))
                        .assignable(allOf(isVampire(), isNonSterile()))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()));
    }
}
