package net.vekn.vtes.cards.library;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatUtilityFactories;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave23Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.EquipmentActionWave14Factories;
import net.vekn.vtes.effects.EquipmentCardFactories;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.MasterCardFactories;
import net.vekn.vtes.effects.MasterWave12Factories;
import net.vekn.vtes.effects.MasterWave17Factories;
import net.vekn.vtes.effects.MasterWave21Factories;
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.RetainerWave25Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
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
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.controlledNonCamarillaVampireIds;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasAttachedCardId;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasEquippableLibraryEquipment;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.makeTheMisereAction;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolveMagicOfTheSmith;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolvePreternaturalStrength;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.validateMagicOfTheSmithTarget;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.armBlackThroneForContract;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.isControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.lockAndTickDreamsOfTheSphinx;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.oldestReadyBrujahIds;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.referendumChoosesControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.smilingJackPaidThisTurn;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.*;
import static net.vekn.vtes.effects.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.StandardGameActions.anyOpponentPlayerTargetArgument;
import static net.vekn.vtes.effects.StandardGameActions.gainActingPlayerPool;
import static net.vekn.vtes.effects.StandardGameActions.gainBlood;
import static net.vekn.vtes.effects.StandardGameActions.resolveBleedAction;
import static net.vekn.vtes.effects.StandardGameActions.uncontrolledVampireTargetValidator;
import static net.vekn.vtes.effects.StandardGameActions.youngerUncontrolledVampireTargetValidator;

/**
 * Library cards sorted F (ignoring leading "The ").
 */
public final class LibraryCardsF {

    private LibraryCardsF() {
    }

    /**
     * Registers part 1 of LibraryCardsF (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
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

        add(cards, CombatCardFactories.fadeFromView("100688"));

        add(cards, ModifierReactionWave18Factories.faeContortion("100689"));

        add(cards, ModifierReactionWave18Factories.faerieWards("100690"));

        add(cards, CardBuilder.create("100691")
                                        .name("Failsafe")
                                        .type("Master")
                                        .unique()
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                StandardGameActions.putPlayedMasterInPlay(game, actionView,
                                                                                player);
                                                                actionView.subject().ifPresent(card -> {
                                                                        game.checkContest(card);
                                                                        card.syncProvidedGameActions();
                                                                });
                                                        }))
                                        .providedGameAction(StandardGameActions.failsafeBurnForPool()));

        add(cards, AllyRetainerFactories.faithfulServant("100692"));

        add(cards, CardBuilder.create("100693")
                        .name("Fake Out")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100693:maneuver")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .initialUses(1)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .delayReplacementAfterCombat()
                                .assignable(isMinion())
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100694")
                        .name("Falcon's Eye")
                        .type("Reaction")
                        .disciplines("spi ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Falcon's Eye"))
                                .assignable(vampireWith("ani"))
                                .usable(allOf(readyToReactWithBlood(1), canGainIntercept()))
                                .variableBloodCost((game, av) -> 1))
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

        add(cards, CardBuilder.create("100695")
                        .name("Fall of the Camarilla")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("100696")
                        .name("Fall of the Sabbat")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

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

        add(cards, CardBuilder.create("100698")
                                        .name("Fame")
                                        .type("Master")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(existsViewMatching(allOf(isVampire(), isReady())))
                                                        .argument(StandardGameActions.readyVampireTargetArgument(
                                                                        Attributes.TARGET_MINION))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION)))))
                                        .trigger(TriggerDefinitionBuilder.create("100698:torpor_burn")
                                                        .name("Fame (Enter Torpor)")
                                                        .type(TriggerType.MINION_ENTER_TORPOR)
                                                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.subject(game)
                                                                        .flatMap(host -> host.optionalId(Attributes.CONTROLLER))
                                                                        .flatMap(ctrlId -> game.views()
                                                                                        .filter(v -> ctrlId.equals(v.id()))
                                                                                        .filter(PlayerView.class::isInstance)
                                                                                        .map(PlayerView.class::cast)
                                                                                        .findFirst())
                                                                        .ifPresent(ctrl -> StandardGameActions.payPool(game,
                                                                                        ctrl, 3))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100698:unlock_burn")
                                                        .name("Fame: Burn 1 Pool (In Torpor)")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                        isVampire(),
                                                                        inPhase(Phase.UNLOCK),
                                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject != null
                                                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                        .map(subject.id()::equals)
                                                                                        .orElse(false)
                                                                        && subject.optionalEnum(Attributes.REGION, Region.class,
                                                                                        null) == Region.TORPOR)
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(fame -> {
                                                                                fame.markUsedThisTurn();
                                                                                StandardGameActions.payPool(game, actionView
                                                                                                .controller()
                                                                                                .as(PlayerView.class), 1);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, ReactionWave24Factories.familialBond("100699"));

        add(cards, CardBuilder.create("102289")
                                        .name("Family Gathering")
                                        .type("Master")
                                        .trifle()
                                        .clan("Hecata")
                                        .gameAction(StandardGameActions.familyGatheringPlay()));

        add(cards, PoliticalWave13Factories.fanfareForElysium("100700"));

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

        add(cards, CombatWave9Factories.farFatuus("100702"));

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

        add(cards, CardBuilder.create("100704")
                        .name("Fast Hands")
                        .type("Combat")
                        .disciplines("cel")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.stealWeaponStrikeEffect("100704:inf", false))
                                .argument(LibraryCombatHelpers.opposingWeaponArgument())
                                .assignable(vampireWith("cel"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        inCombatRange(CombatRange.CLOSE),
                                        (game, subject) -> !LibraryCombatHelpers
                                                .opposingCombatantWeapons(game, subject).isEmpty())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.stealWeaponStrikeEffect("100704:sup", true))
                                .argument(LibraryCombatHelpers.opposingWeaponArgument())
                                .assignable(vampireWithSuperior("cel"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        inCombatRange(CombatRange.CLOSE),
                                        (game, subject) -> !LibraryCombatHelpers
                                                .opposingCombatantWeapons(game, subject).isEmpty()))));

        add(cards, ReactionWave24Factories.fastReaction("100705"));

        add(cards, ReactionWave24Factories.fataAmria("100706"));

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

        add(cards, CardBuilder.create("102380")
                                        .name("Father Anthony")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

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

        add(cards, CardBuilder.create("100709")
                        .name("FBI Special Affairs Division")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("100710")
                                        .name("Fear of Mekhet")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CombatWave19Factories.fearOfTheVoidBelow("100711"));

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

        add(cards, EquipmentActionWave14Factories.felineSaboteur("100718"));

        add(cards, AllyRetainerFactories.felixFixHessian("100719"));

        add(cards, CardBuilder.create("100720")
                        .name("Femur of Toomler")
                        .type("Equipment")
                        .clan("Tzimisce")
                        .poolCost(2)
                        .unique()
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.meleeBonus(
                                                "100720:strike",
                                                1,
                                                DamageType.AGGRAVATED,
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.MELEE))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 2, 0, null)))
                                .assignable(vampireOfClan("Tzimisce"))
                                .usable(readyWithPool(2))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102249")
                                        .name("Feral Hound")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .clan("Ravnos")
                                        .disciplines("ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                StandardGameActions.resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 1,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR);
                                                                                if (action.sourceCard()
                                                                                                .map(View::isInPlay)
                                                                                                .orElse(false)) {
                                                                                        action.actingMinion().ifPresent(m -> m.set(
                                                                                                        Attributes.UNLOCK_NEXT_DISCARD_PHASE,
                                                                                                        true));
                                                                                }
                                                                        }))
                                                        .assignable(allOf(vampireWith("ani"), hasClan("Ravnos")))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                StandardGameActions.resolveEquipOrEmployAction(
                                                                                                game, action, 0, 0, 1,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                                if (action.sourceCard()
                                                                                                .map(View::isInPlay)
                                                                                                .orElse(false)) {
                                                                                        action.actingMinion().ifPresent(m -> m.set(
                                                                                                        Attributes.LOCKED,
                                                                                                        false));
                                                                                }
                                                                        }))
                                                        .assignable(allOf(vampireWithSuperior("ani"), hasClan("Ravnos")))
                                                        .usable(isReadyAndUnlocked()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102249:intercept")
                                                        .name("Feral Hound: Lock for +1 Intercept")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.optionalBoolean(Attributes.LOCKED, false)
                                                                                || subject == null
                                                                                || !subject.id().equals(provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                UUID bearerId = provider.attachedToId().orElse(null);
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                return bearerId != null && action != null
                                                                                && action.state() == ActionState.BLOCK_ATTEMPT
                                                                                && bearerId.equals(action.blockingMinionId()
                                                                                                .orElse(null))
                                                                                && action.stealth() > action.intercept();
                                                        })
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action != null && !provider.optionalBoolean(Attributes.LOCKED,
                                                                                false)) {
                                                                        provider.set(Attributes.LOCKED, true);
                                                                        action.set(Attributes.INTERCEPT, action.optionalInteger(
                                                                                        Attributes.INTERCEPT, 0) + 1);
                                                                }
                                                        }))));

        add(cards, MasterCardFactories.feralSpirit("100721"));

        add(cards, CardBuilder.create("100722")
                                        .name("Ferraille")
                                        .type("Master")
                                        .unique()
                                        .clan("Ministry")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ministry"))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100722:votes")
                                                        .name("Ferraille: Burn 1 Pool for +3 Votes")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING),
                                                                        canPayPool(1)))
                                                        .usable(providerControlledBySubject())
                                                        .usable(providerNotUsedThisTurn("100722:votes"))
                                                        .argument(OptionChoiceArgument
                                                                        .builder(Attributes.VOTE_SIDE,
                                                                                        ArgumentPromptSpec.OptionDomain.CUSTOM)
                                                                        .options(List.of(
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.FOR.name(),
                                                                                                        "For"),
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.AGAINST.name(),
                                                                                                        "Against")))
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(ferraille -> {
                                                                ferraille.markUsedThisTurn("100722:votes");
                                                                PlayerView player = game.view().player(av.controllerId());
                                                                StandardGameActions.payPool(game, player, 1);
                                                                if (player.pool() > 0 && !player.isOusted()) {
                                                                        VoteSide side = VoteSide.valueOf(
                                                                                        av.mandatoryString(
                                                                                                        Attributes.VOTE_SIDE));
                                                                        game.view().currentReferendum()
                                                                                        .ifPresent(ref -> ref.castDirectVotes(
                                                                                                        player.id(),
                                                                                                        ferraille.id(),
                                                                                                        side, 3));
                                                                }
                                                        }))));

        add(cards, CardBuilder.create("100723")
                                        .name("Festivo dello Estinto")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("100724")
                                        .name("Fetish Club Hunting Ground")
                                        .type("Master")
                                        .clan("Toreador antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Toreador antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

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
    }

    /**
     * Registers part 2 of LibraryCardsF (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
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

        add(cards, CardBuilder.create("100728")
                                        .name("Filchware's Pawn Shop")
                                        .type("Master")
                                        .location()
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, ModifierReactionWave18Factories.fillip("100729"));

        add(cards, ModifierReactionWave18Factories.finalLoosening("100730"));

        add(cards, PoliticalWave13Factories.theFinalNights("100731"));

        add(cards, PoliticalWave13Factories.findingThePath("100732"));

        add(cards, CardBuilder.create("102322")
                                        .name("Fiorella, Empty One")
                                        .type("Ally")
                                        .path("Death and the Soul")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102322:stealth")
                                                        .name("Fiorella, Empty One: Lock for +1 Stealth")
                                                        .use()
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                canGainStealth(),
                                                                (game, subject) -> subject != null
                                                                                        && subject.optionalCard()
                                                                                                        .map(c -> c.isAlly()
                                                                                                                        && StandardGameActions
                                                                                                                                        .isWraithOrZombieCard(c))
                                                                                                        .orElse(false)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && !provider.id().equals(subject.id())
                                                                        && provider.controllerId().equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider().ifPresent(fiorella -> {
                                                                fiorella.set(Attributes.LOCKED, true);
                                                                game.view().currentAction().ifPresent(action -> {
                                                                        action.set(Attributes.STEALTH,
                                                                                        action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                                                        "+1 stealth from Fiorella");
                                                                });
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102322:intercept")
                                                        .name("Fiorella, Empty One: Lock for +1 Intercept")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.INTERCEPT, 1,
                                                                                        "+1 intercept from Fiorella, Empty One"))
                                                        .assignable(isMinion())
                                                        .usable(allOf(
                                                                isReady(),
                                                                (game, subject) -> subject != null
                                                                                        && subject.optionalCard()
                                                                                                        .map(c -> c.isAlly()
                                                                                                                        && StandardGameActions
                                                                                                                                        .isWraithOrZombieCard(c))
                                                                                                        .orElse(false)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && !provider.id().equals(subject.id())
                                                                        && provider.controllerId().equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(fiorella -> fiorella.set(Attributes.LOCKED, true)))));

        add(cards, ActionWave20Factories.fireDance("100733"));

        add(cards, CombatWave9Factories.fireInTheBlood("100734"));

        add(cards, ActionWave20Factories.fireOnTheMountain("100735"));

        add(cards, PoliticalWave13Factories.firebrand("100736"));

        add(cards, PoliticalWave22Factories.firstTraditionTheMasquerade("100737"));

        add(cards, CombatUtilityFactories.fistsOfDeath("100738"));

        add(cards, EquipmentCardFactories.flakJacket("100739"));

        add(cards, CardBuilder.create("100740")
                                        .name("Flames of Insurrection")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyVampireOfSect(Sect.ANARCH))));

        add(cards, CombatWave9Factories.flamesOfTheNetherworld("100741"));

        add(cards, CardBuilder.create("100742")
                        .name("Flamethrower")
                        .type("Equipment")
                        .poolCost(4)
                        .notGun()
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.fixedDamage(
                                                "100742:strike",
                                                StrikeKind.WEAPON_STRIKE,
                                                2,
                                                DamageType.AGGRAVATED,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 4, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(4))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100743")
                        .name("Flaming Candle")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> {
                                            StandardGameActions.resolveEquipOrEmployAction(game, action, 0, 0, 0, null);
                                            game.view().set(Attributes.FLAMING_CANDLE_EQUIPPED, true);
                                        }))
                                .assignable(isMinion())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> game != null
                                                && !game.view().optionalBoolean(Attributes.FLAMING_CANDLE_EQUIPPED, false)
                                                && game.views().noneMatch(v -> "100743"
                                                        .equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                                        && (v.isInPlay()
                                                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED))))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("100743:unblockable")
                                .name("Flaming Candle: Burn for Unblockable by Vampires")
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .forbidsBlock((game, action, effect, blocker) -> isVampire().test(game, blocker)))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isActingMinion(),
                                        inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED),
                                        canPayBlood(1)))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                .map(subject.id()::equals)
                                                .orElse(false))
                                .evaluate((game, av) -> {
                                    av.subject().ifPresent(vampire -> {
                                        StandardGameActions.payBlood(vampire, 1);
                                        av.provider().ifPresent(candle -> {
                                            vampire.detachView(candle);
                                            candle.burn(Region.ASH_HEAP);
                                        });
                                    });
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "unblockable by vampires");
                                })));

        add(cards, CardBuilder.create("100744")
                        .name("Flash")
                        .type("Combat")
                        .disciplines("cel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .name("Flash [cel] (Maneuver)")
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("cel")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .name("Flash [cel] (Press)")
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("cel")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .name("Flash [CEL] (Maneuver + Optional Press)")
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .initialUses(-1)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("cel"))));

        add(cards, CardBuilder.create("100745")
                        .name("Flash Grenade")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, EquipmentActionWave14Factories.fleecingTheGaje("100746"));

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

        add(cards, CombatCardFactories.fleshBond("100748"));

        add(cards, CardBuilder.create("100749")
                        .name("Flesh of Marble")
                        .type("Combat")
                        .disciplines("pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100749:inf")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .initialUses(-1))
                                .assignable(vampireWith("pro"))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100749:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .initialUses(-1))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave15Factories.fleshcraft("100750"));

        add(cards, CardBuilder.create("102354")
                                        .name("Fleshforge Chamber")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Tzimisce")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(allOf(isReady(), hasClan("Tzimisce")))))
                                        .providedGameAction(StandardGameActions.fleshforgeStore()));

        add(cards, CombatCardFactories.flowWithinTheMountain("100751"));

        add(cards, ActionCardFactories.flurryOfAction("100752"));

        add(cards, CombatWave19Factories.focusTheBlood("100753"));

        add(cards, CardBuilder.create("100754")
                        .name("Foldable Machine Gun")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, ModifierReactionFactories.folderol("100755"));

        add(cards, CardBuilder.create("100756")
                        .name("Follow the Alpha")
                        .type("Action Modifier")
                        .clan("Gangrel antitribu")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Gangrel antitribu"))
                                .usable(isReadyAndUnlocked())));

        add(cards, ReactionWave24Factories.followTheBlood("100757"));

        add(cards, ModifierReactionWave18Factories.forceOfPersonality("100758"));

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
                                .assignable(vampireWith("for"))
                                .usable(allOf(isReady(), isLocked(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                                .assignable(vampireWithSuperior("for"))
                                .usable(allOf(isReady(), isLocked(), canPayBlood(1), isDirectedAtController()))));

        add(cards, CombatWave19Factories.forearmBlock("100763"));

        add(cards, CardBuilder.create("100764")
                        .name("Foresee")
                        .type("Power")
                        .disciplines("viz")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("viz"))
                                .usable(canPayConviction(1))));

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

        add(cards, CardBuilder.create("100766")
                                        .name("Forest of Shadows")
                                        .type("Master")
                                        .location()
                                        .clan("Malkavian")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Malkavian")))));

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
    }

    /**
     * Registers part 3 of LibraryCardsF (34 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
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

        add(cards, CardBuilder.create("100771")
                        .name("Form of Mist")
                        .type("Combat")
                        .disciplines("pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("100771:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("pro")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .onAttach((game, combat, effectView) -> effectView.subjectId()
                                                .ifPresent(subId -> StandardGameActions
                                                        .recordFormOfMistSuperiorUsed(combat, subId)))
                                        .strikeDefinition(StrikeDefinition.builder("100771:sce_sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver(StandardGameActions::resolveFormOfMistSuperiorStrike)
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))
                                .usable((g, s) -> !StandardGameActions.isFormOfMistSuperiorUsed(g, s)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .onAttach((game, combat, effectView) -> effectView.subjectId()
                                                .ifPresent(subId -> StandardGameActions
                                                        .recordFormOfMistSuperiorUsed(combat, subId)))
                                        .strikeDefinition(StrikeDefinition
                                                .builder("100771:sce_sup_continue", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .continueActionAfterCombat(true)
                                                .resolver(StandardGameActions::resolveFormOfMistSuperiorStrike)
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(allOf(canPayBlood(1), StandardGameActions::canContinueWithFormOfMistSuperior))));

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

        add(cards, CardBuilder.create("100772")
                        .name("Form of the Ghost")
                        .type("Combat")
                        .disciplines("pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100772:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .initialUses(1)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("pro"))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100772:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .initialUses(1)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(StandardGameActions.handProviderUsable())));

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

        add(cards, CardBuilder.create("102225")
                        .name("Form of the Wolf")
                        .type("Combat")
                        .disciplines("pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Form of the Wolf"))
                                .assignable(vampireWith("pro"))
                                .usable(notPlayedCombatCardInCombat("102225")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Form of the Wolf")
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(notPlayedCombatCardInCombat("102225"))));

        add(cards, CardBuilder.create("100774")
                                        .name("Fortitude")
                                        .type("Master")
                                        .disciplineMasterEffects("for")
                                        .gameAction(StandardGameActions.disciplineMaster("for")));

        add(cards, MasterWave21Factories.fortschrittLibrary("100775"));

        add(cards, RetainerWave25Factories.fortuneTeller("100776"));

        add(cards, CardBuilder.create("100777")
                                        .name("Fortune Teller Shop")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Ravnos")
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        2, controlsMinionMatching(allOf(isReady(), hasClan("Ravnos")))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100777:use")
                                                        .name("Fortune Teller Shop: +1 Stealth")
                                                        .modifier(ActionEffectDefinition.modifier()
                                                                        .delta(Attributes.STEALTH, 1,
                                                                                        "+1 stealth from Fortune Teller Shop"))
                                                        .assignable(vampireOfClan("Ravnos"))
                                                        .usable(allOf(isActingMinion(), canGainStealth()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate(av -> av.provider().ifPresent(
                                                                        provider -> provider.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("102323")
                                        .name("Forward Momentum")
                                        .type("Master")
                                        .path("Cathari")
                                        .unique()
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(
                                                                        allOf(isReady(), isVampire(), hasPath("Cathari")))))
                                        .providedGameAction(StandardGameActions.forwardMomentumUnlock()));

        add(cards, ReactionWave24Factories.foulBlood("100778"));

        add(cards, MasterWave17Factories.foundationExhibit("100779"));

        add(cards, CardBuilder.create("100780")
                                        .name("Founders of the Ebony Kingdom")
                                        .type("Action")
                                        .clan("Guruhi")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Guruhi"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("100781")
                        .name("The Fourth Cycle")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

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

        add(cards, CombatWave19Factories.fractura("100783"));

        add(cards, CardBuilder.create("100784")
                        .name("Fractured Armament")
                        .type("Combat")
                        .disciplines("pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.destroyEquipmentStrikeEffect("100784:inf", false))
                                .argument(LibraryCombatHelpers.opposingEquipmentArgument())
                                .assignable(vampireWith("pot"))
                                .usable(allOf(
                                        inCombatRange(CombatRange.CLOSE),
                                        (game, subject) -> !LibraryCombatHelpers
                                                .opposingCombatantEquipment(game, subject).isEmpty())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.destroyEquipmentStrikeEffect("100784:sup", true))
                                .argument(LibraryCombatHelpers.opposingEquipmentArgument())
                                .assignable(vampireWithSuperior("pot"))
                                .usable(allOf(
                                        inCombatRange(CombatRange.CLOSE),
                                        (game, subject) -> !LibraryCombatHelpers
                                                .opposingCombatantEquipment(game, subject).isEmpty()))));

        add(cards, CardBuilder.create("100785")
                                        .name("Fragment of the Book of Nod")
                                        .type("Master")
                                        .unique()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(StandardGameActions.fragmentDraw())
                                        .providedGameAction(StandardGameActions.stealLocationAction(
                                                        StandardGameActions.FRAGMENT_STEAL,
                                                        "Steal Fragment of the Book of Nod",
                                                        isVampire(),
                                                        null)));

        add(cards, CardBuilder.create("100786")
                                        .name("The Framing")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(readyWithBlood(2))));

        add(cards, MasterCardFactories.framingAnAncientGrudge("100787"));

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

        add(cards, CardBuilder.create("102324")
                                        .name("Freakish Conglomeration")
                                        .type("Ally")
                                        .path("Death and the Soul")
                                        .subtype("Zombie")
                                        .life(3)
                                        .strength(3)
                                        .bleed(1)
                                        .disciplines("obl tha")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(allOf(
                                                                vampireWithAny("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false, 4,
                                                                        null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(allOf(
                                                                vampireWithAnySuperior("obl", "tha"),
                                                                hasPath("Death and the Soul")))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102324:unlock_burn_life")
                                                        .name("Freakish Conglomeration: Burn 1 Life During Unlock Phase")
                                                        .use()
                                                        .mandatory((game, subject) -> true)
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject instanceof PlayerView player
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && player.id().equals(provider.controllerId()))
                                                        .evaluate((game, av) -> av.provider().ifPresent(ally -> {
                                                                ally.markUsedThisTurn();
                                                                int remaining = ally.optionalInteger(Attributes.LIFE, 0) - 1;
                                                                if (remaining > 0) {
                                                                        ally.set(Attributes.LIFE, remaining);
                                                                } else {
                                                                        ally.set(Attributes.LIFE, 0);
                                                                        game.queue().pushFirst(Events.changeMinionRegion(
                                                                                        ally.id(), Region.ASH_HEAP,
                                                                                        RegionChangeCause.ZERO_LIFE));
                                                                }
                                                        }))));

        add(cards, CombatWave23Factories.freeFight("100789"));

        add(cards, PoliticalWave22Factories.freeStatesRant("100790"));

        add(cards, CardBuilder.create("100791")
                                        .name("Frenzy")
                                        .type("Master")
                                        .frenzy()
                                        .combatEffect(CombatEffectDefinition.builder("100791:effect")
                                                        .duration(CombatEffectDuration.ROUND)
                                                        .initialUses(-1)
                                                        .equipmentForbidden(true)
                                                        .pressToEndForbidden(true)
                                                        .onAttach((game, combat, effect) -> combat.setPressContinues(true)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable((game, subject) -> game != null && game.view().currentCombat()
                                                                        .filter(c -> c.step() == CombatStep.BEFORE_RANGE)
                                                                        .map(c -> java.util.stream.Stream
                                                                                        .of(c.actingMinionId(),
                                                                                                        c.defendingMinionId())
                                                                                        .anyMatch(id -> !c.isFrenzyBlocked(id)
                                                                                                        && game.hasView(id)
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        game.getView(id))))
                                                                        .orElse(false))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().view().currentCombat()
                                                                                        .map(c -> java.util.stream.Stream
                                                                                                        .of(c.actingMinionId(),
                                                                                                                        c.defendingMinionId())
                                                                                                        .filter(id -> !c.isFrenzyBlocked(
                                                                                                                        id)
                                                                                                                        && av.game()
                                                                                                                                        .hasView(id)
                                                                                                                        && isVampire().test(
                                                                                                                                        av.game(),
                                                                                                                                        av.game().getView(
                                                                                                                                                        id)))
                                                                                                        .toList())
                                                                                        .orElse(List.of()))
                                                                        .build())
                                                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                                                        .ifPresent(targetId -> game.view().currentCombat()
                                                                                        .ifPresent(combat -> {
                                                                                                CombatEffectDefinition def = game
                                                                                                                .combatEffectDefinitions()
                                                                                                                .byId("100791:effect");
                                                                                                CombatEffectView attached = CombatEffectView
                                                                                                                .builder(game)
                                                                                                                .combatId(combat.id())
                                                                                                                .definitionId(def.id())
                                                                                                                .duration(def.duration())
                                                                                                                .usesRemaining(def
                                                                                                                                .initialUses())
                                                                                                                .index(combat.nextEffectSequence())
                                                                                                                .subjectId(targetId)
                                                                                                                .sourceCardId(av.providerId()
                                                                                                                                .orElse(null))
                                                                                                                .cardId("100791")
                                                                                                                .build();
                                                                                                combat.reconcile();
                                                                                                def.onAttach(game, combat,
                                                                                                                attached);
                                                                                                StandardGameActions
                                                                                                                .discardPlayedMasterCard(
                                                                                                                                game,
                                                                                                                                av);
                                                                                                game.reconcile();
                                                                                        })))));

        add(cards, ModifierReactionWave11Factories.friendOfMine("100792"));

        add(cards, MasterWave12Factories.fromASinkingShip("100793"));

        add(cards, CardBuilder.create("100794")
                                        .name("Frontal Assault")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, av) -> Optional.ofNullable(av.controller())
                                                                        .ifPresent(p -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(game, av, p))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100794:enter_combat")
                                                        .name("Frontal Assault: Enter Combat with Prey's Minion")
                                                        .action(ActionDefinition.builder()
                                                                        .enterCombat()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.targetMinionId()
                                                                                        .ifPresent(tId -> CombatView
                                                                                                        .createFromAction(game,
                                                                                                                        action,
                                                                                                                        tId,
                                                                                                                        false))))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || subject == null
                                                                                || !provider.controllerId().equals(
                                                                                                subject.controllerId())) {
                                                                        return false;
                                                                }
                                                                PlayerView prey = game.view().player(subject.controllerId())
                                                                                .prey();
                                                                if (prey == null || prey.isOusted()) {
                                                                        return false;
                                                                }
                                                                return game.views().anyMatch(v -> prey.id()
                                                                                .equals(v.optionalId(Attributes.CONTROLLER)
                                                                                                .orElse(null))
                                                                                && v.optionalEnum(Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.READY
                                                                                && isMinion().test(game, v));
                                                        })
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                Game g = av.game();
                                                                                PlayerView prey = g.view()
                                                                                                .player(av.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return java.util.List.of();
                                                                                }
                                                                                return g.views()
                                                                                                .filter(v -> prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null))
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                && isMinion().test(
                                                                                                                                g,
                                                                                                                                v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build()))
                                        .trigger(TriggerDefinitionBuilder.create("100794:prey_minion_leave_ready")
                                                        .name("Frontal Assault: Gain Pool on Prey Minion Burned or Torporized")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> {
                                                                Region toRegion = context.toRegion().orElse(null);
                                                                UUID removedCtrlId = context.previousControllerId()
                                                                                .orElse(null);
                                                                if (removedCtrlId == null
                                                                                || (toRegion != Region.TORPOR
                                                                                                && toRegion != Region.ASH_HEAP)) {
                                                                        return;
                                                                }
                                                                trigger.source(game).ifPresent(src -> {
                                                                        PlayerView ctrl = game.view()
                                                                                        .player(src.controllerId());
                                                                        if (ctrl != null && !ctrl.isOusted()
                                                                                        && ctrl.prey() != null
                                                                                        && removedCtrlId.equals(
                                                                                                        ctrl.prey().id())) {
                                                                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                                                                ctrl.reconcile();
                                                                        }
                                                                });
                                                        }))
                                        .trigger(TriggerDefinitionBuilder.create("100794:influence_burn")
                                                        .name("Frontal Assault (Influence Phase)")
                                                        .onPhaseBegin(Phase.INFLUENCE)
                                                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(src -> {
                                                                                PlayerView ctrl = game.view()
                                                                                                .player(src.controllerId());
                                                                                PlayerView prey = ctrl.prey();
                                                                                int readyPreyMinions = (prey != null
                                                                                                && !prey.isOusted())
                                                                                                                ? (int) game.views()
                                                                                                                                .filter(v -> prey
                                                                                                                                                .id()
                                                                                                                                                .equals(v.optionalId(
                                                                                                                                                                Attributes.CONTROLLER)
                                                                                                                                                                .orElse(null))
                                                                                                                                                && v.optionalEnum(
                                                                                                                                                                Attributes.REGION,
                                                                                                                                                                Region.class,
                                                                                                                                                                null) == Region.READY
                                                                                                                                                && isMinion().test(
                                                                                                                                                                game,
                                                                                                                                                                v))
                                                                                                                                .count()
                                                                                                                : 0;
                                                                                src.burn(Region.ASH_HEAP);
                                                                                if (readyPreyMinions > 0) {
                                                                                        StandardGameActions.payPool(game, ctrl,
                                                                                                        readyPreyMinions);
                                                                                }
                                                                        }))));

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

        add(cards, CardBuilder.create("100796")
                        .name("Fueled by Heart's Blood")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, ModifierReactionWave11Factories.funeralWake("100797"));
    }
}
