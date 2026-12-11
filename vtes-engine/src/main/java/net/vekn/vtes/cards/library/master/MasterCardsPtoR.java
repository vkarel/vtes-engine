package net.vekn.vtes.cards.library.master;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionsMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.armBlackThroneForContract;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (86 cards, alphabetical).
 */
public final class MasterCardsPtoR {

    private MasterCardsPtoR() {
    }

    /**
     * Registers part 1 of MasterCardsPtoR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101344")
                                        .name("Palace Hunting Ground")
                                        .type("Master")
                                        .clan("Guruhi")
                                        .poolCost(1)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Guruhi", 1))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood(
                                                        allOf(hasClan("Guruhi"), canPayBlood(1)))));

        add(cards, palavraSagradaRioDeJaneiro("102387"));

        add(cards, pallaGrande("101346"));

        add(cards, CardBuilder.create("101347")
                                        .name("Pallid")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101350")
                                        .name("Papillon")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .poolCost(3)
                                        .gameAction(StandardGameActions.huntingGroundPlay(
                                                        3,
                                                        controlsMinionMatching(allOf(
                                                                        isReady(),
                                                                        isVampire(),
                                                                        hasAnyTitle(Title.BARON, Title.PRINCE,
                                                                                        Title.ARCHBISHOP)))))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood(isTitled(), 2)));

        add(cards, CardBuilder.create("101351")
                                        .name("Paragon")
                                        .type("Master")
                                        .clan("Ventrue")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ventrue"))));

        add(cards, parisOperaHouse("101352"));

        add(cards, CardBuilder.create("101354")
                                        .name("Park Hunting Ground")
                                        .type("Master")
                                        .clan("Ravnos")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Ravnos", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("101355")
                                        .name("The Parthenon")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.parthenonExtraMaster()));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101358", "The Path of Blood", "Banu Haqim", "qui", false));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101359", "The Path of Bone", "Giovanni", "nec", false));

        add(cards, CardBuilder.create("101360")
                                        .name("Path of Death and the Soul")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, pathOfEvilRevelations("101361"));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101362", "The Path of Harmony", "Ahrimane", "spi", false));

        add(cards, CardBuilder.create("101363")
                                        .name("The Path of Lilith")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101364", "The Path of Metamorphosis", "Tzimisce", "vic", false));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101365", "The Path of Night", "Lasombra", "obt", false));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101366", "The Path of Paradox", "Ravnos", "chi", false));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101367", "The Path of Retribution", "Salubri antitribu", "val", false));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101368", "The Path of Service", "Gargoyle", "vis", true));

        add(cards, CardBuilder.create("101369")
                                        .name("The Path of Tears")
                                        .type("Master")
                                        .clan("Salubri")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Salubri")))));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101370", "The Path of the Feral Heart", "Gangrel antitribu", "pro", false));

        add(cards, CardBuilder.create("101372")
                                        .name("Path of the Void")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, MasterCardHelpers.pathCostReductionMaster(
                                        "101373", "The Path of Typhon", "Ministry", "ser", false));

        add(cards, pentexLovesYou("101383"));

        add(cards, CardBuilder.create("101384")
                                        .name("Pentex\u2122 Subversion")
                                        .type("Master")
                                        .unique()
                                        .poolCost(2)
                                        .actionModifier(LibraryActionModifiers.attachedHostCannotBlock())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(2),
                                                                        (game, subject) -> game != null && game.views()
                                                                                        .anyMatch(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                                        && isMinion().test(game,
                                                                                                                        v))))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        isReady(), Region.READY))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> actionView
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(host -> {
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                host.attachView(card);
                                                                                                game.checkContest(card);
                                                                                                game.reconcile();
                                                                                        }))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101384:burn")
                                                        .name("Pentex\u2122 Subversion: Burn")
                                                        .action(ActionDefinition.builder("101384:burn")
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> card
                                                                                                        .burn(Region.ASH_HEAP)))
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && !subject.id().equals(
                                                                                        provider.attachedToId().orElse(null))
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, CardBuilder.create("101388")
                                        .name("Perfectionist")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster()));

        add(cards, personalInvolvement("101394"));

        add(cards, CardBuilder.create("101401")
                                        .name("Piper")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable((game, subject) -> subject instanceof PlayerView player
                                                                        && !StandardGameActions
                                                                                        .piperEligibleAnarchs(
                                                                                                        game,
                                                                                                        player)
                                                                                        .isEmpty())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> StandardGameActions
                                                                                        .piperEligibleAnarchs(
                                                                                                        av.game(),
                                                                                                        av.controller().as(
                                                                                                                        PlayerView.class)))
                                                                        .build())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.HAND)
                                                                        .candidates(av -> {
                                                                                PlayerView player = av.controller()
                                                                                                .as(PlayerView.class);
                                                                                View anarch = av.optionalId(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .filter(av.game()::hasView)
                                                                                                .map(av.game()::getView)
                                                                                                .orElse(null);
                                                                                return StandardGameActions
                                                                                                .piperEligibleHandCards(
                                                                                                                av.game(),
                                                                                                                player, anarch);
                                                                        })
                                                                        .build())
                                                        .evaluate(StandardGameActions::resolvePiperMaster)));

        add(cards, CardBuilder.create("101403")
                                        .name("Playing for Keeps")
                                        .type("Master")
                                        .poolCost("X")
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101404")
                                        .name("Poacher's Hunting Ground")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.huntingGroundPlay(0, null))
                                        .providedGameAction(StandardGameActions.poachersHuntingGroundGainBlood()));

        add(cards, policeDepartment("101410"));

        add(cards, CardBuilder.create("101415")
                                        .name("Political Hunting Ground")
                                        .type("Master")
                                        .clan("Lasombra")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Lasombra", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("101416")
                                        .name("Political Seizure")
                                        .type("Master")
                                        .location()
                                        .clan("Lasombra")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Lasombra")))));

        add(cards, CardBuilder.create("101421")
                                        .name("Port Hunting Ground")
                                        .type("Master")
                                        .clan("Ishtarri")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Ishtarri", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));
    }

    /**
     * Registers part 2 of MasterCardsPtoR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, portoDeSantos("102366"));

        add(cards, CardBuilder.create("101424")
                                        .name("Potence")
                                        .type("Master")
                                        .disciplineMasterEffects("pot")
                                        .gameAction(StandardGameActions.disciplineMaster("pot")));

        add(cards, CardBuilder.create("101430")
                                        .name("Power Structure")
                                        .type("Master")
                                        .clan("Lasombra")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Lasombra"))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101430:use")
                                                        .name("Power Structure: +1 Vote to Each Lasombra")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && provider.controllerId().equals(player.id())
                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                        && !v.isContested()
                                                                                        && player.id().equals(v.optionalId(
                                                                                                        Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                        && isVampire().test(game, v)
                                                                                        && hasClan("Lasombra").test(game, v)))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                UUID ctrlId = actionView.controllerId();
                                                                                game.view().currentReferendum()
                                                                                                .ifPresent(ref -> game.views()
                                                                                                                .filter(v -> v.isInPlay()
                                                                                                                                && !v.isContested()
                                                                                                                                && ctrlId.equals(
                                                                                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                                                                                .orElse(null))
                                                                                                                                && isVampire().test(
                                                                                                                                                game,
                                                                                                                                                v)
                                                                                                                                && hasClan("Lasombra")
                                                                                                                                                .test(game, v))
                                                                                                                .forEach(lasombra -> ref
                                                                                                                                .addMinionBonusVotes(
                                                                                                                                                lasombra.id(),
                                                                                                                                                1)));
                                                                        }))));

        add(cards, powerbaseBarranquilla("101431"));

        add(cards, CardBuilder.create("101432")
                                        .name("Powerbase: Berlin")
                                        .type("Master")
                                        .location()
                                        .clan("Ventrue")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ventrue"))));

        add(cards, powerbaseCapeVerde("101433"));

        add(cards, powerbaseChicago("101434"));

        add(cards, CardBuilder.create("101435")
                                        .name("Powerbase: Los Angeles")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101435:discard_action")
                                                        .name("Powerbase: Los Angeles: +1 Discard Phase Action")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && subject.id().equals(game.view().activePlayerId())
                                                                        && game.view().phase() == Phase.DISCARD)
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                provider.set(Attributes.LOCKED, true);
                                                                ctrl.set(Attributes.DISCARD_ACTIONS, ctrl.discardActions() + 1);
                                                                ctrl.set(Attributes.POWERBASE_LA_DISCARD_USES,
                                                                                ctrl.optionalInteger(
                                                                                                Attributes.POWERBASE_LA_DISCARD_USES,
                                                                                                0) + 1);
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101435:unlock_anarch")
                                                        .name("Powerbase: Los Angeles: Unlock Ready Anarch")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || subject == null
                                                                                || !subject.id().equals(provider.controllerId())
                                                                                || !subject.id().equals(
                                                                                                game.view().activePlayerId())
                                                                                || game.view().phase() != Phase.DISCARD) {
                                                                        return false;
                                                                }
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                if (ctrl.optionalInteger(Attributes.POWERBASE_LA_UNLOCK_PENDING,
                                                                                0) <= 0) {
                                                                        return false;
                                                                }
                                                                return game.views().anyMatch(v -> v.optionalEnum(
                                                                                Attributes.REGION, Region.class,
                                                                                null) == Region.READY
                                                                                && !v.isContested()
                                                                                && ctrl.id().equals(v.controllerId())
                                                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                                                && hasSect(Sect.ANARCH).test(game, v));
                                                        })
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.provider()
                                                                                        .map(p -> av.game().views()
                                                                                                        .filter(v -> v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                                        && !v.isContested()
                                                                                                                        && p.controllerId()
                                                                                                                                        .equals(v.controllerId())
                                                                                                                        && v.optionalBoolean(
                                                                                                                                        Attributes.LOCKED,
                                                                                                                                        false)
                                                                                                                        && hasSect(Sect.ANARCH)
                                                                                                                                        .test(av.game(), v))
                                                                                                        .map(View::id)
                                                                                                        .toList())
                                                                                        .orElse(List.of()))
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                int pending = ctrl.optionalInteger(
                                                                                Attributes.POWERBASE_LA_UNLOCK_PENDING, 0);
                                                                if (pending > 0) {
                                                                        ctrl.set(Attributes.POWERBASE_LA_UNLOCK_PENDING,
                                                                                        pending - 1);
                                                                }
                                                                View target = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                target.set(Attributes.LOCKED, false);
                                                        })))
                                        .providedGameAction(StandardGameActions.stealLocationAction(
                                                        "101435:steal",
                                                        "Steal Powerbase: Los Angeles",
                                                        allOf(isVampire(), hasSect(Sect.ANARCH)),
                                                        null)));

        add(cards, CardBuilder.create("101436")
                                        .name("Powerbase: Luanda")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyVampireOfSect(Sect.LAIBON))));

        add(cards, CardBuilder.create("101437")
                                        .name("Powerbase: Madrid")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101437:add_counter")
                                                        .name("Powerbase: Madrid: Add 1 Counter")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) <= 3
                                                                        && !provider.isUsedThisTurn("101437:add_counter"))
                                                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                                                                loc.markUsedThisTurn("101437:add_counter");
                                                                loc.set(Attributes.COUNTERS,
                                                                                loc.optionalInteger(Attributes.COUNTERS, 0)
                                                                                                + 1);
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101437:votes")
                                                        .name("Powerbase: Madrid: Grant Votes to Titled Sabbat Vampire")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId().equals(subject.id())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                                        && game.views().anyMatch(v -> isReady().test(game, v)
                                                                                        && isVampire().test(game, v)
                                                                                        && hasSect(Sect.SABBAT).test(game, v)
                                                                                        && isTitled().test(game, v)))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> isReady().test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> isVampire().test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> hasSect(Sect.SABBAT).test(
                                                                                                        av.game(), v))
                                                                                        .filter(v -> isTitled().test(
                                                                                                        av.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                                                                int counters = loc.optionalInteger(Attributes.COUNTERS, 0);
                                                                if (counters <= 0) {
                                                                        return;
                                                                }
                                                                loc.set(Attributes.LOCKED, true);
                                                                UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                                                game.view().currentReferendum()
                                                                                .ifPresent(ref -> ref.addMinionBonusVotes(
                                                                                                targetId, counters));
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101437:burn_counters")
                                                        .name("Powerbase: Madrid: Burn All Counters")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(loc -> loc.set(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0))))
                                                        .assignable(isVampire())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                                        && !provider.controllerId()
                                                                                        .equals(subject.controllerId()))));

        add(cards, CardBuilder.create("101438")
                                        .name("Powerbase: Mexico City")
                                        .type("Master")
                                        .location()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("101439")
                                        .name("Powerbase: Montreal")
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
                                        .providedGameAction(GameActionDefinitionBuilder.create("101439:use")
                                                        .name("Powerbase: Montreal: Put Blood on Uncontrolled Vampire")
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
                                                                                        inRegion(Region.UNCONTROLLED),
                                                                                        (g, v) -> player.id().equals(
                                                                                                        v.controllerId())))
                                                                                        .test(game, subject))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_MINION, (g, v) -> true))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                StandardGameActions.gainBloodCapped(target, 1);
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101439:steal")
                                                        .name("Steal Powerbase: Montreal")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.SOURCE_CARD)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(loc -> action.actingPlayer()
                                                                                                        .ifPresent(player -> StandardGameActions
                                                                                                                        .transferPermanentControl(
                                                                                                                                        game,
                                                                                                                                        loc,
                                                                                                                                        player)))))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && !provider.controllerId()
                                                                                        .equals(subject.controllerId()))));

        add(cards, CardBuilder.create("102301")
                                        .name("Powerbase: Munich")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Hecata")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(allOf(isReady(), hasClan("Hecata")))))
                                        .providedGameAction(StandardGameActions.powerbaseMunichToPool())
                                        .providedGameAction(StandardGameActions.powerbaseMunichToVampire())
                                        .providedGameAction(StandardGameActions.powerbaseMunichBurn()));

        add(cards, CardBuilder.create("101440")
                                        .name("Powerbase: New York")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("101441")
                                        .name("Powerbase: Rome")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, powerbaseSavannah("101442"));

        add(cards, CardBuilder.create("101443")
                                        .name("Powerbase: Tshwane")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyVampireOfSect(Sect.LAIBON))));

        add(cards, CardBuilder.create("101444")
                                        .name("Powerbase: Washington, D.C.")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("101445")
                                        .name("Powerbase: Z\u00fcrich")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101480")
                                        .name("Presence")
                                        .type("Master")
                                        .disciplineMasterEffects("pre")
                                        .gameAction(StandardGameActions.disciplineMaster("pre")));

        add(cards, CardBuilder.create("101487")
                                        .name("Priority Contract")
                                        .type("Master")
                                        .subtype("Contract")
                                        .unique()
                                        .trifle()
                                        .clan("Banu Haqim")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        controlsReadyClan("Banu Haqim"),
                                                                        (game, subject) -> {
                                                                                if (game == null || !(subject instanceof PlayerView player)) {
                                                                                        return false;
                                                                                }
                                                                                PlayerView prey = player.prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return false;
                                                                                }
                                                                                return game.views().anyMatch(v -> v
                                                                                                .optionalEnum(Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                && isMinion().test(game, v)
                                                                                                && v.integerValue(
                                                                                                                Attributes.CONTRACTS_FORBIDDEN,
                                                                                                                0)
                                                                                                                .value() <= 0
                                                                                                && prey.id().equals(v
                                                                                                                .controllerId()));
                                                                        }))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                                        && isVampire().test(av
                                                                                                                        .game(),
                                                                                                                        v)
                                                                                                        && hasClan("Banu Haqim")
                                                                                                                        .test(av.game(), v)
                                                                                                        && av.controllerId()
                                                                                                                        .equals(v.controllerId()))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                PlayerView ctrl = av.game().view()
                                                                                                .player(av.controllerId());
                                                                                PlayerView prey = ctrl.prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY
                                                                                                                && isMinion().test(
                                                                                                                                av.game(),
                                                                                                                                v)
                                                                                                                && v.integerValue(
                                                                                                                                Attributes.CONTRACTS_FORBIDDEN,
                                                                                                                                0)
                                                                                                                                .value() <= 0
                                                                                                                && prey.id().equals(
                                                                                                                                v.controllerId()))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                                UUID hunterId = av.mandatoryId(Attributes.TARGET_MINION_2);
                                                                UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                                                View target = game.getView(targetId);
                                                                card.set(Attributes.PRIORITY_CONTRACT_HUNTER, hunterId);
                                                                card.moveTo(Region.IN_PLAY);
                                                                target.attachView(card);
                                                                game.checkContest(card);
                                                                card.syncProvidedGameActions();
                                                                game.reconcile();
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101487:enter_combat")
                                                        .name("Priority Contract: Enter Combat")
                                                        .action(ActionDefinition.builder("101487:enter_combat")
                                                                        .enterCombat()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .flatMap(View::attachedToId)
                                                                                        .ifPresent(hostId -> CombatView
                                                                                                        .createFromAction(
                                                                                                                        game,
                                                                                                                        action,
                                                                                                                        hostId,
                                                                                                                        false)))
                                                                        .build())
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalId(
                                                                                        Attributes.PRIORITY_CONTRACT_HUNTER)
                                                                                        .map(subject.id()::equals)
                                                                                        .orElse(false)
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject)
                                                                        && provider.attachedTo()
                                                                                        .filter(host -> host.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY)
                                                                                        .isPresent()))
                                        .trigger(TriggerDefinitionBuilder.create("101487:leave_ready")
                                                        .name("Priority Contract: Burn for 3 Pool When Target Leaves Ready")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(contract -> {
                                                                                PlayerView contractCtrl = game.view().player(
                                                                                                contract.controllerId());
                                                                                if (contractCtrl == null
                                                                                                || contractCtrl.isOusted()) {
                                                                                        return;
                                                                                }
                                                                                armBlackThroneForContract(game, contract);
                                                                                contract.attachedTo().ifPresent(host -> host
                                                                                                .detachView(contract));
                                                                                contract.revokeProvidedGameActions();
                                                                                contract.set(Attributes.PRIORITY_CONTRACT_HUNTER,
                                                                                                (String) null);
                                                                                contract.set(Attributes.LOCKED, false);
                                                                                contract.moveTo(Region.ASH_HEAP);
                                                                                contractCtrl.set(Attributes.POOL,
                                                                                                contractCtrl.pool() + 3);
                                                                                contractCtrl.reconcile();
                                                                                contract.optionalId(Attributes.OWNER)
                                                                                                .filter(ownerId -> !ownerId
                                                                                                                .equals(contractCtrl
                                                                                                                                .id()))
                                                                                                .map(game.view()::player)
                                                                                                .ifPresent(PlayerView::reconcile);
                                                                        }))));

        add(cards, CardBuilder.create("102334")
                                        .name("Privileged Position")
                                        .type("Master")
                                        .path("Power and the Inner Voice")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionsMatching(2,
                                                                        allOf(
                                                                                        isReady(),
                                                                                        isVampire(),
                                                                                        hasPath("Power and the Inner Voice"))))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player)))));

        add(cards, CardBuilder.create("101497")
                                        .name("Prophecies of Gehenna")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101498")
                                        .name("Protean")
                                        .type("Master")
                                        .disciplineMasterEffects("pro")
                                        .gameAction(StandardGameActions.disciplineMaster("pro")));

        add(cards, protectedResources("101500"));

        add(cards, protractedInvestment("101502"));

        add(cards, CardBuilder.create("101504")
                                        .name("Proxy Kissed")
                                        .type("Master")
                                        .clan("Giovanni")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(controlsReadyClan("Giovanni"))));

        add(cards, CardBuilder.create("101520")
                                        .name("Purchase Pact")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionMatching(
                                                                        allOf(
                                                                                        isReady(),
                                                                                        isVampire(),
                                                                                        hasAnyTitle(Title.ARCHBISHOP,
                                                                                                        Title.CARDINAL,
                                                                                                        Title.PRISCUS,
                                                                                                        Title.REGENT))))));

        add(cards, CardBuilder.create("101385")
                                        .name("P\u00e8re Lachaise, France")
                                        .type("Master")
                                        .location()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(3))));

        add(cards, CardBuilder.create("101534")
                                        .name("Quietus")
                                        .type("Master")
                                        .disciplineMasterEffects("qui")
                                        .gameAction(StandardGameActions.disciplineMaster("qui")));

        add(cards, CardBuilder.create("101536")
                                        .name("The Rack")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.rackPlay())
                                        .providedGameAction(StandardGameActions.rackGainBlood())
                                        .providedGameAction(StandardGameActions.rackSteal()));

        add(cards, ravager("101548"));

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

        add(cards, CardBuilder.create("101562")
                                        .name("The Realm of the Black Sun")
                                        .type("Master")
                                        .clan("Ministry")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Ministry"))));
    }

    /**
     * Registers part 3 of MasterCardsPtoR (16 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101564")
                                        .name("Rebel")
                                        .type("Master")
                                        .trifle()
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, true)));

        add(cards, recruitment("101569"));

        add(cards, redeemTheLostSoul("101577"));

        add(cards, CardBuilder.create("101580")
                                        .name("Redline")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101584")
                                        .name("Regarhagan's Hold")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(2))));

        add(cards, regenerativeBlood("101586"));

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

        add(cards, remover("101601"));

        add(cards, CardBuilder.create("101607")
                                        .name("Research")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, respectedRepresentative("102388"));

        add(cards, CardBuilder.create("101619")
                                        .name("Retribution")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101647")
                                        .name("Rogue")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101653")
                                        .name("The Rose Foundation")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("101659")
                                        .name("Ruins of Charizel")
                                        .type("Master")
                                        .location()
                                        .clan("Baali")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Baali"))));

        add(cards, CardBuilder.create("101662")
                                        .name("The Rumor Mill, Tabloid Newspaper")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(StandardGameActions.rumorMillChoose())
                                        .providedGameAction(StandardGameActions.rumorMillIntercept()));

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
    }

private static final String CLAN_CAITIFF = "Caitiff";

private static void applyUnpreventableDamage(Game game, View vampire, int amount) {
        int blood = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (blood >= amount) {
            StandardGameActions.payBlood(vampire, amount);
        } else {
            vampire.set(Attributes.BLOOD, 0);
            game.queue().push(Events.changeMinionRegion(
                    vampire.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        }
    }

private static void markPlayedOncePerGameByPlayer(PlayerView player, String cardId) {
        String token = "m:" + cardId;
        String encoded = player.optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        if (!MasterCardHelpers.containsToken(encoded, token)) {
            player.set(Attributes.EVENTS_PLAYED_THIS_GAME, encoded.isBlank() ? token : encoded + "," + token);
        }
    }

private static void moveToBottomOfCrypt(PlayerView ctrl, CardView card) {
        int maxIdx = ctrl.crypt().stream()
                .mapToInt(c -> c.optionalInteger(Attributes.INDEX, 0))
                .max()
                .orElse(-1);
        card.moveTo(Region.CRYPT);
        card.set(Attributes.INDEX, maxIdx + 1);
        ctrl.reconcile();
    }

private static List<View> otherUnlockedUniqueLocations(Game game, UUID controllerId, UUID excludeId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && controllerId.equals(v.controllerId())
                        && !Objects.equals(v.id(), excludeId)
                        && isLocationPermanent().test(game, v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && v.optionalCard().map(Card::isUnique).orElse(false))
                .toList();
    }

/**
     * Builds {@code Palavra Sagrada, Rio de Janeiro} ({@code 102387}): Caitiff unique location,
     * 1 pool; during an action, lock a ready Caitiff you control to give another vampire you
     * control +1 stealth or +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder palavraSagradaRioDeJaneiro(String id) {
        return CardBuilder.create(id)
                .name("Palavra Sagrada, Rio de Janeiro")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_CAITIFF)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(CLAN_CAITIFF)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":support")
                        .name("Palavra Sagrada: Lock Ready Caitiff for +1 Stealth or +1 Intercept")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null
                                    || !provider.isInPlay() || provider.isContested()
                                    || !(subject instanceof PlayerView player)
                                    || !player.id().equals(provider.controllerId())) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || action.blockingMinionId().isEmpty()) {
                                return false;
                            }
                            boolean canStealth = action.intercept() >= action.stealth();
                            boolean canIntercept = action.stealth() > action.intercept();
                            return (canStealth || canIntercept)
                                    && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                            && isReadyAndUnlocked().test(game, v)
                                            && vampireOfClan(CLAN_CAITIFF).test(game, v));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && vampireOfClan(CLAN_CAITIFF).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    ActionView action = av.game().view().currentAction().orElse(null);
                                    if (action != null
                                            && action.state() == ActionState.BLOCK_ATTEMPT
                                            && action.blockingMinionId().isPresent()) {
                                        if (action.intercept() >= action.stealth()) {
                                            items.add(new ArgumentPromptSpec.OptionItem("STEALTH", "+1 stealth"));
                                        }
                                        if (action.stealth() > action.intercept()) {
                                            items.add(new ArgumentPromptSpec.OptionItem("INTERCEPT", "+1 intercept"));
                                        }
                                    }
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .ifPresent(caitiff -> {
                                    caitiff.set(Attributes.LOCKED, true);
                                    String mode = av.mandatoryString(Attributes.OPTION).toUpperCase();
                                    game.view().currentAction().ifPresent(action -> {
                                        if ("INTERCEPT".equals(mode)) {
                                            action.set(Attributes.INTERCEPT,
                                                    action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                        } else {
                                            action.set(Attributes.STEALTH,
                                                    action.optionalInteger(Attributes.STEALTH, 0) + 1);
                                        }
                                    });
                                })));
    }

/**
     * Builds {@code Palla Grande} ({@code 101346}): Toreador antitribu unique master; enters play
     * with 3 counters; Toreador antitribu get +1 bleed; during your discard phase, burn 1 counter
     * from this card (burn this card if it has no counters).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder pallaGrande(String id) {
        return CardBuilder.create(id)
                .name("Palla Grande")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_TOREADOR_ANTITRIBU)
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
                        View actor = action.actingMinion().orElse(null);
                        return game != null && actor != null
                                && vampireOfClan(MasterCardHelpers.CLAN_TOREADOR_ANTITRIBU).test(game, actor);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 bleed from Palla Grande");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(MasterCardHelpers.CLAN_TOREADOR_ANTITRIBU))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                card.set(Attributes.BLOOD, 3);
                            });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_tick")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (src == null || !src.isInPlay() || src.isContested()) {
                                return;
                            }
                            int rem = src.optionalInteger(Attributes.BLOOD, 0) - 1;
                            if (rem <= 0) {
                                src.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            } else {
                                src.set(Attributes.BLOOD, rem);
                            }
                        }));
    }

/**
     * Builds {@code Paris Opera House} ({@code 101352}): Daughter of Cacophony unique location,
     * 2 pool (burn option); lock to give a Daughter of Cacophony you control +1 stealth, or lock
     * this card and a ready unlocked Daughter of Cacophony you control to give any minion +1
     * stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder parisOperaHouse(String id) {
        return CardBuilder.create(id)
                .name("Paris Opera House")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_DAUGHTER)
                .poolCost(2)
                .burnOption()
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(MasterCardHelpers.CLAN_DAUGHTER)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth_daughter")
                        .name("Paris Opera House: Lock for +1 Stealth (Daughter of Cacophony)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> {
                            if (!MasterCardHelpers.unlockedControlledByPlayer(provider, subject)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || action.blockingMinionId().isEmpty()
                                    || action.intercept() < action.stealth()) {
                                return false;
                            }
                            View actor = action.actingMinion().orElse(null);
                            return actor != null
                                    && subject.id().equals(actor.controllerId())
                                    && vampireOfClan(MasterCardHelpers.CLAN_DAUGHTER).test(game, actor);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            game.view().currentAction().ifPresent(action ->
                                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1));
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth_any")
                        .name("Paris Opera House: Lock Location & Daughter for +1 Stealth (Any Minion)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && game.view().currentAction()
                                        .filter(a -> a.state() == ActionState.BLOCK_ATTEMPT)
                                        .filter(a -> a.blockingMinionId().isPresent())
                                        .filter(a -> a.intercept() >= a.stealth())
                                        .isPresent()
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReadyAndUnlocked().test(game, v)
                                        && vampireOfClan(MasterCardHelpers.CLAN_DAUGHTER).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReadyAndUnlocked().test(av.game(), v)
                                                && vampireOfClan(MasterCardHelpers.CLAN_DAUGHTER).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .ifPresent(daughter -> {
                                    loc.set(Attributes.LOCKED, true);
                                    daughter.set(Attributes.LOCKED, true);
                                    game.view().currentAction().ifPresent(action ->
                                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1));
                                }))));
    }

/**
     * Builds {@code Path of Evil Revelations} ({@code 101361}): unique master; during your master
     * phase burn 1 pool to unlock all infernal minions you control; minions can burn this card as
     * a directed action that inflicts 1 unpreventable environmental damage on acting vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder pathOfEvilRevelations(String id) {
        return CardBuilder.create(id)
                .name("Path of Evil Revelations")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_infernal")
                        .name("Path of Evil Revelations: Burn 1 Pool to Unlock All Infernal Minions")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer(), canPayPool(1)))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> player.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && isInfernal().test(game, v)))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            MasterCardHelpers.burnPool(game, ctrl, 1);
                            game.views()
                                    .filter(v -> ctrl.id().equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && isInfernal().test(game, v))
                                    .forEach(v -> v.set(Attributes.LOCKED, false));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Path of Evil Revelations")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    action.actingMinion()
                                            .filter(m -> isVampire().test(game, m))
                                            .ifPresent(vamp -> applyUnpreventableDamage(game, vamp, 1));
                                    action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                }))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()));
    }

/**
     * Builds {@code Pentex™ Loves You!} ({@code 101383}): 2 pool, Unique location; lock during
     * a bleed action by a Sabbat vampire to burn 1 blood for +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder pentexLovesYou(String id) {
        return MasterCardHelpers.masterCard(id, "Pentex\u2122 Loves You!", null, 2, true, true, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":plus_bleed")
                        .name("Pentex Loves You!: Lock & Burn 1 Blood for +1 Bleed")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Pentex Loves You!")
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                            .ifPresent(loc -> loc.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> StandardGameActions.payBlood(a, 1));
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)));
    }

/**
     * Builds {@code Personal Involvement} ({@code 101394}): 3 pool; if prey has more pool than
     * you (after paying cost), prey burns 3 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder personalInvolvement(String id) {
        return MasterCardHelpers.masterCard(id, "Personal Involvement", null, 3, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(canPayPool(3))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            PlayerView prey = ctrl.prey();
                            if (prey.pool() > ctrl.pool()) {
                                StandardGameActions.payPool(game, prey, 3);
                            }
                        }));
    }

/**
     * Builds {@code Police Department} ({@code 101410}): unique location; lock to give a press,
     * only usable to end combat, to a minion you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder policeDepartment(String id) {
        return CardBuilder.create(id)
                .name("Police Department")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":press_end")
                        .name("Police Department: Press to End Combat")
                        .combat(CombatEffectDefinition.builder(id + ":press_end")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.END)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate(av -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

/**
     * Builds {@code Porto de Santos} ({@code 102366}): master, once per game per Methuselah; gain
     * 1 pool; each Methuselah looks at up to 3 cards from the top of their crypt, moves 1 to their
     * uncontrolled region, and puts the others on the bottom of their crypt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder portoDeSantos(String id) {
        return CardBuilder.create(id)
                .name("Porto de Santos")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView p
                                && !wasPlayedOncePerGameByPlayer(p, id))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .selections(0, 1)
                                .candidates(av -> av.game().view().player(av.controllerId()).crypt().stream()
                                        .limit(3)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            markPlayedOncePerGameByPlayer(ctrl, id);
                            MasterCardHelpers.gainPool(ctrl, 1);
                            UUID ctrlChoice = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            for (PlayerView player : game.view().players()) {
                                if (player.isOusted()) {
                                    continue;
                                }
                                List<CardView> top3 = player.crypt().stream().limit(3).toList();
                                if (top3.isEmpty()) {
                                    continue;
                                }
                                CardView chosen = player.id().equals(ctrl.id()) && ctrlChoice != null
                                        ? top3.stream().filter(c -> c.id().equals(ctrlChoice)).findFirst().orElse(top3.getFirst())
                                        : top3.getFirst();
                                chosen.moveTo(Region.UNCONTROLLED);
                                for (CardView other : top3) {
                                    if (!other.id().equals(chosen.id())) {
                                        moveToBottomOfCrypt(player, other);
                                    }
                                }
                                player.reconcile();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Powerbase: Barranquilla} ({@code 101431}): unique location, 1 pool; enters play
     * with X blood equal to the capacity of a ready Sabbat vampire you control; during your unlock
     * phase move 1 blood to pool (burn at 0); any vampire may burn as a directed action (titled
     * vampires get +1 stealth).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder powerbaseBarranquilla(String id) {
        return CardBuilder.create(id)
                .name("Powerbase: Barranquilla")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(1), controlsMinionMatching(allOf(isReady(), vampireOfSect(Sect.SABBAT)))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int cap = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .map(v -> v.integerValue(Attributes.CAPACITY, 0).value())
                                    .orElse(0);
                            av.provider().ifPresent(loc -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                if (cap <= 0) {
                                    StandardGameActions.burnPermanentToAshHeap(game, loc);
                                } else {
                                    loc.set(Attributes.BLOOD, cap);
                                }
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_gain")
                        .name("Powerbase: Barranquilla — Move 1 Blood to Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            int rem = loc.optionalInteger(Attributes.BLOOD, 0);
                            if (rem <= 0) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            MasterCardHelpers.gainPool(game.view().player(av.controllerId()), 1);
                            if (rem - 1 <= 0) {
                                loc.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, loc);
                            } else {
                                loc.set(Attributes.BLOOD, rem - 1);
                            }
                        })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Powerbase: Barranquilla",
                        isVampire(),
                        0,
                        (game, action) -> action.actingMinion()
                                .filter(m -> isTitled().test(game, m))
                                .isPresent() ? 1 : 0));
    }

/**
     * Builds {@code Powerbase: Cape Verde} ({@code 101433}): Giovanni, unique location; lock during
     * any Methuselah's master phase to move 1 blood from a ready Giovanni or Laibon you control to
     * your pool OR from your pool to a ready vampire you control; any Giovanni or Laibon can steal
     * as a +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder powerbaseCapeVerde(String id) {
        BiPredicate<Game, View> giovanniOrLaibon = (game, v) -> isVampire().test(game, v)
                && (hasClan("Giovanni").test(game, v) || hasSect(Sect.LAIBON).test(game, v));
        return CardBuilder.create(id)
                .name("Powerbase: Cape Verde")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan("Giovanni")
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan("Giovanni")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood_to_pool")
                        .name("Powerbase: Cape Verde — Move 1 Blood to Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER)))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && giovanniOrLaibon.test(game, v)
                                        && v.optionalInteger(Attributes.BLOOD, 0) >= 1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && giovanniOrLaibon.test(av.game(), v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(vamp -> {
                                    loc.set(Attributes.LOCKED, true);
                                    StandardGameActions.payBlood(vamp, 1);
                                    MasterCardHelpers.gainPool(game.view().player(av.controllerId()), 1);
                                }))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pool_to_blood")
                        .name("Powerbase: Cape Verde — Move 1 Pool to Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), canPayPool(1)))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && game.views().anyMatch(v -> subject.id().equals(v.controllerId())
                                        && isReady().test(game, v) && isVampire().test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(vamp -> {
                                    loc.set(Attributes.LOCKED, true);
                                    StandardGameActions.payPool(game, game.view().player(av.controllerId()), 1);
                                    StandardGameActions.gainBloodCapped(vamp, 1);
                                }))))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal Powerbase: Cape Verde (+1 Stealth)",
                        giovanniOrLaibon, (g, a) -> 1));
    }

/**
     * Builds {@code Powerbase: Chicago} ({@code 101434}): unique location, cost 1 pool; during
     * your unlock phase, move 1 blood from the bank to this card OR move all blood on this card to
     * your pool; any other Methuselah's vampire can move all blood on this card to their
     * controller's pool as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder powerbaseChicago(String id) {
        return CardBuilder.create(id)
                .name("Powerbase: Chicago")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Powerbase: Chicago — Add 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable(MasterCardHelpers.unlockedLocationControlledByPlayer())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            loc.set(Attributes.LOCKED, true);
                            loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":collect_pool")
                        .name("Powerbase: Chicago — Move All Blood to Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, provider, subject)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            int amount = loc.optionalInteger(Attributes.BLOOD, 0);
                            if (amount > 0) {
                                loc.set(Attributes.LOCKED, true);
                                loc.set(Attributes.BLOOD, 0);
                                MasterCardHelpers.gainPool(game.view().player(av.controllerId()), amount);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":raid")
                        .name("Powerbase: Chicago — Raid Stored Blood")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .filter(game::hasView).map(game::getView).ifPresent(loc -> {
                                            int amount = loc.optionalInteger(Attributes.BLOOD, 0);
                                            if (amount > 0) {
                                                loc.set(Attributes.BLOOD, 0);
                                                StandardGameActions.gainActingPlayerPool(action, amount);
                                            }
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && subject != null
                                && !provider.controllerId().equals(subject.controllerId())));
    }

/**
     * Builds {@code Powerbase: Savannah} ({@code 101442}): Unique location, Elysium; lock
     * another unique location you control to end combat involving acting vampire before range;
     * any vampire may steal as D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder powerbaseSavannah(String id) {
        return MasterCardHelpers.masterCard(id, "Powerbase: Savannah", null, 0, true, true, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Powerbase: Savannah: Lock Other Unique Location to End Combat")
                        .combat(CombatEffectDefinition.builder(id + ":end_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> {
                                    eff.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                            .ifPresent(loc -> loc.set(Attributes.LOCKED, true));
                                    combat.enterEndOfCombat();
                                })
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && game.view().currentCombat().map(c -> c.isActingMinion(subject.id())).orElse(false)
                                && !otherUnlockedUniqueLocations(game, provider.controllerId(), provider.id())
                                        .isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> otherUnlockedUniqueLocations(av.game(), av.controllerId(),
                                        av.provider().map(View::id).orElse(null))
                                        .stream().map(View::id).toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Steal Powerbase: Savannah")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action).ifPresent(loc -> {
                                    loc.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    loc.set(Attributes.ATTACHED_TO, action.actingPlayerId());
                                    game.reconcile();
                                })))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !Objects.equals(provider.controllerId(), subject.controllerId())));
    }

/**
     * Builds {@code Protected Resources} ({@code 101500}): 2 pool; put in play (cap bleed
     * against you at 2; burn if you bleed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder protectedResources(String id) {
        return MasterCardHelpers.masterCard(id, "Protected Resources", null, 2, false, false, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cap_bleed")
                        .name("Protected Resources: Cap Bleed at 2")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    if (action.bleedAmount() > 2) {
                                        action.set(Attributes.BLEED_AMOUNT, 2);
                                    }
                                }))
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.controllerId(), subject.id())
                                && game.view().currentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.BLEED
                                                && a.bleedAmount() > 2)
                                        .orElse(false)));
    }

/**
     * Builds {@code Protracted Investment} ({@code 101502}): cost 2 pool, enters with 5 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder protractedInvestment(String id) {
        return MasterCardHelpers.investmentMaster(id, "Protracted Investment", 2, null, (game, av) -> 5);
    }

/**
     * Builds {@code Ravager} ({@code 101548}): Kiasyd; attach to a Kiasyd (non-changelings
     * cannot block undirected hunt actions).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ravager(String id) {
        return MasterCardHelpers.masterCard(id, "Ravager", "Kiasyd", 0, false, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, controlsReadyClan("Kiasyd"),
                        (game, v) -> isReady().test(game, v) && hasClan("Kiasyd").test(game, v), null));
    }

/**
     * Builds {@code Recruitment} ({@code 101569}): 2 pool; search crypt for a vampire and place
     * it in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder recruitment(String id) {
        return MasterCardHelpers.masterCard(id, "Recruitment", null, 2, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(2),
                                (game, s) -> !game.view().player(MasterCardHelpers.playerIdOf(s)).crypt().isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.CRYPT)
                                .candidates(av -> av.game().view().player(av.controllerId()).crypt().stream()
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                .ifPresent(v -> {
                                    if (v instanceof CardView cv) {
                                        cv.moveTo(Region.UNCONTROLLED);
                                        game.reconcile();
                                    }
                                })));
    }

/**
     * Builds {@code Redeem the Lost Soul} ({@code 101577}): choose a vampire in your ash heap;
     * gain floor(capacity / 2) pool and remove that vampire from the game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder redeemTheLostSoul(String id) {
        return CardBuilder.create(id)
                .name("Redeem the Lost Soul")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId())
                                        && isVampire().test(game, v)
                                        && inRegion(Region.ASH_HEAP).test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && isVampire().test(av.game(), v)
                                                && inRegion(Region.ASH_HEAP).test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .ifPresent(vamp -> {
                                        int cap = vamp.integerValue(Attributes.CAPACITY, 0).value();
                                        int gain = cap / 2;
                                        vamp.moveTo(Region.REMOVED);
                                        if (gain > 0) {
                                            MasterCardHelpers.gainPool(game.view().player(av.controllerId()), gain);
                                        }
                                        game.reconcile();
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

/**
     * Builds {@code Regenerative Blood} ({@code 101586}): 1 pool, Unique, Samedi, Burn Option;
     * attach to a Samedi you control (heals 2 non-aggravated damage per blood burned).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder regenerativeBlood(String id) {
        return MasterCardHelpers.masterCard(id, "Regenerative Blood", "Samedi", 1, true, false, true, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(1, controlsReadyClan("Samedi"),
                        (game, v) -> isReady().test(game, v) && hasClan("Samedi").test(game, v), null));
    }

/**
     * Builds {@code Remover} ({@code 101601}): attach to a Black Hand vampire (grants +1 stealth
     * D action to lock any card; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder remover(String id) {
        return MasterCardHelpers.masterCard(id, "Remover", null, 0, false, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v)
                                && isBlackHand().test(game, v) && notHasAttachedCard(id).test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_card")
                        .name("Remover: Lock Any Card")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                        .ifPresent(c -> c.set(Attributes.LOCKED, true))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && !v.optionalBoolean(Attributes.LOCKED, false))
                                        .map(View::id).toList())
                                .build()));
    }

/**
     * Builds {@code Respected Representative} ({@code 102388}): Title; add 1 blood to a
     * non-titled, non-Caitiff Camarilla vampire with capacity 4+ you control and attach as
     * Camarilla Primogen.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder respectedRepresentative(String id) {
        BiPredicate<Game, View> eligibleTarget = allOf(
                isReady(), isVampire(), not(isTitled()), not(hasClan("Caitiff")),
                hasSect(Sect.CAMARILLA), hasMinCapacity(4));
        return CardBuilder.create(id)
                .name("Respected Representative")
                .type(MasterCardHelpers.MASTER_TYPE)
                .attributeEffect(Attributes.TITLE, Title.PRIMOGEN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId()) && eligibleTarget.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && eligibleTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView).ifPresent(vamp -> {
                                    StandardGameActions.gainBloodCapped(vamp, 1);
                                    StandardGameActions.putPlayedMasterInPlay(game, av, vamp);
                                })));
    }

private static boolean wasPlayedOncePerGameByPlayer(PlayerView player, String cardId) {
        String encoded = player.optionalString(Attributes.EVENTS_PLAYED_THIS_GAME).orElse("");
        return MasterCardHelpers.containsToken(encoded, "m:" + cardId);
    }
}
