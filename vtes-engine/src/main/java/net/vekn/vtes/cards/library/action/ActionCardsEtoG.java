package net.vekn.vtes.cards.library.action;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionHelpers;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasYoungerUncontrolledVampire;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAdvanced;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMerged;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonSterile;
import static net.vekn.vtes.cards.CardRequirements.isNonTitled;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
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
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.feeStakeCard;

import static net.vekn.vtes.effects.standard.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.standard.StandardGameActions.gainBlood;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolveBleedAction;

/**
 * Standard Action library card registrations (66 cards, alphabetical).
 */
public final class ActionCardsEtoG {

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
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100614")
                                        .name("Edge Vitiation")
                                        .type("Action")
                                        .disciplines("ser")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, edgedIllusion("100615"));

        add(cards, elementalStoicism("100625"));

        add(cards, theEmbrace("100633"));

        add(cards, emergencyPowers("100635"));

        add(cards, CardBuilder.create("100637")
                                        .name("Emergency Rations")
                                        .type("Action")
                                        .clan("Nagaraja")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Nagaraja"))
                                                        .usable(isReadyAndUnlocked())));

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

        add(cards, CardBuilder.create("100647")
                                        .name("Enrage")
                                        .type("Action")
                                        .frenzy()
                                        .disciplines("pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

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
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(allOf(vampireWithAny("obf", "pre"), hasPath("Cathari")))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveEnthrallSuperior))
                                                        .assignable(allOf(
                                                                vampireWithAnySuperior("obf", "pre"),
                                                                hasPath("Cathari")))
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
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(ally -> action.actingPlayer()
                                                                                                        .ifPresent(player -> StandardGameActions
                                                                                                                        .transferAllyControl(
                                                                                                                                        game,
                                                                                                                                        ally,
                                                                                                                                        player)))))
                                                        .argument(StandardGameActions.stealAllyTargetArgument())
                                                        .assignable(vampireWithSuperior("pre"))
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
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100658")
                                        .name("Erosion")
                                        .type("Action")
                                        .disciplines("qui")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("qui"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("qui"))
                                                        .usable(readyWithBlood(1))));

        add(cards, esbat("100660"));

        add(cards, CardBuilder.create("100663")
                                        .name("Esprit de Corps")
                                        .type("Action")
                                        .disciplines("pot pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("pot", "pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("pot", "pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100665")
                                        .name("The Eternal Mask")
                                        .type("Action")
                                        .disciplines("ser")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(readyWithBlood(1))));

        add(cards, eternalVigilance("100666"));

        add(cards, CardBuilder.create("100669")
                                        .name("Ex Nihilo")
                                        .type("Action")
                                        .disciplines("nec")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(readyWithBlood(1))));

        add(cards, exile("100673"));

        add(cards, CardBuilder.create("100701")
                                        .name("Fantasy World")
                                        .type("Action")
                                        .disciplines("chi")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("chi"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("chi"))
                                                        .usable(readyWithBlood(2))));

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
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(retainer -> action
                                                                                                        .actingMinion()
                                                                                                        .ifPresent(actor -> action
                                                                                                                        .actingPlayer()
                                                                                                                        .ifPresent(player -> StandardGameActions
                                                                                                                                        .transferRetainerControl(
                                                                                                                                                        game,
                                                                                                                                                        retainer,
                                                                                                                                                        actor,
                                                                                                                                                        player))))))
                                                        .argument(StandardGameActions.stealRetainerTargetArgument())
                                                        .assignable(vampireWith("dom"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                StandardGameActions.hasRetainerOnAnotherVampire())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(ally -> action.actingPlayer()
                                                                                                        .ifPresent(player -> StandardGameActions
                                                                                                                        .transferAllyControl(
                                                                                                                                        game,
                                                                                                                                        ally,
                                                                                                                                        player)))))
                                                        .argument(StandardGameActions.stealAllyTargetArgument())
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                StandardGameActions.hasOtherPlayerAlly()))));

        add(cards, CardBuilder.create("100708")
                                        .name("Fatuus Mastery")
                                        .type("Action")
                                        .disciplines("chi")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("chi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("chi"))
                                                        .usable(isReadyAndUnlocked())));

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
                                                        .assignable(allOf(vampireWith("dom"), hasClan("Salubri")))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                resolveBleedAction(game, action);
                                                                                if (action.optionalInteger(
                                                                                                Attributes.RESOLVED_BLEED_AMOUNT,
                                                                                                0) >= 1) {
                                                                                        action.optionalId(
                                                                                                        Attributes.TARGET_MINION)
                                                                                                        .flatMap(id -> game
                                                                                                                        .views()
                                                                                                                        .filter(v -> id.equals(
                                                                                                                                        v.id()))
                                                                                                                        .findFirst())
                                                                                                        .ifPresent(v -> gainBlood(
                                                                                                                        v, 2));
                                                                                }
                                                                        }))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                        .candidates(av -> {
                                                                                View actor = av.subject().orElse(null);
                                                                                if (actor == null) {
                                                                                        return List.of();
                                                                                }
                                                                                int actorCap = actor.integerValue(
                                                                                                Attributes.CAPACITY, 0).value();
                                                                                UUID ctrlId = av.controllerId();
                                                                                return av.game().views()
                                                                                                .filter(v -> ctrlId.equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null))
                                                                                                                && isVampire().test(
                                                                                                                                av.game(),
                                                                                                                                v)
                                                                                                                && (v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                                || v.optionalEnum(
                                                                                                                                                Attributes.REGION,
                                                                                                                                                Region.class,
                                                                                                                                                null) == Region.TORPOR
                                                                                                                                || v.optionalEnum(
                                                                                                                                                Attributes.REGION,
                                                                                                                                                Region.class,
                                                                                                                                                null) == Region.UNCONTROLLED)
                                                                                                                && v.integerValue(
                                                                                                                                Attributes.CAPACITY,
                                                                                                                                0)
                                                                                                                                .value() < actorCap)
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .selections(0, 1)
                                                                        .build())
                                                        .assignable(allOf(vampireWithSuperior("dom"), hasClan("Salubri")))
                                                        .usable(readyWithBlood(1))));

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

        add(cards, CardBuilder.create("100725")
                                        .name("Field Training")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("100726")
                                        .name("Fiendish Tongue")
                                        .type("Action")
                                        .actionModifier(LibraryActionModifiers.actionCardBlockerSectIntercept(
                                                Sect.ANARCH, -1))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                int dealt = resolveBleedAction(game, action);
                                                                                if (dealt > 0) {
                                                                                        action.actingMinion()
                                                                                                        .filter(v -> hasClan(
                                                                                                                        "Tzimisce")
                                                                                                                        .test(game, v))
                                                                                                        .ifPresent(v -> v.set(
                                                                                                                        Attributes.FIENDISH_TONGUE_UNLOCK_READY,
                                                                                                                        true));
                                                                                }
                                                                        }))
                                                        .assignable(vampireOfSect(Sect.SABBAT))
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
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(target -> StandardGameActions
                                                                                                        .gainBloodCapped(target,
                                                                                                                        4))))
                                                        .argument(StandardGameActions.otherVampireInPlayTargetArgument())
                                                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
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
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                        "100747:maneuver")))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                                                        allOf(isReady(), isLocked())))
                                                        .assignable(vampireWithSuperior("cel"))
                                                        .usable(readyWithBlood(1))));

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
                                                        .usable(allOf(isReady(), isLocked(), canPayBlood(1))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .locksActingMinion(false)
                                                                        .resolveAction(StandardGameActions::resolveBleedAction))
                                                        .assignable(vampireWithSuperior("for"))
                                                        .usable(allOf(isReady(), isLocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100768")
                                        .name("Forgery")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                if (resolveBleedAction(game, action) >= 1) {
                                                                                        action.actingMinion().ifPresent(
                                                                                                        actor -> gainBlood(
                                                                                                                        actor,
                                                                                                                        1));
                                                                                }
                                                                        }))
                                                        .assignable(allOf(isVampire(), hasMinCapacity(5)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100770")
                                        .name("Form of Corruption")
                                        .type("Action")
                                        .disciplines("ser")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100780")
                                        .name("Founders of the Ebony Kingdom")
                                        .type("Action")
                                        .clan("Guruhi")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Guruhi"))
                                                        .usable(readyWithBlood(1))));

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
                                                        .usable(allOf(readyWithBlood(1), hasYoungerUncontrolledVampire()))));

        add(cards, CardBuilder.create("100786")
                                        .name("The Framing")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("100795")
                                        .name("Frozen Object")
                                        .type("Action")
                                        .disciplines("tem ser")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tem"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tem"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100801")
                                        .name("Games of Instinct")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102290")
                                        .name("The Gate of Acheron")
                                        .type("Action")
                                        .clan("Hecata")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> {
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                1);
                                                                                                game.checkContest(card);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .assignable(vampireOfClan("Hecata"))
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
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject instanceof PlayerView activePlayer
                                                                        && !activePlayer.isOusted()
                                                                        && activePlayer.id().equals(provider.controllerId()))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.markUsedThisTurn();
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
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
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
                                                                                if (counters <= 0 || card.isUsedThisTurn()) {
                                                                                        return;
                                                                                }
                                                                                card.markUsedThisTurn();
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
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && !v.isContested())
                                                                                        .ifPresent(card -> card.set(
                                                                                                        Attributes.COUNTERS,
                                                                                                        card.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0)
                                                                                                                        + 1))))
                                                        .assignable(allOf(vampireOfClan("Hecata"), hasMinCapacity(4)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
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
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> card.burn(
                                                                                                        Region.ASH_HEAP))))
                                                        .assignable(isVampire())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, CardBuilder.create("100812")
                                        .name("Gather")
                                        .type("Action")
                                        .clan("Gangrel")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(readyWithPool(1))));

        add(cards, gearUp("100813"));

        add(cards, CardBuilder.create("100816")
                                        .name("Ghost-Eater")
                                        .type("Action")
                                        .clan("Harbinger of Skulls")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Harbinger of Skulls"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100827")
                                        .name("Gift of Proteus")
                                        .type("Action")
                                        .clan("Gangrel")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, goAnarch("100840"));

        add(cards, CardBuilder.create("100841")
                                        .name("Goblinism")
                                        .type("Action")
                                        .disciplines("myt pot")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pot"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("myt"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("myt"))
                                                        .usable(isReadyAndUnlocked())));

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
                                                        .usable(allOf(readyWithBlood(1), hasYoungerUncontrolledVampire()))));

        add(cards, CardBuilder.create("100846")
                                        .name("Gramle")
                                        .type("Action")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100851")
                                        .name("Grasp the Ghostly")
                                        .type("Action")
                                        .disciplines("nec")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(isReadyAndUnlocked())));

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
                                                                                if (target == null || target.optionalEnum(
                                                                                                Attributes.REGION, Region.class,
                                                                                                null) != Region.TORPOR) {
                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                        "target no longer in torpor (fizzled)");
                                                                                        return;
                                                                                }
                                                                                UUID newCtrlId = action.actingPlayerId();
                                                                                target.set(Attributes.CONTROLLER, newCtrlId);
                                                                                for (View att : List.copyOf(
                                                                                                target.attachedViews())) {
                                                                                        att.set(Attributes.CONTROLLER,
                                                                                                        newCtrlId);
                                                                                }
                                                                                game.checkContest(target);
                                                                                game.reconcile();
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
                                                                                                        null) == Region.TORPOR)
                                                                                        .filter(v -> isVampire().test(av.game(),
                                                                                                        v))
                                                                                        .filter(v -> !av.controllerId().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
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
                                                                                                        && isVampire().test(
                                                                                                                        game, v)
                                                                                                        && !subject.controllerId()
                                                                                                                        .equals(v.optionalId(
                                                                                                                                        Attributes.CONTROLLER)
                                                                                                                                        .orElse(null)))))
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
                                                                                if (target == null || target.optionalEnum(
                                                                                                Attributes.REGION, Region.class,
                                                                                                null) != Region.TORPOR) {
                                                                                        game.view().appendCurrentActionLogDetail(
                                                                                                        "target no longer in torpor (fizzled)");
                                                                                        return;
                                                                                }
                                                                                UUID newCtrlId = action.actingPlayerId();
                                                                                target.set(Attributes.CONTROLLER, newCtrlId);
                                                                                for (View att : List.copyOf(
                                                                                                target.attachedViews())) {
                                                                                        att.set(Attributes.CONTROLLER,
                                                                                                        newCtrlId);
                                                                                }
                                                                                game.checkContest(target);
                                                                                game.reconcile();
                                                                                String vampName = target.optionalCard()
                                                                                                .map(Card::name)
                                                                                                .orElse("vampire");
                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                "stole " + vampName
                                                                                                                + " from torpor");
                                                                                action.actingMinion()
                                                                                                .filter(actor -> actor
                                                                                                                .optionalEnum(Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                && actor.optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0) >= 2)
                                                                                                .ifPresent(actor -> StandardGameActions
                                                                                                                .openFollowUpPrompt(
                                                                                                                                game,
                                                                                                                                StandardGameActions.GRAVEROBBING_READY,
                                                                                                                                newCtrlId,
                                                                                                                                actor.id(),
                                                                                                                                action.id(),
                                                                                                                                Map.of(Attributes.TARGET_MINION,
                                                                                                                                                target.id().toString())));
                                                                        }))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.TORPOR)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.TORPOR)
                                                                                        .filter(v -> isVampire().test(av.game(),
                                                                                                        v))
                                                                                        .filter(v -> !av.controllerId().equals(v
                                                                                                        .optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null)))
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
                                                                                                        && isVampire().test(
                                                                                                                        game, v)
                                                                                                        && !subject.controllerId()
                                                                                                                        .equals(v.optionalId(
                                                                                                                                        Attributes.CONTROLLER)
                                                                                                                                        .orElse(null)))))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100854")
                                        .name("Greater Curse")
                                        .type("Action")
                                        .disciplines("mal dai")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dai"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("mal"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("mal"))
                                                        .usable(readyWithBlood(1))));

        add(cards, gremlins("100856"));

        add(cards, CardBuilder.create("100864")
                                        .name("Guard Duty")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));
    }

private static final String OPTION_BLOOD = "blood";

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
                .filter(v -> v.isInPlay() && !v.isContested()
                        && v.optionalCard().map(Card::isGehenna).orElse(false))
                .count();
    }

/**
     * Builds {@code Earth-Feeder} ({@code 100603}): +2 stealth hunt action, Laibon; if hunt
     * succeeds, attach to acting Laibon (+1 stealth when hunting; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder earthFeeder(String id) {
        return ActionCardHelpers.actionCard(id, "Earth-Feeder", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    ActionCardHelpers.addBloodUpToCapacity(actor, 1);
                                    if (notHasAttachedCard(id).test(game, actor)) {
                                        ActionCardHelpers.attachActionCardToView(game, action, actor, card -> { });
                                    }
                                })))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hunt_stealth")
                        .name("Earth-Feeder: +1 Stealth on Hunt")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Earth-Feeder"))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.HUNT
                                                && subject.id().equals(a.actingMinionId()))
                                        .orElse(false)));
    }

/**
     * Builds {@code Edged Illusion} ({@code 100615}): 2 blood; {@code [chi]} D lock a ready minion
     * and inflict 1 unpreventable damage; {@code [CHI]} D choose any Methuselah and inflict 1
     * unpreventable damage on each ready minion they control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder edgedIllusion(String id) {
        BiPredicate<Game, View> readyMinion = allOf(isMinion(), isReady());
        return ActionCardHelpers.actionCard(id, "Edged Illusion", "chi", null, 2, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                                    target.set(Attributes.LOCKED, true);
                                    ActionCardHelpers.inflictDamage(game, target, 1);
                                })))
                        .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(readyMinion))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(readyMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .ifPresent(pid -> game.views()
                                                .filter(v -> readyMinion.test(game, v) && pid.equals(v.controllerId()))
                                                .toList()
                                                .forEach(m -> ActionCardHelpers.inflictDamage(game, m, 1)))))
                        .argument(anyActivePlayerArgument())
                        .assignable(vampireWithSuperior("chi"))
                        .usable(readyWithBlood(2)));
    }

/**
     * Builds {@code Elemental Stoicism} ({@code 100625}): Action / Combat; {@code [for]} prevent
     * 1 non-aggravated damage; {@code [for][obf]} treat all aggravated damage as normal this
     * combat; {@code [FOR][obf]} +1 stealth action: attach so vampire treats aggravated combat
     * damage as normal (burn if vampire goes to torpor).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder elementalStoicism(String id) {
        return CardBuilder.create(id)
                .name("Elemental Stoicism")
                .type(ActionCardHelpers.ACTION_COMBAT_TYPE)
                .disciplines("for obf")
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
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for_obf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(vampireWithAll("for", "obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View source = action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(cid -> LibraryCardSupport.findView(game, cid))
                                            .orElse(null);
                                    if (actor != null && source instanceof CardView card) {
                                        card.moveTo(Region.IN_PLAY);
                                        card.set(Attributes.CONTROLLER, actor.controllerId());
                                        card.set(Attributes.ATTACHED_TO, actor.id());
                                        game.reconcile();
                                    }
                                }))
                        .assignable(allOf(vampireWithSuperior("for"), hasDiscipline("obf")))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":attached_agg")
                        .name("Elemental Stoicism: Treat Aggravated as Normal")
                        .combat(CombatEffectDefinition.builder(id + ":attached_agg_eff")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Emergency Powers} ({@code 100635}): burn option, unique, +1 stealth, requires
     * ready Seraph; attach to acting Seraph for {@code +X} votes where X is the number of Gehenna
     * cards in play (burns if 0 Gehenna in play).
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
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Enforcer} ({@code 100642}): +1 stealth, Osebo; attach to acting Osebo for
     * +1 strength (max 1 Enforcer per minion).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder enforcer(String id) {
        return ActionCardHelpers.actionCard(id, "Enforcer", null, 0)
                .clan("Osebo")
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor ->
                                        action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            actor.attachView(card);
                                            game.reconcile();
                                        }))))
                        .assignable(vampireOfClan("Osebo"))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                                && subject.attachedViews().stream().noneMatch(att -> att.isInPlay()
                                        && id.equals(att.optionalString(Attributes.CARD_ID).orElse(null))))));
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
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> StandardGameActions.gainBloodCapped(a, 2))))
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(a -> {
                                    StandardGameActions.gainBloodCapped(a, 2);
                                    a.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                                })))
                        .assignable(vampireWith("spi"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(a -> {
                                    StandardGameActions.gainBloodCapped(a, 2);
                                    a.set(Attributes.LOCKED, false);
                                })))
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
                .type(ActionCardHelpers.ACTION_REACT_TYPE)
                .disciplines("vis")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View loc = action.targetCard().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    View card = action.sourceCard().orElse(null);
                                    if (loc != null && card != null) {
                                        card.moveTo(Region.IN_PLAY);
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.set(Attributes.ATTACHED_TO, loc.id());
                                        if (actor != null) {
                                            card.set(Attributes.OPTION, actor.id().toString());
                                            actor.set(Attributes.LOCKED, false);
                                        }
                                        game.reconcile();
                                    }
                                }))
                        .argument(locationTargetArgument())
                        .assignable(vampireWith("vis"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                (game, s) -> hasAnyInPlayLocation(game))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    View reactor = eff.subject().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    if (reactor != null) {
                                        reactor.set(Attributes.LOCKED, false);
                                    }
                                    if (reactor != null && actor != null) {
                                        LibraryCardSupport.queueStandaloneCombat(game, reactor.id(), actor.id());
                                    }
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithSuperior("vis"))
                        .usable(allOf(isReady(), hasActiveAction(),
                                (game, s) -> isActionDirectedAtAnyLocation(game))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept_combat")
                        .name("Ensconced: Burn to Fail Action and Enter Combat")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || subject == null || !subject.id().equals(provider.controllerId())) {
                                return false;
                            }
                            UUID hostLocId = provider.optionalId(Attributes.ATTACHED_TO).orElse(null);
                            UUID boundVampId = parseUuid(provider.optionalString(Attributes.OPTION).orElse(null));
                            if (hostLocId == null || boundVampId == null) {
                                return false;
                            }
                            boolean boundReady = LibraryCardSupport.findView_ReactionWave18(game, boundVampId)
                                    .map(v -> isReady().test(game, v))
                                    .orElse(false);
                            return boundReady && game.view().currentAction()
                                    .map(a -> hostLocId.equals(a.targetCardId().orElse(null)))
                                    .orElse(false);
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider != null && action != null) {
                                UUID boundVampId = parseUuid(provider.optionalString(Attributes.OPTION).orElse(null));
                                UUID actorId = action.actingMinionId();
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                                if (boundVampId != null && actorId != null) {
                                    LibraryCardSupport.queueStandaloneCombat(game, boundVampId, actorId);
                                }
                                action.failFromEffect();
                            }
                        }));
    }

/**
     * Builds {@code Enticement} ({@code 100650}): {@code [ser]} D burn the Edge to burn 2 pool
     * from prey (your minions cannot bleed rest of turn); {@code [SER]} burn 3 pool from prey.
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
                        .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                            if (!game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                return;
                            }
                            game.view().clearEdge();
                            if (ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                StandardGameActions.payPool(game, ctrl.prey(), poolBurn);
                            }
                            game.views()
                                    .filter(v -> isMinion().test(game, v) && isReady().test(game, v)
                                            && ctrl.id().equals(v.controllerId()))
                                    .forEach(m -> m.markUsedThisTurn("bleed_action"));
                        })))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), hasTheEdge()));
    }

/**
     * Builds {@code Entrenching} ({@code 100653}): +1 stealth; if acting vampire has 4 or more blood,
     * gains 4 blood.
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
                                .resolveAction((game, action) -> action.actingMinion()
                                        .filter(actor -> actor.optionalInteger(Attributes.BLOOD, 0) >= 4)
                                        .ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 4))))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(4))));
    }

/**
     * Builds {@code Esbat} ({@code 100660}): +1 stealth, requires Sabbat vampire; move 2 blood from
     * the blood bank to an unlocked Sabbat vampire, or move 1 blood to each of two unlocked Sabbat
     * vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder esbat(String id) {
        BiPredicate<Game, View> unlockedSabbat = allOf(isVampire(), isReady(), isUnlocked(), hasSect(Sect.SABBAT));
        return CardBuilder.create(id)
                .name("Esbat")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    List<UUID> targets = LibraryCardSupport.parseUuidCsv(action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                                    int each = targets.size() == 1 ? 2 : 1;
                                    for (UUID tid : targets) {
                                        LibraryCardSupport.findView_ActionWave14(game, tid).ifPresent(v -> StandardGameActions.gainBloodCapped(v, each));
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 2)
                                .candidates(av -> av.game().views()
                                        .filter(v -> unlockedSabbat.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(unlockedSabbat))));
    }

/**
     * Builds {@code Eternal Vigilance} ({@code 100666}): 1 blood, +1 stealth, Sabbat titled;
     * attach to acting vampire (during an action, burn 1 blood to unlock; burn on torpor).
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
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> ActionCardHelpers.attachActionCardToView(game, action, a, card -> { }))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":wake_block")
                        .name("Eternal Vigilance: Burn 1 Blood to Unlock")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subjectId()
                                        .flatMap(sid -> ActionCardHelpers.findView_Wave20(game, sid))
                                        .ifPresent(s -> {
                                            StandardGameActions.payBlood(s, 1);
                                            s.set(Attributes.LOCKED, false);
                                        })))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), isLocked(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Exile} ({@code 100673}): 2 blood, +1 stealth; {@code [pre]} D lock an ally
     * or younger vampire and unlock acting vampire; {@code [PRE]} D lock X Orun to send a vampire
     * with capacity &lt;= 2X to owner's uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder exile(String id) {
        return ActionCardHelpers.actionCard(id, "Exile", "pre", null, 2, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .ifPresent(t -> t.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(vampireWith("pre"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !ActionCardHelpers.allyOrYoungerReadyMinions(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> ActionCardHelpers.allyOrYoungerReadyMinions(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    int locked = ActionCardHelpers.lockAllUnlockedOrun(actor);
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .filter(t -> ActionCardHelpers.capacityOf_Wave20(t) <= 2 * locked)
                                            .ifPresent(t -> {
                                                if (t instanceof CardView cv) {
                                                    cv.moveTo(Region.UNCONTROLLED);
                                                    game.reconcile();
                                                }
                                            });
                                })))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(readyWithBlood(2), (game, s) -> ActionCardHelpers.countUnlockedOrun(s) > 0))
                        .argument(ActionCardHelpers.readyVampireTargetArg()));
    }

/**
     * Builds {@code Feline Saboteur} ({@code 100718}): {@code [ani][obf]} D choose any Methuselah
     * to discard 1 card at random from hand; {@code [ANI][OBF]} as above and chosen Methuselah
     * burns top 4 cards of their library.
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
                                .ifPresent(target -> {
                                    List<CardView> hand = new ArrayList<>(target.hand());
                                    if (!hand.isEmpty()) {
                                        int idx = ThreadLocalRandom.current().nextInt(hand.size());
                                        hand.get(idx).moveTo(Region.ASH_HEAP);
                                    }
                                    if (superior) {
                                        List<CardView> lib = new ArrayList<>(target.library());
                                        for (int i = 0; i < 4 && i < lib.size(); i++) {
                                            lib.get(i).moveTo(Region.ASH_HEAP);
                                        }
                                    }
                                    target.reconcile();
                                })))
                .argument(anyActivePlayerArgument())
                .assignable(superior ? vampireWithAllSuperior("ani", "obf") : vampireWithAll("ani", "obf"))
                .usable(isReadyAndUnlocked());
    }

/**
     * Builds {@code Fire Dance} ({@code 100733}): +1 stealth, Sabbat titled; attach to Sabbat
     * vampire (once each combat may treat aggravated damage as normal; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fireDance(String id) {
        return ActionCardHelpers.actionCard(id, "Fire Dance", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .filter(t -> notHasAttachedCard(id).test(game, t))
                                        .ifPresent(t -> ActionCardHelpers.attachActionCardToView(game, action, t, card -> { }))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(isReadyAndUnlocked())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v)
                                                && notHasAttachedCard(id).test(av.game(), v))
                                        .map(View::id).toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":treat_normal")
                        .name("Fire Dance: Treat Aggravated Damage as Normal")
                        .combat(CombatEffectDefinition.builder(id + ":agg_normal")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + id)))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentCombat()
                                        .map(c -> !c.hasCombatUsedAction(subject.id() + ":" + id))
                                        .orElse(false)));
    }

/**
     * Builds {@code Fire on the Mountain} ({@code 100735}): +1 stealth, Laibon; D diablerize a
     * locked vampire in torpor; +2 votes in resulting blood hunt referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fireOnTheMountain(String id) {
        return ActionCardHelpers.actionCard(id, "Fire on the Mountain", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .diablerie()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View victim = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .orElse(null);
                                    if (actor != null && victim != null) {
                                        int vBlood = victim.optionalInteger(Attributes.BLOOD, 0);
                                        if (vBlood > 0) {
                                            victim.set(Attributes.BLOOD, 0);
                                            ActionCardHelpers.addBlood(actor, vBlood);
                                        }
                                        game.queue().push(Events.changeMinionRegion(
                                                victim.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                        var ref = StandardGameActions.startBloodHuntReferendum(
                                                game, actor, actor.controllerId());
                                        if (ref != null) {
                                            ref.addMinionBonusVotes(actor.id(), 2);
                                        }
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !lockedTorporVampires(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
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
        BiPredicate<View, View> targetFilter = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId())
                && LibraryCardSupport.capacityOf(v) < LibraryCardSupport.capacityOf(actor)
                && (v.optionalInteger(Attributes.BLOOD, 0) > 0 || !stealableAttachments(v).isEmpty());
        return ActionCardHelpers.actionCard(id, "Fleecing the Gaje", null, "Ravnos", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View target = action.targetMinion().orElse(null);
                                    String choice = action.optionalString(Attributes.OPTION).orElse("");
                                    if (actor == null || target == null) {
                                        return;
                                    }
                                    if (OPTION_BLOOD.equals(choice)) {
                                        if (target.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(target, 1);
                                            StandardGameActions.gainBloodCapped(actor, 1);
                                        }
                                    } else {
                                        try {
                                            UUID cardId = UUID.fromString(choice);
                                            LibraryCardSupport.findView_ActionWave14(game, cardId)
                                                    .ifPresent(card -> LibraryCardSupport.transferEquipmentOrRetainer(game, card, actor));
                                        } catch (IllegalArgumentException ignored) {
                                            // Ignore malformed option
                                        }
                                    }
                                }))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(targetFilter))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    View target = av.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> LibraryCardSupport.findView_ActionWave14(av.game(), tid))
                                            .orElse(null);
                                    if (target == null) {
                                        return items;
                                    }
                                    if (target.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        items.add(new ArgumentPromptSpec.OptionItem(OPTION_BLOOD, "Move 1 blood"));
                                    }
                                    for (View att : stealableAttachments(target)) {
                                        String label = att.optionalCard().map(Card::name).orElse("Card");
                                        items.add(new ArgumentPromptSpec.OptionItem(att.id().toString(), "Steal " + label));
                                    }
                                    return items;
                                })
                                .build())
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(allOf(isReadyAndUnlocked(), LibraryCardSupport.existsActorScopedView(targetFilter))));
    }

/**
     * Builds {@code Flurry of Action} ({@code 100752}): {@code [cel]} D bleed + draw 2 cards on
     * success (discard down to hand size afterward); {@code [CEL]} D bleed + unlock on success.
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
                                    StandardGameActions.resolveBleedAction(game, action);
                                    action.actingPlayer().ifPresent(p -> {
                                        int draws = Math.min(2, p.library().size());
                                        if (draws > 0) {
                                            net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(
                                                    game, p.id(), draws);
                                        }
                                    });
                                }))
                        .assignable(vampireWith("cel"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveBleedAction(game, action);
                                    action.actingMinion().ifPresent(actor -> actor.set(Attributes.LOCKED, false));
                                }))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Gear Up} ({@code 100813}): 1 blood, +1 stealth, requires Anarch; {@code [nec]}
     * unlock & move a card from ash heap to hand; {@code [pre]} unlock & +1 stealth until end of
     * turn; {@code [vic]} unlock & +1 strength until next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gearUp(String id) {
        return ActionCardHelpers.actionCard(id, "Gear Up", "nec pre vic", null, 1, false, false)
                .sect(Sect.ANARCH)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, 1, "Gear Up (+1 stealth)", Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, 1, "Gear Up (+1 strength)", Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                            .ifPresent(card -> {
                                                card.moveTo(Region.HAND);
                                                action.actingPlayer().ifPresent(PlayerView::reconcile);
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(vampireWith("nec"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !game.view().player(s.controllerId()).ashHeap().isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.sourceCard().ifPresent(c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR));
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.sourceCard().ifPresent(c -> c.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR));
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                        .usable(readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":discard_expire")
                        .name("Gear Up [pre]: Expire at End of Turn")
                        .onPhaseEnd(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Attributes.EFFECT_LEVEL_INFERIOR
                                        .equals(src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_expire")
                        .name("Gear Up [vic]: Expire at Unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .filter(src -> Attributes.EFFECT_LEVEL_SUPERIOR
                                        .equals(src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Go Anarch} ({@code 100840}): +1 stealth, requires ready non-titled, non-Anarch
     * vampire; attach to acting vampire; they become Anarch and unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder goAnarch(String id) {
        return CardBuilder.create(id)
                .name("Go Anarch")
                .type(ActionCardHelpers.ACTION_TYPE)
                .makesAnarch()
                .attributeEffect(EnumAttributeEffect.set(Attributes.SECT, Sect.ANARCH, "Anarch from Go Anarch"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(actor -> actor.set(Attributes.LOCKED, false));
                                }))
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isNonTitled()))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Gremlins} ({@code 100856}): {@code [dom]} D bleed +1 bleed;
     * {@code [myt]} +1 stealth D burn non-melee equipment; {@code [MYT]} +1 stealth D bleed +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gremlins(String id) {
        BiPredicate<Game, View> nonMeleeEquipment = (game, v) -> ActionCardHelpers.isEquipment(v)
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
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.burnTargetCard(game, action)))
                        .argument(ActionCardHelpers.inPlayCardArgument(nonMeleeEquipment))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(nonMeleeEquipment))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(isReadyAndUnlocked()));
    }

private static boolean hasAnyInPlayLocation(Game game) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isContested() && isLocationPermanent().test(game, v));
    }

private static BiPredicate<Game, View> hasTheEdge() {
        return (game, subject) -> game != null && subject != null
                && game.view().edgeHolderId().map(subject.controllerId()::equals).orElse(false);
    }

private static boolean isActionDirectedAtAnyLocation(Game game) {
        return game.view().currentAction()
                .flatMap(ActionView::targetCard)
                .map(c -> isLocationPermanent().test(game, c))
                .orElse(false);
    }

private static EntityChoiceArgument locationTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested() && isLocationPermanent().test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

private static List<View> lockedTorporVampires(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && v instanceof CardView cv && cv.region() == Region.TORPOR
                        && isVampire().test(game, v)
                        && isLocked().test(game, v))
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

private static List<View> stealableAttachments(View host) {
        return host.attachedViews().stream()
                .filter(a -> a.isInPlay() && !a.isContested() && (ActionCardHelpers.isEquipment_ActionWave14(a) || ActionCardHelpers.isRetainer(a)))
                .toList();
    }

/**
     * Builds {@code The Embrace} ({@code 100633}): 2 blood, +1 stealth, requires non-sterile
     * vampire; enters play as a 1-capacity non-unique vampire of same clan and sect as acting
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theEmbrace(String id) {
        return CardBuilder.create(id)
                .name("The Embrace")
                .type(ActionCardHelpers.ACTION_TYPE)
                .capacity(1)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    View card = action.sourceCard().orElse(null);
                                    View actor = action.actingMinion().orElse(null);
                                    if (card == null || actor == null) {
                                        return;
                                    }
                                    String clan = actor.get(Card.CLAN);
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    card.set(Attributes.BECAME_VAMPIRE, true);
                                    card.set(Attributes.CAPACITY, 1);
                                    card.set(Attributes.BLOOD, 0);
                                    card.set(Attributes.LOCKED, false);
                                    card.set(Attributes.SECT, sect.name());
                                    if (clan != null && !clan.isBlank()) {
                                        card.set(Attributes.CLAN, clan);
                                    }
                                    card.moveTo(Region.READY);
                                    action.actingPlayer().ifPresent(PlayerView::reconcile);
                                    game.reconcile();
                                }))
                        .assignable(allOf(isVampire(), isNonSterile()))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()));
    }
}
