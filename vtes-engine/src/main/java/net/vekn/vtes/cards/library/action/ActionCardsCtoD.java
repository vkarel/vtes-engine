package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.PoliticalReferendumActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolveBleedAction;

/**
 * Standard Action library card registrations (72 cards, alphabetical).
 */
public final class ActionCardsCtoD {

    private ActionCardsCtoD() {
    }

    /**
     * Registers part 1 of ActionCardsCtoD (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, theCall("100278"));

        add(cards, ActionShard2StubHelpersC.callTheGreatBeast("100280"));

        add(cards, carrionCoffin("100300"));

        add(cards, catBurglary("100305"));

        add(cards, celestialHarmony("100313"));

        add(cards, ActionShard2StubHelpersC.chainOfCommand("100316"));

        add(cards, chairOfHades("100318"));

        add(cards, ActionShard2StubHelpersC.chameleon("100320"));

        add(cards, ActionShard2StubHelpersC.chargeOfTheBuffalo("100330"));

        add(cards, ActionShard2StubHelpersC.charmingLobby("100334"));

        add(cards, cheatTheFates("100336"));

        add(cards, CardBuilder.create("102246")
                .name("Childe of the Revolution")
                .type("Action")
                .sect(Sect.ANARCH)
                .title(Title.BARON)
                .capacity(1)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction(StandardGameActions::resolveChildeOfTheRevolutionAction))
                        .assignable(allOf(vampireWithTitle(Title.BARON), isNonSterile()))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionShard2StubHelpersC.childrenOfStone("100340"));

        add(cards, ActionShard2StubHelpersC.chillOfOblivion("100341"));

        add(cards, ActionCardHelpers.choir("100345"));

        add(cards, chronicleOfTheLostTribe("100346"));

        add(cards, clanImpersonation("100353"));

        add(cards, ActionShard2StubHelpersC.clandestineContract("100355"));

        add(cards, cleansingRitual("100357"));

        add(cards, ActionShard2StubHelpersC.cliosKiss("100359"));

        add(cards, ActionShard2StubHelpersC.cloakOfBlood("100360"));

        add(cards, clothosGift("100365"));

        add(cards, ActionShard2StubHelpersC.coagulatedEntity("100369"));

        add(cards, ActionShard2StubHelpersC.coldAmbersHold("100375"));

        add(cards, commandTheLegion("100384"));

        add(cards, ActionShard2StubHelpersC.communityJustice("100387"));

        add(cards, ActionShard2StubHelpersC.compelTheSpirit("100388"));

        add(cards, CardBuilder.create("100390")
                .name("Computer Hacking")
                .type("Action")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> resolveBleedAction(
                                        game, action)))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100391")
                .name("Conceal")
                .type("Action")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action
                                        .optionalId(Attributes.TARGET_CARD)
                                        .map(game::getView)
                                        .filter(target -> StandardGameActions
                                                .isInPlayEquipment(game,
                                                        target))
                                        .ifPresent(target -> StandardGameActions
                                                .burnPermanentToAshHeap(
                                                        game,
                                                        target))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(v -> StandardGameActions
                                                .isInPlayEquipment(av
                                                                .game(),
                                                        v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("obf"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                existsViewMatching(
                                        StandardGameActions::isInPlayEquipment))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action
                                        .optionalId(Attributes.TARGET_CARD)
                                        .map(game::getView)
                                        .filter(target -> isLocationPermanent()
                                                .test(game, target))
                                        .ifPresent(target -> StandardGameActions
                                                .burnPermanentToAshHeap(
                                                        game,
                                                        target))))
                        .argument(StandardGameActions.anyInPlayLocationTargetArgument(
                                Attributes.TARGET_CARD))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                existsViewMatching(isLocationPermanent())))));

        add(cards, concertTour("100393"));

        add(cards, ActionShard2StubHelpersC.concordance("100395"));

        add(cards, condemnTheSinsOfTheFather("100396"));

        add(cards, ActionShard2StubHelpersC.condemnationBetrayed("100397"));

        add(cards, ActionShard2StubHelpersC.condemnationDoomed("100398"));

        add(cards, ActionShard2StubHelpersC.condemnationLanguid("100399"));
    }

    /**
     * Registers part 2 of ActionCardsCtoD (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, ActionShard2StubHelpersC.condemnationMute("100400"));

        add(cards, consecrationRites("100413"));

        add(cards, ActionShard2StubHelpersC.consignmentToDuat("100415"));

        add(cards, CardBuilder.create("100416")
                .name("Constant Revolution")
                .type("Action")
                .sect(Sect.ANARCH)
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
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create("100416:unlock_counter")
                        .name("Constant Revolution: Add 1 Counter")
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
                                && !CombatModifier.isPermanentSuppressed(game, provider)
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
                .providedGameAction(GameActionDefinitionBuilder.create("100416:resolve_unlock")
                        .name("Constant Revolution: Burn Random Hand Cards / Burn Pool")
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
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView activePlayer
                                && !activePlayer.isOusted()
                                && !activePlayer.id().equals(provider.controllerId())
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
                                    return Math.min(counters,
                                            activePlayer.hand().size());
                                })
                                .split(
                                        av -> av.provider()
                                                .map(c -> c.optionalInteger(
                                                        Attributes.COUNTERS,
                                                        0))
                                                .orElse(0),
                                        "pool",
                                        "cards")
                                .unit("random hand cards to burn")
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
                                    int chosenCards = actionView.optionalInteger(
                                            Attributes.AMOUNT, 0);
                                    var hand = new ArrayList<>(activePlayer.hand());
                                    int actualCards = Math.min(
                                            Math.max(0, chosenCards),
                                            Math.min(counters,
                                                    hand.size()));
                                    for (int i = 0; i < actualCards; i++) {
                                        int idx = ThreadLocalRandom.current()
                                                .nextInt(hand.size());
                                        View chosen = hand.remove(idx);
                                        chosen.moveTo(Region.ASH_HEAP);
                                    }
                                    int poolToBurn = counters - actualCards;
                                    if (poolToBurn > 0) {
                                        StandardGameActions.payPool(game,
                                                activePlayer,
                                                poolToBurn);
                                    }
                                    activePlayer.reconcile();
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create("100416:burn")
                        .name("Constant Revolution: Burn")
                        .action(ActionDefinition.builder("100416:burn")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.payPool(game, action.actingPlayer(), 1);
                                    action.sourceCard()
                                            .filter(View::isInPlay)
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                }))
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            av.set(Attributes.TARGET_CARD, src.id());
                            if (src.controllerId() != null) {
                                av.set(Attributes.TARGET_PLAYER, src.controllerId());
                            }
                        }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && subject != null
                                && isReadyAndUnlocked().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject)
                                && canPayPool(1).test(game, subject))));

        add(cards, consumeTheDead("100417"));

        add(cards, ActionShard2StubHelpersC.contagion("100418"));

        add(cards, corruption("100430"));

        add(cards, ActionShard2StubHelpersC.covenantOfBlood("100436"));

        add(cards, ActionShard2StubHelpersC.createGargoyle("100440"));

        add(cards, ActionShard2StubHelpersC.creationRites("100441"));

        add(cards, CardBuilder.create("102213")
                .name("Creeping Sabotage")
                .type("Action")
                .clan("Nosferatu")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .variableBloodCost((game, action) -> StandardGameActions
                                        .countControlledInPlayCopies(
                                                game,
                                                action.actingPlayerId(),
                                                "102213"))
                                .resolveAction(StandardGameActions::putPlayedActionCardInPlay))
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && subject != null
                                        && canPayBlood(StandardGameActions
                                        .countControlledInPlayCopies(
                                                game,
                                                subject.controllerId(),
                                                "102213"))
                                        .test(game, subject))))
                .providedGameAction(GameActionDefinitionBuilder.create("102213:unlock_burn")
                        .name("Creeping Sabotage: Prey Burns 1 Pool")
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
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView ctrl
                                && !ctrl.isOusted()
                                && ctrl.id().equals(provider.controllerId())
                                && ctrl.prey() != null
                                && !ctrl.prey().isOusted())
                        .evaluate((game, actionView) -> actionView.provider()
                                .ifPresent(card -> {
                                    card.markUsedThisTurn();
                                    PlayerView prey = actionView.controller()
                                            .as(PlayerView.class).prey();
                                    if (prey != null && !prey.isOusted()) {
                                        StandardGameActions.payPool(game, prey,
                                                1);
                                    }
                                    game.reconcile();
                                })))
                .providedGameAction(StandardGameActions.burnInPlayCardAction("102213")));

        add(cards, crypticMission("100477"));

        add(cards, cullTheHerd("100479"));

        add(cards, ActionShard2StubHelpersD.daemonicPossession("100486"));

        add(cards, CardBuilder.create("102314")
                .name("Dance of the Dead")
                .type("Action")
                .path("Death and the Soul")
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .ifPresent(card -> {
                                            PlayerView player = action.actingPlayer();
                                            card.set(Attributes.CONTROLLER,
                                                    player.id());
                                            card.set(Attributes.COUNTERS,
                                                    4);
                                            card.moveTo(Region.IN_PLAY);
                                            player.attachView(
                                                    card);
                                            game.checkContest(
                                                    card);
                                            player.reconcile();
                                        })))
                        .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102314:maneuver")
                        .name("Dance of the Dead: Burn 1 Counter for 1 Maneuver")
                        .combat(net.vekn.vtes.effects.combat.CombatEffectDefinition
                                .builder("102314:maneuver_eff")
                                .duration(net.vekn.vtes.enums.CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .usableSteps(net.vekn.vtes.enums.CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(net.vekn.vtes.effects.combat.ManeuverGrant
                                        .builder("maneuver")
                                        .direction(net.vekn.vtes.enums.CombatRangeDirection.EITHER)
                                        .usage(net.vekn.vtes.enums.CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(isMinion())
                        .usable((game, subject) -> game != null && subject != null
                                && subject.optionalCard()
                                .map(c -> c.isAlly()
                                        && StandardGameActions
                                        .isWraithOrZombieCard(
                                                c))
                                .orElse(false)
                                && game.view().currentCombat()
                                .filter(c -> c.step() == net.vekn.vtes.enums.CombatStep.DETERMINE_RANGE
                                        && c.isCombatant(
                                        subject.id()))
                                .isPresent())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.controllerId()
                                .equals(subject.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                && !provider.isUsedInCombat("102314"))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedInCombat("102314");
                            int remaining = card.optionalInteger(Attributes.COUNTERS, 0)
                                    - 1;
                            if (remaining <= 0) {
                                card.set(Attributes.COUNTERS, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.COUNTERS, remaining);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create("102314:press")
                        .name("Dance of the Dead: Burn 1 Counter for 1 Press")
                        .combat(net.vekn.vtes.effects.combat.CombatEffectDefinition
                                .builder("102314:press_eff")
                                .duration(net.vekn.vtes.enums.CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .usableSteps(net.vekn.vtes.enums.CombatStep.PRESS)
                                .pressGrant(net.vekn.vtes.effects.combat.PressGrant
                                        .builder("press")
                                        .direction(net.vekn.vtes.enums.PressDirection.EITHER)
                                        .usage(net.vekn.vtes.enums.CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(isMinion())
                        .usable((game, subject) -> game != null && subject != null
                                && subject.optionalCard()
                                .map(c -> c.isAlly()
                                        && StandardGameActions
                                        .isWraithOrZombieCard(
                                                c))
                                .orElse(false)
                                && game.view().currentCombat()
                                .filter(c -> c.step() == net.vekn.vtes.enums.CombatStep.PRESS
                                        && c.isCombatant(
                                        subject.id()))
                                .isPresent())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.controllerId()
                                .equals(subject.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                && !provider.isUsedInCombat("102314"))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedInCombat("102314");
                            int remaining = card.optionalInteger(Attributes.COUNTERS, 0)
                                    - 1;
                            if (remaining <= 0) {
                                card.set(Attributes.COUNTERS, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.COUNTERS, remaining);
                            }
                        }))));

        add(cards, ActionCardHelpers.gainPoolAction(
                "100494", "Dark Mirror of the Mind", null,
                allOf(isVampire(), hasMinCapacity(8)), 2));

        add(cards, ActionShard2StubHelpersD.deathPact("100509"));

        add(cards, ActionShard2StubHelpersD.decompose("100512"));

        add(cards, deepCoverAgent("100514"));

        add(cards, CardBuilder.create("100515")
                .name("Deep Song")
                .type("Action")
                .frenzy()
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction((game, action) -> resolveBleedAction(
                                        game, action)))
                        .assignable(vampireWith("ani"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveDeepSongSuperiorAction))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(allOf(
                                isVampire(), isReady(), canBeAffectedByFrenzy())))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(isReadyAndUnlocked())));

        add(cards, defenderOfTheHaven("100517"));

        add(cards, ActionShard2StubHelpersD.derange("100527"));

        add(cards, ActionShard2StubHelpersD.descentIntoDarkness("100528"));

        add(cards, despiral("100530"));

        add(cards, destructiveSecrets("100531"));

        add(cards, discipleOfLazarus("100552"));

        add(cards, dismembermentOfOsiris("100556"));

        add(cards, ActionShard2StubHelpersD.distantFriend("100559"));

        add(cards, distraction("100560"));

        add(cards, diveBomb("100561"));

        add(cards, ActionShard2StubHelpersD.diveIntoMadness("100562"));

        add(cards, ActionShard2StubHelpersD.divineSign("100566"));

        add(cards, CardBuilder.create("100573")
                .name("Dominate Kine")
                .type("Action")
                .disciplines("dom")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    resolveBleedAction(game, action);
                                }))
                        .assignable(vampireWith("dom"))
                        .usable(readyWithBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction(ActionCardsCtoD::resolveDominateKineStealLocation))
                        .argument(StandardGameActions.stealLocationTargetArgument())
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(
                                readyWithBlood(2),
                                (game, subject) -> game != null && subject != null
                                        && existsViewMatching(allOf(
                                        isLocationPermanent(),
                                        (g, v) -> !subject
                                                .controllerId()
                                                .equals(v.controllerId())))
                                        .test(game, subject))))
                .providedGameAction(dominateKineChooseBearerPrompt("100573")));

        add(cards, draba("100578"));

        add(cards, dreamWorld("100587"));
    }

    /**
     * Registers part 3 of ActionCardsCtoD (2 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, ActionShard2StubHelpersD.drinkTheBloodOfAhriman("100589"));

        add(cards, ActionShard2StubHelpersD.dualForm("100592"));
    }

    private static int allyCost(View ally) {
        return ally.optionalCard()
                .map(c -> Math.max(0, CardCostCalculator.parsePrintedCost(c, Card.POOL_COST)
                        + CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)))
                .orElse(0);
    }

    private static int allyOrRetainerCost(View view) {
        return view.optionalCard()
                .map(c -> {
                    String rawPool = c.get(Card.POOL_COST);
                    String rawBlood = c.get(Card.BLOOD_COST);
                    int pool = rawPool != null && !rawPool.isBlank() ? Conversions.toInteger(rawPool) : 0;
                    int blood = rawBlood != null && !rawBlood.isBlank() ? Conversions.toInteger(rawBlood) : 0;
                    return Math.max(pool, blood);
                })
                .orElse(0);
    }

    private static GameActionDefinitionBuilder burnAttachedSelfAction(String cardId, String cardName, int stealth) {
        return GameActionDefinitionBuilder.create(cardId + ":burn_self")
                .name(cardName + ": Burn Card")
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            actor.attachedViews().stream()
                                    .filter(a -> a.isInPlay() && !a.isContested()
                                            && cardId.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .findFirst()
                                    .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c));
                        }))
                .assignable(isVampire())
                .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject));
    }

    /**
     * Builds {@code Carrion Coffin} ({@code 100300}): {@code [pro]} attach to acting vampire
     * (burn 1 blood at end of any turn to unlock; any vampire can burn as D action);
     * {@code [PRO]} as above at +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder carrionCoffin(String id) {
        return ActionCardHelpers.actionCard(id, "Carrion Coffin", "pro", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    ActionCardHelpers.attachActionCardToView(game, action, a, card -> {
                                    });
                                }))
                        .assignable(vampireWith("pro"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View a = action.actingMinion();
                                    ActionCardHelpers.attachActionCardToView(game, action, a, card -> {
                                    });
                                }))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Carrion Coffin: Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.DISCARD),
                                inWindow(GameWindow.DISCARD_PHASE),
                                isReady(),
                                isLocked(),
                                canPayBlood(1),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .evaluate((game, av) -> av.subject().ifPresent(s -> {
                            StandardGameActions.payBlood(s, 1);
                            s.set(Attributes.LOCKED, false);
                        })))
                .providedGameAction(ActionCardHelpers.burnCardByVampireAsDirectedAction(id, "Carrion Coffin"));
    }

    /**
     * Builds {@code Cat Burglary} ({@code 100305}): +1 stealth; {@code [cel]} D bleed (excess
     * above 1 ignored); {@code [CEL]} D bleed any Methuselah (excess above 1 ignored).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder catBurglary(String id) {
        return ActionCardHelpers.actionCard(id, "Cat Burglary", "cel", null, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.capBleedAmount(action, 1);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(vampireWith("cel"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.capBleedAmount(action, 1);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .argument(ActionCardHelpers.otherActivePlayerArgument())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Celestial Harmony} ({@code 100313}): +1 stealth; {@code [aus]} D choose a
     * Methuselah to reveal all but one card in hand; {@code [AUS]} all Methuselahs reveal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder celestialHarmony(String id) {
        return ActionCardHelpers.actionCard(id, "Celestial Harmony", "aus", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .map(pid -> game.view().player(pid))
                                        .filter(tp -> !tp.isOusted())
                                        .ifPresent(tp -> {
                                            int shown = revealAllButOneHandCard(tp, action.actingPlayerId());
                                            action.set(Attributes.OPTION,
                                                    "revealed:" + tp.id() + ":" + shown);
                                        })))
                        .assignable(vampireWith("aus"))
                        .usable(isReadyAndUnlocked())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .map(View::id)
                                        .toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    int total = 0;
                                    for (PlayerView pv : game.view().players()) {
                                        if (!pv.isOusted()) {
                                            total += revealAllButOneHandCard(pv, action.actingPlayerId());
                                        }
                                    }
                                    action.set(Attributes.OPTION, "revealedAll:" + total);
                                }))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(isReadyAndUnlocked()));
    }

    private static int revealAllButOneHandCard(PlayerView targetPlayer, UUID viewerPlayerId) {
        List<CardView> hand = targetPlayer.hand();
        int count = Math.max(0, hand.size() - 1);
        for (int i = 0; i < count; i++) {
            if (!targetPlayer.id().equals(viewerPlayerId)) {
                hand.get(i).set(Attributes.PRIVATE_PEEK_VIEWER, viewerPlayerId);
            }
        }
        return count;
    }

    /**
     * Builds {@code Chair of Hades} ({@code 100318}): +1 stealth; {@code [nec]} D remove a mortal
     * or ghoul (ally or retainer) from the game; {@code [NEC]} D remove a non-wraith ally or
     * retainer or vampire with capacity 2 or less from the game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder chairOfHades(String id) {
        return ActionCardHelpers.actionCard(id, "Chair of Hades", "nec", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> removeTargetFromGame(game, action)))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !chairOfHadesTargets(game, false).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> chairOfHadesTargets(av.game(), false).stream()
                                        .map(View::id).toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> removeTargetFromGame(game, action)))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !chairOfHadesTargets(game, true).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR, Region.IN_PLAY)
                                .candidates(av -> chairOfHadesTargets(av.game(), true).stream()
                                        .map(View::id).toList())
                                .build()));
    }

    private static List<View> chairOfHadesTargets(Game game, boolean superior) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> {
                    boolean wraith = v.optionalCard().map(c -> c.hasSubtype(CardSubtypes.WRAITH)).orElse(false);
                    boolean mortalOrGhoul = v.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)
                            || v.optionalCard()
                            .map(c -> c.hasSubtype(CardSubtypes.MORTAL) || c.hasSubtype(CardSubtypes.GHOUL))
                            .orElse(false);
                    if (isAlly().test(game, v)) {
                        return superior ? !wraith : mortalOrGhoul;
                    }
                    boolean retainer = v.optionalCard()
                            .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(CardTypes.RETAINER))
                            .orElse(false);
                    if (retainer) {
                        return superior ? !wraith : mortalOrGhoul;
                    }
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return superior
                            && (r == Region.READY || r == Region.TORPOR)
                            && isVampire().test(game, v)
                            && ActionCardHelpers.capacityOf_Wave20(v) <= 2;
                })
                .toList();
    }

    /**
     * Builds {@code Cheat the Fates} ({@code 100336}): 3 blood; {@code [pre]} D bleed +2;
     * {@code [tem]} D bleed (non-Temporis minions cannot block); {@code [TEM]} as {@code [tem]}
     * and unlock this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cheatTheFates(String id) {
        return ActionCardHelpers.actionCard(id, "Cheat the Fates", "tem pre", null, 3, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("pre"))
                        .usable(readyWithBlood(3)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed((game, actionView) -> {
                                    if (actionView != null) {
                                        actionView.set(Attributes.CHEAT_THE_FATES_TEM_MODE, true);
                                    }
                                    return true;
                                })
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("tem"))
                        .usable(readyWithBlood(3)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .directed((game, actionView) -> {
                                    if (actionView != null) {
                                        actionView.set(Attributes.CHEAT_THE_FATES_TEM_MODE, true);
                                    }
                                    return true;
                                })
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveBleedAction(game, action);
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(readyWithBlood(3)));
    }

    /**
     * Builds {@code Chronicle of the Lost Tribe} ({@code 100346}): +1 stealth, unique, requires
     * ready Black Hand vampire; put in play (+1 hand size); any vampire with capacity > 4 may steal
     * this card for their controller as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder chronicleOfTheLostTribe(String id) {
        return CardBuilder.create(id)
                .name("Chronicle of the Lost Tribe")
                .type(CardTypes.ACTION)
                .blackHand()
                .unique()
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(MinionActionResolvers::putPlayedActionCardInPlay))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Chronicle of the Lost Tribe: Steal")
                        .action(ActionDefinition.builder(id + ":steal")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    ActionCardHelpers.findActionSource(game, action)
                                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                                            .ifPresent(card -> MinionActionResolvers.transferPermanentControl(game, card, ctrl));
                                }))
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            av.set(Attributes.TARGET_CARD, src.id());
                            if (src.controllerId() != null) {
                                av.set(Attributes.TARGET_PLAYER, src.controllerId());
                            }
                        }))
                        .assignable(allOf(isVampire(), (game, s) -> LibraryCardSupport.capacityOf(s) > 4))
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isAnyContested()
                                && subject != null && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    /**
     * Builds {@code Clan Impersonation} ({@code 100353}): 2 blood, +1 stealth; choose a clan and
     * attach to acting vampire (considered that clan instead of original); bearer can burn as an
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder clanImpersonation(String id) {
        return ActionCardHelpers.actionCard(id, "Clan Impersonation", null, null, 2, false, false)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CLAN;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || provider.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(host.game(), provider)
                                || !Optional.of(host.id()).equals(provider.attachedToId())) {
                            return current;
                        }
                        View winning = host.attachedViews().stream()
                                .filter(a -> a.isInPlay()
                                        && !a.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(host.game(), a)
                                        && (id.equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                        || "100527".equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                        || "101625".equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                        && a.optionalString(Attributes.CLAN).isPresent())
                                .max(Comparator.comparingInt(a -> a.optionalInteger("clanOverrideSeq", 0)))
                                .orElse(null);
                        if (winning == null || !provider.id().equals(winning.id())) {
                            return current;
                        }
                        String override = winning.optionalString(Attributes.CLAN)
                                .map(raw -> Clan.fromName(raw).map(Clan::displayName).orElse(raw))
                                .orElse(null);
                        return override != null
                                ? current.alter(override, "Clan Impersonation (" + override + ")")
                                : current;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    String clan = action.optionalString(Attributes.CLAN)
                                            .map(raw -> Clan.fromName(raw).map(Clan::displayName).orElse(raw))
                                            .orElse(null);
                                    int seq = game.view().optionalInteger("clanOverrideCounter", 0) + 1;
                                    game.view().set("clanOverrideCounter", seq);
                                    action.sourceCard().ifPresent(card -> {
                                        if (clan != null) {
                                            card.set(Attributes.CLAN, clan);
                                        }
                                        card.set("clanOverrideSeq", seq);
                                    });
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                }))
                        .argument(PoliticalReferendumActions.clanArgument(Attributes.CLAN))
                        .assignable(isVampire())
                        .usable(readyWithBlood(2)))
                .providedGameAction(burnAttachedSelfAction(id, "Clan Impersonation", 0));
    }

    /**
     * Builds {@code Cleansing Ritual} ({@code 100357}): 1 blood, +1 stealth; {@code [dom]} add 1
     * blood to a vampire you control; {@code [obe]} burn a card on an ally or younger vampire in
     * your ready region; {@code [OBE]} as {@code [obe]} and unlock target minion during next
     * discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cleansingRitual(String id) {
        BiPredicate<View, View> ownControlledVamp = (actor, v) -> isVampire().test(actor.game(), v)
                && !v.isAnyContested()
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                && actor.controllerId().equals(v.controllerId());
        BiPredicate<View, View> cardOnOwnAllyOrYounger = (actor, card) -> card.isInPlay()
                && !card.isAnyContested()
                && card.attachedToId()
                .flatMap(hid -> LibraryCardSupport.findView_ActionWave14(actor.game(), hid))
                .filter(host -> isReady().test(actor.game(), host)
                        && !host.isAnyContested()
                        && actor.controllerId().equals(host.controllerId())
                        && (isAlly().test(actor.game(), host)
                        || (isVampire().test(actor.game(), host)
                        && LibraryCardSupport.capacityOf(host) < LibraryCardSupport.capacityOf(actor))))
                .isPresent();
        return ActionCardHelpers.actionCard(id, "Cleansing Ritual", "obe dom", null, 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested())
                                        .ifPresent(v -> StandardGameActions.gainBloodCapped(v, 1))))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(ownControlledVamp))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(ownControlledVamp))))
                .gameAction(cleansingRitualObeAction(cardOnOwnAllyOrYounger, false))
                .gameAction(cleansingRitualObeAction(cardOnOwnAllyOrYounger, true));
    }

    private static GameActionDefinitionBuilder cleansingRitualObeAction(
            BiPredicate<View, View> targetFilter, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                .ifPresent(card -> {
                                    Optional<View> host = card.attachedToId().flatMap(hid -> LibraryCardSupport.findView_ActionWave14(game, hid));
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    if (superior) {
                                        host.ifPresent(h -> h.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true));
                                    }
                                })))
                .argument(ActionCardHelpers.actorScopedCardArgument_ActionWave14(targetFilter))
                .assignable(superior ? vampireWithSuperior("obe") : vampireWith("obe"))
                .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(targetFilter)));
    }

    /**
     * Builds {@code Clotho's Gift} ({@code 100365}): 1 blood, +1 stealth; {@code [obf]} draw 1
     * card from crypt; {@code [tem]} add 2 blood to younger uncontrolled vampire; {@code [TEM]}
     * attach locked to acting vampire (during minion phase, lock this card and burn 1 blood to
     * unlock bearer).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder clothosGift(String id) {
        return ActionCardHelpers.actionCard(id, "Clotho's Gift", "tem obf", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (!ctrl.crypt().isEmpty()) {
                                        CardView drawn = ctrl.crypt().getFirst();
                                        int nextUncIdx = ctrl.uncontrolled().size();
                                        drawn.set(Attributes.INDEX, nextUncIdx);
                                        drawn.moveTo(Region.UNCONTROLLED);
                                        ctrl.reconcile();
                                    }
                                }))
                        .assignable(vampireWith("obf"))
                        // [LSJ 20060620]: Can be played even when crypt is empty (draw as much as you can).
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .filter(unc -> unc.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                        .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                unc.optionalInteger(Attributes.BLOOD, 0) + 2))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> youngerUncontrolledIds(av.game(), av.subject().orElse(null), null))
                                .build())
                        .assignable(vampireWith("tem"))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> !youngerUncontrolledIds(game, s, null).isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.sourceCard().ifPresent(card -> card.set(Attributes.LOCKED, true));
                                }))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Clotho's Gift: Lock & Burn 1 Blood to Unlock")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> ActionCardHelpers.isAttachedReadyBearer(game, provider, subject)
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && game.view().phase() == Phase.MINION
                                && game.view().currentWindow() == GameWindow.MINION_PHASE_ACTION
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject.optionalBoolean(Attributes.LOCKED, false)
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true));
                            av.subject().ifPresent(bearer -> {
                                StandardGameActions.payBlood(bearer, 1);
                                bearer.set(Attributes.LOCKED, false);
                            });
                        }));
    }

    /**
     * Builds {@code Command the Legion} ({@code 100384}): X blood; {@code [dom]} lock X-1 allies
     * or younger vampires; {@code [DOM]} up to one target may be same age or older.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder commandTheLegion(String id) {
        return CardBuilder.create(id)
                .name("Command the Legion")
                .type(CardTypes.ACTION)
                .disciplines("dom")
                .bloodCost("X")
                .gameAction(commandTheLegionAction(false))
                .gameAction(commandTheLegionAction(true));
    }

    private static GameActionDefinitionBuilder commandTheLegionAction(boolean superior) {
        BiPredicate<View, View> candidateFilter = (actor, v) -> isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && !v.id().equals(actor.id())
                && (isAlly().test(actor.game(), v)
                || (isVampire().test(actor.game(), v)
                && (superior || ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor))));
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(false)
                        .variableBloodCost((game, action) -> ActionCardHelpers
                                .parseUuidCsv(action.optionalString(Attributes.TARGET_MINIONS).orElse(""))
                                .size() + 1)
                        .resolveAction((game, action) -> {
                            List<UUID> targets = ActionCardHelpers.parseUuidCsv(
                                    action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                            for (UUID tid : targets) {
                                ActionCardHelpers.findView(game, tid)
                                        .filter(t -> isReady().test(game, t) && !t.isAnyContested())
                                        .ifPresent(t -> t.set(Attributes.LOCKED, true));
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 10)
                        .maxSelections(av -> av.subject()
                                .map(s -> Math.max(1, s.optionalInteger(Attributes.BLOOD, 0) - 1))
                                .orElse(1))
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> candidateFilter.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .validator((av, chosen) -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null || chosen.size() + 1 > actor.optionalInteger(Attributes.BLOOD, 0)) {
                                return false;
                            }
                            if (!superior) {
                                return true;
                            }
                            long olderCount = chosen.stream()
                                    .map(tid -> ActionCardHelpers.findView(av.game(), tid).orElse(null))
                                    .filter(Objects::nonNull)
                                    .filter(v -> isVampire().test(av.game(), v)
                                            && ActionCardHelpers.capacityOf(v) >= ActionCardHelpers.capacityOf(actor))
                                    .count();
                            return olderCount <= 1;
                        })
                        .build())
                .assignable(superior ? vampireWithSuperior("dom") : vampireWith("dom"))
                .usable(allOf(readyWithBlood(2), ActionCardHelpers.existsActorScopedView_Wave16(candidateFilter)));
    }

    /**
     * Builds {@code Concert Tour} ({@code 100393}): Daughter of Cacophony, 1 blood, burn option,
     * +1 stealth action; attach to acting vampire; during your unlock phase, burn this card to
     * gain enough blood to reach full capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder concertTour(String id) {
        return ActionCardHelpers.actionCard(id, "Concert Tour", null, "Daughter of Cacophony", 1, 0, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(vampireOfClan(Clan.DAUGHTER_OF_CACOPHONY))
                        .usable(readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_fill")
                        .name("Concert Tour: Burn to Fill to Capacity")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> {
                                    src.attachedToId()
                                            .flatMap(bid -> LibraryCardSupport.findView_ActionWave14(game, bid))
                                            .filter(bearer -> bearer.isInPlay() && !bearer.isAnyContested())
                                            .ifPresent(bearer -> {
                                                int cap = LibraryCardSupport.capacityOf(bearer);
                                                if (cap > bearer.optionalInteger(Attributes.BLOOD, 0)) {
                                                    bearer.set(Attributes.BLOOD, cap);
                                                }
                                            });
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                })));
    }

    private static List<View> matchingCondemnSinsTargets(Game game, View actor, Clan chosenClan) {
        if (game == null || actor == null || chosenClan == null) {
            return List.of();
        }
        int actorCap = LibraryCardSupport.capacityOf(actor);
        return game.views()
                .filter(v -> !v.isAnyContested()
                        && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && isVampire().test(game, v)
                        && hasClan(chosenClan).test(game, v)
                        && LibraryCardSupport.capacityOf(v) < actorCap)
                .toList();
    }

    private static GameActionDefinitionBuilder condemnSinsAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed((game, actionView) -> {
                            if (game == null || actionView == null) {
                                return true;
                            }
                            // [RTR 20081119] [ANK 20180917]: Directed at all Methuselahs controlling a chosen target.
                            Clan chosenClan = actionView.optionalString(Attributes.CLAN)
                                    .flatMap(Clan::fromName)
                                    .orElse(null);
                            Set<String> targetControllers = new LinkedHashSet<>();
                            for (View v : matchingCondemnSinsTargets(game, actionView.actingMinion(), chosenClan)) {
                                v.optionalId(Attributes.CONTROLLER).ifPresent(cid -> targetControllers.add(cid.toString()));
                            }
                            if (!targetControllers.isEmpty()) {
                                actionView.set(Attributes.TARGET_PLAYERS, String.join(",", targetControllers));
                            } else {
                                // Directed at 0 other Methuselahs -> self-targeted / undirected blocking order.
                                actionView.set(Attributes.TARGET_PLAYERS, actionView.actingPlayerId().toString());
                            }
                            return true;
                        })
                        .resolveAction((game, action) -> {
                            Clan chosenClan = action.optionalString(Attributes.CLAN)
                                    .flatMap(Clan::fromName)
                                    .orElse(null);
                            for (View v : matchingCondemnSinsTargets(game, action.actingMinion(), chosenClan)) {
                                v.set(Attributes.LOCKED, true);
                                if (superior && v.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                    StandardGameActions.payBlood(v, 1);
                                }
                            }
                        }))
                .argument(PoliticalReferendumActions.clanArgument(Attributes.CLAN))
                .assignable(superior ? vampireWithSuperior("qui") : vampireWith("qui"))
                .usable(readyWithBlood(1));
    }

    /**
     * Builds {@code Condemn the Sins of the Father} ({@code 100396}): 1 blood, +1 stealth;
     * {@code [qui]} D choose a clan, lock all younger vampires of that clan; {@code [QUI]} as
     * above and each burns 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder condemnTheSinsOfTheFather(String id) {
        return ActionCardHelpers.actionCard(id, "Condemn the Sins of the Father", "qui", null, 1, 0, false)
                .gameAction(condemnSinsAction(false))
                .gameAction(condemnSinsAction(true));
    }

    /**
     * Builds {@code Consecration Rites} ({@code 100413}): +1 stealth, Sabbat titled; attach to a
     * controlled location; burn this card to cause an action directed at that location to fail.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder consecrationRites(String id) {
        return ActionCardHelpers.actionCard(id, "Consecration Rites", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                                        .ifPresent(loc -> ActionCardHelpers.attachActionCardToView(game, action, loc, card -> {
                                        }))))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !controlledLocations(game, s.controllerId()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> controlledLocations(av.game(), av.controllerId()).stream()
                                        .map(View::id).toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_action")
                        .name("Consecration Rites: Burn to Fail Action Targeting Location")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    action.failFromEffect();
                                }))
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !Objects.equals(provider.controllerId(), subject.id())) {
                                return false;
                            }
                            UUID locId = provider.attachedToId().orElse(null);
                            return locId != null && game.view().currentAction()
                                    // [ANK 20260316] [LSJ 20041022]: Cannot be used during BLOCK_ATTEMPT or after ACTION_BLOCKED.
                                    .filter(a -> a.isDirected()
                                            && (a.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                            || a.state() == ActionState.MODIFY_ACTION
                                            || a.state() == ActionState.SELECT_BLOCKERS
                                            || a.state() == ActionState.BLOCKS_DECLINED))
                                    .map(a -> locId.equals(a.optionalId(Attributes.TARGET_CARD)
                                            .or(() -> a.optionalId(Attributes.TARGET))
                                            .orElse(null)))
                                    .orElse(false);
                        }));
    }

    /**
     * Builds {@code Consume the Dead} ({@code 100417}): Nagaraja, Burn Option; {@code [ACTION]} +1
     * stealth directed action to enter combat with a wraith ally or burn a wraith retainer;
     * {@code [REACTION]} usable during combat by a ready (even locked) Nagaraja when a minion is
     * being burned (not by diablerie) — removes that minion from the game instead and this Nagaraja
     * gains 1 blood (vampire) or X+1 blood (ally of cost X).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder consumeTheDead(String id) {
        BiPredicate<View, View> isWraithTargetForActor = (actor, v) -> v != null
                && actor != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isWraithView(v)
                && ((isAlly().test(actor.game(), v)
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !actor.controllerId().equals(v.controllerId()))
                || isRetainerCard(v));

        return CardBuilder.create(id)
                .name("Consume the Dead")
                .type("Action / Reaction")
                .clan("Nagaraja")
                .burnOption()
                .implemented(true)
                .gameAction(GameActionDefinitionBuilder.create(id + ":action")
                        .name("Consume the Dead (Enter Combat with Wraith Ally / Burn Wraith Retainer)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                            .orElse(null);
                                    if (actor == null || target == null || !target.isInPlay() || target.isAnyContested()) {
                                        return;
                                    }
                                    if (isAlly().test(game, target)) {
                                        if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                            CombatView.createFromAction(game, action, actor.id(), target.id(), false);
                                        }
                                    } else {
                                        StandardGameActions.burnPermanentToAshHeap(game, target);
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isWraithTargetForActor.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(allOf(isVampire(), hasClan(Clan.NAGARAJA)))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && game.views().anyMatch(v -> isWraithTargetForActor.test(subject, v)))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":reaction")
                        .name("Consume the Dead (Remove Burned Minion from Game, Gain Blood)")
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().view().currentCombat()
                                        .map(c -> List.of(c.actingMinionId(), c.defendingMinionId()).stream()
                                                .filter(mid -> isCombatBurnableForConsumeTheDead(c, mid))
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(allOf(isVampire(), hasClan(Clan.NAGARAJA)))
                        .usable(allOf(isReady(),
                                (BiPredicate<Game, View>) (game, subject) -> game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.DAMAGE_RESOLUTION
                                                || c.step() == CombatStep.END_OF_ROUND
                                                || c.step() == CombatStep.END_OF_COMBAT)
                                        .map(c -> isCombatBurnableForConsumeTheDead(c, c.actingMinionId())
                                                || isCombatBurnableForConsumeTheDead(c, c.defendingMinionId()))
                                        .orElse(false)))
                        .evaluate((game, av) -> {
                            CombatView combat = game.view().mandatoryCurrentCombat();
                            View reactor = av.subject().orElse(null);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                                    .orElse(null);
                            if (combat == null || reactor == null || target == null) {
                                return;
                            }
                            combat.removePendingRegionChange(target.id());
                            combat.recordPendingRegionChange(new PendingRegionChange(
                                    target.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
                            int gain = isVampire().test(game, target)
                                    ? 1
                                    : Math.max(0, allyOrRetainerCost(target)) + 1;
                            StandardGameActions.gainBloodCapped(reactor, gain);
                            av.provider().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
                            String targetName = target.optionalCard().map(Card::name).orElse("minion");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "removed " + targetName + " from game (+" + gain + " blood)");
                        }))
                .providedGameAction(consumeTheDeadNonCombatPrompt(id));
    }

    private static boolean isCombatBurnableForConsumeTheDead(CombatView combat, UUID minionId) {
        return minionId != null
                && combat.isBeingBurned(minionId)
                && !minionId.equals(combat.optionalId(Attributes.PENDING_COMBAT_DIABLERIE_VICTIM).orElse(null))
                && !minionId.equals(combat.optionalId(Attributes.AMARANTH_BLOOD_HUNT_VICTIM).orElse(null));
    }

    private static GameActionDefinitionBuilder consumeTheDeadNonCombatPrompt(String id) {
        return GameActionDefinitionBuilder.create(id + ":burn_prompt")
                .name("Consume the Dead: Remove Burned Minion or Retainer from Game")
                .use()
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose a ready Nagaraja to play Consume the Dead, or PASS")
                        .options(av -> {
                            List<ArgumentPromptSpec.OptionItem> opts = new ArrayList<>();
                            UUID ctrlId = av.controllerId();
                            av.game().views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && !v.isAnyContested()
                                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && isVampire().test(av.game(), v)
                                            && hasClan(Clan.NAGARAJA).test(av.game(), v))
                                    .forEach(nag -> opts.add(new ArgumentPromptSpec.OptionItem(
                                            nag.id().toString(),
                                            nag.optionalCard().map(Card::name).orElse("Nagaraja"))));
                            opts.add(new ArgumentPromptSpec.OptionItem("PASS", "Decline Consume the Dead"));
                            return opts;
                        })
                        .build())
                .evaluate(ActionCardsCtoD::resolveConsumeTheDeadNonCombatPrompt);
    }

    private static void resolveConsumeTheDeadNonCombatPrompt(Game game, GameActionView av) {
        View target = av.subject().orElse(null);
        String choice = av.optionalString(Attributes.OPTION).orElse("PASS").trim();
        PlayerView player = game.view().player(av.controllerId());
        if (target == null || !target.isInPlay()) {
            resumeParentActionAfterConsumePrompt(game, av);
            return;
        }
        if (!"PASS".equalsIgnoreCase(choice) && player != null && !player.isOusted()) {
            UUID nagarajaId = null;
            try {
                nagarajaId = UUID.fromString(choice);
            } catch (IllegalArgumentException ignored) {
                // fall through to decline
            }
            CardView handCard = player.hand().stream()
                    .filter(c -> "100417".equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                    .findFirst()
                    .orElse(null);
            View reactor = nagarajaId != null && game.hasView(nagarajaId) ? game.getView(nagarajaId) : null;
            if (handCard != null && reactor != null
                    && reactor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !reactor.isAnyContested()
                    && player.id().equals(reactor.optionalId(Attributes.CONTROLLER).orElse(null))
                    && hasClan(Clan.NAGARAJA).test(game, reactor)) {
                int gain = isVampire().test(game, target)
                        ? 1
                        : Math.max(0, allyOrRetainerCost(target)) + 1;
                StandardGameActions.gainBloodCapped(reactor, gain);
                GameEventHandler.movePlayedCardToAshHeap(game, handCard);
                target.set("consumeTheDeadDeclinedBy", (String) null);
                target.set("consumeTheDeadBurnMode", (String) null);
                target.burn(Region.REMOVED);
                resumeParentActionAfterConsumePrompt(game, av);
                game.reconcile();
                return;
            }
        }
        String prevDeclined = target.optionalString("consumeTheDeadDeclinedBy").orElse("");
        String nextDeclined = prevDeclined.isBlank()
                ? av.controllerId().toString()
                : prevDeclined + "," + av.controllerId();
        target.set("consumeTheDeadDeclinedBy", nextDeclined);
        String burnMode = target.optionalString("consumeTheDeadBurnMode").orElse("DIRECT");
        if (net.vekn.vtes.effects.standard.ActionModifierReactionHelpers
                .maybeInterceptConsumeTheDead(game, target, burnMode)) {
            return;
        }
        target.set("consumeTheDeadDeclinedBy", (String) null);
        target.set("consumeTheDeadBurnMode", (String) null);
        target.set("consumeTheDeadResuming", true);
        try {
            if ("MINION_REGION".equals(burnMode)) {
                game.queue().pushFirst(Events.changeMinionRegion(
                        target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
            } else if ("BURN_EVENT".equals(burnMode)) {
                game.queue().pushFirst(Events.burnPermanent(target.id(), Region.ASH_HEAP));
            } else {
                StandardGameActions.burnPermanentToAshHeap(game, target);
            }
        } finally {
            if ("DIRECT".equals(burnMode)) {
                target.set("consumeTheDeadResuming", (String) null);
            }
        }
        if (!"DIRECT".equals(burnMode)) {
            // Clear consumeTheDeadResuming once the queued event pops; handleBurnPermanent/handleChangeMinionRegion
            // checks consumeTheDeadResuming before moving target out of play, and transient attributes reset on burn.
            game.queue().push(Events.checkGameState());
        }
        resumeParentActionAfterConsumePrompt(game, av);
    }

    private static void resumeParentActionAfterConsumePrompt(Game game, GameActionView av) {
        av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(id -> game.getView(id, ActionView.class))
                .filter(act -> act.state() == ActionState.RESOLVING)
                .ifPresent(act -> game.queue().push(Events.resolveAction(act.id())));
    }

    private static List<View> controlledLocations(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && isLocationPermanent().test(game, v))
                .toList();
    }

    /**
     * Builds {@code Corruption} ({@code 100430}): +1 stealth, Ministry; D put 1 corruption
     * counter on a minion controlled by prey; if counters &gt;= capacity/cost, burn counters and
     * steal the minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder corruption(String id) {
        return ActionCardHelpers.actionCard(id, "Corruption", null, "Ministry", 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .filter(target -> target.isInPlay() && !target.isAnyContested())
                                            .ifPresent(target -> {
                                                UUID actorCtrlId = action.actingPlayerId();
                                                MinionActionResolvers.addCorruptionCounter(target, actorCtrlId, 1);
                                                int now = MinionActionResolvers.corruptionCounters(target, actorCtrlId);
                                                int threshold = isVampire().test(game, target)
                                                        ? ActionCardHelpers.capacityOf_Wave20(target)
                                                        : allyCost(target);
                                                if (now >= threshold && !actorCtrlId.equals(target.controllerId())) {
                                                    StandardGameActions.openFollowUpPrompt(
                                                            game,
                                                            StandardGameActions.CAVE_OF_APPLES_STEAL,
                                                            actorCtrlId,
                                                            target.id(),
                                                            action.id());
                                                }
                                            });
                                }))
                        .assignable(vampireOfClan(Clan.MINISTRY))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !preyMinions(game, s.controllerId()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> preyMinions(av.game(), av.controllerId()).stream()
                                        .map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Cryptic Mission} ({@code 100477}): +1 stealth; {@code [tha]} D burn 1 blood on
     * a vampire or inflict 1 unpreventable damage to an ally or retainer; {@code [THA]} as above
     * and acting vampire gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder crypticMission(String id) {
        BiPredicate<Game, View> validTarget = (game, v) -> v.isInPlay() && !v.isAnyContested()
                && ((isVampire().test(game, v)
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR))
                || (isAlly().test(game, v) && isReady().test(game, v))
                || ActionCardHelpers.isRetainer(v));
        return ActionCardHelpers.actionCard(id, "Cryptic Mission", "tha", null, 0, false, false)
                .gameAction(crypticMissionAction(validTarget, false))
                .gameAction(crypticMissionAction(validTarget, true));
    }

    private static GameActionDefinitionBuilder crypticMissionAction(
            BiPredicate<Game, View> validTarget, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            action.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                    .ifPresent(target -> {
                                        if (isVampire().test(game, target)) {
                                            ActionCardHelpers.burnUpToBlood(target, 1);
                                        } else if (ActionCardHelpers.isRetainer(target)) {
                                            ActionCardHelpers.damageRetainer(game, target, 1);
                                        } else {
                                            ActionCardHelpers.inflictDamage(game, target, 1);
                                        }
                                    });
                            if (superior) {
                                StandardGameActions.gainBloodCapped(action.actingMinion(), 1);
                            }
                        }))
                .argument(ActionCardHelpers.inPlayCardArgument_Wave16(validTarget))
                .assignable(superior ? vampireWithSuperior("tha") : vampireWith("tha"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(validTarget)));
    }

    /**
     * Builds {@code Cull the Herd} ({@code 100479}): 1 blood, +1 stealth; D look at another
     * Methuselah's hand, discard all ally and retainer cards from it, and acting vampire gains 1
     * blood per discarded card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cullTheHerd(String id) {
        return ActionCardHelpers.actionCard(id, "Cull the Herd", null, null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                        .map(pid -> game.view().player(pid))
                                        .filter(target -> !target.isOusted())
                                        .ifPresent(target -> {
                                            int discarded = 0;
                                            for (CardView card : List.copyOf(target.hand())) {
                                                boolean allyOrRet = card.optionalCard()
                                                        .map(c -> c.isAlly()
                                                                || (c.get(Card.TYPE) != null
                                                                && c.get(Card.TYPE).contains(CardTypes.RETAINER)))
                                                        .orElse(false);
                                                if (allyOrRet) {
                                                    target.discardCard(card);
                                                    discarded++;
                                                } else {
                                                    card.set(Attributes.PRIVATE_PEEK_VIEWER, action.actingPlayerId());
                                                }
                                            }
                                            target.reconcile();
                                            if (discarded > 0) {
                                                GameEventHandler.enqueueDrawToHandSize(game, target.id());
                                                StandardGameActions.gainBloodCapped(action.actingMinion(), discarded);
                                            }
                                        })))
                        .argument(ActionCardHelpers.otherActivePlayerArgument())
                        .assignable(isVampire())
                        .usable(readyWithBlood(1)));
    }

    /**
     * Builds {@code Deep Cover Agent} ({@code 100514}): +1 stealth, Seraph, Burn Option, Unique;
     * D attach to younger ready vampire (controller keeps control; during unlock peek host's
     * controller's hand; host can burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder deepCoverAgent(String id) {
        return ActionCardHelpers.actionCard(id, "Deep Cover Agent", null, null, 0, 0, true, true)
                .seraph()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .filter(target -> isReady().test(game, target) && !target.isAnyContested())
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.CONTROLLER, action.actingPlayerId())))))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !ActionCardHelpers.youngerReadyVampires(game, s).isEmpty()))
                        .argument(ActionCardHelpers.youngerReadyVampireArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Deep Cover Agent: Look at Controller's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                isActivePlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                (g, s) -> g != null && g.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn()
                                && Objects.equals(provider.controllerId(), subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> {
                            p.markUsedThisTurn();
                            p.attachedToId()
                                    .flatMap(hid -> ActionCardHelpers.findView_Wave20(game, hid))
                                    .ifPresent(host -> {
                                        PlayerView hostCtrl = game.view().player(host.controllerId());
                                        for (CardView hc : hostCtrl.hand()) {
                                            hc.set(Attributes.PRIVATE_PEEK_VIEWER, p.controllerId());
                                        }
                                        p.set(Attributes.OPTION,
                                                "peek:" + hostCtrl.id() + ":" + hostCtrl.hand().size());
                                    });
                        })))
                .providedGameAction(ActionCardHelpers.burnCardByHostVampireAsDirectedAction(id, "Deep Cover Agent"));
    }

    /**
     * Builds {@code Defender of the Haven} ({@code 100517}): Tremere / Tremere antitribu, 1 blood,
     * +1 stealth, max 1 per Gargoyle; attach to a slave Gargoyle with capacity > 4 for {@code +2}
     * intercept against directed actions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder defenderOfTheHaven(String id) {
        BiPredicate<Game, View> bigGargoyle = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && !v.isAnyContested()
                && hasClan(Clan.GARGOYLE).test(game, v)
                && isSlave().test(game, v)
                && ActionCardHelpers.capacityOf(v) > 4
                && notHasAttachedCard(id).test(game, v);
        return CardBuilder.create(id)
                .name("Defender of the Haven")
                .type(CardTypes.ACTION)
                .clan("Tremere / Tremere antitribu")
                .bloodCost(1)
                .attributeEffect(Attributes.INTERCEPT, 2, host -> host != null
                        && host.game().view().currentAction()
                        .filter(ActionView::isDirected)
                        .isPresent())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(garg -> bigGargoyle.test(game, garg))
                                        .ifPresent(garg -> action.sourceCard().ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            garg.attachView(card);
                                            action.actingPlayer().reconcile();
                                            game.reconcile();
                                        }))))
                        .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(bigGargoyle))
                        .assignable(anyOf(vampireOfClan(Clan.TREMERE), vampireOfClan(Clan.TREMERE_ANTITRIBU)))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(bigGargoyle))));
    }

    /**
     * Builds {@code Despiral} ({@code 100530}): Ishtarri, 1 blood, +1 stealth; attach to acting
     * Ishtarri with 1 counter (+X bleed where X = counters); bearer may add a counter as a +1
     * stealth action costing X blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder despiral(String id) {
        return ActionCardHelpers.actionCard(id, "Despiral", null, "Ishtarri", 1, false, false)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || provider.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(host.game(), provider)
                                || !Optional.of(host.id()).equals(provider.attachedToId())) {
                            return current;
                        }
                        int bonus = provider.optionalInteger(Attributes.COUNTERS, 0);
                        if (bonus <= 0) {
                            return current;
                        }
                        int base = ActionCardHelpers.parseInt(current.value(), 0);
                        return current.alter(String.valueOf(base + bonus), "Despiral (+" + bonus + " bleed)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.sourceCard().ifPresent(card -> card.set(Attributes.COUNTERS, 1));
                                }))
                        .assignable(vampireOfClan(Clan.ISHTARRI))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Despiral: Add Counter")
                        .action(ActionDefinition.builder(id + ":add_counter")
                                .baseStealth(1)
                                .directed(false)
                                .variableBloodCost((game, action) -> action.sourceCard()
                                        .map(card -> card.optionalInteger(Attributes.COUNTERS, 0))
                                        .orElse(0))
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(card -> card.isInPlay() && !card.isAnyContested())
                                        .ifPresent(card -> card.set(Attributes.COUNTERS,
                                                card.optionalInteger(Attributes.COUNTERS, 0) + 1))))
                        .assignable(vampireOfClan(Clan.ISHTARRI))
                        .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject)
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && inPhase(Phase.MINION).test(game, subject)
                                && canPayBlood(provider.optionalInteger(Attributes.COUNTERS, 0)).test(game, subject)));
    }

    /**
     * Builds {@code Destructive Secrets} ({@code 100531}): 1 blood, +1 stealth, Nosferatu; D
     * choose any minion — chosen minion cannot block Nosferatu until end of turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder destructiveSecrets(String id) {
        return ActionCardHelpers.actionCard(id, "Destructive Secrets", null, "Nosferatu", 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .filter(target -> target.isInPlay() && !target.isAnyContested())
                                        .ifPresent(target -> {
                                            String existing = target.optionalString(Attributes.CANNOT_BLOCK_CLAN_EOT).orElse("");
                                            if (existing.isBlank()) {
                                                target.set(Attributes.CANNOT_BLOCK_CLAN_EOT, "Nosferatu");
                                            } else if (Arrays.stream(existing.split(","))
                                                    .map(String::trim)
                                                    .noneMatch("Nosferatu"::equalsIgnoreCase)) {
                                                target.set(Attributes.CANNOT_BLOCK_CLAN_EOT, existing + ",Nosferatu");
                                            }
                                        })))
                        .assignable(vampireOfClan(Clan.NOSFERATU))
                        .usable(readyWithBlood(1))
                        .argument(ActionCardHelpers.anyReadyMinionArg()));
    }

    /**
     * Builds {@code Disciple of Lazarus} ({@code 100552}): Harbinger of Skulls, +1 stealth; add 2
     * blood to a younger Harbinger of Skulls in uncontrolled region OR search crypt for a
     * Harbinger of Skulls, reveal them, and move them to uncontrolled region (shuffle afterward).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder discipleOfLazarus(String id) {
        return ActionCardHelpers.actionCard(id, "Disciple of Lazarus", null, "Harbinger of Skulls", 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .filter(unc -> unc.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                        .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                unc.optionalInteger(Attributes.BLOOD, 0) + 2))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> youngerUncontrolledIds(
                                        av.game(), av.subject().orElse(null), "Harbinger of Skulls"))
                                .build())
                        .assignable(vampireOfClan(Clan.HARBINGER_OF_SKULLS))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !youngerUncontrolledIds(game, s, "Harbinger of Skulls").isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    PlayerView ctrl = action.actingPlayer();
                                    List<UUID> matches = ActionCardHelpers.cryptMatchingIds(game, ctrl.id(),
                                            c -> "Harbinger of Skulls".equalsIgnoreCase(c.get(Card.CLAN)));
                                    if (matches.isEmpty()) {
                                        shufflePlayerCrypt(ctrl);
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, id + ":crypt_search", ctrl.id(), ctrl.id(), action.id());
                                }))
                        .assignable(vampireOfClan(Clan.HARBINGER_OF_SKULLS))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":crypt_search")
                        .name("Disciple of Lazarus: Choose Harbinger of Skulls from Crypt")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .candidates(av -> ActionCardHelpers.cryptMatchingIds(av.game(), av.controllerId(),
                                        c -> "Harbinger of Skulls".equalsIgnoreCase(c.get(Card.CLAN))))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.CRYPT
                                            && ctrl.id().equals(c.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .ifPresent(card -> {
                                        game.view().set(Attributes.LAST_REVEALED_CARD, card.id());
                                        card.set(Attributes.INDEX, ctrl.uncontrolled().size());
                                        card.moveTo(Region.UNCONTROLLED);
                                    });
                            shufflePlayerCrypt(ctrl);
                            av.optionalId(Attributes.ACTION)
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .ifPresent(act -> {
                                        act.set(Attributes.FOLLOWUP_DONE, true);
                                        game.queue().push(Events.resolveAction(act.id()));
                                    });
                        }));
    }

    private static void shufflePlayerCrypt(PlayerView player) {
        if (player == null) {
            return;
        }
        player.reconcile();
        List<CardView> crypt = new ArrayList<>(player.crypt());
        Collections.shuffle(crypt);
        for (int i = 0; i < crypt.size(); i++) {
            crypt.get(i).set(Attributes.INDEX, i);
        }
        player.reconcile();
    }

    private static GameActionDefinitionBuilder dismembermentMode(
            boolean burnPool, BiPredicate<Game, View> assignable, BiPredicate<Game, View> titledInTorpor) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                // [ANK 20210124]: Fizzles with no effect if target is no longer a titled vampire in torpor.
                                .filter(victim -> titledInTorpor.test(game, victim) && !victim.isAnyContested())
                                .ifPresent(victim -> {
                                    Clan victimClan = evaluatedClan(victim).orElse(null);
                                    UUID victimCtrlId = victim.optionalId(Attributes.CONTROLLER).orElse(null);
                                    game.queue().push(Events.changeMinionRegion(
                                            victim.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    if (victimClan != null) {
                                        game.views()
                                                .filter(v -> v.isInPlay() && !v.isAnyContested())
                                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                                .filter(v -> isVampire().test(game, v) && hasClan(victimClan).test(game, v))
                                                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                .forEach(v -> StandardGameActions.payBlood(v, 1));
                                    }
                                    if (burnPool && victimCtrlId != null) {
                                        PlayerView ctrl = game.view().player(victimCtrlId);
                                        if (!ctrl.isOusted()) {
                                            StandardGameActions.payPool(game, ctrl, 1);
                                        }
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.TORPOR)
                        .candidates(av -> av.game().views()
                                .filter(v -> titledInTorpor.test(av.game(), v) && !v.isAnyContested())
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(allOf(titledInTorpor, notAnyContested()))));
    }

    /**
     * Builds {@code Dismemberment of Osiris} ({@code 100556}): cost 1; {@code [ser]} D burn a titled
     * vampire in torpor (not diablerie) and each ready vampire of that clan burns 1 blood;
     * {@code [SER]} as above and the titled vampire's controller burns 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dismembermentOfOsiris(String id) {
        BiPredicate<Game, View> titledInTorpor = allOf(isVampire(), isInTorpor(), isTitled());
        return ActionCardHelpers.actionCard(id, "Dismemberment of Osiris", "ser", 1)
                .gameAction(dismembermentMode(false, vampireWith("ser"), titledInTorpor))
                .gameAction(dismembermentMode(true, vampireWithSuperior("ser"), titledInTorpor));
    }

    /**
     * Builds {@code Distraction} ({@code 100560}): 1 blood, +1 stealth; {@code [cel]} draw 5 cards
     * (discard down afterward); {@code [CEL]} D lock a minion controlled by your predator or prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder distraction(String id) {
        BiPredicate<View, View> predOrPreyMinion = (actor, v) -> isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && CryptCardHelpers.isControlledByPredatorOrPrey(actor, v);
        return ActionCardHelpers.actionCard(id, "Distraction", "cel", null, 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView p = action.actingPlayer();
                                    int draws = Math.min(5, p.library().size());
                                    if (draws > 0) {
                                        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, p.id(), draws);
                                    }
                                }))
                        .assignable(vampireWith("cel"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                        .argument(LibraryCardSupport.actorScopedMinionArgument(predOrPreyMinion))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(readyWithBlood(1), LibraryCardSupport.existsActorScopedView(predOrPreyMinion))));
    }

    /**
     * Builds {@code Dive Bomb} ({@code 100561}): +1 stealth, {@code [FLIGHT]} D enter combat with
     * a minion; acting minion gets 1 optional maneuver in round 1; if blocked, blocker gets 1
     * optional press in round 1.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder diveBomb(String id) {
        BiPredicate<Game, View> hasFlight = (game, subject) -> subject != null
                && subject.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() != null;
        return ActionCardHelpers.actionCard(id, "Dive Bomb", "fli", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.ROUND)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":blocker_press")
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver"))
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.DEFENDING_MINION, id + ":blocker_press"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument((actor, target) ->
                                isMinion().test(actor.game(), target)
                                        && !actor.controllerId().equals(target.controllerId())))
                        .assignable(allOf(isMinion(), hasFlight))
                        .usable(allOf(isReadyAndUnlocked(),
                                ActionCardHelpers.existsOtherReadyMinion((actor, target) ->
                                        isMinion().test(actor.game(), target)
                                                && !actor.controllerId().equals(target.controllerId())))));
    }

    private static List<View> eligibleEquipmentLocationBearers(Game game, UUID controllerId, View location) {
        String locCardId = location != null ? location.optionalString(Attributes.CARD_ID).orElse(null) : null;
        boolean maxOneLivingManse = "101114".equals(locCardId);
        return game.views()
                .filter(v -> !v.isAnyContested()
                        && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && isMinion().test(game, v)
                        && !v.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                        && !v.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                        && (!maxOneLivingManse || notHasAttachedCard("101114").test(game, v)))
                .toList();
    }

    private static void attachStolenEquipmentLocationToBearer(
            Game game, View loc, PlayerView newController, View newBearer) {
        UUID prevCtrlId = loc.optionalId(Attributes.CONTROLLER).orElse(null);
        loc.attachedTo().ifPresent(oldHost -> {
            oldHost.detachView(loc);
            oldHost.reconcile();
        });
        if (prevCtrlId != null && game.hasView(prevCtrlId)) {
            game.view().player(prevCtrlId).detachView(loc);
        }
        loc.set(Attributes.CONTROLLER, newController.id());
        if (loc.optionalEnum(Attributes.REGION, Region.class, null) != Region.IN_PLAY) {
            loc.moveTo(Region.IN_PLAY);
        }
        newBearer.attachView(loc);
        game.checkContest(loc);
        loc.syncProvidedGameActions();
        if (prevCtrlId != null && !prevCtrlId.equals(newController.id()) && game.hasView(prevCtrlId)) {
            game.view().player(prevCtrlId).reconcile();
        }
        newBearer.reconcile();
        newController.reconcile();
    }

    private static void resolveDominateKineStealLocation(Game game, ActionView action) {
        if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
            return;
        }
        View loc = action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.isInPlay() && !v.isAnyContested() && isLocationPermanent().test(game, v))
                .orElse(null);
        if (loc == null) {
            return;
        }
        PlayerView newCtrl = action.actingPlayer();
        boolean isEquipmentLoc = loc.optionalCard()
                .map(c -> CardTypes.EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE)) && c.isLocation())
                .orElse(false);
        if (!isEquipmentLoc) {
            StandardGameActions.transferPermanentControl(game, loc, newCtrl);
            return;
        }
        // [RTR 19960112] [RTR 19980623]: Equipment representing a location is placed on any minion
        // controlled by the new controller.
        List<View> bearers = eligibleEquipmentLocationBearers(game, newCtrl.id(), loc);
        if (bearers.isEmpty()) {
            StandardGameActions.transferPermanentControl(game, loc, newCtrl);
        } else if (bearers.size() == 1) {
            attachStolenEquipmentLocationToBearer(game, loc, newCtrl, bearers.getFirst());
        } else {
            StandardGameActions.openFollowUpPrompt(
                    game, "100573:choose_bearer", newCtrl.id(), loc.id(), action.id());
        }
    }

    private static GameActionDefinitionBuilder dominateKineChooseBearerPrompt(String id) {
        return GameActionDefinitionBuilder.create(id + ":choose_bearer")
                .name("Dominate Kine: Choose Minion for Stolen Equipment Location")
                .use()
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> eligibleEquipmentLocationBearers(
                                av.game(), av.controllerId(), av.subject().orElse(null)).stream()
                                .map(View::id)
                                .toList())
                        .build())
                .evaluate((game, av) -> {
                    View loc = av.subject().orElse(null);
                    PlayerView newCtrl = game.view().player(av.controllerId());
                    View bearer = av.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .orElse(null);
                    if (loc != null && loc.isInPlay() && newCtrl != null && !newCtrl.isOusted() && bearer != null) {
                        attachStolenEquipmentLocationToBearer(game, loc, newCtrl, bearer);
                    }
                    av.optionalId(Attributes.ACTION)
                            .filter(game::hasView)
                            .map(aid -> game.getView(aid, ActionView.class))
                            .ifPresent(act -> {
                                act.set(Attributes.FOLLOWUP_DONE, true);
                                game.queue().push(Events.resolveAction(act.id()));
                            });
                });
    }

    /**
     * Builds {@code Draba} ({@code 100578}): cost 1; {@code [chi]} +1 stealth D action attaching
     * to a ready minion (controller may burn to reduce attached minion's stealth to 0);
     * {@code [CHI]} Reaction reduce acting minion's stealth to 0.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder draba(String id) {
        return CardBuilder.create(id)
                .name("Draba")
                .type("Action / Reaction")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(target -> isReady().test(game, target) && !target.isAnyContested())
                                        .ifPresent(target -> action.sourceCard().ifPresent(card -> {
                                            card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            card.moveTo(Region.IN_PLAY);
                                            target.attachView(card);
                                            card.syncProvidedGameActions();
                                            game.reconcile();
                                        }))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isMinion().test(av.game(), v)
                                                && isReady().test(av.game(), v)
                                                && !v.isAnyContested())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("chi"))
                        .usable(readyWithBlood(1)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":zero_stealth")
                        .name("Draba: Burn to Reduce Attached Minion Stealth to 0")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> reduceActionStealthToZero(action)))
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> provider != null && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && providerControlledBySubject().test(game, provider, subject)
                                && game.view().currentAction()
                                .filter(a -> isPreResolutionActionWindow(a)
                                        && Optional.of(subject.id()).equals(a.impulsePlayerId()))
                                .map(a -> Optional.of(a.actingMinionId())
                                        .equals(provider.optionalId(Attributes.ATTACHED_TO)))
                                .orElse(false))
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> reduceActionStealthToZero(action)))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                hasActiveAction(),
                                (game, subject) -> game.view().currentAction()
                                        .map(a -> isPreResolutionActionWindow(a)
                                                && !subject.controllerId().equals(a.actingPlayerId()))
                                        .orElse(false))));
    }

    private static boolean isPreResolutionActionWindow(ActionView action) {
        ActionState s = action.state();
        return s == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || s == ActionState.MODIFY_ACTION
                || s == ActionState.SELECT_BLOCKERS
                || s == ActionState.BLOCK_ATTEMPT
                || s == ActionState.ACTION_BLOCKED
                || s == ActionState.BLOCKS_DECLINED;
    }

    /**
     * Builds {@code Dream World} ({@code 100587}): {@code [pre]} D bleed at +1 bleed;
     * {@code [PRE]} +1 stealth: each of your minions gets +1 bleed for remainder of turn or until
     * a bleed action is blocked (only one Dream World can be played at superior each turn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dreamWorld(String id) {
        return ActionCardHelpers.actionCard(id, "Dream World", "pre", null, 0, 0, false, false)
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
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (provider == null || host == null || !provider.isInPlay()
                                || provider.isAnyContested()
                                || CombatModifier.isPermanentSuppressed(provider.game(), provider)
                                || !Objects.equals(provider.controllerId(), host.controllerId())
                                || !isMinion().test(provider.game(), host)) {
                            return current;
                        }
                        int base = ActionCardHelpers.parseInt(current.value(), 1);
                        return current.alter(String.valueOf(base + 1), "Dream World (+1 bleed)");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("pre"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action, null)))
                        .evaluate((game, av) -> game.view().set(Attributes.DREAM_WORLD_SUPERIOR_PLAYED_TURN, true))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null
                                        && !game.view().optionalBoolean(Attributes.DREAM_WORLD_SUPERIOR_PLAYED_TURN, false))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_discard_end")
                        .onPhaseEnd(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_eot")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    private static boolean isAttachedReadyUnlockedBearer(Game game, View provider, View subject) {
        return ActionCardHelpers.isAttachedReadyBearer(game, provider, subject) && isReadyAndUnlocked().test(game, subject);
    }

    private static boolean isRetainerCard(View view) {
        return view.optionalCard()
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    private static boolean isWraithView(View view) {
        return view.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return sub != null && sub.toLowerCase().contains("wraith");
                })
                .orElse(false);
    }

    private static List<View> preyMinions(Game game, UUID controllerId) {
        UUID preyId = game.view().player(controllerId).prey().id();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && preyId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && isMinion().test(game, v))
                .toList();
    }

    private static void reduceActionStealthToZero(ActionView action) {
        int current = action.stealth();
        if (current > 0) {
            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) - current);
        }
    }

    private static void removeTargetFromGame(Game game, ActionView action) {
        action.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .ifPresent(v -> v.burn(Region.REMOVED));
    }

    /**
     * Builds {@code The Call} ({@code 100278}): +1 stealth; {@code [aus][dem]} add 2 blood to a
     * younger vampire with Dementation in your uncontrolled region; {@code [AUS][DEM]} add 3 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theCall(String id) {
        BiPredicate<View, View> youngerUncDem = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(actor.game(), v)
                && hasDiscipline("dem").test(actor.game(), v)
                && v.integerValue(Attributes.CAPACITY, 0).value()
                < actor.integerValue(Attributes.CAPACITY, 0).value();
        return ActionCardHelpers.actionCard(id, "The Call", "aus dem", 0)
                .gameAction(ActionCardHelpers.addBloodToUncontrolledAction(2, vampireWithAll("aus", "dem"), youngerUncDem))
                .gameAction(ActionCardHelpers.addBloodToUncontrolledAction(3, vampireWithAllSuperior("aus", "dem"), youngerUncDem));
    }

    private static List<UUID> youngerUncontrolledIds(Game game, View actor, String clan) {
        if (game == null || actor == null) {
            return List.of();
        }
        Clan requiredClan = clan != null ? Clan.fromName(clan).orElse(null) : null;
        int actorCap = ActionCardHelpers.capacityOf(actor);
        return game.view().player(actor.controllerId()).uncontrolled().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .filter(c -> clan == null || (requiredClan != null && hasClan(requiredClan).test(game, c)))
                .filter(c -> ActionCardHelpers.capacityOf(c) < actorCap)
                .map(View::id)
                .toList();
    }
}
