package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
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
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMaxCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasOpposingMinionDamage;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasUncontrolledVampireMatching;
import static net.vekn.vtes.cards.CardRequirements.hasYoungerUncontrolledVampire;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonSterile;
import static net.vekn.vtes.cards.CardRequirements.isNonTitled;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isReadyToReact;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

import static net.vekn.vtes.effects.standard.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.standard.StandardGameActions.gainActingPlayerPool;
import static net.vekn.vtes.effects.standard.StandardGameActions.resolveBleedAction;

/**
 * Standard Action library card registrations (81 cards, alphabetical).
 */
public final class ActionCardsStoT {

    private ActionCardsStoT() {
    }

    /**
     * Registers part 1 of ActionCardsStoT (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101672")
                                        .name("Sacrificial Lamb")
                                        .type("Action")
                                        .disciplines("obf")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obf"))
                                                        .usable(readyWithBlood(3)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obf"))
                                                        .usable(readyWithBlood(3))));

        add(cards, CardBuilder.create("101680")
                                        .name("Sanguine Instruction")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, scarletLore("101688"));

        add(cards, schreckNet("101690"));

        add(cards, CardBuilder.create("101698")
                                        .name("Scouting Mission")
                                        .type("Action")
                                        .disciplines("dom")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWith("dom"))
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
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                hasYoungerUncontrolledVampire()))));

        add(cards, scrounging("101700"));

        add(cards, CardBuilder.create("101713")
                                        .name("Seeds of Corruption")
                                        .type("Action")
                                        .disciplines("tha")
                                        .bloodCost(2)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tha"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tha"))
                                                        .usable(readyWithBlood(2))));

        add(cards, senseDeath("101716"));

        add(cards, senseVitality("101720"));

        add(cards, CardBuilder.create("101721")
                                        .name("Sensory Deprivation")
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

        add(cards, sensoryOverload("101722"));

        add(cards, CardBuilder.create("101731")
                                        .name("Set's Curse")
                                        .type("Action")
                                        .disciplines("ser")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("101739")
                                        .name("Shadow of Taint")
                                        .type("Action")
                                        .disciplines("val dom")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("val"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("val"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, shadowOfTheBeast("101740"));

        add(cards, shadowTwin("101746"));

        add(cards, CardBuilder.create("101747")
                                        .name("Shadowed Eyes")
                                        .type("Action")
                                        .disciplines("aus obt")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "obt"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "obt"))
                                                        .usable(readyWithBlood(1))));

        add(cards, sharedNightmare("101755"));

        add(cards, CardBuilder.create("101757")
                                        .name("Shatter the Gate")
                                        .type("Action")
                                        .clan("Baali")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireOfClan("Baali"),
                                                                isInfernal(),
                                                                hasMinCapacity(9)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101759")
                                        .name("Shattering")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("chi dem pro")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101761")
                                        .name("Shattering Crescendo")
                                        .type("Action")
                                        .disciplines("mel pro")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pro"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("mel"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("mel"))
                                                        .usable(readyWithBlood(1))));

        add(cards, sheepdog("101762"));

        add(cards, CardBuilder.create("101763")
                                        .name("Shell Break")
                                        .type("Action")
                                        .clan("Giovanni")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101765")
                                        .name("Shepherd's Innocence")
                                        .type("Action")
                                        .disciplines("ani")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("101772")
                                        .name("Show of Force")
                                        .type("Action")
                                        .disciplines("pot pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true))
                                                        .assignable(vampireWithAll("pot", "pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true))
                                                        .assignable(vampireWithAllSuperior("pot", "pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102295")
                                        .name("Shroud of Decay")
                                        .type("Action")
                                        .disciplines("obl")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveShroudOfDecayInferior))
                                                        .assignable(vampireWith("obl"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveShroudOfDecaySuperior))
                                                        .assignable(vampireWithSuperior("obl"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasPreySevenAshHeapCards()))));

        add(cards, CardBuilder.create("101777")
                                        .name("Sibyl's Tongue")
                                        .type("Action")
                                        .clan("Malkavian antitribu")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Malkavian antitribu"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101784")
                                        .name("Siphon")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, siresCommandChilderInherit("101787"));

        add(cards, CardBuilder.create("101788")
                                        .name("Sixth Tradition: Destruction")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101789")
                                        .name("Skaald")
                                        .type("Action")
                                        .clan("Gangrel")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireOfClan("Gangrel"),
                                                                isNonTitled(),
                                                                hasMinCapacity(5)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, skullduggery("101796"));

        add(cards, CardBuilder.create("101801")
                                        .name("Slaughtering the Herd")
                                        .type("Action")
                                        .disciplines("dom")
                                        .bloodCost(2)
                                        .actionModifier(LibraryActionModifiers.actionCardAlliesCannotBlockBleed())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveBleedAction))
                                                        .assignable(vampireWith("dom"))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> action.targetMinion()
                                                                                                        .ifPresent(target -> {
                                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                                card.set(Attributes.ACTING_MINION,
                                                                                                                                action.actingMinionId());
                                                                                                                target.attachView(
                                                                                                                                card);
                                                                                                                game.reconcile();
                                                                                                        }))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY, Region.TORPOR)
                                                                        .candidates(av -> {
                                                                                PlayerView actorPlayer = av.game().view()
                                                                                                .player(av.controllerId());
                                                                                UUID predId = actorPlayer.predatorId();
                                                                                if (predId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> predId.equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                                .filter(v -> isVampire().test(
                                                                                                                av.game(), v))
                                                                                                .filter(v -> anyOf(isReady(),
                                                                                                                inRegion(Region.TORPOR))
                                                                                                                .test(av.game(), v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(allOf(
                                                                readyWithBlood(2),
                                                                (game, subject) -> {
                                                                                if (game == null || subject == null) {
                                                                                        return false;
                                                                                }
                                                                                UUID predId = game.view()
                                                                                                .player(subject.controllerId())
                                                                                                .predatorId();
                                                                                return predId != null && game.views().anyMatch(
                                                                                                v -> predId.equals(v.optionalId(
                                                                                                                Attributes.CONTROLLER)
                                                                                                                .orElse(null))
                                                                                                                && isVampire().test(
                                                                                                                                game,
                                                                                                                                v)
                                                                                                                && anyOf(isReady(),
                                                                                                                                inRegion(Region.TORPOR))
                                                                                                                                .test(game, v));
                                                                        }))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101801:burn_self")
                                                        .name("Slaughtering the Herd: Burn 4 Blood to Burn")
                                                        .use()
                                                        .assignable(isVampire())
                                                        .usable(allOf(
                                                                inPhase(Phase.MINION),
                                                                isActivePlayer(),
                                                                isReady(),
                                                                canPayBlood(4)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                                                        .map(subject.id()::equals)
                                                                                        .orElse(false))
                                                        .evaluate((game, av) -> av.subject().ifPresent(vampire -> {
                                                                StandardGameActions.payBlood(vampire, 4);
                                                                av.provider().ifPresent(card -> {
                                                                        vampire.detachView(card);
                                                                        card.burn(Region.ASH_HEAP);
                                                                        game.reconcile();
                                                                });
                                                                game.view().appendActionLogDetail(
                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                .orElse(null),
                                                                                "burned 4 blood to burn Slaughtering the Herd");
                                                        })))
                                        .trigger(TriggerDefinitionBuilder.create("101801:burn_on_caster_leave_ready")
                                                        .name("Slaughtering the Herd: Burn When Acting Vampire Leaves Ready")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> trigger.source(game)
                                                                        .ifPresent(card -> {
                                                                                if (!card.isInPlay()) {
                                                                                        return;
                                                                                }
                                                                                UUID leftId = context.subjectId();
                                                                                if (leftId != null
                                                                                                && card.optionalId(
                                                                                                                Attributes.ACTING_MINION)
                                                                                                                .map(leftId::equals)
                                                                                                                .orElse(false)) {
                                                                                        card.optionalId(Attributes.ATTACHED_TO)
                                                                                                        .filter(game::hasView)
                                                                                                        .ifPresent(hostId -> game
                                                                                                                        .getView(hostId)
                                                                                                                        .detachView(card));
                                                                                        card.burn(Region.ASH_HEAP);
                                                                                        game.reconcile();
                                                                                }
                                                                        }))));

        add(cards, sleepOfReason("101803"));

        add(cards, sleightOfHand("101806"));

        add(cards, CardBuilder.create("101809")
                                        .name("Smash and Grab")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("ani dem pot")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed((game, action) -> StandardGameActions
                                                                                        .isTargetControlledByOtherPlayer(
                                                                                                        game,
                                                                                                        action,
                                                                                                        Attributes.TARGET_CARD))
                                                                        .resolveAction((game, action) -> action.targetCard()
                                                                                        .filter(t -> t.isInPlay()
                                                                                                        && !t.isContested()
                                                                                                        && (isAlly().test(game, t)
                                                                                                                        || t.optionalCard()
                                                                                                                                        .map(c -> "Retainer".equalsIgnoreCase(
                                                                                                                                                        c.get(Card.TYPE)))
                                                                                                                                        .orElse(false)))
                                                                                        .ifPresent(target -> {
                                                                                                int remaining = Math.max(
                                                                                                                0,
                                                                                                                target.optionalInteger(
                                                                                                                                Attributes.LIFE,
                                                                                                                                0) - 2);
                                                                                                target.set(Attributes.LIFE,
                                                                                                                remaining);
                                                                                                if (remaining <= 0) {
                                                                                                        StandardGameActions
                                                                                                                        .burnPermanentToAshHeap(
                                                                                                                                        game,
                                                                                                                                        target);
                                                                                                }
                                                                                        })))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY, Region.IN_PLAY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && ((isAlly().test(av.game(), v)
                                                                                                                        && isReady().test(av.game(), v))
                                                                                                                        || v.optionalCard()
                                                                                                                                        .map(c -> "Retainer".equalsIgnoreCase(
                                                                                                                                                        c.get(Card.TYPE)))
                                                                                                                                        .orElse(false)))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> game != null && game.views()
                                                                                        .anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && ((isAlly().test(game, v)
                                                                                                                        && isReady().test(game, v))
                                                                                                                        || v.optionalCard()
                                                                                                                                        .map(c -> "Retainer".equalsIgnoreCase(
                                                                                                                                                        c.get(Card.TYPE)))
                                                                                                                                        .orElse(false))))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.targetCard()
                                                                                        .filter(t -> isLocationPermanent()
                                                                                                        .test(game, t))
                                                                                        .ifPresent(target -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        target))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.IN_PLAY)
                                                                        .candidates(av -> {
                                                                                PlayerView actorPlayer = av.game().view()
                                                                                                .player(av.controllerId());
                                                                                UUID predId = actorPlayer.predatorId();
                                                                                UUID preyId = actorPlayer.preyId();
                                                                                return av.game().views()
                                                                                                .filter(v -> isLocationPermanent()
                                                                                                                .test(av.game(), v)
                                                                                                                && !actorPlayer.id()
                                                                                                                                .equals(v.controllerId())
                                                                                                                && (v.controllerId()
                                                                                                                                .equals(predId)
                                                                                                                                || v.controllerId()
                                                                                                                                                .equals(preyId)))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> {
                                                                                if (game == null || subject == null) {
                                                                                        return false;
                                                                                }
                                                                                PlayerView actorPlayer = game.view()
                                                                                                .player(subject.controllerId());
                                                                                UUID predId = actorPlayer.predatorId();
                                                                                UUID preyId = actorPlayer.preyId();
                                                                                return game.views().anyMatch(
                                                                                                v -> isLocationPermanent()
                                                                                                                .test(game, v)
                                                                                                                && !actorPlayer.id()
                                                                                                                                .equals(v.controllerId())
                                                                                                                && (v.controllerId()
                                                                                                                                .equals(predId)
                                                                                                                                || v.controllerId()
                                                                                                                                                .equals(preyId)));
                                                                        }))));
    }

    /**
     * Registers part 2 of ActionCardsStoT (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101819")
                                        .name("Social Charm")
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
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                if (resolveBleedAction(game, action) >= 1) {
                                                                                        gainActingPlayerPool(action, 1);
                                                                                }
                                                                        }))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101826")
                                        .name("Song of Pan")
                                        .type("Action")
                                        .clan("Kiasyd")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Kiasyd"))
                                                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101828")
                                        .name("Songs of the Distant Vitae")
                                        .type("Action")
                                        .disciplines("qui")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("qui"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("qui"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101830")
                                        .name("Soul Decoration")
                                        .type("Action")
                                        .disciplines("obf vic")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("obf", "vic"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("obf", "vic"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, soulFeasting("101831"));

        add(cards, CardBuilder.create("101833")
                                        .name("Soul of the Earth")
                                        .type("Action")
                                        .clan("Tremere / Tremere antitribu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(),
                                                                        hasAnyClan("Tremere", "Tremere antitribu")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101834")
                                        .name("Soul Painting")
                                        .type("Action")
                                        .disciplines("aus pre")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "pre"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "pre"))
                                                        .usable(readyWithBlood(1))));

        add(cards, soulScan("101835"));

        add(cards, soundOfABreakingOath("101837"));

        add(cards, CardBuilder.create("101838")
                                        .name("Sowing Dissension")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, speedOfThought("101844"));

        add(cards, CardBuilder.create("101845")
                                        .name("Spell of Life")
                                        .type("Action")
                                        .clan("Ministry")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, spiritClaws("101847"));

        add(cards, CardBuilder.create("101848")
                                        .name("Spirit Marionette")
                                        .type("Action")
                                        .disciplines("obe dom")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obe"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obe"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102297")
                                        .name("Split the Veil")
                                        .type("Action")
                                        .clan("Hecata")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> {
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                2);
                                                                                                game.reconcile();
                                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                                "entered play with 2 counters");
                                                                                        })))
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102297:burn_counter")
                                                        .name("Split the Veil: Burn 1 Counter")
                                                        .use()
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
                                                                        && player.id().equals(provider.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                                                        && !player.isUsedInRound("102297:2"))
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                                PlayerView player = av.controller().as(PlayerView.class);
                                                                card.markUsedThisTurn();
                                                                if (!player.isUsedInRound("102297:1")) {
                                                                        player.markUsedInRound("102297:1");
                                                                } else {
                                                                        player.markUsedInRound("102297:2");
                                                                }
                                                                int remaining = Math.max(0,
                                                                                card.optionalInteger(Attributes.COUNTERS, 0)
                                                                                                - 1);
                                                                card.set(Attributes.COUNTERS, remaining);
                                                                if (remaining == 0) {
                                                                        card.burn(Region.ASH_HEAP);
                                                                        game.reconcile();
                                                                        boolean hasTarget = player.ashHeap().stream()
                                                                                        .anyMatch(v -> v.optionalCard()
                                                                                                        .map(c -> c.isAlly()
                                                                                                                        && StandardGameActions
                                                                                                                                        .isWraithOrZombieCard(
                                                                                                                                                        c))
                                                                                                        .orElse(false));
                                                                        if (hasTarget) {
                                                                                StandardGameActions.openFollowUpPrompt(
                                                                                                game,
                                                                                                StandardGameActions.SPLIT_THE_VEIL_RESURRECT,
                                                                                                player.id(),
                                                                                                player.id(),
                                                                                                null);
                                                                        }
                                                                }
                                                        }))));

        add(cards, CardBuilder.create("101863")
                                        .name("The Status Perfectus")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101865")
                                        .name("Steal the Mind")
                                        .type("Action")
                                        .disciplines("myt dom")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("myt"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("myt"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101866")
                                        .name("Stealing Years")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, steelyTenacity("101869"));

        add(cards, sudarioRefraction("101895"));

        add(cards, CardBuilder.create("101897")
                                        .name("Summon History")
                                        .type("Action")
                                        .disciplines("tem")
                                        .bloodCost("X")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tem"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tem"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, summonSoul("101898"));

        add(cards, summonTheAbyss("101900"));

        add(cards, summonTheSerpent("101901"));

        add(cards, CardBuilder.create("101902")
                                        .name("The Summoning")
                                        .type("Action")
                                        .disciplines("pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101903")
                                        .name("Sunrise Service")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, suspensionOfDisbelief("101911"));

        add(cards, tattooSignal("101946"));

        add(cards, CardBuilder.create("101947")
                                        .name("Taunt the Caged Beast")
                                        .type("Action")
                                        .disciplines("ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101954")
                                        .name("Temptation")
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

        add(cards, CardBuilder.create("101964")
                                        .name("Thanks for the Donation")
                                        .type("Action")
                                        .disciplines("dom")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101971")
                                        .name("Thin-Blooded Seer")
                                        .type("Action")
                                        .capacity(1)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isNonSterile(), hasMaxCapacity(2)))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101972")
                                        .name("Thing")
                                        .type("Action")
                                        .clan("Gangrel")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game,
                                                                                        action) -> addBloodToUncontrolledTarget(
                                                                                                        action, 2)))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_CARD,
                                                                        allOf(isVampire(), hasClan("Gangrel"))))
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                hasUncontrolledVampireMatching(allOf(isVampire(),
                                                                                        hasClan("Gangrel")))))));

        add(cards, CardBuilder.create("101973")
                                        .name("Third Tradition: Progeny")
                                        .type("Action")
                                        .capacity(1)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireWithTitle(Title.JUSTICAR, Title.PRINCE),
                                                                isNonSterile()))
                                                        .usable(readyWithBlood(1))));

        add(cards, threadingThePathOfOrpheus("101977"));
    }

    /**
     * Registers part 3 of ActionCardsStoT (11 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, thronesCrumble("101981"));

        add(cards, CardBuilder.create("101984")
                                        .name("Tier of Souls")
                                        .type("Action")
                                        .disciplines("ani")
                                        .actionModifier(LibraryActionModifiers.attachedBleedBonus(1, true))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveTierOfSoulsAction(game, action,
                                                                                                        false)))
                                                        .description("(D) Prey's minion burns 1 blood or life; acting vampire gains 1 blood")
                                                        .argument(StandardGameActions.preyMinionWithBloodOrLifeTargetArgument())
                                                        .assignable(vampireWith("ani"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasPreyMinionWithBloodOrLife())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveTierOfSoulsAction(game, action,
                                                                                                        true)))
                                                        .description("(D) Prey's minion burns 1 blood or life; gain 1 blood; attach for +1 bleed")
                                                        .argument(StandardGameActions.preyMinionWithBloodOrLifeTargetArgument())
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasPreyMinionWithBloodOrLife(),
                                                                (game, subject) -> !StandardGameActions
                                                                                        .hasAttachedCard(subject, "101984"))))
                                        .providedGameAction(StandardGameActions.burnInPlayCardAction("101984")));

        add(cards, CardBuilder.create("101997")
                                        .name("Total Insanity")
                                        .type("Action")
                                        .disciplines("dem")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dem"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("dem"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102262")
                        .name("Touch of Valeren")
                        .type("Action / Combat")
                        .clan("Salubri")
                        .disciplines("for")
                        .bloodCost(1)
                        .combatEffect(CombatEffectDefinition.builder("102262:prevent_other")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(net.vekn.vtes.effects.definitions.ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction(StandardGameActions::resolveTouchOfValerenAction))
                                .argument(StandardGameActions.minionTargetArgument(isReady(), Region.READY))
                                .assignable(allOf(vampireWith("for"), hasClan("Salubri")))
                                .usable(readyWithBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(Integer.MAX_VALUE)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(DamageSourceKind.MINION)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(allOf(vampireWith("for"), hasClan("Salubri")))
                                .usable(allOf(canPayBlood(1), hasOpposingMinionDamage())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .nonCombatant()
                                .assignable(allOf(vampireWithSuperior("for"), hasClan("Salubri")))
                                .usable(allOf(
                                        canPayBlood(1),
                                        (game, subject) -> game != null && subject != null
                                                && game.view().currentCombat()
                                                        .filter(combat -> !combat.isCombatant(subject.id()))
                                                        .map(combat -> combat.pendingDamagePackets().stream()
                                                                .anyMatch(p -> p.remaining() > 0
                                                                        && p.sourceKind() == DamageSourceKind.MINION
                                                                        && subject.controllerId().equals(
                                                                                game.getView(p.targetMinionId())
                                                                                        .controllerId())))
                                                        .orElse(false)))
                                .evaluate((game, actionView) -> game.view().currentCombat().ifPresent(combat -> {
                                    actionView.subject().ifPresent(subject -> combat.pendingDamagePackets().stream()
                                            .filter(p -> p.remaining() > 0
                                                    && p.sourceKind() == DamageSourceKind.MINION
                                                    && subject.controllerId().equals(
                                                            game.getView(p.targetMinionId()).controllerId()))
                                            .map(DamagePacket::targetMinionId)
                                            .findFirst()
                                            .ifPresent(beneficiaryId -> {
                                                CombatEffectView effect = CombatEffectView.builder(game)
                                                        .combatId(combat.id())
                                                        .definitionId("102262:prevent_other")
                                                        .duration(CombatEffectDuration.ROUND)
                                                        .usesRemaining(1)
                                                        .index(combat.nextEffectSequence())
                                                        .subjectId(beneficiaryId)
                                                        .cardId("102262")
                                                        .build();
                                                combat.attachView(effect);
                                                combat.reconcile();
                                            }));
                                }))));

        add(cards, CardBuilder.create("102007")
                                        .name("Trainer")
                                        .type("Action")
                                        .disciplines("ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102013")
                                        .name("Travelers Obey the Tenets")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.MAGAJI))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, treatTheSickMind("102016"));

        add(cards, theTrickOfTheDanya("102024"));

        add(cards, CardBuilder.create("102025")
                                        .name("Triole's Revenge")
                                        .type("Action")
                                        .clan("Brujah")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Brujah"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("102045")
                                        .name("Truth of Blood")
                                        .type("Action")
                                        .disciplines("aus qui")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "qui"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "qui"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102046")
                                        .name("Tumnimos")
                                        .type("Action")
                                        .clan("Ravnos")
                                        .capacity(2)
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireOfClan("Ravnos"),
                                                                isNonSterile(),
                                                                hasMinCapacity(5)))
                                                        .usable(readyWithBlood(2))));
    }

private static final String EQUIPMENT_TYPE = "Equipment";

private static final String REACTION_TYPE = "Reaction";

private static List<UUID> ashHeapLibraryCardIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isVampire()).orElse(false))
                .map(View::id)
                .toList();
    }

private static void attachActionModifierOnce(Game game, ActionView action, String effDefId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(effDefId, "effDefId is null");
        boolean exists = action.attachedEffects().stream()
                .anyMatch(e -> effDefId.equals(e.definition().id()));
        if (!exists) {
            ActionEffectView.builder(game)
                    .actionId(action.id())
                    .actionEffectDefinitionId(effDefId)
                    .effectKind(GameActionType.MODIFIER)
                    .index(action.attachedEffects().size())
                    .build();
            action.reconcile();
        }
    }

private static void burnMinionInsteadOfSteal(Game game, View minion) {
        game.queue().push(Events.changeMinionRegion(
                minion.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
    }

private static EntityChoiceArgument controlledReadyMinionChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && av.controllerId().equals(v.controllerId())
                                && isReady().test(av.game(), v)
                                && isMinion().test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

private static BiPredicate<Game, View> hasLockedAllyOrYoungerVampire() {
        return (game, subject) -> game.views().anyMatch(v -> v.isInPlay() && !v.isContested()
                && isReady().test(game, v)
                && isLocked().test(game, v)
                && (isAlly().test(game, v) || LibraryCardSupport.isYoungerVampire(game, v, subject)));
    }

private static boolean isCancelWindowTargetingOtherPlayersDemVampire(Game game, View subject) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null || subject.controllerId().equals(parent.controllerId())) {
            return false;
        }
        View target = parent.optionalId(Attributes.TARGET_MINION)
                .flatMap(tid -> LibraryCardSupport.findView_ReactionWave18(game, tid))
                .orElse(null);
        return target != null
                && isVampire().test(game, target)
                && LibraryCardSupport.hasDisciplineLevel(target, "dem", false)
                && !parent.controllerId().equals(target.controllerId());
    }

private static EntityChoiceArgument lockedAllyOrYoungerVampireChoice() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    View subj = av.subject().orElse(null);
                    return av.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && isReady().test(av.game(), v)
                                    && isLocked().test(av.game(), v)
                                    && (isAlly().test(av.game(), v)
                                            || (subj != null && LibraryCardSupport.isYoungerVampire(av.game(), v, subj))))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

private static void markSharedNightmareTargets(Game game, ActionView action) {
        String raw = action.optionalString(Attributes.TARGET_MINIONS).orElse("");
        for (String tok : raw.split(",")) {
            String trimmed = tok.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                ActionCardHelpers.findView_Wave20(game, UUID.fromString(trimmed)).ifPresent(m -> {
                    m.set(Attributes.CANNOT_BLOCK_VAMPIRES, true);
                    m.set(Attributes.OPTION, "sharedNightmareNoVote");
                });
            } catch (IllegalArgumentException ignored) {
                // Ignore non-UUID token
            }
        }
    }

private static List<CardView> minionLibraryCardsIn(List<CardView> zone) {
        return zone.stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()
                        && !"Master".equalsIgnoreCase(card.get(Card.TYPE))).orElse(false))
                .toList();
    }

private static void moveCardToTopOfLibrary(Game game, ActionView action) {
        action.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                .ifPresent(v -> {
                    if (v instanceof CardView cv) {
                        cv.moveTo(Region.LIBRARY);
                        cv.set(Attributes.INDEX, 0);
                        game.reconcile();
                    }
                });
    }

private static EntityChoiceArgument optionalWraithArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.game().views()
                        .filter(v -> v.isInPlay() && !v.isContested()
                                && v.optionalCard()
                                        .map(c -> c.get(Card.SUBTYPE) != null
                                                && c.get(Card.SUBTYPE).toLowerCase().contains("wraith"))
                                        .orElse(false))
                        .map(View::id).toList())
                .build();
    }

private static int parseCardInt(Card c, String attr) {
        String raw = c.get(attr);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

private static List<View> predatorOrPreyAllyOrYounger(Game game, View subject) {
        PlayerView ctrl = game.view().player(subject.controllerId());
        UUID preyId = ctrl.prey().id();
        UUID predId = ctrl.predator().id();
        int cap = ActionCardHelpers.capacityOf_Wave20(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && isReady().test(game, v)
                        && (preyId.equals(v.controllerId()) || predId.equals(v.controllerId()))
                        && (isAlly().test(game, v)
                                || (isVampire().test(game, v) && ActionCardHelpers.capacityOf_Wave20(v) < cap)))
                .toList();
    }

private static List<UUID> preyUncontrolledWithBloodIds(Game game, UUID controllerId) {
        PlayerView prey = game.view().player(controllerId).prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return prey.uncontrolled().stream()
                .filter(c -> c.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .map(View::id)
                .toList();
    }

private static void resolveSoulFeasting(Game game, ActionView action, int supBonus) {
        action.actingMinion().ifPresent(actor -> {
            int bonus = 1 + supBonus;
            Optional<View> wraith = action.optionalId(Attributes.TARGET_CARD).flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid));
            if (wraith.isPresent()) {
                StandardGameActions.burnPermanentToAshHeap(game, wraith.get());
                bonus += 3;
            }
            ActionCardHelpers.addBloodUpToCapacity(actor, bonus);
        });
    }

/**
     * Builds {@code Scarlet Lore} ({@code 101688}): 2 blood; {@code [nec]} +1 stealth move a
     * minion card from ash heap to top of library; {@code [myt]} +1 stealth search library for a
     * minion card and place on top; {@code [MYT]} as {@code [myt]} at +2 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scarletLore(String id) {
        return ActionCardHelpers.actionCard(id, "Scarlet Lore", "myt nec", null, 2, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> moveCardToTopOfLibrary(game, action)))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !minionLibraryCardsIn(game.view().player(s.controllerId()).ashHeap())
                                        .isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> minionLibraryCardsIn(
                                        av.game().view().player(av.controllerId()).ashHeap())
                                        .stream().map(View::id).toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> moveCardToTopOfLibrary(game, action)))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !minionLibraryCardsIn(game.view().player(s.controllerId()).library())
                                        .isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> minionLibraryCardsIn(
                                        av.game().view().player(av.controllerId()).library())
                                        .stream().map(View::id).toList())
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction((game, action) -> moveCardToTopOfLibrary(game, action)))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !minionLibraryCardsIn(game.view().player(s.controllerId()).library())
                                        .isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .candidates(av -> minionLibraryCardsIn(
                                        av.game().view().player(av.controllerId()).library())
                                        .stream().map(View::id).toList())
                                .build()));
    }

/**
     * Builds {@code SchreckNET} ({@code 101690}): +1 stealth, Unique, Nosferatu; if capacity
     * &gt;= 6, unlock acting vampire; put in play (lock when referendum succeeds to look at any
     * Methuselah's hand).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder schreckNet(String id) {
        return ActionCardHelpers.actionCard(id, "SchreckNET", null, "Nosferatu", 0, 0, true, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion()
                                            .filter(a -> ActionCardHelpers.capacityOf_Wave20(a) >= 6)
                                            .ifPresent(a -> a.set(Attributes.LOCKED, false));
                                    ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                }))
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("SchreckNET: Lock to Look at Methuselah's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && Objects.equals(provider.controllerId(), subject.id()))
                        .argument(ActionCardHelpers.otherPlayerArg())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            card.set(Attributes.LOCKED, true);
                            av.optionalId(Attributes.TARGET_PLAYER)
                                    .map(pid -> game.view().player(pid))
                                    .ifPresent(tp -> card.set(Attributes.OPTION,
                                            "peek:" + tp.id() + ":" + tp.hand().size()));
                        })));
    }

/**
     * Builds {@code Scrounging} ({@code 101700}): +1 stealth; look at top 3 cards of library, move
     * up to 2 to hand, shuffle library afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scrounging(String id) {
        return CardBuilder.create(id)
                .name("Scrounging")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    for (UUID cid : ActionCardHelpers.parseUuidCsv(action.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
                                        ActionCardHelpers.findView(game, cid)
                                                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                        && ctrl.id().equals(c.controllerId()))
                                                .ifPresent(c -> c.moveTo(Region.HAND));
                                    }
                                    ctrl.reconcile();
                                    ctrl.shuffle(ctrl.library());
                                })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 2)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .limit(3)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !game.view().player(s.controllerId()).library().isEmpty())));
    }

/**
     * Builds {@code Sense Death} ({@code 101716}): +1 stealth; {@code [ani]} D enter combat with
     * younger vampire; {@code [val]} D enter combat with any minion + optional press;
     * {@code [VAL]} + optional maneuver too.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder senseDeath(String id) {
        BiPredicate<View, View> youngerVamp = (actor, target) -> isVampire().test(actor.game(), target)
                && target.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value();
        BiPredicate<View, View> anyMinion = (actor, target) -> isMinion().test(actor.game(), target);
        return ActionCardHelpers.actionCard(id, "Sense Death", "val ani", 0)
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(youngerVamp))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(youngerVamp))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":press"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(anyMinion))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(anyMinion))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":press"))
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(anyMinion))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(anyMinion))));
    }

/**
     * Builds {@code Sense Vitality} ({@code 101720}): +1 stealth; {@code [for]} acting vampire
     * gains 2 blood; {@code [val]} rescue a vampire from torpor; {@code [VAL]} rescue + 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder senseVitality(String id) {
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor());
        return ActionCardHelpers.actionCard(id, "Sense Vitality", "val for", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 2))))
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(ActionCardHelpers.rescueTorporAction(0, 0, vampireWith("val"), torporVamp))
                .gameAction(ActionCardHelpers.rescueTorporAction(0, 1, vampireWithSuperior("val"), torporVamp));
    }

/**
     * Builds {@code Sensory Overload} ({@code 101722}): 1 blood; {@code [chi]} D attach to ready
     * minion (cannot perform actions or block; burn on host's discard phase); {@code [CHI]} burn
     * on controller's unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sensoryOverload(String id) {
        return ActionCardHelpers.actionCard(id, "Sensory Overload", "chi", null, 1, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(t -> {
                                            t.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                            ActionCardHelpers.attachActionCardToView(game, action, t, card -> {
                                                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR);
                                            });
                                        })))
                        .assignable(vampireWith("chi"))
                        .usable(readyWithBlood(1))
                        .argument(ActionCardHelpers.anyReadyMinionArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> ActionCardHelpers.findView_Wave20(game, tid))
                                        .ifPresent(t -> {
                                            t.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                            ActionCardHelpers.attachActionCardToView(game, action, t, card -> {
                                                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR);
                                            });
                                        })))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(readyWithBlood(1))
                        .argument(ActionCardHelpers.anyReadyMinionArg()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_discard")
                        .onPhaseEnd(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> Attributes.EFFECT_LEVEL_INFERIOR.equals(
                                        src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .filter(src -> src.attachedToId()
                                        .flatMap(hid -> ActionCardHelpers.findView_Wave20(game, hid))
                                        .map(h -> Objects.equals(h.controllerId(), game.view().activePlayerId()))
                                        .orElse(false))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                        src.optionalString(Attributes.EFFECT_LEVEL).orElse(null)))
                                .filter(src -> Objects.equals(src.controllerId(), game.view().activePlayerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Shadow of the Beast} ({@code 101740}): 1 blood, max 1 per vampire;
     * {@code [pro]} attach for 1 optional maneuver each combat; {@code [PRO]} also grants 1
     * optional press each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shadowOfTheBeast(String id) {
        return ActionCardHelpers.actionCard(id, "Shadow of the Beast", "pro", null, 1, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 0, 1, Attributes.EFFECT_LEVEL_INFERIOR,
                        vampireWith("pro"), true))
                .gameAction(ActionCardHelpers.attachSelfWithLevelAction(id, 0, 1, Attributes.EFFECT_LEVEL_SUPERIOR,
                        vampireWithSuperior("pro"), true));
    }

/**
     * Builds {@code Shadow Twin} ({@code 101746}): +1 stealth; {@code [obt]} D inflict 1
     * unpreventable damage on any minion or retainer; {@code [OBT]} as above and attach to target
     * minion ({@code -1} stealth, burns during controller's unlock phase).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shadowTwin(String id) {
        BiPredicate<Game, View> targetFilter = (game, v) -> v.isInPlay() && !v.isContested()
                && ((isMinion().test(game, v) && isReady().test(game, v)) || ActionCardHelpers.isRetainer(v));
        return ActionCardHelpers.actionCard(id, "Shadow Twin", "obt", null, 0, false, false)
                .attributeEffect(Attributes.STEALTH, -1)
                .gameAction(shadowTwinAction(targetFilter, false))
                .gameAction(shadowTwinAction(targetFilter, true))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_burn")
                        .name("Shadow Twin: Burn at Unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

private static GameActionDefinitionBuilder shadowTwinAction(
            BiPredicate<Game, View> targetFilter, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                .ifPresent(target -> {
                                    if (ActionCardHelpers.isRetainer(target)) {
                                        ActionCardHelpers.damageRetainer(game, target, 1);
                                    } else {
                                        ActionCardHelpers.inflictDamage(game, target, 1);
                                        if (superior) {
                                            action.sourceCard().ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                target.attachView(card);
                                                action.actingPlayer().ifPresent(PlayerView::reconcile);
                                            });
                                        }
                                    }
                                })))
                .argument(ActionCardHelpers.inPlayCardArgument_Wave16(targetFilter))
                .assignable(superior ? vampireWithSuperior("obt") : vampireWith("obt"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(targetFilter)));
    }

/**
     * Builds {@code Shared Nightmare} ({@code 101755}): 3 blood; {@code [chi]} choose 1-2
     * predator/prey allies or younger vampires (cannot block or vote this turn); {@code [CHI]}
     * choose up to 3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sharedNightmare(String id) {
        return ActionCardHelpers.actionCard(id, "Shared Nightmare", "chi", null, 3, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> markSharedNightmareTargets(game, action)))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(3),
                                (game, s) -> !predatorOrPreyAllyOrYounger(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 2)
                                .candidates(av -> av.subject()
                                        .map(s -> predatorOrPreyAllyOrYounger(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> markSharedNightmareTargets(game, action)))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyWithBlood(3),
                                (game, s) -> !predatorOrPreyAllyOrYounger(game, s).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 3)
                                .candidates(av -> av.subject()
                                        .map(s -> predatorOrPreyAllyOrYounger(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

/**
     * Builds {@code Sheepdog} ({@code 101762}): acting vampire gains 4 blood, attach to acting
     * vampire with {@code SKIP_NEXT_UNLOCK}; burns during controller's unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sheepdog(String id) {
        return CardBuilder.create(id)
                .name("Sheepdog")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(actor -> {
                                        StandardGameActions.gainBloodCapped(actor, 4);
                                        actor.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    });
                                }))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_burn")
                        .name("Sheepdog: Burn at Unlock")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

/**
     * Builds {@code Sires Command, Childer Inherit} ({@code 101787}): +1 stealth, requires ready
     * Laibon; move 1 blood from bank to any other ready Laibon, OR (if Magaji) D lock two ready
     * Laibon of the same clan and same controller.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder siresCommandChilderInherit(String id) {
        BiPredicate<View, View> otherLaibon = (actor, v) -> !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasSect(Sect.LAIBON).test(actor.game(), v);
        BiPredicate<Game, View> readyLaibon = allOf(isVampire(), isReady(), hasSect(Sect.LAIBON));
        return CardBuilder.create(id)
                .name("Sires Command, Childer Inherit")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> StandardGameActions.gainBloodCapped(v, 1))))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(otherLaibon))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView_Wave16(otherLaibon))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    for (UUID tid : ActionCardHelpers.parseUuidCsv(action.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                                        ActionCardHelpers.findView(game, tid).ifPresent(v -> v.set(Attributes.LOCKED, true));
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.CARD)
                                .selections(2, 2)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyLaibon.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .validator((av, chosen) -> {
                                    if (chosen.size() != 2) {
                                        return false;
                                    }
                                    View a = ActionCardHelpers.findView(av.game(), chosen.get(0)).orElse(null);
                                    View b = ActionCardHelpers.findView(av.game(), chosen.get(1)).orElse(null);
                                    if (a == null || b == null) {
                                        return false;
                                    }
                                    String clanA = a.get(Card.CLAN);
                                    String clanB = b.get(Card.CLAN);
                                    return Objects.equals(a.controllerId(), b.controllerId())
                                            && clanA != null && clanA.equalsIgnoreCase(clanB);
                                })
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), vampireWithTitle(Title.MAGAJI)))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Skullduggery} ({@code 101796}): Anarch; {@code [obf]} D bleed +1 stealth +
     * optional maneuver if blocked; {@code [pre]} D bleed +1 bleed; {@code [pro]} D bleed +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder skullduggery(String id) {
        return ActionCardHelpers.actionCard(id, "Skullduggery", "obf pre pro", 0)
                .sect(Sect.ANARCH)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver"))
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Sleep of Reason} ({@code 101803}): cost 2; {@code [dem]} D send a younger
     * vampire with 0 or 1 blood to torpor; {@code [DEM]} any vampire with 0 or 1 blood to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sleepOfReason(String id) {
        BiPredicate<View, View> youngerLowBlood = (actor, target) -> isVampire().test(actor.game(), target)
                && target.optionalInteger(Attributes.BLOOD, 0) <= 1
                && target.integerValue(Attributes.CAPACITY, 0).value()
                        < actor.integerValue(Attributes.CAPACITY, 0).value();
        BiPredicate<View, View> anyLowBlood = (actor, target) -> isVampire().test(actor.game(), target)
                && target.optionalInteger(Attributes.BLOOD, 0) <= 1;
        return ActionCardHelpers.actionCard(id, "Sleep of Reason", "dem", 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(t -> game.queue().push(
                                        Events.changeMinionRegion(t.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)))))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(youngerLowBlood))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyWithBlood(2), ActionCardHelpers.existsOtherReadyMinion(youngerLowBlood))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(t -> game.queue().push(
                                        Events.changeMinionRegion(t.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)))))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(anyLowBlood))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(readyWithBlood(2), ActionCardHelpers.existsOtherReadyMinion(anyLowBlood))));
    }

/**
     * Builds {@code Sleight of Hand} ({@code 101806}): 1 blood; {@code [chi]} D discard all
     * equipment cards from another Methuselah's hand; {@code [CHI]} as above and equip one of the
     * discarded non-location equipment cards onto acting vampire (ignore requirements & cost).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sleightOfHand(String id) {
        return ActionCardHelpers.actionCard(id, "Sleight of Hand", "chi", null, 1, false, false)
                .gameAction(sleightOfHandAction(false))
                .gameAction(sleightOfHandAction(true));
    }

private static GameActionDefinitionBuilder sleightOfHandAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                .map(pid -> game.view().player(pid))
                                .ifPresent(target -> {
                                    CardView stolen = null;
                                    for (CardView card : List.copyOf(target.hand())) {
                                        boolean isEq = card.optionalCard()
                                                .map(c -> EQUIPMENT_TYPE.equalsIgnoreCase(c.get(Card.TYPE)))
                                                .orElse(false);
                                        if (isEq) {
                                            boolean nonLoc = card.optionalCard()
                                                    .map(c -> !Boolean.parseBoolean(c.get(Card.LOCATION)))
                                                    .orElse(false);
                                            if (superior && stolen == null && nonLoc) {
                                                stolen = card;
                                            } else {
                                                card.moveTo(Region.ASH_HEAP);
                                            }
                                        }
                                    }
                                    if (stolen != null) {
                                        CardView toEquip = stolen;
                                        action.actingMinion().ifPresent(actor -> {
                                            toEquip.set(Attributes.CONTROLLER, actor.controllerId());
                                            toEquip.moveTo(Region.IN_PLAY);
                                            actor.attachView(toEquip);
                                            game.checkContest(toEquip);
                                        });
                                        action.actingPlayer().ifPresent(PlayerView::reconcile);
                                    }
                                    target.reconcile();
                                })))
                .argument(ActionCardHelpers.otherActivePlayerArgument())
                .assignable(superior ? vampireWithSuperior("chi") : vampireWith("chi"))
                .usable(readyWithBlood(1));
    }

/**
     * Builds {@code Soul Feasting} ({@code 101831}): +1 stealth; {@code [nec]} hunt, or burn a
     * wraith to hunt at +3 hunt; {@code [NEC]} as above with +1 additional hunt.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder soulFeasting(String id) {
        return ActionCardHelpers.actionCard(id, "Soul Feasting", "nec", null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveSoulFeasting(game, action, 0)))
                        .assignable(vampireWith("nec"))
                        .usable(isReadyAndUnlocked())
                        .argument(optionalWraithArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .hunt()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> resolveSoulFeasting(game, action, 1)))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(isReadyAndUnlocked())
                        .argument(optionalWraithArg()));
    }

/**
     * Builds {@code Soul Scan} ({@code 101835}): 1 blood, +1 stealth; {@code [aus]} search crypt
     * for younger vampire without Obfuscate and move to uncontrolled; {@code [AUS]} up to basic
     * Obfuscate allowed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder soulScan(String id) {
        return ActionCardHelpers.actionCard(id, "Soul Scan", "aus", null, 1, false, false)
                .gameAction(soulScanAction(false))
                .gameAction(soulScanAction(true));
    }

private static GameActionDefinitionBuilder soulScanAction(boolean superior) {
        BiPredicate<View, Card> cryptFilter = (actor, c) -> {
            if (!c.isVampire()) {
                return false;
            }
            int cap = parseCardInt(c, Card.CAPACITY);
            if (cap >= ActionCardHelpers.capacityOf(actor)) {
                return false;
            }
            String obf = c.get(Disciplines.OBFUSCATE);
            if (!superior) {
                return obf == null;
            }
            return obf == null || !DisciplineLevel.SUPERIOR.name().equalsIgnoreCase(obf);
        };
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                .ifPresent(card -> {
                                    card.moveTo(Region.UNCONTROLLED);
                                    action.actingPlayer().ifPresent(p -> {
                                        p.reconcile();
                                        p.shuffle(p.crypt());
                                    });
                                })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return ActionCardHelpers.cryptMatchingIds(av.game(), av.controllerId(), c -> cryptFilter.test(actor, c));
                        })
                        .build())
                .assignable(superior ? vampireWithSuperior("aus") : vampireWith("aus"))
                .usable(allOf(readyWithBlood(1), (game, s) ->
                        !ActionCardHelpers.cryptMatchingIds(game, s.controllerId(), c -> cryptFilter.test(s, c)).isEmpty()));
    }

/**
     * Builds {@code Sound of a Breaking Oath} ({@code 101837}): {@code [aus][dom]} {@code [ACTION]}
     * +1 stealth, attach to a minion you control (if an action to steal them succeeds, burn them
     * instead and inflict 1 unpreventable damage on acting minion); {@code [AUS][DOM]}
     * {@code [REACTION]} play during a steal action on a minion you control to burn them instead
     * and inflict 1 unpreventable damage on acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder soundOfABreakingOath(String id) {
        return CardBuilder.create(id)
                .name("Sound of a Breaking Oath")
                .type(ActionCardHelpers.ACTION_REACT_TYPE)
                .disciplines("aus dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    View card = action.sourceCard().orElse(null);
                                    if (target != null && card != null) {
                                        card.moveTo(Region.IN_PLAY);
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.set(Attributes.ATTACHED_TO, target.id());
                                        game.reconcile();
                                    }
                                }))
                        .argument(controlledReadyMinionChoice())
                        .assignable(vampireWithAll("aus", "dom"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.targetMinion().ifPresent(m -> burnMinionInsteadOfSteal(game, m));
                                    action.actingMinion().ifPresent(a -> LibraryCardSupport.applyUnpreventableDamage(game, a, 1));
                                    action.failFromEffect();
                                }))
                        .assignable(vampireWithAllSuperior("aus", "dom"))
                        .usable(allOf(isReadyToReact(), hasActiveAction(),
                                (game, subject) -> ActionCardHelpers.isActionDirectedAtControlledMinion(game, subject))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":trigger_burn")
                        .name("Sound of a Breaking Oath: Burn Minion Instead of Steal")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .map(mid -> game.view().currentAction()
                                                .map(a -> mid.equals(a.targetMinionId().orElse(null)))
                                                .orElse(false))
                                        .orElse(false))
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider != null && action != null) {
                                provider.optionalId(Attributes.ATTACHED_TO)
                                        .flatMap(mid -> LibraryCardSupport.findView_ReactionWave18(game, mid))
                                        .ifPresent(m -> burnMinionInsteadOfSteal(game, m));
                                action.actingMinion().ifPresent(a -> LibraryCardSupport.applyUnpreventableDamage(game, a, 1));
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                                action.failFromEffect();
                            }
                        }));
    }

/**
     * Builds {@code Speed of Thought} ({@code 101844}): 1 blood; {@code [cel]} D bleed (excess
     * above 1 ignored; minions without {@code [cel]} cannot block); {@code [CEL]} minions without
     * {@code [CEL]} cannot block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder speedOfThought(String id) {
        String infEffId = id + ":inf_block";
        String supEffId = id + ":sup_block";
        return ActionCardHelpers.actionCard(id, "Speed of Thought", "cel", null, 1, false, false)
                .actionEffectDefinition(ActionEffectDefinition.modifier()
                        .id(infEffId)
                        .forbidsBlock((game, action, eff, cand) -> !hasDiscipline("cel").test(game, cand))
                        .build())
                .actionEffectDefinition(ActionEffectDefinition.modifier()
                        .id(supEffId)
                        .forbidsBlock((game, action, eff, cand) -> !hasSuperiorDiscipline("cel").test(game, cand))
                        .build())
                .gameAction(speedOfThoughtAction(infEffId, false))
                .gameAction(speedOfThoughtAction(supEffId, true));
    }

private static GameActionDefinitionBuilder speedOfThoughtAction(String effDefId, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .bleed()
                        .directed(true)
                        .baseStealth((game, action) -> {
                            attachActionModifierOnce(game, action, effDefId);
                            return 0;
                        })
                        .resolveAction((game, action) -> {
                            ActionCardHelpers.capBleedAmount(action, 1);
                            StandardGameActions.resolveBleedAction(game, action);
                        }))
                .assignable(superior ? vampireWithSuperior("cel") : vampireWith("cel"))
                .usable(readyWithBlood(1));
    }

/**
     * Builds {@code Spirit Claws} ({@code 101847}): cost 1, Action / Combat; {@code [pro]} hand
     * strikes aggravated this round; {@code [pro][spi]} maneuver and hand strikes aggravated this
     * round; {@code [PRO][SPI]} +1 stealth Unique action equipping permanent aggravated hand strikes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder spiritClaws(String id) {
        return CardBuilder.create(id)
                .name("Spirit Claws")
                .type("Action / Combat")
                .disciplines("pro spi")
                .bloodCost(1)
                .unique()
                .attributeEffect(CryptCardHelpers.aggravatedHandDamage())
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":pro")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .aggravatedHandDamage(true),
                        "pro", false, 1, null))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pro_spi")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .aggravatedHandDamage(true)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(vampireWith("pro"), vampireWith("spi")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card ->
                                        action.actingMinion().ifPresent(actor -> {
                                            card.moveTo(Region.IN_PLAY);
                                            actor.attachView(card);
                                            game.checkContest(card);
                                            game.reconcile();
                                        }))))
                        .assignable(allOf(vampireWithSuperior("pro"), vampireWithSuperior("spi")))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))));
    }

/**
     * Builds {@code Steely Tenacity} ({@code 101869}): 1 blood, Anarch; {@code [ani]} Combat:
     * hand/melee strike at +1 damage with 1 optional press; {@code [dom]} Action: bleed at +1
     * bleed; {@code [qui]} Action: +1 stealth, enter combat with a minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder steelyTenacity(String id) {
        return CardBuilder.create(id)
                .name("Steely Tenacity")
                .type(ActionCardHelpers.ACTION_COMBAT_TYPE)
                .sect(Sect.ANARCH)
                .disciplines("ani dom qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ani")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(LibraryCardSupport.handStrikeDefinition(id + ":ani_s", id, 1))
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .delayReplacementAfterAction()
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .delayReplacementAfterAction()
                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .delayReplacementAfterAction()
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && !v.id().equals(av.subjectId().orElse(null))
                                                && isReady().test(av.game(), v)
                                                && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":replace_self")
                        .name("Steely Tenacity: Return from Ash Heap to Hand")
                        .use()
                        .optionalReplacementDraw()
                        .drawCauses(net.vekn.vtes.enums.DrawCause.CARD_PLAY_REPLACEMENT)
                        .allowOutOfTurn()
                        .assignable(net.vekn.vtes.cards.CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> provider instanceof CardView cv
                                && cv.region() == Region.ASH_HEAP
                                && subject instanceof PlayerView player
                                && player.activeDrawContext()
                                        .filter(ctx -> cv.id().equals(ctx.sourceCardId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .filter(CardView.class::isInstance)
                                .map(CardView.class::cast)
                                .ifPresent(cv -> {
                                    PlayerView player = av.controller().as(PlayerView.class);
                                    cv.set(Attributes.INDEX, player.hand().size());
                                    cv.moveTo(Region.HAND);
                                    player.reconcile();
                                })));
    }

/**
     * Builds {@code Sudario Refraction} ({@code 101895}): +1 stealth, Giovanni; choose up to 3
     * library cards in your ash heap, move them to the top of your library, then discard 3 cards
     * at random.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sudarioRefraction(String id) {
        return ActionCardHelpers.actionCard(id, "Sudario Refraction", null, "Giovanni", 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = game.view().player(action.actingPlayerId());
                                    String raw = action.optionalString(Attributes.TARGET_CARD).orElse("");
                                    for (String tok : raw.split(",")) {
                                        String trimmed = tok.trim();
                                        if (trimmed.isEmpty()) {
                                            continue;
                                        }
                                        try {
                                            ActionCardHelpers.findView_Wave20(game, UUID.fromString(trimmed)).ifPresent(v -> {
                                                if (v instanceof CardView cv && cv.region() == Region.ASH_HEAP) {
                                                    cv.moveTo(Region.LIBRARY);
                                                    cv.set(Attributes.INDEX, 0);
                                                }
                                            });
                                        } catch (IllegalArgumentException ignored) {
                                            // Ignore non-UUID token
                                        }
                                    }
                                    game.reconcile();
                                    for (int i = 0; i < 3; i++) {
                                        List<CardView> hand = ctrl.hand();
                                        if (hand.isEmpty()) {
                                            break;
                                        }
                                        CardView victim = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                                        victim.moveTo(Region.ASH_HEAP);
                                    }
                                    game.reconcile();
                                }))
                        .assignable(vampireOfClan("Giovanni"))
                        .usable(isReadyAndUnlocked())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(0, 3)
                                .candidates(av -> av.game().view().player(av.controllerId()).ashHeap().stream()
                                        .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                        .map(View::id).toList())
                                .build()));
    }

/**
     * Builds {@code Summon Soul} ({@code 101898}): +1 stealth; {@code [nec]} acting vampire gains
     * 2 blood; {@code [NEC]} remove this card from game and shuffle 1..2 library cards from your
     * ash heap into your library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder summonSoul(String id) {
        return ActionCardHelpers.actionCard(id, "Summon Soul", "nec", null, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> StandardGameActions.gainBloodCapped(a, 2))))
                        .assignable(vampireWith("nec"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.sourceCard().ifPresent(c -> c.moveTo(Region.REMOVED));
                                    action.actingPlayer().ifPresent(ctrl -> {
                                        for (UUID cid : ActionCardHelpers.parseUuidCsv(action.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
                                            ActionCardHelpers.findView(game, cid)
                                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                                            && ctrl.id().equals(c.controllerId()))
                                                    .ifPresent(c -> c.moveTo(Region.LIBRARY));
                                        }
                                        ctrl.reconcile();
                                        ctrl.shuffle(ctrl.library());
                                    });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 2)
                                .candidates(av -> ashHeapLibraryCardIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !ashHeapLibraryCardIds(game, s.controllerId()).isEmpty())));
    }

/**
     * Builds {@code Summon the Abyss} ({@code 101900}): 2 blood; {@code [obt]} D each ready
     * vampire controlled by your prey burns 1 blood; {@code [OBT]} as above with {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder summonTheAbyss(String id) {
        return ActionCardHelpers.actionCard(id, "Summon the Abyss", "obt", null, 2, 0, false)
                .gameAction(summonTheAbyssAction(0, vampireWith("obt")))
                .gameAction(summonTheAbyssAction(1, vampireWithSuperior("obt")));
    }

private static GameActionDefinitionBuilder summonTheAbyssAction(int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingPlayer()
                                .map(PlayerView::prey)
                                .filter(prey -> !prey.isOusted())
                                .ifPresent(prey -> game.views()
                                        .filter(v -> isVampire().test(game, v) && isReady().test(game, v)
                                                && prey.id().equals(v.controllerId()))
                                        .toList()
                                        .forEach(v -> ActionCardHelpers.burnUpToBlood(v, 1)))))
                .assignable(assignable)
                .usable(readyWithBlood(2));
    }

/**
     * Builds {@code Summon the Serpent} ({@code 101901}): Ministry, 2 blood, +1 stealth; search
     * crypt for a vampire with Serpentis and move them to uncontrolled region with 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder summonTheSerpent(String id) {
        return ActionCardHelpers.actionCard(id, "Summon the Serpent", null, "Ministry", 2, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .ifPresent(card -> {
                                            card.moveTo(Region.UNCONTROLLED);
                                            card.set(Attributes.BLOOD, card.optionalInteger(Attributes.BLOOD, 0) + 1);
                                            action.actingPlayer().ifPresent(p -> {
                                                p.reconcile();
                                                p.shuffle(p.crypt());
                                            });
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> ActionCardHelpers.cryptMatchingIds(av.game(), av.controllerId(),
                                        c -> c.isVampire() && c.get(Disciplines.SERPENTIS) != null))
                                .build())
                        .assignable(vampireOfClan("Ministry"))
                        .usable(allOf(readyWithBlood(2),
                                (game, s) -> !ActionCardHelpers.cryptMatchingIds(game, s.controllerId(),
                                        c -> c.isVampire() && c.get(Disciplines.SERPENTIS) != null).isEmpty())));
    }

/**
     * Builds {@code Suspension of Disbelief} ({@code 101911}): {@code [chi]} D bleed +1 bleed;
     * {@code [CHI]} as above and reaction cards played during this action cost 1 additional blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder suspensionOfDisbelief(String id) {
        String surchargeId = id + ":surcharge";
        return ActionCardHelpers.actionCard(id, "Suspension of Disbelief", "chi", null, 0, false, false)
                .actionEffectDefinition(ActionEffectDefinition.modifier()
                        .id(surchargeId)
                        .costModifier(ctx -> {
                            if (ctx != null && ctx.card() != null
                                    && REACTION_TYPE.equalsIgnoreCase(ctx.card().get(Card.TYPE))) {
                                return CostModifier.CostDelta.blood(1);
                            }
                            return CostModifier.CostDelta.ZERO;
                        })
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("chi"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .baseStealth((game, action) -> {
                                    attachActionModifierOnce(game, action, surchargeId);
                                    return 0;
                                })
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Tattoo Signal} ({@code 101946}): burn option, +1 stealth, requires Seraph,
     * max 1 per minion; put on acting Seraph; ready Seraph may lock this card to unlock another
     * ready Black Hand vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tattooSignal(String id) {
        BiPredicate<View, View> otherLockedBlackHand = (actor, v) -> !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && isBlackHand().test(actor.game(), v);
        return CardBuilder.create(id)
                .name("Tattoo Signal")
                .type(ActionCardHelpers.ACTION_TYPE)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Tattoo Signal: Lock to Unlock Another Black Hand Vampire")
                        .use()
                        .argument(LibraryCardSupport.actorScopedMinionArgument(otherLockedBlackHand))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && LibraryCardSupport.existsActorScopedView(otherLockedBlackHand).test(game, subject))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> LibraryCardSupport.findView_ActionWave14(game, tid))
                                    .ifPresent(v -> v.set(Attributes.LOCKED, false));
                        }));
    }

/**
     * Builds {@code The Trick of the Danya} ({@code 102024}): 1 blood, +1 stealth; {@code [chi]}
     * move 1 blood from an uncontrolled minion in your prey's uncontrolled region to your pool or
     * to a vampire in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theTrickOfTheDanya(String id) {
        return ActionCardHelpers.actionCard(id, "The Trick of the Danya", "chi", null, 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View source = action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                            .orElse(null);
                                    View dest = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> LibraryCardSupport.findView_ActionWave14(game, tid))
                                            .orElse(null);
                                    if (source == null || dest == null || source.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    source.set(Attributes.BLOOD, source.optionalInteger(Attributes.BLOOD, 0) - 1);
                                    if (dest instanceof PlayerView player) {
                                        ActionCardHelpers.gainPool(player, 1);
                                    } else {
                                        dest.set(Attributes.BLOOD, dest.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> preyUncontrolledWithBloodIds(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.PLAYER, EntityType.CARD)
                                .candidates(av -> {
                                    List<UUID> dests = new ArrayList<>();
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    dests.add(ctrl.id());
                                    ctrl.uncontrolled().stream()
                                            .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                                            .map(View::id)
                                            .forEach(dests::add);
                                    return dests;
                                })
                                .build())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(1),
                                (game, subject) -> !preyUncontrolledWithBloodIds(game, subject.controllerId()).isEmpty())));
    }

/**
     * Builds {@code Threading the Path of Orpheus} ({@code 101977}): Harbinger of Skulls, +1
     * stealth action; burn a card played by another Methuselah on a vampire you control, and lock
     * that vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder threadingThePathOfOrpheus(String id) {
        BiPredicate<View, View> opponentCardOnOwnVamp = (actor, card) -> card.isInPlay()
                && !card.isContested()
                && !actor.controllerId().equals(card.optionalId(Attributes.OWNER).orElse(null))
                && card.attachedToId()
                        .flatMap(hid -> LibraryCardSupport.findView_ActionWave14(actor.game(), hid))
                        .filter(host -> isVampire().test(actor.game(), host)
                                && actor.controllerId().equals(host.controllerId()))
                        .isPresent();
        return ActionCardHelpers.actionCard(id, "Threading the Path of Orpheus", null, "Harbinger of Skulls", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> LibraryCardSupport.findView_ActionWave14(game, cid))
                                        .ifPresent(card -> {
                                            Optional<View> host = card.attachedToId().flatMap(hid -> LibraryCardSupport.findView_ActionWave14(game, hid));
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                            host.ifPresent(h -> h.set(Attributes.LOCKED, true));
                                        })))
                        .argument(ActionCardHelpers.actorScopedCardArgument_ActionWave14(opponentCardOnOwnVamp))
                        .assignable(vampireOfClan("Harbinger of Skulls"))
                        .usable(allOf(isReadyAndUnlocked(), LibraryCardSupport.existsActorScopedView(opponentCardOnOwnVamp))));
    }

/**
     * Builds {@code Thrones Crumble} ({@code 101981}): {@code [ser]} D burn 2 blood from a ready
     * titled vampire; {@code [SER]} as above and lock the target vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder thronesCrumble(String id) {
        BiPredicate<Game, View> readyTitled = allOf(isVampire(), isReady(), isTitled());
        return ActionCardHelpers.actionCard(id, "Thrones Crumble", "ser", null, 0, 0, false)
                .gameAction(thronesCrumbleAction(readyTitled, false))
                .gameAction(thronesCrumbleAction(readyTitled, true));
    }

private static GameActionDefinitionBuilder thronesCrumbleAction(
            BiPredicate<Game, View> readyTitled, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            ActionCardHelpers.burnUpToBlood(target, 2);
                            if (superior) {
                                target.set(Attributes.LOCKED, true);
                            }
                        })))
                .argument(LibraryCardSupport.inPlayMinionArgument(readyTitled))
                .assignable(superior ? vampireWithSuperior("ser") : vampireWith("ser"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyTitled)));
    }

/**
     * Builds {@code Treat the Sick Mind} ({@code 102016}): {@code [dem]} {@code [ACTION]} unlock
     * an ally or younger vampire; {@code [obe]} {@code [ACTION]} same at +1 stealth; {@code [OBE]}
     * {@code [REACTION]} cancel a card played by another Methuselah targeting a vampire with
     * {@code [dem]} they don't control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder treatTheSickMind(String id) {
        return CardBuilder.create(id)
                .name("Treat the Sick Mind")
                .type(ActionCardHelpers.ACTION_REACT_TYPE)
                .disciplines("dem obe")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(m -> m.set(Attributes.LOCKED, false))))
                        .argument(lockedAllyOrYoungerVampireChoice())
                        .assignable(vampireWith("dem"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                hasLockedAllyOrYoungerVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(m -> m.set(Attributes.LOCKED, false))))
                        .argument(lockedAllyOrYoungerVampireChoice())
                        .assignable(vampireWith("obe"))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(),
                                hasLockedAllyOrYoungerVampire())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> isCancelWindowTargetingOtherPlayersDemVampire(game, subject)))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }
}
