package net.vekn.vtes.cards.library.master;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasNotClan;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isSlave;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.providerControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.providerInPlay;
import static net.vekn.vtes.cards.CardRequirements.providerNotUsedThisTurn;
import static net.vekn.vtes.cards.CardRequirements.providerUnlocked;
import static net.vekn.vtes.cards.CardRequirements.providerUnlockedControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.armBlackThroneForContract;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.oldestReadyBrujahIds;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (69 cards, alphabetical).
 */
public final class MasterCardsAtoB {

    private MasterCardsAtoB() {
    }

    /**
     * Registers part 1 of MasterCardsAtoB (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100009")
                                        .name("Abombwe")
                                        .type("Master")
                                        .trifle()
                                        .disciplineMasterEffects("abo")
                                        .gameAction(StandardGameActions.disciplineMaster("abo")));

        add(cards, absolutionOfTheDiabolist("100012"));

        add(cards, academiaDeCampeoesSaoPaulo("102368"));

        add(cards, CardBuilder.create("100015")
                                        .name("Academic Hunting Ground")
                                        .type("Master")
                                        .clan("Tremere")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Tremere", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("100017")
                                        .name("Achilles' Heel")
                                        .type("Master")
                                        .clan("Blood Brother")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Blood Brother"))));

        add(cards, CardBuilder.create("100018")
                                        .name("Aching Beauty")
                                        .type("Master")
                                        .clan("Toreador")
                                        .poolCost(2)
                                        .trigger(LibraryActionModifiers.achingBeautyBlockAttemptPoolBurnTrigger())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Toreador")))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(isReady(), hasClan("Toreador")), Region.READY))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

        add(cards, acquiredVentrueAssets("100019"));

        add(cards, CardBuilder.create("100023")
                                        .name("The Admonitions")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, agentOfPower("100025"));

        add(cards, aggressiveTactics("100026"));

        add(cards, alsArmyApparatus("100035"));

        add(cards, CardBuilder.create("100037")
                                        .name("Alamut")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Banu Haqim")
                                        .poolCost(1)
                                        .trigger(LibraryActionModifiers.alamutBleedCountersTrigger())
                                        .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Banu Haqim")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100037:votes")
                                                        .name("Alamut: Burn Counters for +X Votes")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING),
                                                                        (game, subject) -> subject != null
                                                                                        && game.views().anyMatch(v -> v
                                                                                                        .optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                        && !v.isContested()
                                                                                                        && subject.id().equals(
                                                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                                                        .orElse(null))
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        v))))
                                                        .usable((game, provider, subject) -> providerControlledBySubject()
                                                                        .test(game, provider, subject)
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                                        && !v.isContested()
                                                                                                        && av.controllerId()
                                                                                                                        .equals(v.optionalId(
                                                                                                                                        Attributes.CONTROLLER)
                                                                                                                                        .orElse(null))
                                                                                                        && isVampire().test(
                                                                                                                        av.game(),
                                                                                                                        v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                        .min(av -> 1)
                                                                        .max(av -> Math.max(1, av.provider()
                                                                                        .map(p -> p.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0))
                                                                                        .orElse(0)))
                                                                        .unit("counters")
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(alamut -> {
                                                                int available = alamut.optionalInteger(Attributes.COUNTERS, 0);
                                                                int spend = Math.min(available,
                                                                                av.optionalInteger(Attributes.AMOUNT, 0));
                                                                if (spend <= 0) {
                                                                        return;
                                                                }
                                                                alamut.set(Attributes.COUNTERS, available - spend);
                                                                UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                                                game.view().currentReferendum()
                                                                                .ifPresent(ref -> ref.addMinionBonusVotes(
                                                                                                targetId, spend));
                                                        }))));

        add(cards, alvusia("100041"));

        add(cards, CardBuilder.create("100049")
                                        .name("Amusement Park Hunting Ground")
                                        .type("Master")
                                        .clan("Brujah antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Brujah antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, anachronism("100050"));

        add(cards, CardBuilder.create("100052")
                                        .name("The Anarch Free Press")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .unique()
                                        .poolCost(1)
                                        .trigger(LibraryActionModifiers.anarchFreePressHuntTrigger())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyVampireOfSect(Sect.ANARCH)))
                                                        .evaluate((game, av) -> Optional.ofNullable(av.controller())
                                                                        .ifPresent(p -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(game, av, p))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100052:intercept")
                                                        .name("The Anarch Free Press: +1 Intercept")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.INTERCEPT, 1,
                                                                                        "+1 intercept from The Anarch Free Press"))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(allOf(isReadyToReact(), canGainIntercept()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate(av -> av.provider()
                                                                        .ifPresent(p -> p.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("100054")
                                        .name("Anarch Railroad")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.locationStealthUse(
                                                        StandardGameActions.ANARCH_RAILROAD_STEALTH,
                                                        "Anarch Railroad",
                                                        hasSect(Sect.ANARCH),
                                                        false)));

        add(cards, CardBuilder.create("100055")
                                        .name("Anarch Revolt")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100055:unlock_burn")
                                                        .name("Anarch Revolt: Burn 1 Pool")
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
                                                                        && !controlsMinionMatching(
                                                                                        allOf(isReady(), hasSect(Sect.ANARCH)))
                                                                                        .test(game, activePlayer))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.markUsedThisTurn();
                                                                                StandardGameActions.payPool(game, actionView
                                                                                                .controller()
                                                                                                .as(PlayerView.class), 1);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100055:burn")
                                                        .name("Anarch Revolt: Burn")
                                                        .political(ReferendumDefinition.builder("100055:burn")
                                                                        .resolvePassed((game, referendum) -> referendum
                                                                                        .sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card)))
                                                                        .build())
                                                        .assignable(isVampire())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, CardBuilder.create("100058")
                                        .name("Anarch Troublemaker")
                                        .type("Master")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100058:lock_vampires")
                                                        .name("Anarch Troublemaker: Give Control & Lock Vampires")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.view().phase() == Phase.UNLOCK
                                                                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                                                        && isActivePlayer().test(game, subject)
                                                                        && Optional.ofNullable(
                                                                                        game.view().player(subject.id()).prey())
                                                                                        .filter(prey -> !prey.isOusted())
                                                                                        .isPresent())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .selections(0, 2)
                                                                        .maxSelections(av -> {
                                                                                PlayerView prey = av.game().view()
                                                                                                .player(av.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return 0;
                                                                                }
                                                                                int count = (int) av.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY)
                                                                                                .filter(v -> prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                                .filter(v -> isVampire().test(
                                                                                                                av.game(), v))
                                                                                                .count();
                                                                                return Math.min(2, count);
                                                                        })
                                                                        .candidates(av -> {
                                                                                PlayerView prey = av.game().view()
                                                                                                .player(av.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY)
                                                                                                .filter(v -> prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                                .filter(v -> isVampire().test(
                                                                                                                av.game(), v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView ctrl = game.view()
                                                                                                .player(card.controllerId());
                                                                                PlayerView prey = ctrl.prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return;
                                                                                }
                                                                                String raw = actionView.optionalString(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .orElse("");
                                                                                for (String part : raw.split(",")) {
                                                                                        if (!part.isBlank()) {
                                                                                                UUID targetId = UUID.fromString(
                                                                                                                part.trim());
                                                                                                game.views()
                                                                                                                .filter(v -> targetId
                                                                                                                                .equals(v.id()))
                                                                                                                .findFirst()
                                                                                                                .ifPresent(v -> v
                                                                                                                                .set(Attributes.LOCKED,
                                                                                                                                                true));
                                                                                        }
                                                                                }
                                                                                card.set(Attributes.LOCKED, true);
                                                                                card.set(Attributes.CONTROLLER, prey.id());
                                                                                card.revokeProvidedGameActions();
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100058:burn_equipment")
                                                        .name("Anarch Troublemaker: Give Control & Burn Equipment")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.view().phase() == Phase.UNLOCK
                                                                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                                                        && isActivePlayer().test(game, subject)
                                                                        && Optional.ofNullable(
                                                                                        game.view().player(subject.id()).prey())
                                                                                        .filter(prey -> !prey.isOusted())
                                                                                        .filter(prey -> game.views().anyMatch(
                                                                                                        eq -> eq.isInPlay()
                                                                                                                        && eq.optionalCard()
                                                                                                                                        .map(c -> "Equipment"
                                                                                                                                                        .equals(c.get(Card.TYPE)))
                                                                                                                                        .orElse(false)
                                                                                                                        && eq.attachedTo()
                                                                                                                                        .map(host -> prey
                                                                                                                                                        .id()
                                                                                                                                                        .equals(
                                                                                                                                                                        host.optionalId(Attributes.CONTROLLER)
                                                                                                                                                                                        .orElse(null)))
                                                                                                                                        .orElse(false)))
                                                                                        .isPresent())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.IN_PLAY)
                                                                        .candidates(av -> {
                                                                                PlayerView prey = av.game().view()
                                                                                                .player(av.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && v.optionalCard()
                                                                                                                                .map(c -> "Equipment".equals(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                .orElse(false)
                                                                                                                && v.attachedTo()
                                                                                                                                .map(host -> prey.id()
                                                                                                                                                .equals(host.optionalId(
                                                                                                                                                                Attributes.CONTROLLER)
                                                                                                                                                                .orElse(null)))
                                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView ctrl = game.view()
                                                                                                .player(card.controllerId());
                                                                                PlayerView prey = ctrl.prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return;
                                                                                }
                                                                                actionView.optionalId(Attributes.TARGET_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .ifPresent(eq -> eq.burn(
                                                                                                                Region.ASH_HEAP));
                                                                                card.set(Attributes.LOCKED, true);
                                                                                card.set(Attributes.CONTROLLER, prey.id());
                                                                                card.revokeProvidedGameActions();
                                                                                game.reconcile();
                                                                        }))));

        add(cards, ancestorSpirit("100061"));

        add(cards, CardBuilder.create("100067")
                                        .name("Angel of Berlin")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(controlsMinionMatching(allOf(isReady(), isImbued())))));

        add(cards, CardBuilder.create("100070")
                                        .name("Animalism")
                                        .type("Master")
                                        .disciplineMasterEffects("ani")
                                        .gameAction(StandardGameActions.disciplineMaster("ani")));

        add(cards, antediluvianAwakening("100073"));

        add(cards, CardBuilder.create("100081")
                                        .name("Arcane Library")
                                        .type("Master")
                                        .clan("Tremere")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Tremere")))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100081:use")
                                                        .name("Arcane Library: Put Blood on Uncontrolled Tremere")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.INFLUENCE),
                                                                        isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && provider.controllerId().equals(player.id())
                                                                        && existsViewMatching(allOf(
                                                                                        isVampire(),
                                                                                        hasClan("Tremere"),
                                                                                        inRegion(Region.UNCONTROLLED),
                                                                                        (g, v) -> player.id().equals(
                                                                                                        v.controllerId())))
                                                                                        .test(game, subject))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_MINION, hasClan("Tremere")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                StandardGameActions.gainBloodCapped(target, 1);
                                                                        }))));

        add(cards, arcanumChapterhouseAlexandria("100082"));

        add(cards, CardBuilder.create("100085")
                                        .name("Archon Investigation")
                                        .type("Master")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(allOf(
                                                                        canPayPool(3),
                                                                        (game, subject) -> {
                                                                                ActionView action = game.view().currentAction()
                                                                                                .orElse(null);
                                                                                return action != null
                                                                                                && action.actionKind() == ActionKind.BLEED
                                                                                                && action.state() == net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED
                                                                                                && subject != null
                                                                                                && subject.id().equals(action
                                                                                                                .targetPlayerId()
                                                                                                                .orElse(null))
                                                                                                && action.bleedAmount() >= 4;
                                                                        }))
                                                        .evaluate((game, av) -> game.view().currentAction()
                                                                        .ifPresent(action -> {
                                                                                game.queue().push(Events.changeMinionRegion(
                                                                                                action.actingMinionId(),
                                                                                                Region.ASH_HEAP,
                                                                                                net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
                                                                                action.failAction();
                                                                        }))));

        add(cards, theArtHoleNewYork("102369"));

        add(cards, CardBuilder.create("100095")
                                        .name("Art Museum")
                                        .type("Master")
                                        .clan("Toreador")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Toreador")))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100095:use")
                                                        .name("Art Museum: Put Blood on Uncontrolled Toreador")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.INFLUENCE),
                                                                        isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && provider.controllerId().equals(player.id())
                                                                        && existsViewMatching(allOf(
                                                                                        isVampire(),
                                                                                        hasClan("Toreador"),
                                                                                        inRegion(Region.UNCONTROLLED),
                                                                                        (g, v) -> player.id().equals(
                                                                                                        v.controllerId())))
                                                                                        .test(game, subject))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_MINION, hasClan("Toreador")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                StandardGameActions.gainBloodCapped(target, 1);
                                                                        }))));

        add(cards, theArtOfLove("100096"));

        add(cards, theArtOfPain("100098"));

        add(cards, artisticallyInept("100101"));

        add(cards, CardBuilder.create("100104")
                                        .name("Ascendance")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                player.set(Attributes.POOL, player.pool() + 1);
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, CardBuilder.create("100106")
                                        .name("Ashur Tablets")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100108")
                                        .name("Asylum Hunting Ground")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Malkavian", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("100114")
                                        .name("Auspex")
                                        .type("Master")
                                        .disciplineMasterEffects("aus")
                                        .gameAction(StandardGameActions.disciplineMaster("aus")));
    }

    /**
     * Registers part 2 of MasterCardsAtoB (34 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100120")
                                        .name("Aye")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100126")
                                        .name("Backways")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Gangrel")
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        2, controlsMinionMatching(allOf(isReady(), hasClan("Gangrel")))))
                                        .providedGameAction(StandardGameActions.locationStealthUse(
                                                        StandardGameActions.BACKWAYS_STEALTH,
                                                        "Backways",
                                                        hasClan("Gangrel"),
                                                        true)));

        add(cards, CardBuilder.create("102371")
                                        .name("Bar \u00daltimo Trago, Campina Grande")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100135")
                                        .name("The Barrens")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100135:use")
                                                        .name("The Barrens: Discard and Draw")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isActivePlayer(),
                                                                (game, subject) -> subject instanceof PlayerView pv
                                                                                        && !pv.hand().isEmpty()))
                                                        .usable(providerUnlocked())
                                                        .argument(StandardGameActions.handCardArgument(Attributes.TARGET_CARD))
                                                        .evaluate((game, actionView) -> {
                                                                actionView.provider()
                                                                                .ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                                Optional.ofNullable(actionView.controller())
                                                                                .filter(PlayerView.class::isInstance)
                                                                                .map(PlayerView.class::cast)
                                                                                .ifPresent(player -> {
                                                                                        UUID targetCardId = actionView
                                                                                                        .mandatoryId(Attributes.TARGET_CARD);
                                                                                        player.discardCard(targetCardId);
                                                                                        if (!player.library().isEmpty()) {
                                                                                                net.vekn.vtes.events.GameEventHandler
                                                                                                                .enqueueLibraryDraw(
                                                                                                                                game,
                                                                                                                                player.id(),
                                                                                                                                1);
                                                                                        }
                                                                                });
                                                        })));

        add(cards, CardBuilder.create("100136")
                                        .name("Base Hunting Ground")
                                        .type("Master")
                                        .clan("Osebo")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Osebo", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, bastilleOperaHouse("100140"));

        add(cards, CardBuilder.create("100141")
                                        .name("Battle Frenzy")
                                        .type("Master")
                                        .frenzy()
                                        .clan("Osebo")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(controlsReadyClan("Osebo"))));

        add(cards, MasterCardHelpers.clanBloodToUncontrolledMaster(
                                        "100143", "Bay and Howl", "Gangrel antitribu"));

        add(cards, CardBuilder.create("100154")
                                        .name("Bestial Visage")
                                        .type("Master")
                                        .attributeEffect(Attributes.STEALTH, -1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(existsViewMatching(allOf(
                                                                        isVampire(),
                                                                        hasClan("Gangrel antitribu"),
                                                                        anyOf(isReady(), isInTorpor()))))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isVampire(), hasClan("Gangrel antitribu"),
                                                                                        anyOf(isReady(), isInTorpor())),
                                                                        Region.READY, Region.TORPOR))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

        add(cards, CardBuilder.create("100156")
                                        .name("Betrayer")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102287")
                                        .name("Biotech Company Hunting Ground")
                                        .type("Master")
                                        .clan("Hecata")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Hecata", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("100165")
                                        .name("Black Forest Base")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                        hasSect(Sect.SABBAT)))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100165:pol")
                                                        .name("Black Forest Base: Call Referendum (+2 Pool)")
                                                        .political(ReferendumDefinition.builder("100165:pol")
                                                                        .resolvePassed((game, ref) -> ref.callingPlayer()
                                                                                        .ifPresent(p -> p.set(Attributes.POOL,
                                                                                                        p.pool() + 2))))
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn("100165:pol"))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(bfb -> bfb.markUsedThisTurn("100165:pol"))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100165:burn")
                                                        .name("Black Forest Base: Burn Location (Changeling)")
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(bfb -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        bfb))))
                                                        .assignable(allOf(
                                                                        isAlly(),
                                                                        (game, subject) -> subject != null
                                                                                        && subject.optionalCard()
                                                                                                        .map(c -> "Changeling"
                                                                                                                        .equalsIgnoreCase(
                                                                                                                                        c.get(Card.SUBTYPE)))
                                                                                                        .orElse(false)))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && isAlly().test(game, subject)
                                                                        && subject.optionalCard()
                                                                                        .map(c -> "Changeling".equalsIgnoreCase(
                                                                                                        c.get(Card.SUBTYPE)))
                                                                                        .orElse(false))));

        add(cards, CardBuilder.create("102351")
                                        .name("Black Market Cache")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Ravnos")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ravnos"))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.LIBRARY)
                                                                        .selections(0, 3)
                                                                        .candidates(av -> {
                                                                                if (!(av.controller() instanceof PlayerView player)) {
                                                                                        return List.of();
                                                                                }
                                                                                return player.library().stream()
                                                                                                .filter(c -> c.optionalCard()
                                                                                                                .map(card -> "Equipment"
                                                                                                                                .equals(card.get(
                                                                                                                                                Card.TYPE))
                                                                                                                                && !card.isUnique())
                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(cache -> {
                                                                PlayerView player = av.controller().as(PlayerView.class);
                                                                cache.set(Attributes.CONTROLLER, player.id());
                                                                cache.moveTo(Region.IN_PLAY);
                                                                player.attachView(cache);
                                                                game.checkContest(cache);
                                                                String raw = av.optionalString(Attributes.TARGET_CARD)
                                                                                .orElse("");
                                                                int cachedCount = 0;
                                                                if (!raw.isBlank()) {
                                                                        for (String token : raw.split(",")) {
                                                                                String trimmed = token.trim();
                                                                                if (trimmed.isEmpty()) {
                                                                                        continue;
                                                                                }
                                                                                UUID id = UUID.fromString(trimmed);
                                                                                if (game.hasView(id)) {
                                                                                        View equip = game.getView(id);
                                                                                        equip.moveTo(Region.REMOVED);
                                                                                        cache.attachView(equip);
                                                                                        cachedCount++;
                                                                                }
                                                                        }
                                                                }
                                                                player.reconcile();
                                                                player.shuffle(player.library());
                                                                cache.reconcile();
                                                                if (cachedCount == 0 || cache.attachedViews().isEmpty()) {
                                                                        StandardGameActions.burnPermanentToAshHeap(game, cache);
                                                                }
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102351:draw")
                                                        .name("Black Market Cache: Draw Cached Equipment (or Library)")
                                                        .use()
                                                        .optionalLibraryDrawSource()
                                                        .drawReplacementSelfDeclinable(true)
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (!(subject instanceof PlayerView player)
                                                                                || provider == null) {
                                                                        return false;
                                                                }
                                                                return provider.isInPlay()
                                                                                && !provider.isContested()
                                                                                && player.id().equals(provider.controllerId())
                                                                                && !provider.attachedViews().isEmpty();
                                                        })
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .selections(0, 1)
                                                                        .candidates(av -> av.provider()
                                                                                        .map(cache -> cache.attachedViews()
                                                                                                        .stream()
                                                                                                        .map(View::id)
                                                                                                        .toList())
                                                                                        .orElse(List.of()))
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                PlayerView player = av.controller().as(PlayerView.class);
                                                                View cache = av.provider().orElse(null);
                                                                Optional<UUID> chosenOpt = av
                                                                                .optionalId(Attributes.TARGET_CARD);
                                                                if (chosenOpt.isPresent() && game.hasView(chosenOpt.get())) {
                                                                        View equip = game.getView(chosenOpt.get());
                                                                        if (cache != null) {
                                                                                cache.detachView(equip);
                                                                        }
                                                                        equip.set(Attributes.ATTACHED_TO, (String) null);
                                                                        equip.set(Attributes.INDEX, player.hand().size());
                                                                        equip.moveTo(Region.HAND);
                                                                        if (cache != null) {
                                                                                cache.reconcile();
                                                                                if (cache.attachedViews().isEmpty()) {
                                                                                        StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        cache);
                                                                                }
                                                                        }
                                                                        player.reconcile();
                                                                } else {
                                                                        StandardGameActions.declineCurrentDrawReplacement(
                                                                                        player, av);
                                                                }
                                                        })));

        add(cards, CardBuilder.create("100172")
                                        .name("The Black Throne")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Banu Haqim")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Banu Haqim")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100172:votes")
                                                        .name("The Black Throne: Lock for +2 Votes")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING)))
                                                        .usable(providerUnlockedControlledBySubject())
                                                        .evaluate((game, av) -> av.provider().ifPresent(throne -> {
                                                                throne.set(Attributes.LOCKED, true);
                                                                game.view().currentReferendum()
                                                                                .ifPresent(ref -> ref.addPlayerBonusVotes(
                                                                                                av.controllerId(), 2));
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100172:contract_pool")
                                                        .name("The Black Throne: Lock for 1 Pool (Contract Completed)")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()))
                                                        .usable((game, provider, subject) -> providerUnlockedControlledBySubject()
                                                                        .test(game, provider, subject)
                                                                        && provider.optionalBoolean(
                                                                                        Attributes.BLACK_THRONE_CONTRACT_TRIGGERED,
                                                                                        false))
                                                        .evaluate((game, av) -> av.provider().ifPresent(throne -> {
                                                                throne.set(Attributes.LOCKED, true);
                                                                throne.set(Attributes.BLACK_THRONE_CONTRACT_TRIGGERED,
                                                                                (String) null);
                                                                if (av.controller() instanceof PlayerView player
                                                                                && !player.isOusted()) {
                                                                        player.set(Attributes.POOL, player.pool() + 1);
                                                                }
                                                        })))
                                        .trigger(TriggerDefinitionBuilder.create("100172:contract_leave_ready")
                                                        .name("The Black Throne: Contract Target Left Ready")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> {
                                                                UUID leavingId = context.subjectId();
                                                                if (leavingId == null) {
                                                                        return;
                                                                }
                                                                game.views()
                                                                                .filter(v -> leavingId.equals(v.id()))
                                                                                .findFirst()
                                                                                .ifPresent(leaving -> leaving.attachedViews()
                                                                                                .forEach(att -> armBlackThroneForContract(
                                                                                                                game, att)));
                                                        })));

        add(cards, CardBuilder.create("100178")
                                        .name("Bleeding the Vine")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(1))));

        add(cards, blessedResilience("100181"));

        add(cards, CardBuilder.create("100184")
                                        .name("Blessing of the Beast")
                                        .type("Master")
                                        .clan("Ahrimane")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ahrimane"))));

        add(cards, blessingsOfTheLoa("100186"));

        add(cards, blindSpot("100188"));

        add(cards, bloodBuff("100196"));

        add(cards, CardBuilder.create("100199")
                                        .name("Blood Doll")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionMatching(allOf(isVampire(), isReady())))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        isReady(), Region.READY))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION)))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100199:blood_to_pool")
                                                        .name("Blood Doll: Move 1 Blood to Pool")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                        inPhase(Phase.MASTER),
                                                                        inWindow(GameWindow.MASTER_PHASE),
                                                                        isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                actionView.subject().ifPresent(host -> {
                                                                                        StandardGameActions.payBlood(host, 1);
                                                                                        if (host.controller() instanceof PlayerView ctrl) {
                                                                                                ctrl.set(Attributes.POOL, ctrl
                                                                                                                .pool() + 1);
                                                                                        }
                                                                                });
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100199:pool_to_blood")
                                                        .name("Blood Doll: Move 1 Pool to Blood")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                        inPhase(Phase.MASTER),
                                                                        inWindow(GameWindow.MASTER_PHASE),
                                                                        isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && subject.controller() instanceof PlayerView ctrl
                                                                        && ctrl.pool() >= 1
                                                                        && subject.optionalInteger(Attributes.BLOOD,
                                                                                        0) < subject
                                                                                                        .optionalInteger(
                                                                                                                        Attributes.CAPACITY,
                                                                                                                        0))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                actionView.subject().ifPresent(host -> {
                                                                                        if (host.controller() instanceof PlayerView ctrl
                                                                                                        && ctrl.pool() >= 1) {
                                                                                                StandardGameActions.payPool(
                                                                                                                game, ctrl, 1);
                                                                                                StandardGameActions
                                                                                                                .gainBloodCapped(
                                                                                                                                host,
                                                                                                                                1);
                                                                                        }
                                                                                });
                                                                        }))));

        add(cards, bloodPuppy("100207"));

        add(cards, CardBuilder.create("100216")
                                        .name("Blood Turnip")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyVampireOfSect(Sect.ANARCH))));

        add(cards, bloodingByTheCode("100221"));

        add(cards, CardBuilder.create("100242")
                                        .name("Bounty")
                                        .type("Master")
                                        .poolCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, brainwash("100245"));

        add(cards, CardBuilder.create("100247")
                                        .name("Bravo")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster()));

        add(cards, CardBuilder.create("102236")
                                        .name("The British Museum, London")
                                        .type("Master")
                                        .location()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("100258")
                                        .name("Brothers Grimm")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100260")
                                        .name("Brujah Debate")
                                        .type("Master")
                                        .clan("Brujah")
                                        .poolCost(1)
                                        .combatModifier(LibraryActionModifiers.brujahDebateStrength())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Brujah")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100260:lock_brujah")
                                                        .name("Brujah Debate: Lock Oldest Brujah")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()
                                                                                        && controlsReadyClan("Brujah")
                                                                                                        .test(game, subject)))
                                                        .usable((game, provider, subject) -> providerInPlay().test(game,
                                                                        provider, subject)
                                                                        && providerNotUsedThisTurn("100260:lock").test(game,
                                                                                        provider, subject))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> oldestReadyBrujahIds(
                                                                                        av.game(), av.controllerId()))
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(
                                                                                p -> p.markUsedThisTurn("100260:lock"));
                                                                View target = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                target.set(Attributes.LOCKED, true);
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100260:burn")
                                                        .name("Brujah Debate: Burn")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card))))
                                                        .assignable(allOf(isMinion(), hasNotClan("Ventrue")))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(providerInPlay())));

        add(cards, CardBuilder.create("100261")
                                        .name("Brujah Frenzy")
                                        .type("Master")
                                        .frenzy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, burdenTheMind("100268"));

        add(cards, bureaucraticOverload("100269"));

        add(cards, CardBuilder.create("102311")
                                        .name("Burial Site Hunting Ground")
                                        .type("Master")
                                        .path("Death and the Soul")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.huntingGroundPlay(
                                                        2,
                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                        hasPath("Death and the Soul")))))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));
    }

private static final String CLAN_GARGOYLE = "Gargoyle";

/**
     * Builds {@code Absolution of the Diabolist} ({@code 100012}): 1 pool, out-of-turn; requires
     * ready Justicar or Inner Circle; cancels an active blood hunt referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder absolutionOfTheDiabolist(String id) {
        return MasterCardHelpers.masterCard(id, "Absolution of the Diabolist", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .usable(allOf(canPayPool(1),
                                controlsMinionMatching(allOf(isReady(), isVampire(),
                                        hasAnyTitle(Title.INNER_CIRCLE, Title.JUSTICAR))),
                                MasterCardHelpers.hasActiveBloodHunt()))
                        .evaluate((game, av) -> game.view().currentReferendum()
                                .ifPresent(ReferendumView::failFromEffect)));
    }

/**
     * Builds {@code Academia de Campeões, São Paulo} ({@code 102368}): Brujah unique location;
     * during your discard phase, lock to move up to 2 combat cards requiring Potence from your
     * ash heap to the bottom of your library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder academiaDeCampeoesSaoPaulo(String id) {
        Predicate<Card> potCombat = c -> MasterCardHelpers.hasCardType(c, "Combat") && MasterCardHelpers.requiresDiscipline(c, Disciplines.POTENCE);
        return CardBuilder.create(id)
                .name("Academia de Campe\u00f5es, S\u00e3o Paulo")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_BRUJAH)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(MasterCardHelpers.CLAN_BRUJAH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":recycle")
                        .name("Academia de Campe\u00f5es: Move up to 2 [pot] Combat Cards to Bottom of Library")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.DISCARD), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && !ashHeapMatching(game, subject.id(), potCombat).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(1, 2)
                                .candidates(av -> ashHeapMatching(av.game(), av.controllerId(), potCombat))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            List<UUID> chosen = MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse(""));
                            int moved = 0;
                            for (UUID cid : chosen) {
                                if (moved >= 2) {
                                    break;
                                }
                                CardView card = MasterCardHelpers.findCardView(game, cid).orElse(null);
                                if (card != null
                                        && card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                        && card.optionalCard().filter(potCombat).isPresent()) {
                                    MasterCardHelpers.moveToBottomOfLibrary(ctrl, card);
                                    moved++;
                                }
                            }
                            if (moved > 0) {
                                loc.set(Attributes.LOCKED, true);
                            }
                        })));
    }

/**
     * Builds {@code Acquired Ventrue Assets} ({@code 100019}): Giovanni; enters play with 1 blood
     * per Giovanni you control; during your master phase, move 1 blood to a Giovanni you control
     * (burn if 0); any non-Ventrue minion can burn as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder acquiredVentrueAssets(String id) {
        return CardBuilder.create(id)
                .name("Acquired Ventrue Assets")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan("Giovanni"))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int giovanniCount = (int) game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && vampireOfClan("Giovanni").test(game, v))
                                    .count();
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (giovanniCount <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, giovanniCount);
                                }
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Acquired Ventrue Assets: Move 1 Blood to Giovanni")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && vampireOfClan("Giovanni").test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfClan("Giovanni").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int remaining = card.optionalInteger(Attributes.BLOOD, 0);
                            if (remaining <= 0) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(vamp -> {
                                        StandardGameActions.gainBloodCapped(vamp, 1);
                                        if (remaining - 1 <= 0) {
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                        } else {
                                            card.set(Attributes.BLOOD, remaining - 1);
                                        }
                                    });
                        })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Acquired Ventrue Assets",
                        allOf(isMinion(), not(hasClan("Ventrue"))), 0));
    }

/**
     * Builds {@code Agent of Power} ({@code 100025}): unique, Master: Discipline, Trifle; put on a
     * vampire you control and choose a Discipline to gain +1 level; burns during your discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder agentOfPower(String id) {
        return CardBuilder.create(id)
                .name("Agent of Power")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .disciplineMaster()
                .trifle()
                .attributeEffect(MasterCardHelpers.dynamicChosenDisciplineEffect("Agent of Power"))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_burn")
                        .onPhaseBegin(Phase.DISCARD)
                        .effect((game, trigger, context) -> {
                            UUID activeId = game.view().activePlayerId();
                            game.views()
                                    .filter(v -> v.isInPlay()
                                            && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .filter(v -> Objects.equals(
                                            activeId, v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .toList()
                                    .forEach(card -> {
                                        card.moveTo(Region.ASH_HEAP);
                                        game.reconcile();
                                    });
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsMinionMatching(allOf(isVampire(), anyOf(isReady(), isInTorpor()))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> controlledVampiresInPlay(av.game(), av.controllerId()))
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .options(MasterCardHelpers.VAMPIRE_DISCIPLINE_OPTIONS)
                                .build()
                                .withDescription("Choose a Discipline"))
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                            String discipline = av.mandatoryString(Attributes.OPTION);
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(card -> card.set(Attributes.OPTION, discipline));
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code Aggressive Tactics} ({@code 100026}): cost 2 pool; put in play on a chosen
     * Methuselah (-1 hand size); any vampire can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder aggressiveTactics(String id) {
        return CardBuilder.create(id)
                .name("Aggressive Tactics")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .attributeEffect(Attributes.HAND_SIZE, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(2))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_PLAYER)
                                .filter(game::hasView)
                                .map(id2 -> game.view().player(id2))
                                .ifPresent(target -> StandardGameActions.putPlayedMasterInPlay(game, av, target))))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Aggressive Tactics", isVampire(), 0));
    }

/**
     * Builds {@code Al's Army Apparatus} ({@code 100035}): Brujah unique location; during your
     * minion phase, lock to search your library for a weapon, move it to your hand, shuffle,
     * and discard 1 card afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder alsArmyApparatus(String id) {
        return CardBuilder.create(id)
                .name("Al's Army Apparatus")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_BRUJAH)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(MasterCardHelpers.CLAN_BRUJAH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":search_weapon")
                        .name("Al's Army Apparatus: Search Library for Weapon")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && !MasterCardHelpers.libraryMatching(game, subject.id(), MasterCardsAtoB::isWeaponCard).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> MasterCardHelpers.libraryMatching(av.game(), av.controllerId(), MasterCardsAtoB::isWeaponCard))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 1)
                                .candidates(av -> MasterCardHelpers.handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            loc.set(Attributes.LOCKED, true);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                                    .ifPresent(weapon -> {
                                        weapon.moveTo(Region.HAND);
                                        ctrl.reconcile();
                                    });
                            ctrl.shuffle(ctrl.library());
                            MasterCardHelpers.discardOneChosenOrFirst(game, ctrl, av.optionalId(Attributes.TARGET_CARD_2).orElse(null));
                        })));
    }

/**
     * Builds {@code Alvusia} ({@code 100041}): Tremere unique master; enters play with 1 counter
     * per Tremere and Gargoyle you control; during an action burn 1 counter to give a slave
     * Gargoyle you control +1 bleed or +1 strength; gains 1 counter when a Tremere or Gargoyle
     * enters play during your influence phase; burns if it has 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder alvusia(String id) {
        return CardBuilder.create(id)
                .name("Alvusia")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_TREMERE)
                .attributeEffect(MasterCardHelpers.actionScopedStrengthEffect(id, "Alvusia"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(MasterCardHelpers.CLAN_TREMERE))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int count = (int) game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && v.isInPlay() && !v.isContested()
                                            && isVampire().test(game, v)
                                            && (hasClan(MasterCardHelpers.CLAN_TREMERE).test(game, v)
                                                    || hasClan(CLAN_GARGOYLE).test(game, v)))
                                    .count();
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (count <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, count);
                                }
                            });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":influence_counter")
                        .onPhaseEnd(Phase.INFLUENCE)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (src == null || !src.isInPlay() || src.isContested()) {
                                return;
                            }
                            UUID ctrlId = src.controllerId();
                            int current = (int) game.views()
                                    .filter(v -> ctrlId.equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && isVampire().test(game, v)
                                            && (hasClan(MasterCardHelpers.CLAN_TREMERE).test(game, v)
                                                    || hasClan(CLAN_GARGOYLE).test(game, v)))
                                    .count();
                            int prev = src.optionalInteger(Attributes.INDEX, current);
                            if (current > prev) {
                                src.set(Attributes.BLOOD, src.optionalInteger(Attributes.BLOOD, 0) + (current - prev));
                            }
                            src.set(Attributes.INDEX, current);
                        }))
                .providedGameAction(MasterCardHelpers.counterBuffAction(
                        id + ":buff",
                        "Alvusia: Burn Counter for +1 Bleed or +1 Strength",
                        (game, v) -> isReady().test(game, v)
                                && vampireOfClan(CLAN_GARGOYLE).test(game, v)
                                && isSlave().test(game, v)));
    }

/**
     * Builds {@code Anachronism} ({@code 100050}): 1 pool; attach to a vampire with capacity
     * above 6; burns ranged weapons currently on that vampire (except Ivory Bow).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder anachronism(String id) {
        return MasterCardHelpers.masterCard(id, "Anachronism", null, 1, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(1), (game, s) -> !vampiresWithCapacityAbove(game, 6).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> vampiresWithCapacityAbove(av.game(), 6).stream()
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                .ifPresent(target -> {
                                    List<View> rangedWeapons = target.attachedViews().stream()
                                            .filter(v -> v.isInPlay()
                                                    && !"101015".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                                    && v.optionalCard()
                                                            .flatMap(Card::weaponDefinition)
                                                            .map(wd -> wd.weaponType()
                                                                    == WeaponDefinition.WeaponType.RANGED)
                                                            .orElse(false))
                                            .toList();
                                    rangedWeapons.forEach(w -> StandardGameActions.burnPermanentToAshHeap(game, w));
                                    MasterCardHelpers.attachMasterToView(game, av, target, null);
                                })));
    }

/**
     * Builds {@code Ancestor Spirit} ({@code 100061}): unique master; put on a Laibon with capacity
     * above 4; gets +1 bleed and +1 vote in any referendum he or she calls (enforced in
     * {@link net.vekn.vtes.views.ReferendumView}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ancestorSpirit(String id) {
        BiPredicate<Game, View> validHost = allOf(
                isVampire(), hasSect(Sect.LAIBON), hasMinCapacity(5), anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Ancestor Spirit")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, net.vekn.vtes.views.ReferendumView referendum,
                            View source, View minion) {
                        return referendum.callingMinionId().map(minion.id()::equals).orElse(false)
                                && source.optionalId(Attributes.ATTACHED_TO).map(minion.id()::equals).orElse(false)
                                ? 1
                                : 0;
                    }
                })
                .gameAction(MasterCardHelpers.attachMasterToMinion(validHost, false));
    }

/**
     * Builds {@code Antediluvian Awakening} ({@code 100073}): unique master; during each
     * Methuselah's unlock phase, that Methuselah burns 1 pool unless they burn a vampire they
     * control with capacity 4 or more to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder antediluvianAwakening(String id) {
        return CardBuilder.create(id)
                .name("Antediluvian Awakening")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Antediluvian Awakening: Burn 1 Pool")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_burn")
                                && subject instanceof PlayerView active
                                && !active.isOusted())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_burn");
                            PlayerView active = game.view().player(av.controllerId());
                            if (!active.isOusted()) {
                                MasterCardHelpers.burnPool(game, active, 1);
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":sacrifice")
                        .name("Antediluvian Awakening: Burn Capacity 4+ Vampire to Burn This Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                        && v.isInPlay() && !v.isContested()
                                        && isVampire().test(game, v)
                                        && hasMinCapacity(4).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && v.isInPlay() && !v.isContested()
                                                && isVampire().test(av.game(), v)
                                                && hasMinCapacity(4).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(vid -> MasterCardHelpers.findView(game, vid))
                                .ifPresent(vamp -> {
                                    game.queue().push(Events.changeMinionRegion(
                                            vamp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                }))));
    }

/**
     * Builds {@code Arcanum Chapterhouse, Alexandria} ({@code 100082}): unique location; predator
     * and prey each burn 1 pool during their unlock phase for each Hunting Ground they control;
     * any minion can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder arcanumChapterhouseAlexandria(String id) {
        return CardBuilder.create(id)
                .name("Arcanum Chapterhouse, Alexandria")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Arcanum Chapterhouse, Alexandria: Burn Pool for Hunting Grounds")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.isUsedThisTurn(id + ":unlock_burn")
                                    || !(subject instanceof PlayerView active) || active.isOusted()) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(provider.controllerId());
                            if (!active.id().equals(ctrl.predator().id()) && !active.id().equals(ctrl.prey().id())) {
                                return false;
                            }
                            return game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                    && active.id().equals(v.controllerId())
                                    && v.optionalCard().map(Card::isHuntingGround).orElse(false));
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_burn");
                            PlayerView active = game.view().player(av.controllerId());
                            int hgCount = (int) game.views()
                                    .filter(v -> v.isInPlay() && !v.isContested()
                                            && active.id().equals(v.controllerId())
                                            && v.optionalCard().map(Card::isHuntingGround).orElse(false))
                                    .count();
                            if (hgCount > 0) {
                                StandardGameActions.payPool(game, active, hgCount);
                            }
                            game.reconcile();
                        })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Arcanum Chapterhouse, Alexandria", isMinion(), 0));
    }

/**
     * Builds {@code Artistically Inept} ({@code 100101}): 1 pool, Brujah; attach to ready Brujah
     * (Toreador cannot block; Toreador may burn as D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder artisticallyInept(String id) {
        return MasterCardHelpers.masterCard(id, "Artistically Inept", "Brujah", 1, false, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(1, controlsReadyClan("Brujah"),
                        (game, v) -> isReady().test(game, v) && hasClan("Brujah").test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Artistically Inept")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(vampireOfClan("Toreador"))
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()));
    }

private static List<UUID> ashHeapMatching(Game game, UUID playerId, Predicate<Card> pred) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().filter(pred).isPresent())
                .map(View::id)
                .toList();
    }

/**
     * Builds {@code Bastille Opera House} ({@code 100140}): unique location; lock during polling
     * step of a political action to get +1 vote per ready Daughter of Cacophony you control, or
     * if you control none, lock and burn this location for +1 vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bastilleOperaHouse(String id) {
        return CardBuilder.create(id)
                .name("Bastille Opera House")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Bastille Opera House: Cast Direct Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveReferendum(), inReferendumState(ReferendumState.POLLING)))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject))
                        .argument(OptionChoiceArgument.builder(Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                                        new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            UUID ctrlId = av.controllerId();
                            int daughters = (int) game.views()
                                    .filter(v -> ctrlId.equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && vampireOfClan(MasterCardHelpers.CLAN_DAUGHTER).test(game, v))
                                    .count();
                            VoteSide side = VoteSide.valueOf(av.mandatoryString(Attributes.VOTE_SIDE).toUpperCase());
                            loc.set(Attributes.LOCKED, true);
                            int votes = daughters > 0 ? daughters : 1;
                            game.view().currentReferendum().ifPresent(ref ->
                                    ref.castDirectVotes(ctrlId, loc.id(), side, votes));
                            if (daughters <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            }
                        })));
    }

/**
     * Builds {@code Blessed Resilience} ({@code 100181}): move a vampire in your ash heap with
     * superior Fortitude {@code [FOR]} and superior Necromancy {@code [NEC]} to your ready region
     * with 0 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blessedResilience(String id) {
        BiPredicate<Game, View> ashHeapForNecVamp = (game, v) -> isVampire().test(game, v)
                && inRegion(Region.ASH_HEAP).test(game, v)
                && vampireWithAllSuperior("for", "nec").test(game, v);
        return CardBuilder.create(id)
                .name("Blessed Resilience")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId()) && ashHeapForNecVamp.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && ashHeapForNecVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(vamp -> {
                                        vamp.set(Attributes.BLOOD, 0);
                                        vamp.set(Attributes.LOCKED, false);
                                        vamp.moveTo(Region.READY);
                                        game.reconcile();
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Blessings of the Loa} ({@code 100186}): Samedi unique master (burn option);
     * Samedi you control with capacity 4 or more get +1 bleed against your prey for each vampire
     * in torpor your prey controls.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blessingsOfTheLoa(String id) {
        return CardBuilder.create(id)
                .name("Blessings of the Loa")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_SAMEDI)
                .burnOption()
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
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        Game game = provider.game();
                        if (game == null) {
                            return false;
                        }
                        View actor = action.actingMinion().orElse(null);
                        if (actor == null || !Objects.equals(provider.controllerId(), actor.controllerId())) {
                            return false;
                        }
                        if (!vampireOfClan(MasterCardHelpers.CLAN_SAMEDI).test(game, actor) || !hasMinCapacity(4).test(game, actor)) {
                            return false;
                        }
                        PlayerView prey = MasterCardHelpers.preyOf(game, provider.controllerId()).orElse(null);
                        return prey != null && Objects.equals(prey.id(), action.targetPlayerId().orElse(null));
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        Game game = provider.game();
                        PlayerView prey = MasterCardHelpers.preyOf(game, provider.controllerId()).orElse(null);
                        if (prey == null) {
                            return current;
                        }
                        int torporCount = (int) game.views()
                                .filter(v -> prey.id().equals(v.controllerId())
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                        && isVampire().test(game, v))
                                .count();
                        if (torporCount <= 0) {
                            return current;
                        }
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + torporCount), "+" + torporCount + " bleed from Blessings of the Loa");
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }
                })
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, controlsReadyClan(MasterCardHelpers.CLAN_SAMEDI)));
    }

/**
     * Builds {@code Blind Spot} ({@code 100188}): choose a vampire you control and an ally or
     * younger vampire controlled by prey — marks prey's minion so it cannot block or play
     * reactions against that vampire this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blindSpot(String id) {
        return MasterCardHelpers.masterCard(id, "Blind Spot", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !controlledReadyVampires(game, MasterCardHelpers.playerIdOf(s)).isEmpty()
                                && !preyMinions(game, MasterCardHelpers.playerIdOf(s)).isEmpty())
                        .argument(controlledReadyVampireArg(Attributes.TARGET_MINION))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> preyMinions(av.game(), av.controllerId()).stream()
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION_2)
                                .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                .ifPresent(target -> {
                                    target.set(Attributes.CANNOT_BLOCK_VAMPIRES, true);
                                    av.optionalId(Attributes.TARGET_MINION)
                                            .ifPresent(aid -> target.set(Attributes.OPTION, "blindSpot:" + aid));
                                })));
    }

/**
     * Builds {@code Blood Buff} ({@code 100196}): Trifle, Blood Brother; put on a ready Blood Brother
     * you control for +1 level of Sanguinus {@code [san]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodBuff(String id) {
        BiPredicate<Game, View> validHost = allOf(isVampire(), hasClan("Blood Brother"), isReady());
        return CardBuilder.create(id)
                .name("Blood Buff")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .clan("Blood Brother")
                .disciplineEffect("san")
                .gameAction(MasterCardHelpers.attachMasterToMinion(validHost, true));
    }

/**
     * Builds {@code Blood Puppy} ({@code 100207}): unique master, 2 pool; enters play with 3 blood
     * from the blood bank; during your unlock phase move 1 blood to pool, add 1 blood from bank,
     * or burn to move all blood to pool; any minion can burn it as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodPuppy(String id) {
        return CardBuilder.create(id)
                .name("Blood Puppy")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(2))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                card.set(Attributes.BLOOD, 3);
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_use")
                        .name("Blood Puppy: Unlock Phase Blood Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("TO_POOL", "Move 1 blood to your pool"),
                                        new ArgumentPromptSpec.OptionItem("FROM_BANK", "Add 1 blood from blood bank"),
                                        new ArgumentPromptSpec.OptionItem("BURN_ALL", "Burn Blood Puppy for all blood as pool")))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            String opt = av.mandatoryString(Attributes.OPTION).toUpperCase();
                            int blood = card.optionalInteger(Attributes.BLOOD, 0);
                            card.set(Attributes.LOCKED, true);
                            if ("FROM_BANK".equals(opt)) {
                                card.set(Attributes.BLOOD, blood + 1);
                            } else if ("BURN_ALL".equals(opt)) {
                                MasterCardHelpers.gainPool(ctrl, blood);
                                card.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else if (blood > 0) {
                                MasterCardHelpers.gainPool(ctrl, 1);
                                card.set(Attributes.BLOOD, blood - 1);
                            }
                        })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(id + ":burn", "Burn Blood Puppy", isMinion(), 0, null));
    }

/**
     * Builds {@code Blooding by the Code} ({@code 100221}): Salubri antitribu, cost 1 pool; attach
     * to a Salubri antitribu you control (max 1): +1 Valeren, +1 strength, +1 capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodingByTheCode(String id) {
        return CardBuilder.create(id)
                .name("Blooding by the Code")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan("Salubri antitribu")
                .poolCost(1)
                .disciplineEffect(Disciplines.VALEREN)
                .attributeEffect(Attributes.STRENGTH, 1)
                .attributeEffect(Attributes.CAPACITY, 1)
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id, 1, "Salubri antitribu",
                        allOf(isReady(), vampireOfClan("Salubri antitribu")), 1));
    }

/**
     * Builds {@code Brainwash} ({@code 100245}): attach to an uncontrolled minion in prey's
     * uncontrolled region (no transfers allowed; any minion may burn as +1 stealth D action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder brainwash(String id) {
        return MasterCardHelpers.masterCard(id, "Brainwash", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> !game.view().player(MasterCardHelpers.playerIdOf(s)).prey().uncontrolled().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().view().player(av.controllerId()).prey()
                                        .uncontrolled().stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                .ifPresent(unc -> MasterCardHelpers.attachMasterToView(game, av, unc, null))))
                .providedGameAction(MasterCardHelpers.burnMasterAsAction(id, "Brainwash", 1, true));
    }

/**
     * Builds {@code Burden the Mind} ({@code 100268}): 1 pool; attach to any minion; attached
     * minion may burn this card and unlock as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder burdenTheMind(String id) {
        return MasterCardHelpers.masterCard(id, "Burden the Mind", null, 1, false, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(1, null, (game, v) -> isReady().test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Burden the Mind: Burn Card and Unlock")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    MasterCardHelpers.findActionSource(game, action)
                                            .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src));
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

/**
     * Builds {@code Bureaucratic Overload} ({@code 100269}): Unique; put in play; political
     * actions cost 1 additional blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bureaucraticOverload(String id) {
        return MasterCardHelpers.masterCard(id, "Bureaucratic Overload", null, 0, true, false, false, false)
                .costModifier(ctx -> ctx != null && ctx.card() != null
                        && ctx.card().get(Card.TYPE) != null
                        && ctx.card().get(Card.TYPE).contains("Political Action")
                        ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(0, null));
    }

private static EntityChoiceArgument controlledReadyVampireArg(String attr) {
        return EntityChoiceArgument.builder(attr)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> controlledReadyVampires(av.game(), av.controllerId())
                        .stream().map(View::id).toList())
                .build();
    }

private static List<View> controlledReadyVampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && isReady().test(game, v) && isVampire().test(game, v))
                .toList();
    }

private static List<UUID> controlledVampiresInPlay(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

private static boolean isWeaponCard(Card c) {
        return c != null && c.weaponDefinition().isPresent();
    }

private static List<View> otherPlayersAllies(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !controllerId.equals(v.controllerId())
                        && isReady().test(game, v) && isAlly().test(game, v))
                .toList();
    }

private static List<View> preyMinions(Game game, UUID controllerId) {
        UUID preyId = game.view().player(controllerId).prey().id();
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && preyId.equals(v.controllerId())
                        && isReady().test(game, v) && isMinion().test(game, v))
                .toList();
    }

/**
     * Builds {@code The Art Hole, New York} ({@code 102369}): unique location, cost 1 pool,
     * requires ready Primogen; after a Primogen you control performs a successful action, lock to
     * unlock that Primogen; titled Camarilla vampires can steal as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theArtHoleNewYork(String id) {
        BiPredicate<Game, View> actionSucceeded = (game, s) -> game.view().currentAction()
                .flatMap(ActionView::outcome)
                .map(o -> o == ActionOutcome.SUCCESSFUL)
                .orElse(false);
        return CardBuilder.create(id)
                .name("The Art Hole, New York")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(
                        1, controlsMinionMatching(allOf(isReady(), vampireWithTitle(Title.PRIMOGEN)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_primogen")
                        .name("The Art Hole, New York: Unlock Primogen")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> action.actingMinion()
                                        .ifPresent(actor -> actor.set(Attributes.LOCKED, false))))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(isReady(), isLocked(), isActingMinion(), actionSucceeded))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(loc -> loc.set(Attributes.LOCKED, true))))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal The Art Hole, New York",
                        allOf(isVampire(), isTitled(), hasSect(Sect.CAMARILLA)), null));
    }

/**
     * Builds {@code The Art of Love} ({@code 100096}): Toreador antitribu; take control of an
     * ally controlled by another Methuselah until end of turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theArtOfLove(String id) {
        return MasterCardHelpers.masterCard(id, "The Art of Love", "Toreador antitribu", 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(controlsReadyClan("Toreador antitribu"),
                                (game, s) -> !otherPlayersAllies(game, MasterCardHelpers.playerIdOf(s)).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> otherPlayersAllies(av.game(), av.controllerId())
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                .ifPresent(ally -> {
                                    ally.set(Attributes.CONTROLLER, av.controllerId());
                                    game.reconcile();
                                })));
    }

/**
     * Builds {@code The Art of Pain} ({@code 100098}): Toreador antitribu, unique, cost 2 pool;
     * attach to a ready Toreador antitribu -> +2 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theArtOfPain(String id) {
        return CardBuilder.create(id)
                .name("The Art of Pain")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan("Toreador antitribu")
                .poolCost(2)
                .attributeEffect(Attributes.STRENGTH, 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(2), controlsReadyClan("Toreador antitribu")))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && vampireOfClan("Toreador antitribu").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView)
                                .ifPresent(vamp -> StandardGameActions.putPlayedMasterInPlay(game, av, vamp))));
    }

private static List<View> vampiresWithCapacityAbove(Game game, int minExclusive) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isVampire().test(game, v) && MasterCardHelpers.capacityOf(v) > minExclusive)
                .toList();
    }
}
