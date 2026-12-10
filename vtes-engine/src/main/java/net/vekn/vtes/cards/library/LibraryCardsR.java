package net.vekn.vtes.cards.library;

import java.util.List;
import java.util.Map;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionWave16Factories;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatUtilityFactories;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave23Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.EquipmentActionWave14Factories;
import net.vekn.vtes.effects.EquipmentCardFactories;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.MasterWave12Factories;
import net.vekn.vtes.effects.MasterWave21Factories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.ReactionWave25Factories;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.RetainerWave25Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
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
 * Library cards sorted R (ignoring leading "The ").
 */
public final class LibraryCardsR {

    private LibraryCardsR() {
    }

    /**
     * Registers part 1 of LibraryCardsR (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, PoliticalWave13Factories.rabbleRazing("101535"));

        add(cards, CardBuilder.create("101536")
                                        .name("The Rack")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.rackPlay())
                                        .providedGameAction(StandardGameActions.rackGainBlood())
                                        .providedGameAction(StandardGameActions.rackSteal()));

        add(cards, CardBuilder.create("101537")
                                        .name("Rafastio Ghoul")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102336")
                        .name("Rage of Apedemak")
                        .type("Combat")
                        .path("Caine")
                        .disciplines("ani pot")
                        .frenzy()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.rageOfApedemakEffect(1))
                                .assignable(allOf(vampireWithAny("ani", "pot"), hasPath("Caine")))
                                .usable(allOf(notPlayedCombatCardInCombat("102336"), notFrenzyBlockedInCombat())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.rageOfApedemakEffect(2))
                                .assignable(allOf(vampireWithAnySuperior("ani", "pot"), hasPath("Caine")))
                                .usable(allOf(notPlayedCombatCardInCombat("102336"), notFrenzyBlockedInCombat()))));

        add(cards, CardBuilder.create("102303")
                        .name("Raising the Portcullis")
                        .type("Political Action")
                        .clan("Lasombra")
                        .actionModifier(LibraryActionModifiers.raisingThePortcullisBleed())
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .resolvePassed((game, ref) -> {
                                            View card = ref.sourceCard()
                                                    .or(() -> ref.optionalId(Attributes.ACTION)
                                                            .filter(game::hasView)
                                                            .map(id -> game.getView(id, net.vekn.vtes.views.ActionView.class))
                                                            .flatMap(net.vekn.vtes.views.ActionView::sourceCard))
                                                    .orElse(null);
                                            PlayerView caller = ref.callingPlayer().orElse(null);
                                            if (card != null && caller != null) {
                                                card.set(Attributes.CONTROLLER, caller.id());
                                                card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                caller.attachView(card);
                                                caller.reconcile();
                                            }
                                        }))
                                .assignable(vampireOfClan("Lasombra"))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> game != null && subject != null
                                                && game.views().noneMatch(v -> v.isInPlay()
                                                        && subject.controllerId().equals(v.controllerId())
                                                        && "102303".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("102303:burn")
                                .name("Call Referendum to Burn Raising the Portcullis")
                                .political(ReferendumDefinition.builder("102303:burn")
                                        .resolvePassed((game, ref) -> ref.sourceCard()
                                                .or(() -> ref.optionalId(Attributes.PROVIDER)
                                                        .filter(game::hasView)
                                                        .map(game::getView))
                                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())
                                .usable(providerInPlay())));

        add(cards, CombatWave9Factories.rakingTalons("101538"));

        add(cards, ActionWave16Factories.rampage("101539"));

        add(cards, ModifierReactionWave18Factories.randomPatterns("101540"));

        add(cards, CardBuilder.create("101541")
                        .name("Rant!")
                        .type("Action Modifier")
                        .sect(Sect.ANARCH)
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

        add(cards, CardBuilder.create("101543")
                                        .name("Rapid Healing")
                                        .type("Action")
                                        .disciplines("for")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .rescue()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .requiredActorRegion(Region.TORPOR)
                                                                        .skipsCombatOnBlock(true)
                                                                        .resolveAction((game, action) -> action.actingMinion()
                                                                                        .filter(actor -> actor.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.TORPOR)
                                                                                        .ifPresent(actor -> StandardGameActions
                                                                                                        .moveRescuedVampireToReady(
                                                                                                                        game,
                                                                                                                        actor))))
                                                        .assignable(vampireWith("for"))
                                                        .usable(allOf(isInTorpor(), isUnlocked())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .rescue()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .requiredActorRegion(Region.TORPOR)
                                                                        .skipsCombatOnBlock(true)
                                                                        .resolveAction((game, action) -> action.actingMinion()
                                                                                        .filter(actor -> actor.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.TORPOR)
                                                                                        .ifPresent(actor -> {
                                                                                                StandardGameActions
                                                                                                                .moveRescuedVampireToReady(
                                                                                                                                game,
                                                                                                                                actor);
                                                                                                StandardGameActions
                                                                                                                .gainBloodCapped(
                                                                                                                                actor,
                                                                                                                                1);
                                                                                        })))
                                                        .assignable(vampireWithSuperior("for"))
                                                        .usable(allOf(isInTorpor(), isUnlocked()))));

        add(cards, CombatWave19Factories.rapidThought("101544"));

        add(cards, CardBuilder.create("101545")
                                        .name("Raptor")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .life(1)
                                        .disciplines("ani")
                                        .bloodCost(2)
                                        .attributeEffect(Attributes.INTERCEPT, 1)
                                        .attributeEffect(LibraryActionModifiers.raptorOpposingHandSizePenalty())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 2, 0, 1,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 2, 0, 1,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101546")
                                        .name("Rastacourere")
                                        .type("Action")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(1))));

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

        add(cards, MasterWave21Factories.ravager("101548"));

        add(cards, ActionWave20Factories.rave("101549"));

        add(cards, CardBuilder.create("101550")
                                        .name("Raven Spy")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .life(1)
                                        .superiorLife(2)
                                        .disciplines("ani")
                                        .bloodCost(1)
                                        .attributeEffect(Attributes.INTERCEPT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 1,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(1))));

        add(cards, PoliticalWave22Factories.ravnosAcceptance("101551"));

        add(cards, CardBuilder.create("101552")
                                        .name("Ravnos Cache")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Ravnos")
                                        .alternateCostSource(StandardGameActions.ravnosCacheAlternateCostSource())
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(allOf(isReady(), hasClan("Ravnos")))))
                                        .providedGameAction(StandardGameActions.ravnosCacheAddCounters())
                                        .providedGameAction(StandardGameActions.ravnosCachePayPool())
                                        .providedGameAction(StandardGameActions.ravnosCachePayBlood()));

        add(cards, CardBuilder.create("101553")
                                        .name("Ravnos Carnival")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Ravnos")
                                        .poolCost(1)
                                        .alternateCostSource(StandardGameActions.ravnosCarnivalAlternateCostSource())
                                        .gameAction(StandardGameActions.ravnosCarnivalPlay())
                                        .providedGameAction(StandardGameActions.ravnosCarnivalPayBlood()));

        add(cards, CardBuilder.create("101554")
                                        .name("Raw Recruit")
                                        .type("Action")
                                        .clan("Gargoyle")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireOfClan("Gargoyle"), hasTrait("slave")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ActionCardFactories.rayzeelsSong("101555"));

        add(cards, AllyRetainerFactories.razorBat("101556"));

        add(cards, CardBuilder.create("101557")
                        .name("React with Conviction")
                        .type("Conviction")
                        .gameAction(convictionAttachAction("101557", "Put React with Conviction on Imbued"))
                        .providedGameAction(GameActionDefinitionBuilder.create("101557:cancel")
                                .name("React with Conviction: Burn to Cancel")
                                .use()
                                .assignable(isImbued())
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                        && game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                        && hasPriority().test(game, subject)
                                        && isReactWithConvictionCancelTarget(game, subject))
                                .evaluate((game, av) -> {
                                    av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                                    av.cancelParent();
                                    game.reconcile();
                                })));

        add(cards, CardBuilder.create("101558")
                        .name("Read Intentions")
                        .type("Combat")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101558:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .initialUses(1)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.END)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("aus")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.dodgeStrikeEffect("101558:sup"))
                                .assignable(vampireWithSuperior("aus"))));

        add(cards, ModifierReactionWave11Factories.readTheWinds("101559"));

        add(cards, CardBuilder.create("101560")
                                        .name("Reality")
                                        .type("Action")
                                        .disciplines("chi")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("chi"))
                                                        .usable(readyWithBlood(3)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("chi"))
                                                        .usable(readyWithBlood(3))));

        add(cards, CombatWave23Factories.realityMirror("101561"));

        add(cards, CardBuilder.create("101562")
                                        .name("The Realm of the Black Sun")
                                        .type("Master")
                                        .clan("Ministry")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ministry"))));

        add(cards, CardBuilder.create("101563")
                                        .name("Reanimated Corpse")
                                        .type("Ally")
                                        .subtype("Zombie")
                                        .life(2)
                                        .strength(2)
                                        .bleed(2)
                                        .disciplines("thn")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitVariableBloodAllyActionDefinition(
                                                                        false, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .argument(StandardGameActions
                                                                        .variableBloodCostArgument(Attributes.AMOUNT, 0))
                                                        .assignable(vampireWith("thn"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitVariableBloodAllyActionDefinition(
                                                                        false, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .argument(StandardGameActions
                                                                        .variableBloodCostArgument(Attributes.AMOUNT, 0))
                                                        .assignable(vampireWithSuperior("thn"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101564")
                                        .name("Rebel")
                                        .type("Master")
                                        .trifle()
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, true)));

        add(cards, CardBuilder.create("101565")
                        .name("Rebirth")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(isMinion(), isRedList()))
                                .usable(isReady())));

        add(cards, CardBuilder.create("101566")
                        .name("Recalled to the Founder")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("101567")
                        .name("Reckless Agitation")
                        .type("Political Action")
                        .sect(Sect.INDEPENDENT, Sect.ANARCH)
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.otherPlayersPoolAllocationArgument(
                                                Attributes.ALLOCATIONS, 2, 6))
                                        .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                                .assignable(allOf(
                                        isVampire(),
                                        hasAnySect(Sect.INDEPENDENT, Sect.ANARCH),
                                        hasMinCapacity(5)))
                                .usable(allOf(readyWithBlood(2), hasAtLeastActivePlayers(3)))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionWave16Factories.recruitingParty("101568"));

        add(cards, MasterWave21Factories.recruitment("101569"));

        add(cards, ActionWave16Factories.recruitmentExercise("101570"));

        add(cards, CardBuilder.create("101571")
                                        .name("Recure of the Homeland")
                                        .type("Action")
                                        .clan("Tremere antitribu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Tremere antitribu"))
                                                        .usable(isInTorpor())));

        add(cards, ModifierReactionWave18Factories.recurringContemplation("101572"));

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

        add(cards, ActionWave20Factories.redList("101574"));

        add(cards, CardBuilder.create("101575")
                        .name("The Red Question")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isNonTitled()))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, RetainerWave25Factories.redcapWilder("101576"));

        add(cards, MasterWave12Factories.redeemTheLostSoul("101577"));
    }

    /**
     * Registers part 2 of LibraryCardsR (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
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

        add(cards, ActionWave20Factories.redistribution("101579"));

        add(cards, CardBuilder.create("101580")
                                        .name("Redline")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, ReactionWave25Factories.reformBody("101581"));

        add(cards, CardBuilder.create("101582")
                                        .name("Reformation")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("chi dom ser")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, PoliticalWave13Factories.regainingTheUpperHand("101583"));

        add(cards, CardBuilder.create("101584")
                                        .name("Regarhagan's Hold")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("101585")
                                        .name("Regeneration")
                                        .type("Action")
                                        .disciplines("for")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("for"))
                                                        .usable(allOf(isInTorpor(), isUnlocked())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("for"))
                                                        .usable(allOf(isInTorpor(), isUnlocked()))));

        add(cards, MasterWave21Factories.regenerativeBlood("101586"));

        add(cards, CardBuilder.create("101587")
                                        .name("Regent")
                                        .type("Master")
                                        .unique()
                                        .poolCost(1)
                                        .transfersOnDiablerieToSect(Sect.SABBAT)
                                        .attributeEffect(Attributes.TITLE, Title.REGENT)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsMinionMatching(allOf(
                                                                                        isReady(),
                                                                                        isVampire(),
                                                                                        hasSect(Sect.SABBAT),
                                                                                        hasMinCapacity(8)))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> av.controllerId().equals(
                                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isReady().test(av.game(),
                                                                                                        v))
                                                                                        .filter(v -> isVampire().test(av.game(),
                                                                                                        v))
                                                                                        .filter(v -> hasSect(Sect.SABBAT)
                                                                                                        .test(av.game(), v))
                                                                                        .filter(v -> hasMinCapacity(8)
                                                                                                        .test(av.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                card.set(Attributes.CONTROLLER,
                                                                                                actionView.controllerId());
                                                                                card.set(Attributes.LOCKED, false);
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                target.attachView(card);
                                                                                game.checkContest(card);
                                                                                target.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101587:enter_combat")
                                                        .name("Regent: Enter Combat With Regent")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                        .filter(game::hasView)
                                                                                        .map(game::getView)
                                                                                        .map(host -> isReady().test(game, host)
                                                                                                        && !subject.controllerId()
                                                                                                                        .equals(host.controllerId()))
                                                                                        .orElse(false))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .flatMap(p -> p.optionalId(Attributes.ATTACHED_TO))
                                                                        .ifPresent(hostId -> av.set(Attributes.TARGET_MINION,
                                                                                        hostId)))));

        add(cards, CardBuilder.create("101588")
                        .name("Rego Motum")
                        .type("Combat")
                        .disciplines("tha")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(2)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(DamageSourceKind.MINION)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("tha"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        hasOpposingMinionDamage(),
                                        notPlayedCombatCardInCombat("101588"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(4)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(DamageSourceKind.MINION)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("tha"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        hasOpposingMinionDamage(),
                                        notPlayedCombatCardInCombat("101588")))));

        add(cards, CardBuilder.create("101589")
                                        .name("Reindoctrination")
                                        .type("Action")
                                        .clan("Tremere / Tremere antitribu")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(),
                                                                        hasAnyClan("Tremere", "Tremere antitribu")))
                                                        .usable(readyWithBlood(2))));

        add(cards, PoliticalWave22Factories.reinforcements("101590"));

        add(cards, PoliticalWave22Factories.reinsOfPower("101591"));

        add(cards, CardBuilder.create("101592")
                        .name("Rejuvenate")
                        .type("Power")
                        .disciplines("def")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(imbuedWith("def"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, ActionCardFactories.releaseOfTheShackledSoul("101593"));

        add(cards, CombatWave15Factories.relentlessPursuit("101594"));

        add(cards, CardBuilder.create("101595")
                        .name("Relentless Reaper")
                        .type("Combat")
                        .disciplines("thn for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .initialUses(1)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent").amount(1).build()))
                                .assignable(vampireWith("for")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .initialUses(1)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                .build()))
                                .assignable(vampireWith("thn")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.END_OF_COMBAT)
                                        .initialUses(1)
                                        .onAttach((game, combat, effectView) -> {
                                            effectView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                            combat.startNewRoundFromEndOfCombat();
                                        }))
                                .assignable(vampireWithSuperior("thn"))
                                .usable(allOf(canPayBlood(1), StandardGameActions::canStartNewRoundAtEndOfCombat))));

        add(cards, CardBuilder.create("102337")
                        .name("Relentlessness")
                        .type("Action Modifier")
                        .path("Power and the Inner Voice")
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

        add(cards, CardBuilder.create("101596")
                        .name("Reliquary: Akunanse Remains")
                        .type("Equipment")
                        .clan("Akunanse")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Akunanse"))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101597")
                        .name("Reliquary: Biague")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101598")
                        .name("Reliquary: Shango Remains")
                        .type("Equipment")
                        .clan("Banu Haqim")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Banu Haqim"))
                                .usable(isReadyAndUnlocked())));

        add(cards, EquipmentActionWave14Factories.reliquaryTrinket("101599"));

        add(cards, CardBuilder.create("101600")
                                        .name("Remnant of the Endless Storm")
                                        .type("Ally")
                                        .life(5)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(6)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 6, false))
                                                        .assignable(vampireWithTitle(Title.MAGAJI))
                                                        .usable(readyWithPool(6))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, MasterWave21Factories.remover("101601"));

        add(cards, AllyRetainerFactories.renegadeGarou("101602"));

        add(cards, CardBuilder.create("101603")
                                        .name("Renewed Vigor")
                                        .type("Action")
                                        .disciplines("obe for")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("for"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obe"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obe"))
                                                        .usable(readyWithBlood(1))));

        add(cards, ActionWave20Factories.repairTheUndeadFlesh("101604"));

        add(cards, CardBuilder.create("101605")
                                        .name("Repo Man")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false))
                                                        .assignable(isVampire())
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierReactionWave18Factories.repulsion("101606"));

        add(cards, CardBuilder.create("101607")
                                        .name("Research")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CombatUtilityFactories.resilience("101608"));

        add(cards, CardBuilder.create("101609")
                                        .name("Resilient Mind")
                                        .type("Action")
                                        .disciplines("for")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("for"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("for"))
                                                        .usable(isReadyAndUnlocked())));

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

        add(cards, MasterWave12Factories.respectedRepresentative("102388"));

        add(cards, CardBuilder.create("101611")
                        .name("Respire")
                        .type("Power")
                        .disciplines("red")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(imbuedWith("red"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(imbuedWith("red"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, AllyRetainerFactories.resplendentProtector("101612"));

        add(cards, CardBuilder.create("101613")
                                        .name("Restoration")
                                        .type("Action")
                                        .disciplines("for")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.actingMinion()
                                                                                        .ifPresent(m -> StandardGameActions
                                                                                                        .gainBloodCapped(m,
                                                                                                                        2))))
                                                        .assignable(vampireWith("for"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.actingMinion()
                                                                                        .ifPresent(m -> StandardGameActions
                                                                                                        .gainBloodCapped(m,
                                                                                                                        3))))
                                                        .assignable(vampireWithSuperior("for"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101614")
                        .name("Restricted Vitae")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, ActionWave16Factories.restructure("101615"));

        add(cards, CardBuilder.create("101616")
                                        .name("Resume the Coil")
                                        .type("Action")
                                        .disciplines("nec")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(allOf(isInTorpor(), isUnlocked())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101617")
                                        .name("Resurrection")
                                        .type("Action")
                                        .disciplines("obe val")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("val"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obe"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obe"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101618")
                                        .name("Retain the Quick Blood")
                                        .type("Action")
                                        .disciplines("cel qui")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("cel", "qui"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("cel", "qui"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101619")
                                        .name("Retribution")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101620")
                                        .name("The Return to Innocence")
                                        .type("Action")
                                        .bloodCost(4)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(readyWithBlood(4))));
    }

    /**
     * Registers part 3 of LibraryCardsR (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, ActionCardFactories.reunionKamut("101621"));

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

        add(cards, ReactionWave24Factories.revelationOfDespair("101623"));

        add(cards, CardBuilder.create("101624")
                                        .name("Revelation of Ecstasy")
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

        add(cards, ActionWave20Factories.revelationOfTheSire("101625"));

        add(cards, CombatWave19Factories.revelationOfWrath("101626"));

        add(cards, CardBuilder.create("101627")
                                        .name("Revelations")
                                        .type("Action")
                                        .disciplines("aus")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                PlayerView prey = action.actingPlayer()
                                                                                                .map(PlayerView::prey)
                                                                                                .filter(p -> !p.isOusted())
                                                                                                .orElse(null);
                                                                                if (prey == null) {
                                                                                        return;
                                                                                }
                                                                                action.optionalId(Attributes.TARGET_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.HAND)
                                                                                                .filter(v -> prey.id().equals(v
                                                                                                                .controllerId()))
                                                                                                .ifPresent(card -> {
                                                                                                        card.moveTo(Region.ASH_HEAP);
                                                                                                        prey.reconcile();
                                                                                                        game.reconcile();
                                                                                                });
                                                                        }))
                                                        .assignable(vampireWith("aus"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (game, subject) -> {
                                                                                if (subject == null) {
                                                                                        return false;
                                                                                }
                                                                                PlayerView prey = game.view()
                                                                                                .player(subject.controllerId())
                                                                                                .prey();
                                                                                return prey != null && !prey.isOusted()
                                                                                                && !prey.hand().isEmpty();
                                                                        }))
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.HAND)
                                                                        .candidates(actionView -> {
                                                                                PlayerView prey = actionView.game().view()
                                                                                                .player(actionView.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return List.of();
                                                                                }
                                                                                return prey.hand().stream()
                                                                                                .map(net.vekn.vtes.views.View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                PlayerView prey = action.actingPlayer()
                                                                                                .map(PlayerView::prey)
                                                                                                .filter(p -> !p.isOusted())
                                                                                                .orElse(null);
                                                                                View card = action.optionalId(
                                                                                                Attributes.SOURCE_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .orElse(null);
                                                                                if (prey != null && card != null) {
                                                                                        card.moveTo(Region.IN_PLAY);
                                                                                        prey.attachView(card);
                                                                                        game.reconcile();
                                                                                }
                                                                        }))
                                                        .assignable(vampireWithSuperior("aus"))
                                                        .usable(readyWithBlood(1)))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101627:burn")
                                                        .name("Revelations: Burn Card")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.SOURCE_CARD)
                                                                                        .or(() -> action.optionalId(
                                                                                                        Attributes.TARGET_CARD))
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(card -> {
                                                                                                StandardGameActions
                                                                                                                .burnPermanentToAshHeap(
                                                                                                                                game,
                                                                                                                                card);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .assignable(isMinion())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && inPhase(Phase.MINION).test(game, subject)
                                                                        && isReadyAndUnlocked().test(game, subject))));

        add(cards, CardBuilder.create("101628")
                                        .name("Revenant")
                                        .type("Retainer")
                                        .clan("Tzimisce")
                                        .bloodCost(1)
                                        .attributeEffect(Attributes.INTERCEPT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        null)))
                                                        .assignable(vampireOfClan("Tzimisce"))
                                                        .usable(readyWithBlood(1))));

        add(cards, PoliticalWave22Factories.reversalOfFortunes("101629"));

        add(cards, PoliticalWave22Factories.revocationOfTyre("101630"));

        add(cards, CardBuilder.create("101631")
                        .name("Revolutionary Council")
                        .type("Political Action")
                        .title(Title.BARON)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.revolutionaryCouncilAnarchsArgument())
                                        .term(StandardGameActions.revolutionaryCouncilAllocationsArgument())
                                        .resolvePassed(StandardGameActions::resolveRevolutionaryCouncil))
                                .assignable(vampireWithTitle(Title.BARON))
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101632")
                                        .name("Rewilding")
                                        .type("Action")
                                        .clan("Gangrel")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveRewildingAction))
                                                        .argument(StandardGameActions.stealLocationTargetArgument())
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && subject != null
                                                                                        && existsViewMatching(allOf(
                                                                                                        isLocationPermanent(),
                                                                                                        (g, v) -> !subject
                                                                                                                        .controllerId()
                                                                                                                        .equals(v.controllerId())))
                                                                                                        .test(game, subject)))));

        add(cards, ReactionWave24Factories.rewindTime("101633"));

        add(cards, CardBuilder.create("101634")
                                        .name("Riddle Phantastique")
                                        .type("Action")
                                        .clan("Kiasyd")
                                        .bloodCost(2)
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Kiasyd"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CombatWave15Factories.righteousAura("101635"));

        add(cards, CardBuilder.create("102359")
                        .name("Righteous Blade")
                        .type("Equipment")
                        .clan("Salubri")
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.meleeBonus(
                                                "102359:strike",
                                                1,
                                                DamageType.NORMAL,
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.MELEE)
                                .pressGrant(net.vekn.vtes.effects.PressGrant.builder("102359:press")
                                        .direction(net.vekn.vtes.enums.PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 0, 0, null)))
                                .assignable(vampireOfClan("Salubri"))
                                .usable(isReadyAndUnlocked())
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave15Factories.rigorMortis("101636"));

        add(cards, CombatWave9Factories.riposte("101637"));

        add(cards, CardBuilder.create("101638")
                                        .name("Rise of the Fallen")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isMinion(), isInfernal()))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101639")
                        .name("Rise of the Nephtali")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("101640")
                        .name("The Rising")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, EquipmentActionWave14Factories.ritualChallenge("101641"));

        add(cards, CardBuilder.create("102243")
                        .name("Ritual Goblet")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, ReactionWave24Factories.ritualOfTheBitterRose("101642"));

        add(cards, CardBuilder.create("101643")
                        .name("Ritual Scalpel")
                        .type("Equipment")
                        .clan("Nagaraja")
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Nagaraja"))
                                .usable(isReadyAndUnlocked())));

        add(cards, AllyRetainerFactories.robertCarter("101644"));

        add(cards, CardBuilder.create("101645")
                                        .name("Rock Cat")
                                        .type("Ally")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .clan("Gargoyle")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Gargoyle"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

        add(cards, CombatWave15Factories.rockheart("101646"));

        add(cards, CardBuilder.create("101647")
                                        .name("Rogue")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CombatWave19Factories.roll("101648"));

        add(cards, CardBuilder.create("101649")
                        .name("Rolling with the Punches")
                        .type("Combat")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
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
                                .assignable(vampireWith("for"))
                                .usable(hasPendingDamage()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent_all")
                                                .amount(Integer.MAX_VALUE)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(DamageSourceKind.MINION)
                                                .duration(CombatEffectDuration.ROUND)
                                                .usage(CombatGrantUsage.UNLIMITED)
                                                .build()))
                                .assignable(vampireWithSuperior("for"))
                                .usable(hasOpposingMinionDamage())));

        add(cards, AllyRetainerFactories.romGypsy("101650"));

        add(cards, CardBuilder.create("102389")
                                        .name("Ron Zertnert, S.A.D. Agent")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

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

        add(cards, ActionCardFactories.rootOfVitality("101652"));

        add(cards, CardBuilder.create("101653")
                                        .name("The Rose Foundation")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("101654")
                                        .name("R\u00f6tschreck")
                                        .type("Master")
                                        .frenzy()
                                        .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                                        .trigger(TriggerDefinitionBuilder.create("101654:burn_on_unlock")
                                                        .name("R\u00f6tschreck: Burn During Next Unlock Phase")
                                                        .onPhaseBegin(Phase.UNLOCK)
                                                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST_CONTROLLER)
                                                        .matchSubject(true)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .filter(View::isInPlay)
                                                                        .ifPresent(rotschreck -> rotschreck
                                                                                        .attachedTo()
                                                                                        .ifPresent(host -> {
                                                                                                host.detachView(rotschreck);
                                                                                                rotschreck.moveTo(Region.ASH_HEAP);
                                                                                                host.reconcile();
                                                                                                rotschreck.optionalId(Attributes.OWNER)
                                                                                                                .map(game.view()::player)
                                                                                                                .ifPresent(PlayerView::reconcile);
                                                                                        }))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable((game, subject) -> game != null && game.view().currentCombat()
                                                                        .map(c -> c.isRotschreckTargetEligible(
                                                                                        c.actingMinionId())
                                                                                        || c.isRotschreckTargetEligible(
                                                                                                        c.defendingMinionId()))
                                                                        .orElse(false))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().view().currentCombat()
                                                                                        .map(c -> java.util.stream.Stream
                                                                                                        .of(c.actingMinionId(),
                                                                                                                        c.defendingMinionId())
                                                                                                        .filter(c::isRotschreckTargetEligible)
                                                                                                        .toList())
                                                                                        .orElse(List.of()))
                                                                        .build())
                                                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                                                        .ifPresent(targetId -> {
                                                                                View target = game.getView(targetId);
                                                                                StandardGameActions.putPlayedMasterInPlay(game,
                                                                                                av, target);
                                                                                game.view().currentCombat()
                                                                                                .ifPresent(combat -> {
                                                                                                        combat.set(Attributes.ROTSCHRECK_PENDING_TARGET,
                                                                                                                        targetId);
                                                                                                        combat.enterEndOfCombat();
                                                                                                });
                                                                                game.reconcile();
                                                                        }))));

        add(cards, CardBuilder.create("102304")
                                        .name("Rotting Behemoth")
                                        .type("Ally")
                                        .subtype("Zombie")
                                        .life(6)
                                        .strength(3)
                                        .bleed(0)
                                        .cannotGainLife()
                                        .clan("Hecata")
                                        .disciplines("obl")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 3, 0, false,
                                                                                                null, null, null,
                                                                                                Attributes.EFFECT_LEVEL_INFERIOR);
                                                                                action.sourceCard().ifPresent(behemoth -> StandardGameActions
                                                                                                .triggerRottingBehemothEnterPlay(
                                                                                                                game,
                                                                                                                behemoth,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(allOf(vampireWith("obl"), hasClan("Hecata")))
                                                        .usable(readyWithBlood(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                                                                        return;
                                                                                }
                                                                                StandardGameActions.resolveRecruitAllyAction(
                                                                                                game, action, 3, 0, false,
                                                                                                null, null, null,
                                                                                                Attributes.EFFECT_LEVEL_SUPERIOR);
                                                                                action.sourceCard().ifPresent(behemoth -> StandardGameActions
                                                                                                .triggerRottingBehemothEnterPlay(
                                                                                                                game,
                                                                                                                behemoth,
                                                                                                                action.actingPlayerId(),
                                                                                                                action.id()));
                                                                        }))
                                                        .assignable(allOf(vampireWithSuperior("obl"), hasClan("Hecata")))
                                                        .usable(readyWithBlood(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 1, 0))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102304:press")
                                                        .name("Rotting Behemoth: Burn 1 Life for 1 Press")
                                                        .combat(CombatEffectDefinition.builder("102304:press_eff")
                                                                        .duration(CombatEffectDuration.ROUND)
                                                                        .initialUses(1)
                                                                        .usableSteps(CombatStep.PRESS)
                                                                        .pressGrant(PressGrant.builder("press")
                                                                                        .direction(PressDirection.EITHER)
                                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> {
                                                                if (game == null || subject == null) {
                                                                        return false;
                                                                }
                                                                CombatView combat = game.view().currentCombat().orElse(null);
                                                                return combat != null
                                                                                && combat.round() == 1
                                                                                && combat.step() == CombatStep.PRESS
                                                                                && subject.optionalInteger(Attributes.LIFE, 0) >= 1
                                                                                && !subject.isUsedInCombatRound("102304:press");
                                                        })
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.id().equals(subject.id())
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equalsIgnoreCase(
                                                                                        provider.effectLevel().orElse("")))
                                                        .evaluate((game, av) -> av.subject().ifPresent(behemoth -> {
                                                                behemoth.markUsedInCombatRound("102304:press");
                                                                int life = behemoth.optionalInteger(Attributes.LIFE, 0);
                                                                if (life > 1) {
                                                                        behemoth.set(Attributes.LIFE, life - 1);
                                                                } else {
                                                                        behemoth.set(Attributes.LIFE, 0);
                                                                        game.queue().pushFirst(Events.changeMinionRegion(
                                                                                        behemoth.id(), Region.ASH_HEAP,
                                                                                        RegionChangeCause.ZERO_LIFE));
                                                                }
                                                        }))));

        add(cards, CardBuilder.create("102215")
                        .name("Roundhouse")
                        .type("Combat")
                        .disciplines("pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "102215:inf", 2, DamageType.NORMAL, false, false, true)))
                                .assignable(vampireWith("pot"))
                                .usable(inCombatRange(CombatRange.CLOSE)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "102215:sup", 3, DamageType.NORMAL, false, false, true)))
                                .assignable(vampireWithSuperior("pot"))
                                .usable(inCombatRange(CombatRange.CLOSE))));

        add(cards, EquipmentCardFactories.rowanRing("101655"));

        add(cards, EquipmentCardFactories.rangedWeapon(
                        "101656", "RPG Launcher", 2, 6, DamageType.NORMAL, false, false, true, 2));

        add(cards, CardBuilder.create("101657")
                                        .name("Rubicon")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isTitled()))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101658")
                        .name("Ruins of Ceoris")
                        .type("Equipment")
                        .clan("Tremere antitribu")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Tremere antitribu"))
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101659")
                                        .name("Ruins of Charizel")
                                        .type("Master")
                                        .location()
                                        .clan("Baali")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Baali"))));
    }

    /**
     * Registers part 4 of LibraryCardsR (5 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101660")
                        .name("Ruins of Villers Abbey, Belgium")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, ActionWave16Factories.rumble("101661"));

        add(cards, CardBuilder.create("101662")
                                        .name("The Rumor Mill, Tabloid Newspaper")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(StandardGameActions.rumorMillChoose())
                                        .providedGameAction(StandardGameActions.rumorMillIntercept()));

        add(cards, PoliticalWave22Factories.rumorsOfGehenna("101663"));

        add(cards, CardBuilder.create("101664")
                                        .name("Rutor's Hand")
                                        .type("Action")
                                        .disciplines("tha")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .name("Rutor's Hand [tha]")
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveRutorsHand(
                                                                                                        game, action, false)))
                                                        .assignable(vampireWith("tha"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (game, subject) -> !hasAttachedCardId(subject,
                                                                                        "101664")))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .name("Rutor's Hand [THA]")
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveRutorsHand(
                                                                                                        game, action, true)))
                                                        .assignable(vampireWithSuperior("tha"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (game, subject) -> !hasAttachedCardId(subject,
                                                                                        "101664")))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101664:unlock")
                                                        .name("Rutor's Hand: Lock to Unlock Vampire")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(
                                                                                        provider.attachedToId().orElse(null))
                                                                        && isReady().test(game, subject)
                                                                        && isLocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject)
                                                                        && game.view().currentWindow() == net.vekn.vtes.enums.GameWindow.MINION_PHASE_ACTION
                                                                        && subject.controllerId()
                                                                                        .equals(game.view().activePlayerId()))
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                                av.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                                                                game.reconcile();
                                                        })));
    }
}
