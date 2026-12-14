package net.vekn.vtes.cards.library.action;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.isActingPlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isInfernal;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonSterile;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Action library card registrations (26 cards, alphabetical).
 */
public final class ActionCardsUtoZ {

    private ActionCardsUtoZ() {
    }

    /**
     * Registers part 1 of ActionCardsUtoZ (26 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102306")
                                        .name("Umbrous Clutch")
                                        .type("Action")
                                        .disciplines("obl")
                                        .combatEffect(CombatEffectDefinition.builder("102306:maneuver")
                                                        .duration(CombatEffectDuration.UNTIL_USED)
                                                        .initialUses(1)
                                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                                        .direction(CombatRangeDirection.EITHER)
                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(vampireWith("obl"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                        "102306:maneuver")))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(vampireWithSuperior("obl"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102056")
                                        .name("Unburdening the Bestial Soul")
                                        .type("Action")
                                        .disciplines("obe ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obe"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obe"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102063")
                                        .name("Under Siege")
                                        .type("Action")
                                        .unique()
                                        .poolCost(1)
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
                                                                                                                3);
                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                player.attachView(
                                                                                                                card);
                                                                                                game.checkContest(
                                                                                                                card);
                                                                                                player.reconcile();
                                                                                        })))
                                                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102063:block")
                                                        .name("Under Siege: Burn 1 Counter to Unlock and Block with +1 Intercept")
                                                        .use()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(allOf(
                                                                isReady(),
                                                                hasActiveAction(),
                                                                inActionState(
                                                                                        net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                                                                        net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT),
                                                                hasImpulse(),
                                                                not(isActingPlayer()),
                                                                (game, subject) -> {
                                                                                if (game == null || subject == null) {
                                                                                        return false;
                                                                                }
                                                                                net.vekn.vtes.views.ActionView action = game
                                                                                                .view().currentAction()
                                                                                                .orElse(null);
                                                                                if (action == null
                                                                                                || action.isUsedInAction(
                                                                                                                "102063")) {
                                                                                        return false;
                                                                                }
                                                                                if (action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT) {
                                                                                        return action.blockingMinionId()
                                                                                                        .map(subject.id()::equals)
                                                                                                        .orElse(false);
                                                                                }
                                                                                UUID ctrlId = subject.controllerId();
                                                                                return !action.hasDeclinedBlocks(ctrlId)
                                                                                                && !action.hasAttemptedBlock(
                                                                                                                subject.id())
                                                                                                && !action.isBlockingForbidden(
                                                                                                                subject)
                                                                                                && (action.currentBlockingPlayerId()
                                                                                                                .map(ctrlId::equals)
                                                                                                                .orElse(false)
                                                                                                                || (action.isCrossTableBlockWindowOpen()
                                                                                                                                && !action.isNormalBlockingPlayer(
                                                                                                                                                ctrlId)));
                                                                        }))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS,
                                                                                        0) >= 1)
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject()
                                                                        .ifPresent(vamp -> game.view().currentAction()
                                                                                        .ifPresent(action -> {
                                                                                                action.markUsedInAction(
                                                                                                                "102063");
                                                                                                int remaining = card
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.COUNTERS,
                                                                                                                                0)
                                                                                                                - 1;
                                                                                                if (remaining <= 0) {
                                                                                                        card.set(Attributes.COUNTERS,
                                                                                                                        0);
                                                                                                        StandardGameActions
                                                                                                                        .burnPermanentToAshHeap(
                                                                                                                                        game,
                                                                                                                                        card);
                                                                                                } else {
                                                                                                        card.set(Attributes.COUNTERS,
                                                                                                                        remaining);
                                                                                                }
                                                                                                vamp.set(Attributes.LOCKED,
                                                                                                                false);
                                                                                                if (action.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS) {
                                                                                                        action.declareBlockFromReaction(
                                                                                                                        vamp);
                                                                                                }
                                                                                                action.set(Attributes.INTERCEPT,
                                                                                                                action.optionalInteger(
                                                                                                                                Attributes.INTERCEPT,
                                                                                                                                0)
                                                                                                                                + 1);
                                                                                                game.view().appendActionLogDetail(
                                                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                                                .orElse(null),
                                                                                                                "burned 1 counter from Under Siege (+1 intercept)");
                                                                                        }))))));

        add(cards, CardBuilder.create("102067")
                                        .name("Undue Influence")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("chi pre qui")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102076")
                                        .name("Unleash Hell's Fury")
                                        .type("Action")
                                        .disciplines("dai")
                                        .poolCost(2)
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(readyWithPool(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("102082")
                                        .name("Unwholesome Bond")
                                        .type("Action")
                                        .disciplines("san")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("san"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("san"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, vaticination("102093"));

        add(cards, CardBuilder.create("102094")
                                        .name("Vaulderie")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, verminChannel("102112"));

        add(cards, CardBuilder.create("102118")
                                        .name("Victim of Habit")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(isVampire())
                                                        .usable(readyWithBlood(1))));

        add(cards, violationOfTrust("102122"));

        add(cards, CardBuilder.create("102125")
                                        .name("Visionquest")
                                        .type("Action")
                                        .clan("Ahrimane")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Ahrimane"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102135")
                                        .name("Vulture's Buffet")
                                        .type("Action")
                                        .disciplines("spi obf")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder().actionKind(net.vekn.vtes.enums.ActionKind.HUNT))
                                                        .assignable(vampireWith("obf"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder().actionKind(net.vekn.vtes.enums.ActionKind.HUNT))
                                                        .assignable(vampireWith("spi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder().actionKind(net.vekn.vtes.enums.ActionKind.HUNT))
                                                        .assignable(vampireWithSuperior("spi"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ActionCardHelpers.bountyHuntAction(
                                        "102145", "War Party",
                                        vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT),
                                        List.of(Title.ARCHBISHOP, Title.PRISCUS, Title.CARDINAL, Title.REGENT),
                                        false));

        add(cards, CardBuilder.create("102146")
                                        .name("Warding the Beast")
                                        .type("Action")
                                        .disciplines("val pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("val"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("val"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102159")
                                        .name("Waters of Duat")
                                        .type("Action")
                                        .clan("Ministry")
                                        .capacity(1)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .putsVampireInPlay()
                                                                        .resolveAction(StandardGameActions::resolveWatersOfDuat))
                                                        .assignable(allOf(
                                                                vampireOfClan("Ministry"),
                                                                isNonSterile(),
                                                                hasMinCapacity(5)))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, waveOfInsanity("102160"));

        add(cards, CardBuilder.create("102165")
                                        .name("Web of Knives Recruit")
                                        .type("Action")
                                        .clan("Banu Haqim")
                                        .capacity(3)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder().putsVampireInPlay())
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(readyWithPool(1))));

        add(cards, wellMarked("102172"));

        add(cards, whispersFromTheDead("102175"));

        add(cards, CardBuilder.create("102181")
                                        .name("The Wildebeest")
                                        .type("Action")
                                        .clan("Ahrimane")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Ahrimane"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("102182")
                                        .name("Will of the Council")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, wiseSpider("102187"));

        add(cards, theWorldsACanvas("102193"));

        add(cards, CardBuilder.create("102206")
                                        .name("Zillah's Tears")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, zipLine("102209"));
    }

private static List<View> contractsOnControlledMinions(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && v.attachedToId()
                                .flatMap(hid -> ActionCardHelpers.findView_Wave20(game, hid))
                                .map(h -> controllerId.equals(h.controllerId()) && isMinion().test(game, h))
                                .orElse(false)
                        && v.optionalCard().map(c -> {
                            String name = c.name();
                            String sub = c.get(Card.SUBTYPE);
                            return (sub != null && sub.toLowerCase().contains("contract"))
                                    || (name != null && name.toLowerCase().contains("contract"));
                        }).orElse(false))
                .toList();
    }

/**
     * Builds {@code The World's a Canvas} ({@code 102193}): cost 2, Anarch; {@code [dom]} D burn
     * floor(blood/2) on uncontrolled crypt card of prey; {@code [obf]} +1 stealth D burn a location;
     * {@code [vic]} D burn 4 blood from ready titled non-Anarch vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theWorldsACanvas(String id) {
        BiPredicate<View, View> preyUncontrolledWithBlood = (actor, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && ActionCardHelpers.isControlledByPrey(actor, v)
                && v.optionalInteger(Attributes.BLOOD, 0) >= 2;
        BiPredicate<Game, View> titledNonAnarch = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && isTitled().test(game, v)
                && !hasSect(Sect.ANARCH).test(game, v);
        return ActionCardHelpers.actionCard(id, "The World's a Canvas", "dom obf vic", 2)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .map(game::getView)
                                        .ifPresent(crypt -> {
                                            int burn = crypt.optionalInteger(Attributes.BLOOD, 0) / 2;
                                            if (burn > 0) {
                                                StandardGameActions.payBlood(crypt, burn);
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> preyUncontrolledWithBlood.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(2), (game, subject) -> subject != null
                                && game.views().anyMatch(v -> preyUncontrolledWithBlood.test(subject, v)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(ActionCardHelpers::burnTargetCard))
                        .argument(ActionCardHelpers.inPlayCardArgument(isLocationPermanent()))
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(isLocationPermanent()))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                                    int burn = Math.min(4, target.optionalInteger(Attributes.BLOOD, 0));
                                    if (burn > 0) {
                                        StandardGameActions.payBlood(target, burn);
                                    }
                                })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(titledNonAnarch))
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(titledNonAnarch))));
    }

/**
     * Builds {@code Vaticination} ({@code 102093}): True Brujah, burn option, +3 stealth; D choose
     * any card from any Methuselah's hand and discard it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vaticination(String id) {
        return ActionCardHelpers.actionCard(id, "Vaticination", null, "True Brujah", 0, false, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView(game, cid))
                                        .ifPresent(card -> {
                                            UUID ownerId = card.controllerId();
                                            card.moveTo(Region.ASH_HEAP);
                                            game.view().player(ownerId).reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .flatMap(p -> p.hand().stream())
                                        .filter(c -> av.providerId().map(pid -> !pid.equals(c.id())).orElse(true))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan("True Brujah"))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> game.view().players().stream()
                                .filter(p -> !p.isOusted())
                                .anyMatch(p -> !p.hand().isEmpty()))));
    }

/**
     * Builds {@code Vermin Channel} ({@code 102112}): Nosferatu antitribu, 1 blood, +3 stealth
     * D bleed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder verminChannel(String id) {
        return ActionCardHelpers.actionCard(id, "Vermin Channel", null, "Nosferatu antitribu", 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(3)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireOfClan("Nosferatu antitribu"))
                        .usable(readyWithBlood(1)));
    }

/**
     * Builds {@code Violation of Trust} ({@code 102122}): +1 stealth action; burn a contract on a
     * minion you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder violationOfTrust(String id) {
        return ActionCardHelpers.actionCard(id, "Violation of Trust", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> ActionCardHelpers.findView_Wave20(game, cid))
                                        .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c))))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !contractsOnControlledMinions(game, s.controllerId()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> contractsOnControlledMinions(av.game(), av.controllerId()).stream()
                                        .map(View::id).toList())
                                .build()));
    }

/**
     * Builds {@code Wave of Insanity} ({@code 102160}): +1 stealth; {@code [dem]} D lock an ally;
     * {@code [DEM]} lock all allies.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder waveOfInsanity(String id) {
        BiPredicate<Game, View> readyAlly = allOf(isAlly(), isReady());
        return ActionCardHelpers.actionCard(id, "Wave of Insanity", "dem", null, 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(a -> a.set(Attributes.LOCKED, true))))
                        .argument(LibraryCardSupport.inPlayMinionArgument(readyAlly))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyAlly))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> game.views()
                                        .filter(v -> readyAlly.test(game, v))
                                        .toList()
                                        .forEach(a -> a.set(Attributes.LOCKED, true))))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(isReadyAndUnlocked()));
    }

/**
     * Builds {@code Well-Marked} ({@code 102172}): 1 blood, +1 stealth, requires Laibon, max 1 per
     * minion; attach to acting Laibon (if capacity &ge; 5, unlock); once each combat prevent 1
     * non-aggravated strike damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wellMarked(String id) {
        return ActionCardHelpers.actionCard(id, "Well-Marked", null, null, 1, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent")
                        .preventionSpec(DamagePreventionSpec.builder("prevent1")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL)
                                .allowedSources(DamageSourceKind.MINION)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    View actor = action.actingMinion();
                                        if (ActionCardHelpers.capacityOf(actor) >= 5) {
                                            actor.set(Attributes.LOCKED, false);
                                        }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))));
    }

private static GameActionDefinitionBuilder whispersAction(int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction(LibraryCardSupport::retrieveAshHeapLibraryCard))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> LibraryCardSupport.ashHeapLibraryCardIds(av.game(), av.controllerId()))
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1),
                        (game, subject) -> !LibraryCardSupport.ashHeapLibraryCardIds(game, subject.controllerId()).isEmpty()));
    }

/**
     * Builds {@code Whispers from the Dead} ({@code 102175}): 1 blood; {@code [nec]} move a library
     * card from your ash heap to your hand; {@code [NEC]} as above with {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder whispersFromTheDead(String id) {
        return ActionCardHelpers.actionCard(id, "Whispers from the Dead", "nec", null, 1, 0, false)
                .gameAction(whispersAction(0, vampireWith("nec")))
                .gameAction(whispersAction(1, vampireWithSuperior("nec")));
    }

/**
     * Builds {@code Wise Spider} ({@code 102187}): Akunanse, 1 blood, +1 stealth, max 1 per
     * vampire; attach to acting Akunanse, unlock at end of turn, and grant {@code +1} hand size
     * while ready.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wiseSpider(String id) {
        return ActionCardHelpers.actionCard(id, "Wise Spider", null, "Akunanse", 1, false, false)
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    action.actingMinion().set(Attributes.UNLOCK_AT_END_OF_TURN, true);
                                }))
                        .assignable(vampireOfClan("Akunanse"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))));
    }

/**
     * Builds {@code Zip Line} ({@code 102209}): +2 stealth action; attach to acting minion; this
     * minion may burn this card to get {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder zipLine(String id) {
        return CardBuilder.create(id)
                .name("Zip Line")
                .type(ActionCardHelpers.ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Zip Line: Burn for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.STEALTH, 1, "Zip Line: +1 stealth")))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }
}
