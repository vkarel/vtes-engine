package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionTokens;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Action library card registrations (58 cards, alphabetical).
 */
public final class ActionCardsAtoB {

    private ActionCardsAtoB() {
    }

    /**
     * Registers part 1 of ActionCardsAtoB (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, operation419("100002"));

        add(cards, abactor("100004"));

        add(cards, CardBuilder.create("100006")
                .name("Abbot")
                .type("Action")
                .actionModifier(LibraryActionModifiers.abbotDirectedIntercept())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .ifPresent(card -> {
                                            View actor = action.actingMinion();
                                            card.set(Attributes.CONTROLLER,
                                                    actor.controllerId());
                                            card.set(Attributes.LOCKED,
                                                    false);
                                            card.moveTo(Region.IN_PLAY);
                                            actor.attachView(
                                                    card);
                                            actor.set(Attributes.LOCKED,
                                                    false);
                                            actor.reconcile();
                                            game.reconcile();
                                        })))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                notHasAttachedCard("100006")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionShard1StubHelpers.ablativeSkin("100008"));

        add(cards, ActionShard1StubHelpers.abomination("100010"));

        add(cards, CardBuilder.create("102309")
                .name("Abuse of Power")
                .type("Action")
                .path("Caine")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .onPostCombat((game, combat, parentAction) -> {
                                    View actingVamp = parentAction.actingMinion();
                                    View opposingVamp = parentAction.targetMinion().orElse(null);
                                    if (actingVamp == null || opposingVamp == null) {
                                        return;
                                    }
                                    boolean actingReady = actingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                    boolean opposingReady = opposingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                    if (actingReady != opposingReady) {
                                        opposingVamp.optionalId(Attributes.CONTROLLER)
                                                .filter(game::hasView)
                                                .map(id -> game.getView(id, PlayerView.class))
                                                .filter(p -> !p.isOusted())
                                                .ifPresent(oppCtrl -> StandardGameActions.payPool(game, oppCtrl, 1));
                                    }
                                }))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                        .assignable(allOf(isVampire(), hasPath("Caine")))
                        .usable(isReadyAndUnlocked())));

        add(cards, ActionShard1StubHelpers.ahrimaneProtectorate("100028"));

        add(cards, theAilingSpirit("100030"));

        add(cards, CardBuilder.create("100046")
                .name("Ambush")
                .type("Action")
                .combatEffect(CombatEffectDefinition.builder("100046:maneuver")
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction((game, action) -> {
                                    // [ANK 20210124]: Fizzles if target minion is unlocked on resolution.
                                    boolean targetLocked = action.targetMinion()
                                            .map(t -> t.optionalBoolean(Attributes.LOCKED, false))
                                            .orElse(false);
                                    if (targetLocked) {
                                        StandardGameActions.resolveEnterCombatAction(game, action);
                                    }
                                })
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                        "100046:maneuver")))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isReady(), isLocked())))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                                        && !v.isAnyContested()
                                        && isReady().test(game, v)
                                        && isMinion().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && !Objects.equals(subject.controllerId(), v.controllerId()))))));

        add(cards, anarchSecession("100057"));

        add(cards, ActionShard1StubHelpers.animaGathering("100068"));

        add(cards, anonymousFreight("100072"));

        add(cards, ActionShard1StubHelpers.antithesis("100075"));

        add(cards, CardBuilder.create("100079")
                .name("Aranthebes, The Immortal")
                .type("Action")
                .unique()
                .poolCost(1)
                .actionModifier(LibraryActionModifiers.aranthebesDefensiveBleedPenalty())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .ifPresent(card -> {
                                            PlayerView player = action.actingPlayer();
                                            card.set(Attributes.CONTROLLER,
                                                    player.id());
                                            card.set(Attributes.LOCKED,
                                                    false);
                                            card.moveTo(Region.IN_PLAY);
                                            player.attachView(
                                                    card);
                                            game.checkContest(
                                                    card);
                                            player.reconcile();
                                        })))
                        .assignable(isMinion())
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("100079:stealth")
                        .name("Aranthebes, The Immortal: Lock for -1 Stealth to Predator")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                notInInterruptWindow(),
                                inActionState(
                                        net.vekn.vtes.enums.ActionState.DECLARED,
                                        net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        net.vekn.vtes.enums.ActionState.MODIFY_ACTION,
                                        net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                        net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT,
                                        net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED),
                                (game, subject) -> {
                                    if (!(subject instanceof PlayerView player)
                                            || player.predator() == null) {
                                        return false;
                                    }
                                    return game.view().currentAction()
                                            .map(a -> player.predator().id()
                                                    .equals(a.actingPlayerId()))
                                            .orElse(false);
                                }))
                        .usable(providerUnlockedControlledBySubject())
                        .evaluate((game, av) -> av.provider().ifPresent(aranthebes -> {
                            aranthebes.set(Attributes.LOCKED, true);
                            net.vekn.vtes.views.ActionView action = game.view().mandatoryCurrentAction();
                            action.set(Attributes.STEALTH,
                                    action.optionalInteger(
                                            Attributes.STEALTH, 0)
                                            - 1);
                            action.resetBlockAttemptPasses();
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID)
                                            .orElse(null),
                                    "-1 stealth from Aranthebes");
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create("100079:shuffle")
                        .name("Shuffle Aranthebes, The Immortal into Owner's Library")
                        .action(ActionDefinition.builder("100079:shuffle")
                                .directed(true)
                                .resolveAction((game, action) -> ActionCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> {
                                            card.optionalId(Attributes.ATTACHED_TO)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(host -> host
                                                            .detachView(card));
                                            card.set(Attributes.ATTACHED_TO,
                                                    (String) null);
                                            card.set(Attributes.LOCKED,
                                                    false);
                                            card.set(Attributes.CONTESTED,
                                                    false);
                                            PlayerView owner = game.view()
                                                    .player(card.ownerId());
                                            card.set(Attributes.CONTROLLER,
                                                    owner.id());
                                            card.set(Attributes.INDEX, owner
                                                    .library()
                                                    .size());
                                            card.moveTo(Region.LIBRARY);
                                            game.reconcile();
                                            owner.shuffle(owner.library());
                                            game.view().appendCurrentActionLogDetail(
                                                    "shuffled Aranthebes into library");
                                        })))
                        .evaluate((game, av) -> av.provider().ifPresent(prov ->
                                game.view().currentAction().ifPresent(act -> {
                                    act.set(Attributes.TARGET_CARD, prov.id());
                                    if (prov.controllerId() != null) {
                                        act.set(Attributes.TARGET_PLAYER, prov.controllerId());
                                    }
                                })))
                        .assignable(allOf(isVampire(), hasMinCapacity(5)))
                        .usable(isReadyAndUnlocked())
                        .usable(providerInPlay())));

        add(cards, ActionShard1StubHelpers.armorOfTerra("100088"));

        add(cards, CardBuilder.create("100093")
                .name("Army of Rats")
                .type("Action")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(StandardGameActions::putPlayedActionCardInPlay))
                        .assignable(vampireWith("ani"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("100093:unlock_burn")
                        .name("Army of Rats: Prey Burns 1 Pool")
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
                                && !ctrl.isUsedThisTurn("100093:pool_burned")
                                && ctrl.id().equals(provider.controllerId())
                                && ctrl.prey() != null
                                && !ctrl.prey().isOusted())
                        .evaluate((game, actionView) -> actionView.provider()
                                .ifPresent(card -> {
                                    card.markUsedThisTurn();
                                    PlayerView ctrl = actionView.controller().as(PlayerView.class);
                                    ctrl.markUsedThisTurn("100093:pool_burned");
                                    PlayerView prey = ctrl.prey();
                                    if (prey != null && !prey.isOusted()) {
                                        StandardGameActions.payPool(game, prey, 1);
                                    }
                                    game.reconcile();
                                })))
                .providedGameAction(StandardGameActions.burnInPlayCardAction("100093")));

        add(cards, arson("100094"));

        add(cards, ActionCardHelpers.gainPoolAction(
                "100099", "Art Scam", "Toreador antitribu",
                vampireOfClan(Clan.TOREADOR_ANTITRIBU), 2));

        add(cards, ActionShard1StubHelpers.artsTraumaticEssence("100100"));

        add(cards, ActionShard1StubHelpers.atonement("100109"));

        add(cards, ActionShard1StubHelpers.augur("100110"));

        add(cards, CardBuilder.create("102310")
                .name("Augury of Doom")
                .type("Action")
                .path("Caine")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.putPlayedActionCardInPlay(
                                            game, action);
                                    StandardGameActions.checkAuguryOfDoom(game);
                                }))
                        .assignable(allOf(isVampire(), hasPath("Caine")))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null && subject != null
                                        && StandardGameActions
                                        .countControlledInPlayCopies(
                                                game,
                                                subject.controllerId(),
                                                "102310") == 0))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102310:prey_unlock_burn")
                        .name("Augury of Doom: Burn Pool per Torpor Vampire")
                        .use()
                        .mandatory()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view()
                                        .currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.isUsedThisTurn()
                                    || !(subject instanceof PlayerView activePlayer)
                                    || activePlayer.isOusted()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(provider.controllerId());
                            PlayerView prey = ctrl != null ? ctrl.prey() : null;
                            if (prey == null || prey.isOusted()
                                    || !prey.id().equals(activePlayer.id())) {
                                return false;
                            }
                            return game.views().anyMatch(v -> prey.id().equals(
                                    v.optionalId(Attributes.CONTROLLER)
                                            .orElse(null))
                                    && v.optionalEnum(Attributes.REGION,
                                    Region.class,
                                    null) == Region.TORPOR
                                    && isVampire().test(game, v));
                        })
                        .evaluate((game, actionView) -> actionView.provider()
                                .ifPresent(card -> {
                                    card.markUsedThisTurn();
                                    PlayerView prey = actionView.controller()
                                            .as(PlayerView.class);
                                    int torporCount = (int) game.views()
                                            .filter(v -> prey.id().equals(v
                                                    .optionalId(Attributes.CONTROLLER)
                                                    .orElse(null))
                                                    && v.optionalEnum(
                                                    Attributes.REGION,
                                                    Region.class,
                                                    null) == Region.TORPOR
                                                    && isVampire().test(
                                                    game,
                                                    v))
                                            .count();
                                    if (torporCount > 0) {
                                        StandardGameActions.payPool(game, prey,
                                                torporCount);
                                    }
                                    StandardGameActions.checkAuguryOfDoom(game);
                                    game.reconcile();
                                }))));

        add(cards, ActionShard1StubHelpers.baltimorePurge("100128"));

        add(cards, ActionShard1StubHelpers.bamba("100129"));

        add(cards, ActionShard1StubHelpers.barrenness("100134"));

        add(cards, ActionShard1StubHelpers.bauble("100142"));

        add(cards, ActionShard1StubHelpers.theBecoming("100147"));

        add(cards, belongingGrantsProtection("100150"));

        add(cards, ActionShard1StubHelpers.bestowVigor("100155"));

        add(cards, ActionShard1StubHelpers.bigGame("100159"));

        add(cards, CardBuilder.create("100162")
                .name("Biothaumaturgic Experiment")
                .type("Action")
                .disciplines("tha")
                .poolCost(1)
                .attributeEffect(Attributes.STRENGTH, 1)
                .combatEffect(CombatEffectDefinition.builder("100162:maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("100162:maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Biothaumaturgic Experiment [tha] (Employ Animal Retainer)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(StandardGameActions::resolveBiothaumaturgicExperimentInferior))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> StandardGameActions
                                                .eligibleAnimalRetainersInHand(
                                                        av.game(),
                                                        s, 1))
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWith("tha"))
                        .usable(allOf(
                                readyWithPool(1),
                                (game, subject) -> !StandardGameActions
                                        .eligibleAnimalRetainersInHand(game,
                                                subject, 1)
                                        .isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Biothaumaturgic Experiment [THA] (Attach +1 Strength & Maneuver)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(StandardGameActions::resolveBiothaumaturgicExperimentSuperior))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.optionalEnum(
                                                Attributes.REGION,
                                                Region.class,
                                                null) == Region.READY
                                                && !v.isAnyContested()
                                                && isMinion().test(av.game(), v)
                                                && av.controllerId()
                                                .equals(v.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("tha"))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionShard1StubHelpers.blackHandEmissary("100167"));

        add(cards, blackHandRitual("100168"));

        add(cards, blackMetamorphosis("100169"));

        add(cards, blackmail("100173"));
    }

    /**
     * Registers part 2 of ActionCardsAtoB (23 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, ActionShard1StubHelpers.blessedAudience("100179"));

        add(cards, ActionShard1StubHelpers.blessingOfChaos("100182"));

        add(cards, ActionShard1StubHelpers.blessingOfTheName("100185"));

        add(cards, blitheAcceptance("100191"));

        add(cards, bloodBond("100194"));

        add(cards, ActionShard1StubHelpers.bloodClots("100197"));

        add(cards, bloodFeast("100200"));

        add(cards, ActionCardHelpers.bountyHuntAction(
                "100202", "Blood Hunt",
                vampireWithTitle(Title.JUSTICAR, Title.PRINCE),
                List.of(Title.PRINCE, Title.JUSTICAR, Title.INNER_CIRCLE),
                true));

        add(cards, ActionShard1StubHelpers.bloodOfSandman("100204"));

        add(cards, ActionShard1StubHelpers.bloodOfTheSabbat("100206"));

        add(cards, ActionShard1StubHelpers.bloodTempering("100213"));

        add(cards, ActionShard1StubHelpers.bloodbath("100218"));

        add(cards, blooding("100220"));

        add(cards, ActionShard1StubHelpers.bloodlust("100222"));

        add(cards, bloodwork("100225"));

        add(cards, ActionShard1StubHelpers.bond("100234"));

        add(cards, CardBuilder.create("100240")
                .name("Border Skirmish")
                .type("Action")
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    UUID actingPlayerId = action.actingPlayerId();
                                    for (PlayerView other : game.view().players()) {
                                        if (other.isOusted()
                                                || other.id().equals(actingPlayerId)) {
                                            continue;
                                        }
                                        List<CardView> hand = other.hand();
                                        if (!hand.isEmpty()) {
                                            CardView chosen = hand.get(
                                                    ThreadLocalRandom.current()
                                                            .nextInt(hand.size()));
                                            StandardGameActions.discardCardFromHandWithoutDraw(
                                                    game,
                                                    other.id(),
                                                    chosen.id());
                                        }
                                    }
                                    action.actingMinion().set(Attributes.UNLOCK_AT_END_OF_TURN, true);
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102247")
                .name("Break the Bonds")
                .type("Action")
                .sect(Sect.ANARCH)
                .disciplines("ani obf pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .baseBleed((game, action) -> action.effectDisciplines()
                                        .contains("ani") ? 1 : 0)
                                .directed(true)
                                .resolveAction((game, action) -> StandardGameActions
                                        .resolveBreakTheBondsAction(
                                                game,
                                                action,
                                                action.effectDisciplines()
                                                        .contains("obf"),
                                                action.effectDisciplines()
                                                        .contains("pre"))))
                        .argument(net.vekn.vtes.effects.arguments.OptionChoiceArgument.multiDiscipline(
                                "ani", "obf", "pre"))
                        .assignable(allOf(
                                vampireWithAny("ani", "obf", "pre"),
                                hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked())));

        add(cards, brickLaying("100253"));

        add(cards, ActionShard1StubHelpers.brotherInArms("100256"));

        add(cards, brutalInfluence("100263"));

        add(cards, ActionShard1StubHelpers.bujo("100265"));

        add(cards, CardBuilder.create("100266")
                .name("Bum's Rush")
                .type("Action")
                .combatEffect(CombatEffectDefinition.builder("100266:maneuver")
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                        "100266:maneuver")))
                        .delayReplacementAfterAction()
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())));
    }

    /**
     * Builds {@code Abactor} ({@code 100004}): +1 stealth hunt action at +4 hunt; after
     * successful resolution, calls a blood hunt referendum on the acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder abactor(String id) {
        return ActionCardHelpers.actionCard(id, "Abactor", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    int huntDelta = ActionModifier.huntDelta(game, action, actor);
                                    int huntAmount = actor.optionalInteger(Attributes.DISEASE_COUNTERS, 0) > 0
                                            ? Math.max(0, 4 + huntDelta)
                                            : Math.max(0, 5 + huntDelta);
                                    int gained = StandardGameActions.gainBloodCapped(actor, huntAmount);
                                    // [LSJ 20090411]: Blood hunt is called only if the vampire gained blood.
                                    if (gained > 0 && isVampire().test(game, actor)) {
                                        StandardGameActions.startBloodHuntReferendum(game, actor, actor.controllerId());
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> !"true".equalsIgnoreCase(
                                        subject.value(Attributes.CANNOT_HUNT).value()))));
    }

    private static void addPool(PlayerView player, int amount) {
        if (amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    private static List<View> ailingSpiritTargets(Game game, View actor) {
        UUID actorCtrl = actor != null ? actor.controllerId() : null;
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested() && isReady().test(game, v))
                .filter(v -> !Objects.equals(actorCtrl, v.controllerId()))
                .filter(v -> hasClan(Clan.MALKAVIAN).test(game, v)
                        || hasClan(Clan.MALKAVIAN_ANTITRIBU).test(game, v)
                        || (isAlly().test(game, v) && isMortalOrMageAlly(v)))
                .toList();
    }

    private static boolean isMortalOrMageAlly(View v) {
        String sub = v.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse(null);
        if (sub == null) {
            return false;
        }
        String lower = sub.toLowerCase(Locale.ROOT);
        return lower.contains("mortal") || lower.contains("mage");
    }

    /**
     * Builds {@code Anarch Secession} ({@code 100057}): +1 stealth; ready non-Anarch titled
     * vampire becomes Anarch (if city title, becomes Baron of same city); untitled minions cannot
     * block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder anarchSecession(String id) {
        return ActionCardHelpers.actionCard(id, "Anarch Secession", null, null, 0, 0, false, false)
                .makesAnarch()
                .attributeEffect(Attributes.TITLE, Title.BARON)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CITY;
                    }

                    @Override
                    public Value<String> alter(View source, View target, Value<String> current) {
                        String city = source != null ? source.optionalString(Attributes.CITY).orElse(null) : null;
                        if (city == null || city.isBlank()) {
                            return current;
                        }
                        return current != null
                                ? current.alter(city, "Anarch Secession (Baron of " + city + ")")
                                : Value.of(city, "Anarch Secession (Baron of " + city + ")");
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    Optional<String> city = Optional.ofNullable(actor.value(Attributes.CITY, null).value())
                                            .filter(s -> !s.isBlank())
                                            .or(() -> actor.optionalString(Attributes.CITY).filter(s -> !s.isBlank()))
                                            .or(() -> actor.optionalCard().map(c -> c.get(Card.CITY))
                                                    .filter(s -> s != null && !s.isBlank()));
                                    actor.set(Attributes.SECT, Sect.ANARCH);
                                    // Burn any prior attached title card (e.g., Praxis Seizure / Crusade).
                                    actor.attachedViews().stream()
                                            .filter(att -> att.isInPlay()
                                                    && att.optionalCard()
                                                    .map(c -> c.attributeEffects().stream()
                                                            .anyMatch(ae -> Attributes.TITLE.equals(ae.attribute())))
                                                    .orElse(false))
                                            .toList()
                                            .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
                                    if (city.isPresent()) {
                                        actor.set(Attributes.TITLE, Title.BARON);
                                        actor.set(Attributes.CITY, city.get());
                                        ActionCardHelpers.attachActionCardToView(game, action, actor,
                                                card -> card.set(Attributes.CITY, city.get()));
                                        game.checkTitleContest(actor);
                                    } else {
                                        actor.set(Attributes.TITLE, "");
                                    }
                                    game.reconcile();
                                }))
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isTitled()))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Anonymous Freight} ({@code 100072}): +3 stealth equip action; vampire equips
     * a non-location equipment card from hand (requirements and cost apply as normal).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder anonymousFreight(String id) {
        return ActionCardHelpers.actionCard(id, "Anonymous Freight", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.equipOrEmployFromHand(game, action, 0, 0)))
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, s) -> s != null
                                        && !s.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                                        && !s.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                                        && !nonLocationEquipmentInHand(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an eligible non-location equipment card from your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> nonLocationEquipmentInHand(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Arson} ({@code 100094}): do not replace until after action; D burn a location.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder arson(String id) {
        return ActionCardHelpers.actionCard(id, "Arson", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .burnsLocation()
                                .resolveAction((game, action) -> ActionCardHelpers.burnTargetCard(game, action)))
                        .delayReplacementAfterAction()
                        .argument(ActionCardHelpers.inPlayCardArgument(isLocationPermanent()))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isLocationPermanent()))));
    }

    /**
     * Builds {@code Belonging Grants Protection} ({@code 100150}): +1 stealth, magaji; unlock
     * another ready Laibon OR move 2 blood to a younger Laibon in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder belongingGrantsProtection(String id) {
        BiPredicate<View, View> otherLockedLaibon = (actor, target) -> isVampire().test(actor.game(), target)
                && hasSect(Sect.LAIBON).test(actor.game(), target)
                && isLocked().test(actor.game(), target);
        BiPredicate<View, View> youngerUncLaibon = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(actor.game(), v)
                && hasSect(Sect.LAIBON).test(actor.game(), v)
                && v.integerValue(Attributes.CAPACITY, 0).value()
                < actor.integerValue(Attributes.CAPACITY, 0).value();
        return ActionCardHelpers.actionCard(id, "Belonging Grants Protection", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> t.set(Attributes.LOCKED, false))))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherLockedLaibon))
                        .assignable(vampireWithTitle(Title.MAGAJI))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(otherLockedLaibon))))
                .gameAction(ActionCardHelpers.addBloodToUncontrolledAction(2, vampireWithTitle(Title.MAGAJI), youngerUncLaibon));
    }

    /**
     * Builds {@code Black Hand Ritual} ({@code 100168}): +1 stealth, requires ready Black Hand
     * vampire; unlock a younger ready Black Hand vampire OR D burn any Gehenna card in play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blackHandRitual(String id) {
        BiPredicate<Game, View> bhVamp = allOf(isVampire(), isBlackHand());
        BiPredicate<View, View> youngerLockedBh = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && isBlackHand().test(actor.game(), v)
                && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor);
        BiPredicate<Game, View> gehennaInPlay = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && v.optionalCard().map(Card::isGehenna).orElse(false);
        return CardBuilder.create(id)
                .name("Black Hand Ritual")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> v.set(Attributes.LOCKED, false))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a younger locked Black Hand vampire to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> youngerLockedBh.test(actor, v))
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(bhVamp)
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView_Wave16(youngerLockedBh))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .filter(View::isInPlay)
                                        .ifPresent(c -> {
                                            UUID ctrlId = c.controllerId();
                                            StandardGameActions.burnPermanentToAshHeap(game, c);
                                            if (ctrlId != null && game.hasView(ctrlId)) {
                                                PlayerView ctrl = game.view().player(ctrlId);
                                                ctrl.releaseDelayedEndOfTurnReplacements();
                                                GameEventHandler.enqueueDrawToHandSize(game, ctrlId);
                                            }
                                        })))
                        .argument(ActionCardHelpers.inPlayCardArgument(gehennaInPlay))
                        .assignable(bhVamp)
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(gehennaInPlay))));
    }

    /**
     * Builds {@code Black Metamorphosis} ({@code 100169}): 2 blood, +1 stealth, max 1 per vampire;
     * {@code [obt]} attach for 1 limited additional strike each round; {@code [OBT]} also grants
     * 1 optional press each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blackMetamorphosis(String id) {
        return ActionCardHelpers.actionCard(id, "Black Metamorphosis", "obt", null, 2, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":inf_eff")
                        .duration(CombatEffectDuration.COMBAT)
                        .requiredEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true))
                .combatEffect(CombatEffectDefinition.builder(id + ":sup_eff")
                        .duration(CombatEffectDuration.COMBAT)
                        .requiredEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 1, 2, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("obt"), true))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 1, 2, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("obt"), true));
    }

    /**
     * Builds {@code Blackmail} ({@code 100173}): {@code [obf]} D lock a ready vampire;
     * {@code [OBF]} D put on a ready vampire (cannot block acting vampire; attached vampire may
     * burn 2 blood during unlock phase to burn this card).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blackmail(String id) {
        return ActionCardHelpers.actionCard(id, "Blackmail", "obf", null, 0, 0, false, false)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        return source != null && actor != null && candidateBlocker != null
                                && source.attachedToId().map(candidateBlocker.id()::equals).orElse(false)
                                && Optional.of(actor.id()).equals(source.optionalId(Attributes.TARGET_MINION));
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(v -> v.set(Attributes.LOCKED, true))))
                        .assignable(vampireWith("obf"))
                        .usable(isReadyAndUnlocked())
                        .argument(ActionCardHelpers.readyVampireTargetArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.TARGET_MINION, action.actingMinionId())))))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(ActionCardHelpers.readyVampireTargetArg()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Blackmail: Burn 2 Blood to Burn Card")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                isReady(),
                                canPayBlood(2),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 2));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                        }));
    }

    /**
     * Builds {@code Blithe Acceptance} ({@code 100191}): 1 blood; {@code [obf]} attach to acting
     * vampire (+1 stealth; burn if entering combat; max 1); {@code [OBF]} as above, may burn 1
     * blood instead of burning card when entering combat ({@code [ANK 20230527]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blitheAcceptance(String id) {
        String combatPromptId = id + ":combat_choice";
        GameActionDefinition combatPrompt = GameActionDefinitionBuilder.create(combatPromptId)
                .name("Blithe Acceptance [OBF]: Burn 1 Blood or Burn Blithe Acceptance")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn 1 blood on this vampire or burn Blithe Acceptance")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OptionTokens.PAY, "Burn 1 blood to keep Blithe Acceptance"),
                                new ArgumentPromptSpec.OptionItem(OptionTokens.BURN, "Burn Blithe Acceptance")))
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.SOURCE_CARD)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(View::isInPlay)
                        .ifPresent(card -> {
                            View host = card.attachedTo().orElse(null);
                            String choice = av.optionalString(Attributes.OPTION).orElse(OptionTokens.BURN);
                            if (OptionTokens.PAY.equalsIgnoreCase(choice)
                                    && host != null && host.isInPlay()
                                    && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(host, 1);
                            } else {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            }
                            game.reconcile();
                        }))
                .build();

        return ActionCardHelpers.actionCard(id, "Blithe Acceptance", "obf", null, 1, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, 1, "Blithe Acceptance (+1 stealth)"))
                .providedGameAction(combatPrompt)
                .trigger(TriggerDefinitionBuilder.create(id + ":on_enter_combat")
                        .name("Blithe Acceptance: Burn on Entering Combat (or Burn 1 Blood at [OBF])")
                        .onCombatStart()
                        .matchSubject(false)
                        .effect((game, trigger, ctx) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .ifPresent(src -> src.attachedTo().ifPresent(host ->
                                        game.view().currentCombat()
                                                .filter(c -> c.isCombatant(host.id()))
                                                .ifPresent(c -> {
                                                    boolean isSup = Attributes.EFFECT_LEVEL_SUPERIOR
                                                            .equalsIgnoreCase(src.effectLevel().orElse(null));
                                                    if (isSup && host.optionalInteger(Attributes.BLOOD, 0) >= 1
                                                            && game.view().currentGameAction().isEmpty()) {
                                                        UUID ctrlId = host.controllerId();
                                                        StandardGameActions.openFollowUpPrompt(
                                                                game,
                                                                combatPromptId,
                                                                ctrlId,
                                                                ctrlId,
                                                                null,
                                                                Map.of(Attributes.SOURCE_CARD, src.id().toString()));
                                                    } else {
                                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                                    }
                                                })))))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR, vampireWith("obf"), true))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(
                        id, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithSuperior("obf"), true));
    }

    /**
     * Builds {@code Blood Bond} ({@code 100194}): 2 blood, +1 stealth D action; put this card on
     * any vampire; attached vampire cannot block the acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodBond(String id) {
        return ActionCardHelpers.actionCard(id, "Blood Bond", null, null, 2, 0, false, false)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        return source != null && actor != null && candidateBlocker != null
                                && source.attachedToId().map(candidateBlocker.id()::equals).orElse(false)
                                && Optional.of(actor.id()).equals(source.optionalId(Attributes.TARGET_MINION));
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(game, action, target,
                                                card -> card.set(Attributes.TARGET_MINION, action.actingMinionId())))))
                        .assignable(isVampire())
                        .usable(allOf(readyWithBlood(2), existsViewMatching(isVampire())))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire to place Blood Bond on")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay()
                                                && !v.isAnyContested()
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()));
    }

    /**
     * Builds {@code Blood Feast} ({@code 100200}): cost 1, +1 stealth, archbishop/priscus/cardinal/regent;
     * each ready Sabbat vampire you control gains 1 blood from the blood bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodFeast(String id) {
        return ActionCardHelpers.actionCard(id, "Blood Feast", null, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    UUID ctrlId = action.actingPlayerId();
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(game, v) && hasSect(Sect.SABBAT).test(game, v))
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                                }))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(readyWithBlood(1)));
    }

    /**
     * Builds {@code Blooding} ({@code 100220}): +1 stealth, requires ready Sabbat vampire, max 1
     * per vampire; put on acting vampire, gain 1 blood, vampire is Black Hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blooding(String id) {
        return CardBuilder.create(id)
                .name("Blooding")
                .type(CardTypes.ACTION)
                .attributeEffect(booleanTrueEffect(Card.BLACK_HAND, "Black Hand from Blooding"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    StandardGameActions.gainBloodCapped(action.actingMinion(), 1);
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Bloodwork} ({@code 100225}): requires ready Black Hand vampire; D bleed at +1
     * bleed (excess above 2 ignored); +1 stealth if target Methuselah controls a ready Sabbat
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodwork(String id) {
        return CardBuilder.create(id)
                .name("Bloodwork")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .baseStealth((game, action) -> {
                                    UUID targetPid = action.effectiveTargetPlayerId().orElse(null);
                                    if (targetPid == null) {
                                        return 0;
                                    }
                                    boolean hasSabbat = game.views().anyMatch(v -> isVampire().test(game, v)
                                            && isReady().test(game, v)
                                            && hasSect(Sect.SABBAT).test(game, v)
                                            && targetPid.equals(v.controllerId()));
                                    return hasSabbat ? 1 : 0;
                                })
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.capBleedAmount(action, 2);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(isReadyAndUnlocked()));
    }

    private static AttributeEffect booleanTrueEffect(String attributeName, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null ? current.alter(Boolean.TRUE.toString(), description)
                        : Value.of(Boolean.TRUE.toString(), description);
            }
        };
    }

    /**
     * Builds {@code Brick Laying} ({@code 100253}): {@code [pot]} D lock an ally or younger
     * vampire; {@code [POT]} as above and inflict 1 damage on that minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder brickLaying(String id) {
        BiPredicate<View, View> allyOrYounger = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(actor.game(), v)
                && (isAlly().test(actor.game(), v)
                || (isVampire().test(actor.game(), v)
                && CardRequirements.effectiveCapacityForCardController(
                        actor.game(), v, actor.controllerId()) < ActionCardHelpers.capacityOf(actor)));
        BiPredicate<View, View> havenOnAllyOrYounger = (actor, card) -> card != null
                && card.isInPlay()
                && !card.isAnyContested()
                && card.optionalCard().map(c -> c.hasSubtype("Haven")).orElse(false)
                && card.attachedTo().map(host -> allyOrYounger.test(actor, host)).orElse(false);

        return ActionCardHelpers.actionCard(id, "Brick Laying", "pot", null, 0, false, false)
                .gameAction(brickLayingLockAction(allyOrYounger, false))
                .gameAction(brickLayingLockAction(allyOrYounger, true))
                .gameAction(brickLayingBurnHavenAction(havenOnAllyOrYounger, false))
                .gameAction(brickLayingBurnHavenAction(havenOnAllyOrYounger, true));
    }

    private static GameActionDefinitionBuilder brickLayingLockAction(
            BiPredicate<View, View> targetFilter, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .name(superior
                        ? "Brick Laying [POT] (Lock Ally/Younger Vampire & Inflict 1 Damage)"
                        : "Brick Laying [pot] (Lock Ally/Younger Vampire)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            target.set(Attributes.LOCKED, true);
                            if (superior) {
                                ActionCardHelpers.inflictDamage(game, target, 1);
                            }
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose an ally or younger vampire to lock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> av.subject()
                                .map(actor -> av.game().views()
                                        .filter(v -> targetFilter.test(actor, v))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(superior ? vampireWithSuperior("pot") : vampireWith("pot"))
                .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView_Wave16(targetFilter)));
    }

    private static GameActionDefinitionBuilder brickLayingBurnHavenAction(
            BiPredicate<View, View> havenFilter, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .name(superior
                        ? "Brick Laying [POT] (Burn Haven on Ally/Younger Vampire & Inflict 1 Damage)"
                        : "Brick Laying [pot] (Burn Haven on Ally/Younger Vampire)")
                .action(ActionDefinition.builder()
                        .directed(true)
                        .burnsLocation()
                        .resolveAction((game, action) -> action.targetCard()
                                .filter(View::isInPlay)
                                .ifPresent(haven -> {
                                    View host = haven.attachedTo().orElse(null);
                                    StandardGameActions.burnPermanentToAshHeap(game, haven);
                                    if (superior && host != null && host.isInPlay()) {
                                        ActionCardHelpers.inflictDamage(game, host, 1);
                                    }
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Haven on an ally or younger vampire to burn")
                        .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                        .regions(Region.IN_PLAY)
                        .candidates(av -> av.subject()
                                .map(actor -> av.game().views()
                                        .filter(v -> havenFilter.test(actor, v))
                                        .map(View::id)
                                        .toList())
                                .orElse(List.of()))
                        .build())
                .assignable(superior ? vampireWithSuperior("pot") : vampireWith("pot"))
                .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView_Wave16(havenFilter)));
    }

    private static int lockUpToUnlockedOrun(View subject, int maxToLock) {
        if (subject == null || maxToLock <= 0) {
            return 0;
        }
        int count = 0;
        for (View v : subject.attachedViews()) {
            if (count >= maxToLock) {
                break;
            }
            if (v.isInPlay()
                    && !v.isAnyContested()
                    && "101331".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                    && !v.optionalBoolean(Attributes.LOCKED, false)) {
                v.set(Attributes.LOCKED, true);
                count++;
            }
        }
        return count;
    }

    /**
     * Builds {@code Brutal Influence} ({@code 100263}): 1 blood; {@code [pot]} D bleed at +1
     * bleed (+X bleed by locking X Orun on announcement per {@code [ANK 20221208]}); {@code [POT]}
     * +1 stealth: lock X Orun to move X blood from blood bank to a younger Laibon in uncontrolled.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder brutalInfluence(String id) {
        return ActionCardHelpers.actionCard(id, "Brutal Influence", "pot", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .baseBleed((game, action) -> 1 + (action != null
                                        ? Math.max(0, action.optionalInteger(Attributes.AMOUNT, 0))
                                        : 0))
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many unlocked Orun on this vampire to lock for +1 bleed each")
                                .min(0)
                                .max(av -> av.subject().map(ActionCardHelpers::countUnlockedOrun).orElse(0))
                                .unit("Orun")
                                .build())
                        .evaluate((game, av) -> {
                            int requested = Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0));
                            int locked = av.subject()
                                    .map(actor -> lockUpToUnlockedOrun(actor, requested))
                                    .orElse(0);
                            av.set(Attributes.AMOUNT, locked);
                        })
                        .assignable(vampireWith("pot"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    int requested = Math.max(1, action.optionalInteger(Attributes.AMOUNT,
                                            ActionCardHelpers.countUnlockedOrun(actor)));
                                    int locked = lockUpToUnlockedOrun(actor, requested);
                                    if (locked > 0) {
                                        action.optionalId(Attributes.TARGET_CARD)
                                                .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                                                .ifPresent(unc -> ActionCardHelpers.addBlood(unc, locked));
                                    }
                                }))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(readyWithBlood(1),
                                (game, s) -> ActionCardHelpers.countUnlockedOrun(s) > 0
                                        && !youngerUncontrolledLaibon(game, s).isEmpty()))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how many unlocked Orun to lock to move blood")
                                .min(1)
                                .max(av -> av.subject().map(ActionCardHelpers::countUnlockedOrun).orElse(1))
                                .unit("Orun")
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a younger Laibon in your uncontrolled region")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.subject()
                                        .map(s -> youngerUncontrolledLaibon(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    private static List<CardView> nonLocationEquipmentInHand(Game game, View subject) {
        PlayerView ctrl = game.view().player(subject.controllerId());
        int actorBlood = subject.optionalInteger(Attributes.BLOOD, 0);
        int ctrlPool = ctrl.pool();
        return ctrl.hand().stream()
                .filter(c -> c.optionalCard().map(card -> {
                    if (!CardTypes.EQUIPMENT.equalsIgnoreCase(card.get(Card.TYPE)) || card.isLocation()) {
                        return false;
                    }
                    int pCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
                    int bCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
                    if (ctrlPool < pCost || actorBlood < bCost) {
                        return false;
                    }
                    return card.definedGameActions().isEmpty()
                            || card.definedGameActions().stream().anyMatch(ga -> ga.isAssignable(game, subject));
                }).orElse(false))
                .toList();
    }

    /**
     * Builds {@code 419 Operation} ({@code 100002}): +1 stealth, Osebo; put in play; during your
     * unlock phase move 1 pool from prey to this card or move all counters from this card to your
     * pool; prey can burn the Edge to take counters and burn this card ({@code [ANK 20221011-3]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder operation419(String id) {
        String unlockUseKey = id + ":unlock_used";
        return ActionCardHelpers.actionCard(id, "419 Operation", null, "Osebo", 0, 0, false, false)
                .usesCounters()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> ActionCardHelpers.putActionCardInPlayOnController(game, action, null)))
                        .assignable(vampireOfClan(Clan.OSEBO))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":siphon")
                        .name("419 Operation: Move 1 Pool from Prey to Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(unlockUseKey)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().player(subject.id()).prey() != null
                                && !game.view().player(subject.id()).prey().isOusted()
                                && game.view().player(subject.id()).prey().pool() > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn(unlockUseKey);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            PlayerView prey = ctrl.prey();
                            if (prey != null && !prey.isOusted() && prey.pool() > 0) {
                                StandardGameActions.payPool(game, prey, 1);
                                card.set(Attributes.COUNTERS, card.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":collect")
                        .name("419 Operation: Collect Pool Counters")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, s) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn(unlockUseKey)
                                && Objects.equals(provider.controllerId(), subject.id())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.markUsedThisTurn(unlockUseKey);
                            int n = card.optionalInteger(Attributes.COUNTERS, 0);
                            if (n > 0) {
                                card.set(Attributes.COUNTERS, (String) null);
                                addPool(game.view().player(av.controllerId()), n);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":prey_burn_edge")
                        .name("419 Operation: Burn Edge to Reclaim Pool and Burn Card")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().player(provider.controllerId()).prey() != null
                                && Objects.equals(game.view().player(provider.controllerId()).prey().id(), subject.id())
                                && game.view().hasEdge(subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView prey = game.view().player(av.controllerId());
                            game.view().clearEdge();
                            int n = card.optionalInteger(Attributes.COUNTERS, 0);
                            if (n > 0) {
                                addPool(prey, n);
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                        })));
    }

    /**
     * Builds {@code The Ailing Spirit} ({@code 100030}): {@code [dom]} D bleed +1; {@code [obe]}
     * D bleed +1 (Dementation/mortal/mage get -1 intercept); {@code [OBE]} +1 stealth D take
     * control of a Malkavian, Malkavian antitribu, mortal, or mage until end of turn
     * ({@code [LSJ 20081105]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theAilingSpirit(String id) {
        String obeBleedActionId = id + ":obe_bleed";
        return ActionCardHelpers.actionCard(id, "The Ailing Spirit", "obe dom", null, 0, 0, false, false)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (action == null || blocker == null
                                || !obeBleedActionId.equals(action.definition().id())) {
                            return 0;
                        }
                        boolean penalized = (isVampire().test(game, blocker)
                                && hasDiscipline("dem").test(game, blocker))
                                || (isAlly().test(game, blocker) && isMortalOrMageAlly(blocker));
                        return penalized ? -1 : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("The Ailing Spirit [dom] (+1 Bleed)")
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("dom"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create(obeBleedActionId)
                        .name("The Ailing Spirit [obe] (+1 Bleed, -1 Intercept to [dem]/Mortal/Mage)")
                        .action(ActionDefinition.builder(obeBleedActionId)
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("obe"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("The Ailing Spirit [OBE] (Take Temporary Control)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .filter(t -> t.isInPlay()
                                                && !Objects.equals(action.actingPlayerId(), t.controllerId()))
                                        .ifPresent(t -> {
                                            UUID prevCtrl = t.controllerId();
                                            if (t.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO).isEmpty()) {
                                                t.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, prevCtrl);
                                            }
                                            t.set(Attributes.TEMPORARY_CONTROL_STEALER, action.actingPlayerId());
                                            t.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            t.syncProvidedGameActions();
                                            game.reconcile();
                                        })))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> !ailingSpiritTargets(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Malkavian, Malkavian antitribu, mortal, or mage controlled by another Methuselah")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> ailingSpiritTargets(av.game(), s).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    private static List<View> youngerUncontrolledLaibon(Game game, View subject) {
        int cap = ActionCardHelpers.capacityOf_Wave20(subject);
        return game.view().player(subject.controllerId()).uncontrolled().stream()
                .filter(v -> vampireOfSect(Sect.LAIBON).test(game, v) && ActionCardHelpers.capacityOf_Wave20(v) < cap)
                .map(v -> (View) v)
                .toList();
    }
}
