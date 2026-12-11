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
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerPriority;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canGainStealth;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.currentActionIsMinionCard;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasNoBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActingMinion;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.providerControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.providerUnlocked;
import static net.vekn.vtes.cards.CardRequirements.providerUnlockedControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.lockAndTickDreamsOfTheSphinx;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Master library card registrations (73 cards, alphabetical).
 */
public final class MasterCardsCtoD {

    private MasterCardsCtoD() {
    }

    /**
     * Registers part 1 of MasterCardsCtoD (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, cadet("100275"));

        add(cards, cairoIntlAirport("100277"));

        add(cards, camarillaConclave("102269"));

        add(cards, CardBuilder.create("100288")
                                        .name("Campground Hunting Ground")
                                        .type("Master")
                                        .clan("Gangrel antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Gangrel antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("100292")
                                        .name("Capitalist")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, false, true)));

        add(cards, CardBuilder.create("102298")
                                        .name("Cappadocian Crypt")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Hecata")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), hasClan("Hecata"))))));

        add(cards, CardBuilder.create("100297")
                                        .name("Carfax Abbey")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        2,
                                                        controlsMinionMatching(
                                                                        allOf(isReady(), isVampire(), hasSect(Sect.ANARCH)))))
                                        .providedGameAction(StandardGameActions.carfaxAbbeyGainBlood()));

        add(cards, carnivale("100299"));

        add(cards, carthageRemembered("100302"));

        add(cards, CardBuilder.create("100303")
                                        .name("Carver's Meat Packing and Storage")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100303:add_blood")
                                                        .name("Carver's Meat Packing: Add X Blood")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && player.id().equals(provider.controllerId())
                                                                        && game.views().anyMatch(v -> v.optionalInteger(
                                                                                        Attributes.HOSTAGE_COUNTERS, 0) > 0)
                                                                        && game.views().anyMatch(v -> player.id().equals(
                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                        && v.optionalEnum(Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                        && isVampire().test(game, v)))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                Game g = av.game();
                                                                                UUID ctrlId = av.controllerId();
                                                                                return g.views()
                                                                                                .filter(v -> ctrlId.equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null))
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                && isVampire().test(
                                                                                                                                g,
                                                                                                                                v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                int hostageVamps = (int) game.views()
                                                                                                .filter(v -> v.optionalInteger(
                                                                                                                Attributes.HOSTAGE_COUNTERS,
                                                                                                                0) > 0)
                                                                                                .count();
                                                                                if (hostageVamps <= 0
                                                                                                || provider.optionalBoolean(
                                                                                                                Attributes.LOCKED,
                                                                                                                false)) {
                                                                                        return;
                                                                                }
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                StandardGameActions.gainBloodCapped(target,
                                                                                                hostageVamps);
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100303:burn_hostage")
                                                        .name("Carver's Meat Packing: Burn 2 Blood to Clear Hostage Counters")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                        inPhase(Phase.UNLOCK),
                                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                                        isReady(),
                                                                        canPayBlood(2),
                                                                        (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && game.views().anyMatch(v -> v.optionalInteger(
                                                                                        Attributes.HOSTAGE_COUNTERS, 0) > 0))
                                                        .variableBloodCost((game, av) -> 2)
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.TORPOR)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalInteger(
                                                                                                        Attributes.HOSTAGE_COUNTERS,
                                                                                                        0) > 0)
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.subject().ifPresent(
                                                                                s -> StandardGameActions.payBlood(s, 2));
                                                                View target = game.getView(actionView
                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                target.set(Attributes.HOSTAGE_COUNTERS, (String) null);
                                                                game.reconcile();
                                                        }))
                                        .trigger(TriggerDefinitionBuilder.create("100303:hostage_on_torpor")
                                                        .name("Carver's Meat Packing: Place Hostage Counter")
                                                        .onMinionEnterTorpor()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> {
                                                                UUID minionId = context.subjectId();
                                                                if (minionId == null || !game.hasView(minionId)) {
                                                                        return;
                                                                }
                                                                View minion = game.getView(minionId);
                                                                if (isVampire().test(game, minion)
                                                                                && minion.integerValue(Attributes.CAPACITY, 0)
                                                                                                .value() <= 3) {
                                                                        minion.set(Attributes.HOSTAGE_COUNTERS,
                                                                                        minion.optionalInteger(
                                                                                                        Attributes.HOSTAGE_COUNTERS,
                                                                                                        0) + 1);
                                                                }
                                                        }))
                                        .trigger(TriggerDefinitionBuilder.create("100303:clear_hostages")
                                                        .name("Carver's Meat Packing: Clear Hostage Counters")
                                                        .onCardLeavePlay()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> game.views()
                                                                        .filter(v -> v.optionalInteger(
                                                                                        Attributes.HOSTAGE_COUNTERS, 0) > 0)
                                                                        .forEach(v -> v.set(Attributes.HOSTAGE_COUNTERS,
                                                                                        (String) null)))));

        add(cards, CardBuilder.create("100310")
                                        .name("Cavalier")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster()));

        add(cards, CardBuilder.create("100311")
                                        .name("Cave of Apples")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Ministry")
                                        .poolCost(3)
                                        .gameAction(StandardGameActions.locationPlay(3, controlsReadyClan("Ministry")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100311:corrupt")
                                                        .name("Cave of Apples: Place Corruption Counter")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveCaveOfApplesAction))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> {
                                                                                PlayerView prey = game.view()
                                                                                                .player(subject.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return false;
                                                                                }
                                                                                int actorCap = subject.integerValue(
                                                                                                Attributes.CAPACITY, 0).value();
                                                                                return game.views().anyMatch(v -> isReady()
                                                                                                .test(game, v)
                                                                                                && prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null))
                                                                                                && (isAlly().test(game, v)
                                                                                                                || (isVampire().test(
                                                                                                                                game,
                                                                                                                                v)
                                                                                                                                && v.integerValue(
                                                                                                                                                Attributes.CAPACITY,
                                                                                                                                                0)
                                                                                                                                                .value() < actorCap)));
                                                                        }))
                                                        .usable(providerControlledBySubject())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                PlayerView prey = av.game().view()
                                                                                                .player(av.controllerId())
                                                                                                .prey();
                                                                                View actor = av.subject().orElse(null);
                                                                                if (prey == null || prey.isOusted()
                                                                                                || actor == null) {
                                                                                        return List.of();
                                                                                }
                                                                                int actorCap = actor.integerValue(
                                                                                                Attributes.CAPACITY, 0).value();
                                                                                return av.game().views()
                                                                                                .filter(v -> isReady().test(
                                                                                                                av.game(), v))
                                                                                                .filter(v -> prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                                .filter(v -> isAlly().test(
                                                                                                                av.game(), v)
                                                                                                                || (isVampire().test(
                                                                                                                                av.game(),
                                                                                                                                v)
                                                                                                                                && v.integerValue(
                                                                                                                                                Attributes.CAPACITY,
                                                                                                                                                0)
                                                                                                                                                .value() < actorCap))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())));

        add(cards, CardBuilder.create("100312")
                                        .name("Celerity")
                                        .type("Master")
                                        .disciplineMasterEffects("cel")
                                        .gameAction(StandardGameActions.disciplineMaster("cel")));

        add(cards, censusTaker("100314"));

        add(cards, CardBuilder.create("100315")
                                        .name("Centralized Background Check")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .costModifier(StandardGameActions.centralizedBackgroundCheckCostModifier())
                                        .gameAction(StandardGameActions.locationPlay(0, null)));

        add(cards, chanjelinWard("100326"));

        add(cards, CardBuilder.create("100327")
                                        .name("Channel 10")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.channel10Intercept()));

        add(cards, CardBuilder.create("100329")
                                        .name("Chantry")
                                        .type("Master")
                                        .clan("Tremere")
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Tremere"))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100329:use")
                                                        .name("Chantry: Rescue Tremere from Torpor")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        existsViewMatching(allOf(
                                                                                        isVampire(),
                                                                                        hasClan("Tremere"),
                                                                                        inRegion(Region.TORPOR))),
                                                                        anyOf(
                                                                                        canPayPool(1),
                                                                                        controlsMinionMatching(allOf(
                                                                                                        isReady(),
                                                                                                        hasClan("Tremere"),
                                                                                                        canPayBlood(1))))))
                                                        .usable(providerUnlocked())
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isVampire(), hasClan("Tremere"),
                                                                                        inRegion(Region.TORPOR)),
                                                                        Region.TORPOR))
                                                        .evaluate((game, actionView) -> {
                                                                actionView.provider()
                                                                                .ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                                Optional.ofNullable(actionView.controller())
                                                                                .filter(PlayerView.class::isInstance)
                                                                                .map(PlayerView.class::cast)
                                                                                .ifPresent(player -> {
                                                                                        if (player.pool() >= 1) {
                                                                                                StandardGameActions.payPool(
                                                                                                                game, player,
                                                                                                                1);
                                                                                        } else {
                                                                                                player.controlledPermanents()
                                                                                                                .stream()
                                                                                                                .filter(m -> isReady()
                                                                                                                                .test(game, m)
                                                                                                                                && hasClan("Tremere")
                                                                                                                                                .test(game, m)
                                                                                                                                && canPayBlood(1)
                                                                                                                                                .test(game, m))
                                                                                                                .findFirst()
                                                                                                                .ifPresent(m -> StandardGameActions
                                                                                                                                .payBlood(m, 1));
                                                                                        }
                                                                                });
                                                                View target = game.getView(actionView
                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                target.moveTo(Region.READY);
                                                                target.optionalId(Attributes.CONTROLLER)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .filter(PlayerView.class::isInstance)
                                                                                .map(PlayerView.class::cast)
                                                                                .ifPresent(PlayerView::reconcile);
                                                        })));

        add(cards, CardBuilder.create("100332")
                                        .name("Charisma")
                                        .type("Master")
                                        .unique()
                                        .costModifier(StandardGameActions.charismaCostModifier())
                                        .gameAction(StandardGameActions.charismaPlay()));

        add(cards, CardBuilder.create("100339")
                                        .name("Children of Osiris")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("100342")
                                        .name("Chimerstry")
                                        .type("Master")
                                        .disciplineMasterEffects("chi")
                                        .gameAction(StandardGameActions.disciplineMaster("chi")));

        add(cards, churchOfTheOrderOfStBlaise("100347"));

        add(cards, CardBuilder.create("100348")
                                        .name("The Church of Vindicated Faith")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                        allOf(isReady(), isImbued()))))));

        add(cards, CardBuilder.create("102374")
                                        .name("Circulatory System Outlet")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood(
                                                        (g, v) -> v.optionalInteger(Attributes.BLOOD, 0) == 0))
                                        .providedGameAction(StandardGameActions.stealLocationAction(
                                                        StandardGameActions.CIRCULATORY_SYSTEM_STEAL,
                                                        "Steal Circulatory System Outlet",
                                                        isVampire(),
                                                        null)));

        add(cards, CardBuilder.create("100351")
                                        .name("City Gangrel Connections")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Gangrel antitribu")
                                        .attributeEffect(Attributes.VOTES, 1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(
                                                                        allOf(isReady(), hasClan("Gangrel antitribu"))))));

        add(cards, CardBuilder.create("100366")
                                        .name("Club Illusion")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(1, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100366:bleed")
                                                        .name("Club Illusion: Burn 1 Blood for +1 Bleed")
                                                        .modifier(ActionEffectDefinition.modifier()
                                                                        .delta(Attributes.BLEED_AMOUNT, 1,
                                                                                        "+1 bleed from Club Illusion"))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(allOf(
                                                                        isActingMinion(),
                                                                        isBleedAction(),
                                                                        inActionState(
                                                                                        net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                        net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS),
                                                                        hasNoBlockingMinion(),
                                                                        canPayBlood(1)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && game.view().currentAction()
                                                                                        .map(a -> !a.isUsedInAction("100366"))
                                                                                        .orElse(false))
                                                        .evaluate((game, av) -> {
                                                                av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                                                game.view().currentAction()
                                                                                .ifPresent(a -> a.markUsedInAction("100366"));
                                                        })));

        add(cards, CardBuilder.create("100367")
                                        .name("Club Zombie")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(4)
                                        .gameAction(StandardGameActions.locationPlay(4, null))
                                        .providedGameAction(StandardGameActions.clubZombieIntercept())
                                        .providedGameAction(StandardGameActions.clubZombieGainBlood())
                                        .trigger(TriggerDefinitionBuilder.create("100367:record_unlock_eligibility")
                                                        .name("Club Zombie: Record Start-of-Turn Unlock Eligibility")
                                                        .onPhaseBegin(Phase.UNLOCK)
                                                        .priority(TriggerPriority.BEFORE_STANDARD)
                                                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                        .matchSubject(true)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(v -> v.set(
                                                                                        Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN,
                                                                                        !v.isContested() && !v.optionalBoolean(
                                                                                                        Attributes.LOCKED,
                                                                                                        false) ? Boolean.TRUE.toString()
                                                                                                                        : null))))
                                        .trigger(TriggerDefinitionBuilder.create("100367:clear_unlock_eligibility")
                                                        .name("Club Zombie: Clear Unlock Eligibility")
                                                        .onPhaseEnd(Phase.UNLOCK)
                                                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                        .matchSubject(true)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(v -> v.set(
                                                                                        Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN,
                                                                                        (String) null)))));

        add(cards, CardBuilder.create("100372")
                                        .name("Code of Samiel")
                                        .type("Master")
                                        .clan("Salubri antitribu")
                                        .poolCost(2)
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(2),
                                                                        controlsReadyClan("Salubri antitribu")))));

        add(cards, commandPerformance("100383"));

        add(cards, communalHavenCathedral("100385"));

        add(cards, CardBuilder.create("100386")
                                        .name("Communal Haven: Temple")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .actionModifier(LibraryActionModifiers.communalHavenTempleIntercept())
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1,
                                                        (g, s) -> s instanceof PlayerView p
                                                                        && StandardGameActions.countControlledCardsInPlay(
                                                                                        g, p.id(),
                                                                                        StandardGameActions.CARD_COMMUNAL_HAVEN_TEMPLE) == 0)));

        add(cards, conductor("100402"));

        add(cards, CardBuilder.create("100407")
                                        .name("Conniver")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, false, false)));

        add(cards, CardBuilder.create("100419")
                                        .name("Contingency Planning")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(1))));

        add(cards, contract("100420"));
    }

    /**
     * Registers part 2 of MasterCardsCtoD (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, conventoDaPenhaVilaVelha("102375"));

        add(cards, MasterCardHelpers.clanBloodToUncontrolledMaster(
                                        "100421", "Convergence", "Pander"));

        add(cards, coronersContact("100424"));

        add(cards, CardBuilder.create("100425")
                                        .name("Corporal Reservoir")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100426")
                                        .name("Corporate Hunting Ground")
                                        .type("Master")
                                        .clan("Ventrue antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Ventrue antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("100435")
                                        .name("The Coven")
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
                                        .providedGameAction(StandardGameActions.theCovenAddBlood())
                                        .trigger(TriggerDefinitionBuilder.create("100435:handoff")
                                                        .name("The Coven (Discard Handoff)")
                                                        .onPhaseBegin(Phase.DISCARD)
                                                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                                                        .matchSubject(true)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.subject(game)
                                                                        .map(v -> v.as(PlayerView.class))
                                                                        .ifPresent(ctrl -> trigger.source(game)
                                                                                        .filter(coven -> coven.isInPlay()
                                                                                                        && !coven.isContested())
                                                                                        .ifPresent(coven -> ctrl.optionalId(
                                                                                                        Attributes.PREDATOR)
                                                                                                        .flatMap(predId -> game
                                                                                                                        .views()
                                                                                                                        .filter(v -> predId
                                                                                                                                        .equals(v.id()))
                                                                                                                        .filter(PlayerView.class::isInstance)
                                                                                                                        .map(PlayerView.class::cast)
                                                                                                                        .findFirst())
                                                                                                        .ifPresent(predator -> {
                                                                                                                coven.set(Attributes.CONTROLLER,
                                                                                                                                predator.id());
                                                                                                                coven.set(Attributes.ATTACHED_TO,
                                                                                                                                predator.id());
                                                                                                                coven.syncProvidedGameActions();
                                                                                                                ctrl.reconcile();
                                                                                                                predator.reconcile();
                                                                                                        }))))));

        add(cards, CardBuilder.create("100438")
                                        .name("Cracking the Wall")
                                        .type("Master")
                                        .clan("Malkavian antitribu")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsReadyClan("Malkavian antitribu")))));

        add(cards, CardBuilder.create("100442")
                                        .name("Creep Show")
                                        .type("Master")
                                        .trifle()
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, true, true)));

        add(cards, CardBuilder.create("100444")
                                        .name("Creepshow Casino")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.creepshowCasinoStealth()));

        add(cards, CardBuilder.create("100445")
                                        .name("Crematorium")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Harbinger of Skulls")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1,
                                                        controlsMinionMatching(
                                                                        allOf(isReady(), hasClan("Harbinger of Skulls")))))
                                        .providedGameAction(StandardGameActions.crematoriumBurnVampire()));

        add(cards, theCrocodileTemple("100449"));

        add(cards, cultivatedBloodShortage("100480"));

        add(cards, CardBuilder.create("100482")
                                        .name("Curmudgeon")
                                        .type("Master")
                                        .trifle()
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, true, false))
                                        .providedGameAction(StandardGameActions.curmudgeonChooseTarget()));

        add(cards, CardBuilder.create("100483")
                                        .name("Curse of Nitocris")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102313")
                                        .name("Cursed Abattoir")
                                        .type("Master")
                                        .path("Death and the Soul")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), isVampire(),
                                                                        hasPath("Death and the Soul")))))
                                        .providedGameAction(StandardGameActions.cursedAbattoirBleed())
                                        .trigger(TriggerDefinitionBuilder.create("102313:zombie_burned")
                                                        .name("Cursed Abattoir: Gain Counter on Zombie Burn")
                                                        .onCardBurned()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(abattoir -> {
                                                                                UUID burnedId = context.subjectId();
                                                                                UUID prevCtrl = context.previousControllerId()
                                                                                                .orElse(null);
                                                                                if (burnedId == null || !game.hasView(burnedId)
                                                                                                || !abattoir.controllerId()
                                                                                                                .equals(prevCtrl)) {
                                                                                        return;
                                                                                }
                                                                                boolean isZombie = game.getView(burnedId)
                                                                                                .optionalCard()
                                                                                                .map(c -> "Zombie"
                                                                                                                .equalsIgnoreCase(
                                                                                                                                c.get(Card.SUBTYPE)))
                                                                                                .orElse(false);
                                                                                if (isZombie) {
                                                                                        abattoir.set(Attributes.COUNTERS,
                                                                                                        abattoir.optionalInteger(
                                                                                                                        Attributes.COUNTERS,
                                                                                                                        0) + 1);
                                                                                }
                                                                        }))));

        add(cards, CardBuilder.create("100485")
                                        .name("Dabbler")
                                        .type("Master")
                                        .trifle()
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, true, false)));

        add(cards, theDamned("100490"));

        add(cards, danseMacabre("100491"));

        add(cards, CardBuilder.create("100493")
                                        .name("Dark Influences")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("102299")
                                        .name("Dead Pool")
                                        .type("Master")
                                        .unique()
                                        .clan("Lasombra")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), hasClan("Lasombra")))))
                                        .trigger(TriggerDefinitionBuilder.create("102299:vampire_leave_ready")
                                                        .name("Dead Pool: Add 1 Counter When Opposing Vampire Leaves Ready in Combat")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> {
                                                                UUID leavingId = context.subjectId();
                                                                if (leavingId == null || !game.hasView(leavingId)) {
                                                                        return;
                                                                }
                                                                View leaving = game.getView(leavingId);
                                                                if (!isVampire().test(game, leaving)) {
                                                                        return;
                                                                }
                                                                trigger.source(game)
                                                                                .filter(dp -> dp.isInPlay()
                                                                                                && !dp.isContested())
                                                                                .ifPresent(dp -> game.view().currentCombat()
                                                                                                .filter(combat -> combat
                                                                                                                .isCombatant(leavingId))
                                                                                                .map(combat -> combat
                                                                                                                .opposingMinionId(
                                                                                                                                leavingId))
                                                                                                .filter(game::hasView)
                                                                                                .map(game::getView)
                                                                                                .filter(opp -> dp.controllerId()
                                                                                                                .equals(
                                                                                                                                opp.optionalId(Attributes.CONTROLLER)
                                                                                                                                                .orElse(null)))
                                                                                                .filter(opp -> hasClan(
                                                                                                                "Lasombra")
                                                                                                                .test(game, opp))
                                                                                                .ifPresent(ignored -> dp.set(
                                                                                                                Attributes.COUNTERS,
                                                                                                                dp.optionalInteger(
                                                                                                                                Attributes.COUNTERS,
                                                                                                                                0)
                                                                                                                                + 1)));
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102299:bleed")
                                                        .name("Dead Pool: Burn 1 Counter for +2 Bleed")
                                                        .use()
                                                        .assignable(vampireOfClan("Lasombra"))
                                                        .usable(allOf(
                                                                        isActingMinion(),
                                                                        isBleedAction(),
                                                                        inActionState(
                                                                                        net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                        net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        net.vekn.vtes.enums.ActionState.MODIFY_ACTION,
                                                                                        net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                                                                        net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT,
                                                                                        net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS,
                                                                                        0) >= 1)
                                                        .evaluate((game, av) -> av.provider().ifPresent(dp -> {
                                                                dp.set(Attributes.COUNTERS,
                                                                                Math.max(0, dp.optionalInteger(
                                                                                                Attributes.COUNTERS, 0) - 1));
                                                                game.view().currentAction().ifPresent(action -> {
                                                                        action.set(Attributes.BLEED_AMOUNT,
                                                                                        action.optionalInteger(
                                                                                                        Attributes.BLEED_AMOUNT,
                                                                                                        0) + 2);
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                        .orElse(null),
                                                                                        "+2 bleed");
                                                                });
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102299:votes")
                                                        .name("Dead Pool: Burn 1 Counter for +2 Votes")
                                                        .use()
                                                        .assignable(vampireOfClan("Lasombra"))
                                                        .usable(allOf(
                                                                        isReady(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS,
                                                                                        0) >= 1)
                                                        .argument(OptionChoiceArgument.builder(
                                                                        Attributes.VOTE_SIDE,
                                                                        ArgumentPromptSpec.OptionDomain.CUSTOM)
                                                                        .options(List.of(
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.FOR.name(),
                                                                                                        "For"),
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.AGAINST.name(),
                                                                                                        "Against")))
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(dp -> av.subject().ifPresent(vamp -> {
                                                                                dp.set(Attributes.COUNTERS,
                                                                                                Math.max(0, dp.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0) - 1));
                                                                                VoteSide side = VoteSide.valueOf(
                                                                                                av.mandatoryString(
                                                                                                                Attributes.VOTE_SIDE)
                                                                                                                .toUpperCase());
                                                                                game.view().currentReferendum().ifPresent(
                                                                                                ref -> ref.castDirectVotes(
                                                                                                                av.controller().id(),
                                                                                                                vamp.id(),
                                                                                                                side,
                                                                                                                2));
                                                                        })))));

        add(cards, dealWithTheDevil("100506"));

        add(cards, CardBuilder.create("100521")
                                        .name("Dementation")
                                        .type("Master")
                                        .disciplineMasterEffects("dem")
                                        .gameAction(StandardGameActions.disciplineMaster("dem")));

        add(cards, demonstration("100522"));

        add(cards, CardBuilder.create("100526")
                                        .name("Depravity")
                                        .type("Master")
                                        .unique()
                                        .poolCost(1)
                                        .attributeEffect(Attributes.STRENGTH, 1)
                                        .actionModifier(LibraryActionModifiers.attachedStealthOnActionKind(
                                                ActionKind.DIABLERIE, 1))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsMinionMatching(
                                                                                        allOf(isReady(), isVampire()))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(actionView -> actionView.game().views()
                                                                                        .filter(v -> actionView.controllerId()
                                                                                                        .equals(v.optionalId(
                                                                                                                        Attributes.CONTROLLER)
                                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isReady().test(
                                                                                                        actionView.game(), v))
                                                                                        .filter(v -> isVampire().test(
                                                                                                        actionView.game(), v))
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
                                                                        }))));

        add(cards, CardBuilder.create("102377")
                                        .name("Destilaria Estrela da Para\u00edba")
                                        .type("Master")
                                        .location()
                                        .clan("Nosferatu")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))));

        add(cards, CardBuilder.create("100533")
                                        .name("Detection")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100535")
                                        .name("Development")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100543")
                                        .name("The Diamond Thunderbolt")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("100545")
                                        .name("Direct Intervention")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(allOf(
                                                                        inWindow(GameWindow.CANCEL_WINDOW),
                                                                        currentActionIsMinionCard(),
                                                                        canPayPool(1)))
                                                        .evaluate((game, actionView) -> {
                                                                actionView.cancelParent();
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, dirtyContract("100546"));

        add(cards, disPater("100548"));

        add(cards, CardBuilder.create("100572")
                                        .name("Dominate")
                                        .type("Master")
                                        .disciplineMasterEffects("dom")
                                        .gameAction(StandardGameActions.disciplineMaster("dom")));

        add(cards, dominion("100574"));

        add(cards, doubleSpiralCorporation("102378"));

        add(cards, CardBuilder.create("100588")
                                        .name("Dreams of the Sphinx")
                                        .type("Master")
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100588:hand_size")
                                                        .name("Dreams of the Sphinx: +2 Hand Size")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(providerUnlockedControlledBySubject())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView ctrl = game.view()
                                                                                                .player(card.controllerId());
                                                                                ctrl.set(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                                                                                                ctrl.optionalInteger(
                                                                                                                Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                                                                                                                0) + 2);
                                                                                lockAndTickDreamsOfTheSphinx(game, card);
                                                                                game.queue().push(Events
                                                                                                .drawToHandsize(ctrl.id()));
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100588:gain_pool")
                                                        .name("Dreams of the Sphinx: Gain 1 Pool (Edge)")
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
                                                                        && Optional.of(subject.id()).equals(game.view()
                                                                                        .optionalId(Attributes.EDGE_HOLDER)))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView ctrl = game.view()
                                                                                                .player(card.controllerId());
                                                                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                                                                lockAndTickDreamsOfTheSphinx(game, card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100588:add_blood")
                                                        .name("Dreams of the Sphinx: +1 Blood to Uncontrolled Vampire")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.views().anyMatch(v -> v.optionalEnum(
                                                                                        Attributes.REGION, Region.class,
                                                                                        null) == Region.UNCONTROLLED
                                                                                        && subject.id().equals(v.optionalId(
                                                                                                        Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                        && isVampire().test(game, v)))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_CARD, isVampire()))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                actionView.optionalId(Attributes.TARGET_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .ifPresent(v -> v.set(
                                                                                                                Attributes.BLOOD,
                                                                                                                v.optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0)
                                                                                                                                + 1));
                                                                                lockAndTickDreamsOfTheSphinx(game, card);
                                                                                game.reconcile();
                                                                        }))));
    }

    /**
     * Registers part 3 of MasterCardsCtoD (3 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, dropPointNetwork("100590"));

        add(cards, CardBuilder.create("100594")
                                        .name("Dummy Corporation")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(StandardGameActions.dummyCorporationReduceBleed()));

        add(cards, CardBuilder.create("100541")
                                        .name("D\u00eda de los Muertos")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        (game, subject) -> !game.view().optionalBoolean(
                                                                                        Attributes.DIA_DE_LOS_MUERTOS_PLAYED,
                                                                                        false)))
                                                        .evaluate((game, actionView) -> {
                                                                game.view().set(Attributes.DIA_DE_LOS_MUERTOS_PLAYED, true);
                                                                View ctrl = actionView.controller();
                                                                if (ctrl != null) {
                                                                        ctrl.set(Attributes.DIA_DE_LOS_MUERTOS_ROUND,
                                                                                        game.view().optionalInteger(
                                                                                                        Attributes.ROUND, 0));
                                                                }
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));
    }

private static final String CLAN_GIOVANNI = "Giovanni";

private static List<UUID> ashHeapIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream().map(View::id).toList();
    }

private static void attachVoteBonusEffect(
            Game game, ActionView action, UUID controllerId, String cardId, String effectDefId, UUID targetMinionId, int votes) {
        ActionEffectView.Builder eb = ActionEffectView.builder(game)
                .actionEffectDefinitionId(effectDefId)
                .actionId(action.id())
                .effectKind(GameActionType.MODIFIER)
                .effectPlayerId(controllerId)
                .subjectId(targetMinionId)
                .attribute(Attributes.TARGET_MINION, targetMinionId.toString())
                .attribute(Attributes.VOTES, String.valueOf(votes));
        if (cardId != null) {
            eb.cardId(cardId);
        }
        eb.build();
        game.reconcile();
    }

/**
     * Builds {@code Cadet} ({@code 100275}): Trifle; put on a non-Black Hand Sabbat vampire in your
     * uncontrolled region (max 1 Cadet); while controlled, that vampire is Black Hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cadet(String id) {
        return CardBuilder.create(id)
                .name("Cadet")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(Card.BLACK_HAND, "Black Hand from Cadet"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, subject) -> !eligibleCadetTargets(game, subject.id(), id).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> eligibleCadetTargets(av.game(), av.controllerId(), id))
                                .build())
                        .evaluate((game, av) -> {
                            View target = game.getView(av.mandatoryId(Attributes.TARGET_CARD));
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code Cairo Int'l Airport} ({@code 100277}): unique location, 2 pool; any minion you
     * control may burn 1 blood on an uncontrolled minion in your prey's uncontrolled region as a
     * directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cairoIntlAirport(String id) {
        return CardBuilder.create(id)
                .name("Cairo Int'l Airport")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_uncontrolled_blood")
                        .name("Cairo Int'l Airport: Burn 1 Blood on Prey's Uncontrolled Minion")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                        .ifPresent(unc -> {
                                            int cur = unc.optionalInteger(Attributes.BLOOD, 0);
                                            if (cur > 0) {
                                                unc.set(Attributes.BLOOD, cur - 1);
                                            }
                                        })))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject != null
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && !preyUncontrolledWithBlood(game, subject.controllerId()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> preyUncontrolledWithBlood(av.game(), av.controllerId()))
                                .build()));
    }

/**
     * Builds {@code Camarilla Conclave} ({@code 102269}): unique master requiring a ready Justicar
     * or Inner Circle member; enters play with 4 counters; during a political action by a
     * Camarilla vampire you control or its polling step, burn 1 counter to give the acting vampire
     * +1 stealth or give each non-Camarilla vampire -1 vote; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder camarillaConclave(String id) {
        BiPredicate<Game, View> req = controlsMinionMatching(
                allOf(isReady(), isVampire(), hasAnyTitle(Title.JUSTICAR, Title.INNER_CIRCLE)));
        return CardBuilder.create(id)
                .name("Camarilla Conclave")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        ReferendumView ref = game.view().currentReferendum().orElse(null);
                        if (ref == null) {
                            return false;
                        }
                        String activeRefId = provider.optionalString(Attributes.OPTION).orElse("");
                        int penalty = provider.optionalInteger(Attributes.AMOUNT, 0);
                        return penalty > 0
                                && ref.id().toString().equals(activeRefId)
                                && isVampire().test(game, host)
                                && !hasSect(Sect.CAMARILLA).test(game, host);
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        int penalty = provider.optionalInteger(Attributes.AMOUNT, 0);
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - penalty), "-" + penalty + " vote from Camarilla Conclave");
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(req)
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                card.set(Attributes.BLOOD, 4);
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name("Camarilla Conclave: Burn Counter (+1 Stealth or -1 Non-Camarilla Votes)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || !(subject instanceof PlayerView player)
                                    || !player.id().equals(provider.controllerId())
                                    || provider.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || action.actionKind() != ActionKind.POLITICAL) {
                                return false;
                            }
                            View actor = action.actingMinion().orElse(null);
                            if (actor == null
                                    || !player.id().equals(actor.controllerId())
                                    || !vampireOfSect(Sect.CAMARILLA).test(game, actor)) {
                                return false;
                            }
                            boolean stealthNeeded = action.state() == ActionState.BLOCK_ATTEMPT
                                    && action.blockingMinionId().isPresent()
                                    && action.intercept() >= action.stealth();
                            boolean referendumOpen = game.view().currentReferendum().isPresent();
                            return stealthNeeded || referendumOpen;
                        })
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    ActionView action = av.game().view().currentAction().orElse(null);
                                    if (action != null
                                            && action.state() == ActionState.BLOCK_ATTEMPT
                                            && action.blockingMinionId().isPresent()
                                            && action.intercept() >= action.stealth()) {
                                        items.add(new ArgumentPromptSpec.OptionItem("STEALTH", "+1 stealth"));
                                    }
                                    if (av.game().view().currentReferendum().isPresent()) {
                                        items.add(new ArgumentPromptSpec.OptionItem("MINUS_VOTE", "-1 vote"));
                                    }
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int counters = card.optionalInteger(Attributes.BLOOD, 0);
                            if (counters <= 0) {
                                return;
                            }
                            String mode = av.mandatoryString(Attributes.OPTION).toUpperCase();
                            if ("MINUS_VOTE".equals(mode)) {
                                game.view().currentReferendum().ifPresent(ref -> {
                                    String refIdStr = ref.id().toString();
                                    int prev = refIdStr.equals(card.optionalString(Attributes.OPTION).orElse(""))
                                            ? card.optionalInteger(Attributes.AMOUNT, 0)
                                            : 0;
                                    card.set(Attributes.OPTION, refIdStr);
                                    card.set(Attributes.AMOUNT, prev + 1);
                                });
                            } else {
                                game.view().currentAction().ifPresent(action ->
                                        action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1));
                            }
                            if (counters - 1 <= 0) {
                                card.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.BLOOD, counters - 1);
                            }
                        })));
    }

/**
     * Builds {@code Carnivale} ({@code 100299}): unique master; put on a ready Toreador; you may burn
     * this card to give this Toreador +1 stealth for the current action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder carnivale(String id) {
        BiPredicate<Game, View> validHost = allOf(isVampire(), hasClan("Toreador"), isReady());
        return CardBuilder.create(id)
                .name("Carnivale")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.attachMasterToMinion(validHost, false))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Carnivale: Burn for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Carnivale"))
                        .assignable(allOf(isVampire(), hasClan("Toreador")))
                        .usable(allOf(isReady(), canGainStealth()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.moveTo(Region.ASH_HEAP);
                            game.reconcile();
                        })));
    }

/**
     * Builds {@code Carthage Remembered} ({@code 100302}): Brujah master, 1 pool; Brujah princes
     * and Brujah justicars get +1 stealth on bleed actions; any minion may burn this card as a
     * directed action (Ventrue and Malkavians get -1 stealth on that action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder carthageRemembered(String id) {
        return CardBuilder.create(id)
                .name("Carthage Remembered")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_BRUJAH)
                .poolCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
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
                                && vampireOfClan(MasterCardHelpers.CLAN_BRUJAH).test(game, actor)
                                && hasAnyTitle(Title.PRINCE, Title.JUSTICAR).test(game, actor);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 stealth from Carthage Remembered");
                    }
                })
                .gameAction(MasterCardHelpers.putInPlayMasterAction(1, controlsReadyClan(MasterCardHelpers.CLAN_BRUJAH)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Carthage Remembered",
                        isMinion(),
                        0,
                        (game, action) -> action.actingMinion()
                                .filter(m -> hasClan(MasterCardHelpers.CLAN_VENTRUE).test(game, m)
                                        || hasClan(MasterCardHelpers.CLAN_MALKAVIAN).test(game, m))
                                .isPresent() ? -1 : 0));
    }

/**
     * Builds {@code Census Taker} ({@code 100314}): unique master, 1 pool; put on a ready Black
     * Hand vampire; during an action, lock attached vampire to give another Sabbat vampire +1 bleed
     * or +2 votes, or give another Black Hand vampire +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder censusTaker(String id) {
        BiPredicate<Game, View> validHost = allOf(isReady(), isVampire(), isBlackHand());
        return CardBuilder.create(id)
                .name("Census Taker")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .actionEffectDefinition(ActionEffectDefinition.modifier(id + ":votes_eff")
                        .build())
                .gameAction(MasterCardHelpers.attachToAnyMinionAction(1, validHost, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":support")
                        .name("Census Taker: Lock to Grant +1 Bleed, +2 Votes, or +1 Intercept")
                        .use()
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), hasActiveAction()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isContested()
                                && subject != null
                                && Objects.equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null), subject.id()))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    items.add(new ArgumentPromptSpec.OptionItem("BLEED", "+1 bleed"));
                                    items.add(new ArgumentPromptSpec.OptionItem("VOTES", "+1 vote"));
                                    ActionView action = av.game().view().currentAction().orElse(null);
                                    if (action != null
                                            && action.state() == ActionState.BLOCK_ATTEMPT
                                            && action.blockingMinionId().isPresent()
                                            && action.stealth() > action.intercept()) {
                                        items.add(new ArgumentPromptSpec.OptionItem("INTERCEPT", "+1 intercept"));
                                    }
                                    return items;
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID actorId = av.subjectId().orElse(null);
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && !v.id().equals(actorId)
                                                    && isReady().test(av.game(), v)
                                                    && isVampire().test(av.game(), v)
                                                    && (hasSect(Sect.SABBAT).test(av.game(), v)
                                                            || isBlackHand().test(av.game(), v)))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.subject().ifPresent(bearer -> {
                            bearer.set(Attributes.LOCKED, true);
                            String mode = av.mandatoryString(Attributes.OPTION).toUpperCase();
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            if ("BLEED".equals(mode)) {
                                action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                            } else if ("INTERCEPT".equals(mode)) {
                                action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            } else if ("VOTES".equals(mode)) {
                                av.optionalId(Attributes.TARGET_MINION).ifPresent(targetId ->
                                        attachVoteBonusEffect(game, action, av.controllerId(), id, id + ":votes_eff", targetId, 2));
                            }
                        })));
    }

/**
     * Builds {@code Chanjelin Ward} ({@code 100326}): Kiasyd, Burn Option; attach to controlled
     * vampire (other Methuselahs' actions targeting host cost +1 blood; host may burn to fail an
     * action targeting host; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder chanjelinWard(String id) {
        return MasterCardHelpers.masterCard(id, "Chanjelin Ward", "Kiasyd", 0, false, false, true, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, controlsReadyClan("Kiasyd"),
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v)
                                && notHasAttachedCard(id).test(game, v), null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Chanjelin Ward: Burn to Cause Action Targeting Host to Fail")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    action.failFromEffect();
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && game.view().currentAction()
                                        .map(a -> subject.id().equals(a.optionalId(Attributes.TARGET_MINION).orElse(null)))
                                        .orElse(false)));
    }

/**
     * Builds {@code Church of the Order of St. Blaise} ({@code 100347}): unique location, requires
     * ready Sabbat vampire; lock to add 1 counter to another location you control that uses
     * counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder churchOfTheOrderOfStBlaise(String id) {
        return CardBuilder.create(id)
                .name("Church of the Order of St. Blaise")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(
                        0, controlsMinionMatching(allOf(isReady(), vampireOfSect(Sect.SABBAT)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Church of the Order of St. Blaise: Add 1 Counter to Location")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> !v.id().equals(provider.id())
                                        && v.isInPlay() && !v.isContested()
                                        && player.id().equals(v.controllerId())
                                        && v.optionalCard().map(Card::isLocation).orElse(false)
                                        && (v.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                || v.optionalInteger(Attributes.BLOOD, 0) > 0)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.provider().map(provider -> av.game().views()
                                        .filter(v -> !v.id().equals(provider.id())
                                                && v.isInPlay() && !v.isContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && v.optionalCard().map(Card::isLocation).orElse(false)
                                                && (v.optionalInteger(Attributes.COUNTERS, 0) > 0
                                                        || v.optionalInteger(Attributes.BLOOD, 0) > 0))
                                        .map(View::id)
                                        .toList()).orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(loc -> {
                                    provider.set(Attributes.LOCKED, true);
                                    if (loc.optionalInteger(Attributes.BLOOD, 0) > 0
                                            && loc.optionalInteger(Attributes.COUNTERS, 0) == 0) {
                                        loc.set(Attributes.BLOOD, loc.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    } else {
                                        loc.set(Attributes.COUNTERS, loc.optionalInteger(Attributes.COUNTERS, 0) + 1);
                                    }
                                }))));
    }

/**
     * Builds {@code Command Performance} ({@code 100383}): Daughter of Cacophony, unique, cost 2
     * pool, burn option; during your minion phase, lock to unlock a ready Daughter of Cacophony;
     * titled vampires can call a +1 stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder commandPerformance(String id) {
        return CardBuilder.create(id)
                .name("Command Performance")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan("Daughter of Cacophony")
                .poolCost(2)
                .burnOption()
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan("Daughter of Cacophony")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Command Performance: Unlock Daughter of Cacophony")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MINION), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && game.views().anyMatch(v -> isReady().test(game, v)
                                        && v.optionalBoolean(Attributes.LOCKED, false)
                                        && vampireOfClan("Daughter of Cacophony").test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReady().test(av.game(), v)
                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                && vampireOfClan("Daughter of Cacophony").test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(target -> {
                                    provider.set(Attributes.LOCKED, true);
                                    target.set(Attributes.LOCKED, false);
                                }))))
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(id + ":burn_ref:ref", 0))
                .providedGameAction(MasterCardHelpers.referendumBurnMasterAction(
                        id + ":burn_ref", "Call Referendum to Burn Command Performance",
                        allOf(isVampire(), isTitled())));
    }

/**
     * Builds {@code Communal Haven: Cathedral} ({@code 100385}): location, 1 pool; lock during your
     * master phase to transfer equipment and/or move blood between any two ready Sabbat vampires
     * you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder communalHavenCathedral(String id) {
        return MasterCardHelpers.transferBetweenReadyVampiresLocation(
                id,
                "Communal Haven: Cathedral",
                false,
                1,
                vampireOfSect(Sect.SABBAT),
                true,
                false);
    }

/**
     * Builds {@code Conductor} ({@code 100402}): Daughter of Cacophony unique master, 1 pool; put
     * on a Daughter of Cacophony; while this Daughter of Cacophony is unlocked or acting, each
     * unlocked or acting Daughter of Cacophony gets +1 vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder conductor(String id) {
        return CardBuilder.create(id)
                .name("Conductor")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_DAUGHTER)
                .poolCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        View attachedHost = provider.optionalId(Attributes.ATTACHED_TO)
                                .flatMap(hid -> MasterCardHelpers.findView(game, hid))
                                .orElse(null);
                        if (attachedHost == null || !isUnlockedOrActing(game, attachedHost)) {
                            return false;
                        }
                        return isReady().test(game, host)
                                && vampireOfClan(MasterCardHelpers.CLAN_DAUGHTER).test(game, host)
                                && isUnlockedOrActing(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Conductor");
                    }
                })
                .gameAction(MasterCardHelpers.attachToAnyMinionAction(
                        1,
                        allOf(isVampire(), hasClan(MasterCardHelpers.CLAN_DAUGHTER), anyOf(isReady(), isInTorpor())),
                        controlsReadyClan(MasterCardHelpers.CLAN_DAUGHTER)));
    }

/**
     * Builds {@code Contract} ({@code 100420}): master contract; choose a Banu Haqim and put this
     * card on a ready minion; the chosen Banu Haqim can enter combat with the attached minion as a
     * +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder contract(String id) {
        return MasterCardHelpers.chosenVampireContract(
                id,
                "Contract",
                null,
                false,
                false,
                allOf(isVampire(), hasClan(MasterCardHelpers.CLAN_BANU_HAQIM)),
                isReady(),
                false);
    }

/**
     * Builds {@code Convento da Penha, Vila Velha} ({@code 102375}): unique location, 1 pool;
     * during a political action, any Methuselah can lock this location to give an acting vampire
     * they control +1 stealth (other Methuselahs give the controller 1 pool).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder conventoDaPenhaVilaVelha(String id) {
        return CardBuilder.create(id)
                .name("Convento da Penha, Vila Velha")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Convento da Penha: Lock for +1 Stealth on Political Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || !(subject instanceof PlayerView player)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.actionKind() != ActionKind.POLITICAL
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || action.blockingMinionId().isEmpty()
                                    || action.intercept() < action.stealth()) {
                                return false;
                            }
                            View actor = action.actingMinion().orElse(null);
                            if (actor == null || !player.id().equals(actor.controllerId())
                                    || !isVampire().test(game, actor)) {
                                return false;
                            }
                            return player.id().equals(provider.controllerId()) || player.pool() >= 1;
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView user = game.view().player(av.controllerId());
                            UUID locCtrlId = loc.controllerId();
                            if (locCtrlId != null && !locCtrlId.equals(user.id())) {
                                MasterCardHelpers.burnPool(game, user, 1);
                                MasterCardHelpers.gainPool(game.view().player(locCtrlId), 1);
                            }
                            loc.set(Attributes.LOCKED, true);
                            game.view().currentAction().ifPresent(action ->
                                    action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1));
                        })));
    }

/**
     * Builds {@code Coroner's Contact} ({@code 100424}): master, 1 pool; search your crypt for a
     * Samedi, place it in your uncontrolled region with 1 blood from the blood bank, and shuffle.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder coronersContact(String id) {
        return MasterCardHelpers.searchCryptToUncontrolledMaster(
                id,
                "Coroner's Contact",
                1,
                c -> c.isVampire() && MasterCardHelpers.CLAN_SAMEDI.equalsIgnoreCase(c.get(Card.CLAN)),
                1);
    }

/**
     * Builds {@code Cultivated Blood Shortage} ({@code 100480}): put in play; each Ventrue burns
     * 1 blood during controller's unlock phase (or locks if unable); any vampire may burn as +1
     * stealth D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cultivatedBloodShortage(String id) {
        return MasterCardHelpers.masterCard(id, "Cultivated Blood Shortage", null, 0, false, false, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Cultivated Blood Shortage: Ventrue Burn 1 Blood or Lock")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                net.vekn.vtes.cards.CardRequirements.inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_burn")
                                && subject instanceof PlayerView active
                                && !active.isOusted()
                                && game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                                        && active.id().equals(v.controllerId())
                                        && isReady().test(game, v)
                                        && hasClan("Ventrue").test(game, v)))
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_burn");
                            UUID activeId = av.controllerId();
                            game.views()
                                    .filter(v -> v.isInPlay() && !v.isContested()
                                            && activeId.equals(v.controllerId())
                                            && isReady().test(game, v)
                                            && hasClan("Ventrue").test(game, v))
                                    .toList()
                                    .forEach(v -> {
                                        if (v.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(v, 1);
                                        } else {
                                            v.set(Attributes.LOCKED, true);
                                        }
                                    });
                            game.reconcile();
                        })))
                .providedGameAction(MasterCardHelpers.burnMasterAsAction(id, "Cultivated Blood Shortage", 1, true));
    }

/**
     * Builds {@code Danse Macabre} ({@code 100491}): choose a ready Sabbat vampire you control;
     * marks that vampire so once this turn after a successful action they may burn 1 blood to
     * unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder danseMacabre(String id) {
        return MasterCardHelpers.masterCard(id, "Danse Macabre", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsReadyVampireOfSect(Sect.SABBAT))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && isReady().test(av.game(), v)
                                                && vampireOfSect(Sect.SABBAT).test(av.game(), v))
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView_Wave21(game, tid))
                                .ifPresent(v -> MasterCardHelpers.attachMasterToView(game, av, v, null))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Danse Macabre: Burn 1 Blood to Unlock After Successful Action")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    action.actingMinion().ifPresent(a -> {
                                        StandardGameActions.payBlood(a, 1);
                                        a.set(Attributes.LOCKED, false);
                                    });
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                            .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c));
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_eot")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Deal with the Devil} ({@code 100506}): discard your hand and draw a new one;
     * do not replace this card until after you discard your hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dealWithTheDevil(String id) {
        return CardBuilder.create(id)
                .name("Deal with the Devil")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            List<CardView> toDiscard = List.copyOf(player.hand());
                            for (CardView card : toDiscard) {
                                card.moveTo(Region.ASH_HEAP);
                            }
                            player.reconcile();
                        }));
    }

/**
     * Builds {@code Demonstration} ({@code 100522}): 1 pool, Unique, Ventrue antitribu; put in
     * play; lock during polling to cancel votes and ballots of any vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder demonstration(String id) {
        return MasterCardHelpers.masterCard(id, "Demonstration", "Ventrue antitribu", 1, true, false, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(1, controlsReadyClan("Ventrue antitribu")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":abstain")
                        .name("Demonstration: Lock to Cancel Vampire's Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveReferendum()))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id()))
                        .argument(MasterCardHelpers.readyVampireTargetArg())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION).ifPresent(tid -> game.view().currentReferendum()
                                    .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(tid, "Demonstration")));
                        }));
    }

/**
     * Builds {@code Dirty Contract} ({@code 100546}): Samedi contract (burn option); choose any
     * Samedi and put on any minion except a Nosferatu or Giovanni; the chosen Samedi can enter
     * combat with the attached minion as a +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dirtyContract(String id) {
        return MasterCardHelpers.chosenVampireContract(
                id,
                "Dirty Contract",
                MasterCardHelpers.CLAN_SAMEDI,
                false,
                true,
                allOf(isVampire(), hasClan(MasterCardHelpers.CLAN_SAMEDI)),
                allOf(isMinion(), anyOf(isReady(), isInTorpor()),
                        not(hasClan("Nosferatu")), not(hasClan(CLAN_GIOVANNI))),
                false);
    }

/**
     * Builds {@code Dis Pater} ({@code 100548}): Giovanni unique master; once each action, when a
     * Giovanni you control is bleeding your prey, remove 7 cards in your ash heap from the game to
     * give that action +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder disPater(String id) {
        return CardBuilder.create(id)
                .name("Dis Pater")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_GIOVANNI)
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, controlsReadyClan(CLAN_GIOVANNI)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed_boost")
                        .name("Dis Pater: Remove 7 Ash Heap Cards for +1 Bleed")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), hasActiveAction(), isBleedAction()))
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || !(subject instanceof PlayerView player)
                                    || !player.id().equals(provider.controllerId())) {
                                return false;
                            }
                            if (player.ashHeap().size() < 7) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.id().toString().equals(provider.optionalString(Attributes.OPTION).orElse(""))) {
                                return false;
                            }
                            View actor = action.actingMinion().orElse(null);
                            PlayerView prey = MasterCardHelpers.preyOf(game, player.id()).orElse(null);
                            return actor != null
                                    && player.id().equals(actor.controllerId())
                                    && vampireOfClan(CLAN_GIOVANNI).test(game, actor)
                                    && prey != null
                                    && Objects.equals(prey.id(), action.targetPlayerId().orElse(null));
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 7)
                                .candidates(av -> ashHeapIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            if (!removeAshHeapCards(game, ctrl, av.optionalString(Attributes.TARGET_CARD_2).orElse(""), 7)) {
                                return;
                            }
                            card.set(Attributes.OPTION, action.id().toString());
                            action.set(Attributes.BLEED_AMOUNT, action.optionalInteger(Attributes.BLEED_AMOUNT, 0) + 1);
                        })));
    }

/**
     * Builds {@code Dominion} ({@code 100574}): attach to a Black Hand vampire (vampires must
     * burn 1 blood to attempt to block; max 1).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dominion(String id) {
        return MasterCardHelpers.masterCard(id, "Dominion", null, 0, false, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(0, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v)
                                && isBlackHand().test(game, v) && notHasAttachedCard(id).test(game, v), null));
    }

/**
     * Builds {@code Double Spiral Corporation} ({@code 102378}): unique location; lock to discard
     * a card; during your influence phase, lock to get +1 transfer; vampires can steal this
     * location as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder doubleSpiralCorporation(String id) {
        return CardBuilder.create(id)
                .name("Double Spiral Corporation")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard")
                        .name("Double Spiral Corporation: Lock to Discard a Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(isPlayer())
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject)
                                && subject instanceof PlayerView p && !p.hand().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> MasterCardHelpers.handIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            loc.set(Attributes.LOCKED, true);
                            MasterCardHelpers.discardOneChosenOrFirst(game, ctrl, av.optionalId(Attributes.TARGET_CARD).orElse(null));
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":transfer")
                        .name("Double Spiral Corporation: Lock for +1 Transfer")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.INFLUENCE), isActivePlayer()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedControlledByPlayer(provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            loc.set(Attributes.LOCKED, true);
                            ctrl.set(Attributes.TRANSFERS, ctrl.transfers() + 1);
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal Double Spiral Corporation", isVampire(), null));
    }

/**
     * Builds {@code Drop Point Network} ({@code 100590}): master, 1 pool, requires a ready Black
     * Hand vampire; remove 7 cards in your ash heap from the game to search your library for a
     * minion card, move it to your hand, shuffle, and discard 1 card afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dropPointNetwork(String id) {
        return CardBuilder.create(id)
                .name("Drop Point Network")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                canPayPool(1),
                                controlsMinionMatching(allOf(isReady(), isVampire(), isBlackHand())),
                                (game, subject) -> subject instanceof PlayerView p && p.ashHeap().size() >= 7))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 7)
                                .candidates(av -> ashHeapIds(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> MasterCardHelpers.libraryMatching(av.game(), av.controllerId(),
                                        MasterCardHelpers::isMinionLibraryCard))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (removeAshHeapCards(game, ctrl, av.optionalString(Attributes.TARGET_CARD_2).orElse(""), 7)) {
                                UUID fetchedId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                                av.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                                        .ifPresent(found -> {
                                            found.moveTo(Region.HAND);
                                            ctrl.reconcile();
                                        });
                                ctrl.shuffle(ctrl.library());
                                UUID otherHandId = ctrl.hand().stream()
                                        .map(View::id)
                                        .filter(hid -> !hid.equals(fetchedId))
                                        .findFirst()
                                        .orElse(null);
                                MasterCardHelpers.discardOneChosenOrFirst(game, ctrl, otherHandId);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

private static List<UUID> eligibleCadetTargets(Game game, UUID controllerId, String cardId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v)
                        && hasSect(Sect.SABBAT).test(game, v)
                        && not(isBlackHand()).test(game, v))
                .filter(v -> v.attachedViews().stream()
                        .noneMatch(att -> att.isInPlay() && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                .map(View::id)
                .toList();
    }

private static boolean isUnlockedOrActing(Game game, View minion) {
        if (!minion.optionalBoolean(Attributes.LOCKED, false)) {
            return true;
        }
        return game.view().currentAction()
                .flatMap(ActionView::actingMinion)
                .map(a -> a.id().equals(minion.id()))
                .orElse(false);
    }

private static List<UUID> preyUncontrolledWithBlood(Game game, UUID playerId) {
        PlayerView prey = MasterCardHelpers.preyOf(game, playerId).orElse(null);
        if (prey == null) {
            return List.of();
        }
        return MasterCardHelpers.uncontrolledMatching(game, prey.id(), v -> v.optionalInteger(Attributes.BLOOD, 0) > 0);
    }

private static boolean removeAshHeapCards(Game game, PlayerView ctrl, String csvIds, int required) {
        List<CardView> toRemove = new ArrayList<>();
        for (UUID uid : MasterCardHelpers.parseUuidList(csvIds)) {
            MasterCardHelpers.findCardView(game, uid)
                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && ctrl.id().equals(c.ownerId()))
                    .ifPresent(toRemove::add);
        }
        if (toRemove.size() < required) {
            for (CardView c : ctrl.ashHeap()) {
                if (toRemove.size() >= required) {
                    break;
                }
                if (toRemove.stream().noneMatch(r -> r.id().equals(c.id()))) {
                    toRemove.add(c);
                }
            }
        }
        if (toRemove.size() < required) {
            return false;
        }
        for (int i = 0; i < required; i++) {
            toRemove.get(i).moveTo(Region.REMOVED);
        }
        ctrl.reconcile();
        return true;
    }

/**
     * Builds {@code The Crocodile Temple} ({@code 100449}): Unique location, Ministry; lock
     * after resolution of a successful action directed at you to inflict 1 environmental damage
     * on acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theCrocodileTemple(String id) {
        return MasterCardHelpers.masterCard(id, "The Crocodile Temple", "Ministry", 0, true, true, false, false)
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(0, controlsReadyClan("Ministry")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":smite")
                        .name("The Crocodile Temple: Lock for 1 Environmental Damage")
                        .reaction(ActionEffectDefinition.reaction()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> MasterCardHelpers.findView_Wave21(game, cid))
                                            .ifPresent(loc -> loc.set(Attributes.LOCKED, true));
                                    action.actingMinion().ifPresent(a -> MasterCardHelpers.applyUnpreventableDamage(game, a, 1));
                                }))
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id())));
    }

/**
     * Builds {@code The Damned} ({@code 100490}): 1 pool, Unique; attach to a vampire with
     * capacity below 5 (burns 1 additional blood after each successful bleed).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theDamned(String id) {
        return MasterCardHelpers.masterCard(id, "The Damned", null, 1, true, false, false, false)
                .gameAction(MasterCardHelpers.attachMasterToMinionAction(1, null,
                        (game, v) -> isReady().test(game, v) && isVampire().test(game, v) && MasterCardHelpers.capacityOf(v) < 5, null));
    }
}
