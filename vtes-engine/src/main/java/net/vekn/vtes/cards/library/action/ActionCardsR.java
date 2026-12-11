package net.vekn.vtes.cards.library.action;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasNotClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasTrait;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonSterile;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isRedList;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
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
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasAttachedCardId;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Action library card registrations (37 cards, alphabetical).
 */
public final class ActionCardsR {

    private ActionCardsR() {
    }

    /**
     * Registers part 1 of ActionCardsR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, rampage("101539"));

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

        add(cards, CardBuilder.create("101546")
                                        .name("Rastacourere")
                                        .type("Action")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(1))));

        add(cards, rave("101549"));

        add(cards, CardBuilder.create("101554")
                                        .name("Raw Recruit")
                                        .type("Action")
                                        .clan("Gargoyle")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireOfClan("Gargoyle"), hasTrait("slave")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, rayzeelsSong("101555"));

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

        add(cards, recruitingParty("101568"));

        add(cards, recruitmentExercise("101570"));

        add(cards, CardBuilder.create("101571")
                                        .name("Recure of the Homeland")
                                        .type("Action")
                                        .clan("Tremere antitribu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Tremere antitribu"))
                                                        .usable(isInTorpor())));

        add(cards, redList("101574"));

        add(cards, redistribution("101579"));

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

        add(cards, releaseOfTheShackledSoul("101593"));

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

        add(cards, repairTheUndeadFlesh("101604"));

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

        add(cards, restructure("101615"));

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

        add(cards, CardBuilder.create("101620")
                                        .name("The Return to Innocence")
                                        .type("Action")
                                        .bloodCost(4)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(readyWithBlood(4))));

        add(cards, reunionKamut("101621"));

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

        add(cards, revelationOfTheSire("101625"));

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
                                                        .argument(net.vekn.vtes.effects.arguments.EntityChoiceArgument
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

        add(cards, CardBuilder.create("101638")
                                        .name("Rise of the Fallen")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isMinion(), isInfernal()))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ritualChallenge("101641"));

        add(cards, rootOfVitality("101652"));

        add(cards, CardBuilder.create("101657")
                                        .name("Rubicon")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isTitled()))
                                                        .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 2 of ActionCardsR (2 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, rumble("101661"));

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

private static String clanOf(View minion) {
        return minion.optionalString(Attributes.CLAN)
                .or(() -> minion.optionalCard().map(c -> c.get(Card.CLAN)))
                .orElse("");
    }

private static List<View> equipmentOn(View subject) {
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && v.optionalCard()
                        .map(c -> c.get(Card.TYPE) != null && c.get(Card.TYPE).contains(ActionCardHelpers.EQUIPMENT_TYPE))
                        .orElse(false))
                .toList();
    }

private static boolean isRetainer(View v) {
        return v != null && v.isInPlay() && !v.isContested()
                && v.optionalCard().map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
    }

private static EntityChoiceArgument optionalCircleBloodBrotherArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(0, 1)
                .candidates(av -> av.subject()
                        .map(s -> ActionCardHelpers.otherReadyCircleBloodBrothers(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

private static List<View> otherControlledReadyVampires(Game game, View subject) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v))
                .toList();
    }

private static void payActionBloodCost(ActionView action, int cost) {
        if (cost > 0) {
            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, cost));
        }
    }

/**
     * Builds {@code Rampage} ({@code 101539}): {@code [pot]} D burn any location (if you control
     * it, +1 stealth).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rampage(String id) {
        BiPredicate<Game, View> anyLocation = (game, v) -> v.isInPlay()
                && !v.isContested()
                && isLocationPermanent().test(game, v);
        return ActionCardHelpers.actionCard(id, "Rampage", "pot", null, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .baseStealth((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .filter(loc -> action.actingPlayerId().equals(loc.controllerId()))
                                        .isPresent() ? 1 : 0)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc))))
                        .argument(ActionCardHelpers.inPlayCardArgument_Wave16(anyLocation))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(anyLocation))));
    }

/**
     * Builds {@code Rave} ({@code 101549}): +1 stealth; move blood (or life) and/or equipment
     * from acting minion to another ready vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rave(String id) {
        return ActionCardHelpers.actionCard(id, "Rave", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View dest = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .orElse(null);
                                    if (actor != null && dest != null) {
                                        int amt = Math.min(
                                                action.optionalInteger(Attributes.AMOUNT, 1),
                                                actor.optionalInteger(Attributes.BLOOD, 0));
                                        if (amt > 0) {
                                            StandardGameActions.payBlood(actor, amt);
                                            ActionCardHelpers.addBlood(dest, amt);
                                        }
                                        action.optionalId(Attributes.TARGET_CARD)
                                                .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                                                .ifPresent(eq -> {
                                                    eq.set(Attributes.ATTACHED_TO, dest.id());
                                                    game.reconcile();
                                                });
                                    }
                                }))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !otherControlledReadyVampires(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> otherControlledReadyVampires(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(0)
                                .max(av -> av.subject()
                                        .map(s -> Math.max(0, s.optionalInteger(Attributes.BLOOD, 0)))
                                        .orElse(0))
                                .unit("blood")
                                .build()
                                .withDescription("Choose how much blood to move"))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .selections(0, 1)
                                .candidates(av -> av.subject()
                                        .map(s -> equipmentOn(s).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

/**
     * Builds {@code Rayzeel's Song} ({@code 101555}): {@code [ani]} burn 1 blood to unlock an ally;
     * {@code [val]} D bleed +1 bleed; {@code [VAL]} +1 stealth add 1 life to damaged ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rayzeelsSong(String id) {
        BiPredicate<Game, View> lockedAlly = allOf(isAlly(), isReady(), isLocked());
        BiPredicate<Game, View> damagedAlly = ActionCardHelpers::isDamagedAlly;
        return ActionCardHelpers.actionCard(id, "Rayzeel's Song", "val ani", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    payActionBloodCost(action, 1);
                                    action.targetMinion().ifPresent(ally -> ally.set(Attributes.LOCKED, false));
                                }))
                        .argument(ActionCardHelpers.inPlayMinionArgument(lockedAlly))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(lockedAlly))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("val"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(ally -> ActionCardHelpers.healAllyLife(ally, 1))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(damagedAlly))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(damagedAlly))));
    }

/**
     * Builds {@code Recruiting Party} ({@code 101568}): Ventrue antitribu; each Ventrue antitribu
     * in your uncontrolled region gains 1 blood from the bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder recruitingParty(String id) {
        return ActionCardHelpers.actionCard(id, "Recruiting Party", null, "Ventrue antitribu", 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> ctrl
                                        .uncontrolled().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> "Ventrue antitribu".equalsIgnoreCase(card.get(Card.CLAN)))
                                                .orElse(false))
                                        .forEach(c -> c.set(Attributes.BLOOD, c.optionalInteger(Attributes.BLOOD, 0) + 1)))))
                        .assignable(vampireOfClan("Ventrue antitribu"))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Recruitment Exercise} ({@code 101570}): +1 stealth, requires Black Hand
     * vampire; move top card from crypt to uncontrolled; add 1 blood if it is a Black Hand
     * vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder recruitmentExercise(String id) {
        return CardBuilder.create(id)
                .name("Recruitment Exercise")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    if (ctrl.crypt().isEmpty()) {
                                        return;
                                    }
                                    CardView top = ctrl.crypt().getFirst();
                                    top.moveTo(Region.UNCONTROLLED);
                                    if (isBlackHand().test(game, top)) {
                                        top.set(Attributes.BLOOD, top.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    }
                                    ctrl.reconcile();
                                })))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !game.view().player(s.controllerId()).crypt().isEmpty())));
    }

/**
     * Builds {@code Red List} ({@code 101574}): ready titled non-Red List vampire; D choose a
     * ready ally or ready younger vampire — becomes Red List (cannot block this action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder redList(String id) {
        return ActionCardHelpers.actionCard(id, "Red List", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(t -> t.set(Card.RED_LIST, true))))
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !ActionCardHelpers.allyOrYoungerReadyMinions(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> ActionCardHelpers.allyOrYoungerReadyMinions(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

/**
     * Builds {@code Redistribution} ({@code 101579}): +1 stealth; {@code [san]} acting Blood
     * Brother gains 1 blood and moves blood/equipment among circle; {@code [SAN]} as above, and
     * unlocks acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder redistribution(String id) {
        return ActionCardHelpers.actionCard(id, "Redistribution", "san", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveRedistribution(game, action, false)))
                        .assignable(vampireWith("san"))
                        .usable(isReadyAndUnlocked())
                        .argument(optionalCircleBloodBrotherArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveRedistribution(game, action, true)))
                        .assignable(vampireWithSuperior("san"))
                        .usable(isReadyAndUnlocked())
                        .argument(optionalCircleBloodBrotherArg()));
    }

/**
     * Builds {@code Release of the Shackled Soul} ({@code 101593}): cost 1; {@code [nec]} D burn an
     * ally or retainer controlled by your prey; {@code [NEC]} as above with +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder releaseOfTheShackledSoul(String id) {
        BiPredicate<View, View> preyAllyOrRetainer = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isContested()
                && ActionCardHelpers.isControlledByPrey(actor, v)
                && (isAlly().test(actor.game(), v) || isRetainer(v));
        return ActionCardHelpers.actionCard(id, "Release of the Shackled Soul", "nec", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction(ActionCardHelpers::burnTargetCard))
                        .argument(ActionCardHelpers.actorScopedCardArgument(preyAllyOrRetainer))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView(preyAllyOrRetainer))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(ActionCardHelpers::burnTargetCard))
                        .argument(ActionCardHelpers.actorScopedCardArgument(preyAllyOrRetainer))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView(preyAllyOrRetainer))));
    }

/**
     * Builds {@code Repair the Undead Flesh} ({@code 101604}): +3 stealth; {@code [for]} attach
     * to acting vampire (may mend aggravated combat damage for 3 blood/point; burn on torpor);
     * {@code [FOR]} 2 blood/point.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder repairTheUndeadFlesh(String id) {
        return ActionCardHelpers.actionCard(id, "Repair the Undead Flesh", "for", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> ActionCardHelpers.attachActionCardToView(game, action, a,
                                                card -> card.set(Attributes.COUNTERS, 3)))))
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> ActionCardHelpers.attachActionCardToView(game, action, a,
                                                card -> card.set(Attributes.COUNTERS, 2)))))
                        .assignable(vampireWithSuperior("for"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":mend_agg")
                        .name("Repair the Undead Flesh: Mend Aggravated Damage")
                        .combat(CombatEffectDefinition.builder(id + ":mend_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .mendingBloodCostPerPoint(2)
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

private static void resolveRedistribution(Game game, ActionView action, boolean unlock) {
        action.actingMinion().ifPresent(actor -> {
            ActionCardHelpers.addBloodUpToCapacity(actor, 1);
            action.optionalId(Attributes.TARGET_MINION)
                    .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                    .ifPresent(bb -> {
                        if (actor.optionalInteger(Attributes.BLOOD, 0) > 1) {
                            StandardGameActions.payBlood(actor, 1);
                            ActionCardHelpers.addBlood(bb, 1);
                        }
                    });
            if (unlock) {
                actor.set(Attributes.LOCKED, false);
            }
        });
    }

/**
     * Builds {@code Restructure} ({@code 101615}): 1 blood; {@code [dem]} D attach to an ally
     * (does not unlock as normal; controller can burn 1 pool during unlock to unlock);
     * {@code [DEM]} D steal an ally controlled by another Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder restructure(String id) {
        BiPredicate<Game, View> readyAlly = allOf(isAlly(), isReady());
        BiPredicate<View, View> oppAlly = (actor, v) -> isAlly().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId());
        return ActionCardHelpers.actionCard(id, "Restructure", "dem", null, 1, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(ally -> {
                                    ally.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    action.sourceCard().ifPresent(card -> {
                                        card.moveTo(Region.IN_PLAY);
                                        ally.attachView(card);
                                        action.actingPlayer().ifPresent(PlayerView::reconcile);
                                    });
                                })))
                        .argument(ActionCardHelpers.inPlayMinionArgument_Wave16(readyAlly))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(readyAlly))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> action
                                        .targetMinion()
                                        .ifPresent(ally -> MinionActionResolvers.transferAllyControl(game, ally, ctrl)))))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(oppAlly))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView_Wave16(oppAlly))));
    }

/**
     * Builds {@code Reunion Kamut} ({@code 101621}): +1 stealth, Black Hand; move 2 blood from the
     * blood bank to a Black Hand vampire in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder reunionKamut(String id) {
        BiPredicate<View, View> uncBlackHand = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && actor.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(actor.game(), v)
                && isBlackHand().test(actor.game(), v);
        return ActionCardHelpers.actionCard(id, "Reunion Kamut", null, 0)
                .gameAction(ActionCardHelpers.addBloodToUncontrolledAction(2, allOf(isVampire(), isBlackHand()), uncBlackHand));
    }

/**
     * Builds {@code Revelation of the Sire} ({@code 101625}): 1 blood, non-sterile non-Caitiff
     * vampire; attach to a younger Caitiff (becomes acting vampire's clan and gains +1 capacity).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder revelationOfTheSire(String id) {
        return ActionCardHelpers.actionCard(id, "Revelation of the Sire", null, null, 1, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.CAPACITY, 1, "Revelation of the Sire (+1 capacity)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    String clan = clanOf(actor);
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                            .ifPresent(target -> {
                                                if (!clan.isBlank()) {
                                                    target.set(Attributes.CLAN, clan);
                                                }
                                                ActionCardHelpers.attachActionCardToView(game, action, target, card -> { });
                                            });
                                })))
                        .assignable(allOf(isVampire(), isNonSterile(), hasNotClan("Caitiff")))
                        .usable(allOf(readyWithBlood(1), (game, s) -> !youngerCaitiff(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> youngerCaitiff(av.game(), s).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

/**
     * Builds {@code Ritual Challenge} ({@code 101641}): Gangrel, 1 blood, +1 stealth action, max 1
     * per vampire; put on acting Gangrel for {@code +1} strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ritualChallenge(String id) {
        return ActionCardHelpers.actionCard(id, "Ritual Challenge", null, "Gangrel", 1, 0, false)
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(vampireOfClan("Gangrel"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))));
    }

/**
     * Builds {@code Root of Vitality} ({@code 101652}): +1 stealth; {@code [vic]} rescue a vampire
     * from torpor; {@code [VIC]} add 1 life to a damaged ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rootOfVitality(String id) {
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor());
        BiPredicate<Game, View> damagedAlly = ActionCardHelpers::isDamagedAlly;
        return ActionCardHelpers.actionCard(id, "Root of Vitality", "vic", 0)
                .gameAction(ActionCardHelpers.rescueTorporAction(0, 0, vampireWith("vic"), torporVamp))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(ally -> ActionCardHelpers.healAllyLife(ally, 1))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(damagedAlly))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(damagedAlly))));
    }

/**
     * Builds {@code Rumble} ({@code 101661}): requires Sabbat vampire; D enter combat with a ready
     * minion controlled by another Methuselah (+1 hand size during combat; burn 1 pool if acting
     * vampire is not ready at end of combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rumble(String id) {
        BiPredicate<View, View> otherMinion = (actor, v) -> isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId());
        return CardBuilder.create(id)
                .name("Rumble")
                .type(ActionCardHelpers.ACTION_TYPE)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                            PlayerView p = game.view().player(s.controllerId());
                            p.set(Attributes.HAND_SIZE, p.optionalInteger(Attributes.HAND_SIZE, 7) + 1);
                        }))
                        .onCombatEnd((game, combat, eff) -> eff.subject().ifPresent(s -> {
                            PlayerView p = game.view().player(s.controllerId());
                            p.set(Attributes.HAND_SIZE, Math.max(0, p.optionalInteger(Attributes.HAND_SIZE, 7) - 1));
                            boolean notReady = !isReady().test(game, s) || combat.pendingRegionChange(s.id()).isPresent();
                            if (notReady) {
                                StandardGameActions.payPool(game, p, 1);
                            }
                        })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":combat"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(otherMinion))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView_Wave16(otherMinion))));
    }

private static List<View> youngerCaitiff(Game game, View subject) {
        int cap = ActionCardHelpers.capacityOf_Wave20(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && hasClan("Caitiff").test(game, v)
                        && ActionCardHelpers.capacityOf_Wave20(v) < cap)
                .toList();
    }
}
