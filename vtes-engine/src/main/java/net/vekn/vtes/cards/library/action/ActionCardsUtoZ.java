package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Action library card registrations (26 cards, alphabetical, {@code U} through {@code Z}).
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
        add(cards, umbrousClutch("102306"));
        add(cards, ActionShard9StubHelpers.unburdeningTheBestialSoul("102056"));
        add(cards, ActionShard9StubHelpers.underSiege("102063"));
        add(cards, ActionShard9StubHelpers.undueInfluence("102067"));
        add(cards, ActionShard9StubHelpers.unleashHellsFury("102076"));
        add(cards, ActionShard9StubHelpers.unwholesomeBond("102082"));
        add(cards, ActionShard9StubHelpers.vaticination("102093"));
        add(cards, ActionShard9StubHelpers.vaulderie("102094"));
        add(cards, verminChannel("102112"));
        add(cards, ActionShard9StubHelpers.victimOfHabit("102118"));
        add(cards, violationOfTrust("102122"));
        add(cards, ActionShard9StubHelpers.visionquest("102125"));
        add(cards, ActionShard9StubHelpers.vulturesBuffet("102135"));

        add(cards, ActionCardHelpers.bountyHuntAction(
                "102145", "War Party",
                vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT),
                List.of(Title.ARCHBISHOP, Title.PRISCUS, Title.CARDINAL, Title.REGENT),
                false));

        add(cards, ActionShard9StubHelpers.wardingTheBeast("102146"));

        add(cards, CardBuilder.create("102159")
                .name("Waters of Duat")
                .type(CardTypes.ACTION)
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
                                vampireOfClan(Clan.MINISTRY),
                                isNonSterile(),
                                hasMinCapacity(5)))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, waveOfInsanity("102160"));
        add(cards, ActionShard9StubHelpers.webOfKnivesRecruit("102165"));
        add(cards, wellMarked("102172"));
        add(cards, whispersFromTheDead("102175"));
        add(cards, ActionShard9StubHelpers.theWildebeest("102181"));
        add(cards, ActionShard9StubHelpers.willOfTheCouncil("102182"));
        add(cards, wiseSpider("102187"));
        add(cards, theWorldsACanvas("102193"));
        add(cards, ActionShard9StubHelpers.zillahsTears("102206"));
        add(cards, zipLine("102209"));
    }

    /**
     * Builds {@code Umbrous Clutch} ({@code 102306}): Oblivion, +1 stealth {@code (D)} enter
     * combat with a minion; {@code [OBL]} also grants 1 optional maneuver during that combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder umbrousClutch(String id) {
        BiPredicate<Game, View> existsTarget = (game, subject) -> subject != null
                && game.views().anyMatch(v -> isMinion().test(game, v)
                && isReady().test(game, v)
                && !v.isAnyContested()
                && !subject.controllerId().equals(v.controllerId()));
        return CardBuilder.create(id)
                .name("Umbrous Clutch")
                .type(CardTypes.ACTION)
                .disciplines("obl")
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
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
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isReady(), (g, v) -> !v.isAnyContested())))
                        .assignable(vampireWith("obl"))
                        .usable(allOf(isReadyAndUnlocked(), existsTarget))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                        id + ":maneuver")))
                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                allOf(isReady(), (g, v) -> !v.isAnyContested())))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(allOf(isReadyAndUnlocked(), existsTarget))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static List<View> contractsOnControlledMinions(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && v.attachedToId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .map(h -> h.isInPlay()
                                && !h.isAnyContested()
                                && controllerId.equals(h.controllerId())
                                && isReady().test(game, h)
                                && isMinion().test(game, h))
                        .orElse(false)
                        && v.optionalCard().map(c -> c.hasSubtype("Contract")).orElse(false))
                .toList();
    }

    /**
     * Builds {@code The World's a Canvas} ({@code 102193}): cost 2, Anarch; {@code [dom]} D burn
     * floor(blood/2) on an uncontrolled crypt card of prey; {@code [obf]} +1 stealth D burn a
     * location; {@code [vic]} D burn 4 blood from a ready titled non-Anarch vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theWorldsACanvas(String id) {
        BiPredicate<View, View> preyUncontrolledCrypt = (actor, v) -> v != null
                && actor != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && ActionCardHelpers.isControlledByPrey(actor, v)
                && v.optionalCard().map(Card::isCrypt).orElse(false);
        BiPredicate<Game, View> titledNonAnarch = (game, v) -> isVampire().test(game, v)
                && isReady().test(game, v)
                && !v.isAnyContested()
                && isTitled().test(game, v)
                && !hasSect(Sect.ANARCH).test(game, v);
        return ActionCardHelpers.actionCard(id, "The World's a Canvas", "dom obf vic", 2)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.UNCONTROLLED
                                                && v.optionalCard().map(Card::isCrypt).orElse(false))
                                        .ifPresent(crypt -> {
                                            int burn = crypt.optionalInteger(Attributes.BLOOD, 0) / 2;
                                            if (burn > 0) {
                                                StandardGameActions.payBlood(crypt, burn);
                                                game.view().appendCurrentActionLogDetail(
                                                        "burned " + burn + " blood from uncontrolled crypt card");
                                            }
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a crypt card in your prey's uncontrolled region")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> preyUncontrolledCrypt.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(2), (game, subject) -> subject != null
                                && game.views().anyMatch(v -> preyUncontrolledCrypt.test(subject, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> isLocationPermanent().test(game, v))
                                        .ifPresent(loc -> ActionCardHelpers.burnTargetCard(game, action))))
                        .argument(ActionCardHelpers.inPlayCardArgument(isLocationPermanent())
                                .withDescription("Choose a location to burn"))
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(isLocationPermanent())))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> titledNonAnarch.test(game, t))
                                        .ifPresent(target -> {
                                            int burn = Math.min(4, target.optionalInteger(Attributes.BLOOD, 0));
                                            if (burn > 0) {
                                                StandardGameActions.payBlood(target, burn);
                                                game.view().appendCurrentActionLogDetail(
                                                        "burned " + burn + " blood from "
                                                                + target.optionalCard().map(Card::name)
                                                                .orElse("vampire"));
                                            }
                                        })))
                        .argument(ActionCardHelpers.inPlayMinionArgument(titledNonAnarch)
                                .withDescription("Choose a ready titled non-Anarch vampire to burn 4 blood from"))
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(titledNonAnarch)))
                        .usable(StandardGameActions.handProviderUsable()));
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
                        .assignable(vampireOfClan(Clan.NOSFERATU_ANTITRIBU))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()));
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
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> contractsOnControlledMinions(game, action.actingPlayerId())
                                                .stream().anyMatch(m -> m.id().equals(c.id())))
                                        .ifPresent(c -> {
                                            String name = c.optionalCard().map(Card::name).orElse("contract");
                                            StandardGameActions.burnPermanentToAshHeap(game, c);
                                            game.view().appendCurrentActionLogDetail(
                                                    "burned contract " + name);
                                        })))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !contractsOnControlledMinions(game, s.controllerId()).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a contract on a minion you control to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> contractsOnControlledMinions(av.game(), av.controllerId()).stream()
                                        .map(View::id).toList())
                                .build()));
    }

    /**
     * Builds {@code Wave of Insanity} ({@code 102160}): +1 stealth; {@code [dem]} D lock an ally;
     * {@code [DEM]} lock all allies (directed at all Methuselahs controlling an ally per
     * {@code [LSJ 20080809-1] [RTR 20081119]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder waveOfInsanity(String id) {
        BiPredicate<Game, View> readyAlly = allOf(isAlly(), isReady(), (g, v) -> !v.isAnyContested());
        return ActionCardHelpers.actionCard(id, "Wave of Insanity", "dem", null, 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(a -> readyAlly.test(game, a))
                                        .ifPresent(a -> a.set(Attributes.LOCKED, true))))
                        .argument(LibraryCardSupport.inPlayMinionArgument(readyAlly)
                                .withDescription("Choose a ready ally to lock"))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyAlly)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> {
                                    if (game == null || action == null) {
                                        return true;
                                    }
                                    // [LSJ 20080809-1] [RTR 20081119]: Directed at all Methuselahs controlling an ally.
                                    Set<String> controllers = new LinkedHashSet<>();
                                    game.views()
                                            .filter(v -> readyAlly.test(game, v))
                                            .forEach(a -> a.optionalId(Attributes.CONTROLLER)
                                                    .ifPresent(cid -> controllers.add(cid.toString())));
                                    if (!controllers.isEmpty()) {
                                        action.set(Attributes.TARGET_PLAYERS, String.join(",", controllers));
                                        return true;
                                    }
                                    return false;
                                })
                                .resolveAction((game, action) -> game.views()
                                        .filter(v -> readyAlly.test(game, v))
                                        .toList()
                                        .forEach(a -> a.set(Attributes.LOCKED, true))))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Well-Marked} ({@code 102172}): 1 blood, +1 stealth, requires Laibon, max 1 per
     * minion; attach to acting Laibon (if capacity &ge; 5, unlock); once each combat prevent 1
     * non-aggravated strike damage from the opponent's strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wellMarked(String id) {
        return ActionCardHelpers.actionCard(id, "Well-Marked", null, null, 1, false, false)
                .sect(Sect.LAIBON)
                .maxOnePerMinion()
                .combatEffect(CombatEffectDefinition.builder(id + ":prevent")
                        .preventionSpec(DamagePreventionSpec.builder("prevent1")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL)
                                .allowedSources(DamageSourceKind.MINION)
                                .packetMatcher((game, combat, packet) -> {
                                    if (combat == null || packet == null
                                            || packet.sourceEntityId() == null
                                            || packet.targetMinionId() == null) {
                                        return false;
                                    }
                                    UUID opponentId = packet.targetMinionId().equals(combat.actingMinionId())
                                            ? combat.defendingMinionId()
                                            : combat.actingMinionId();
                                    return packet.sourceKind() == DamageSourceKind.MINION
                                            && packet.sourceEntityId().equals(opponentId);
                                })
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
                                    View card = action.sourceCard().orElse(null);
                                    if (card != null && card.isInPlay()
                                            && actor.id().equals(card.attachedToId().orElse(null))
                                            && ActionCardHelpers.capacityOf(actor) >= 5) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static GameActionDefinitionBuilder whispersAction(int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .allowsAshHeapTarget()
                        .resolveAction(LibraryCardSupport::retrieveAshHeapLibraryCard))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a library card in your ash heap to move to your hand")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> LibraryCardSupport.ashHeapLibraryCardIds(av.game(), av.controllerId()))
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1),
                        (game, subject) -> !LibraryCardSupport.ashHeapLibraryCardIds(game, subject.controllerId())
                                .isEmpty()))
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Whispers from the Dead} ({@code 102175}): 1 blood; {@code [nec]} move a library
     * card from your ash heap to your hand (discard down afterward); {@code [NEC]} as above with
     * {@code +1} stealth.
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
                .maxOnePerMinion()
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    View actor = action.actingMinion();
                                    View card = action.sourceCard().orElse(null);
                                    if (card != null && card.isInPlay()
                                            && actor.id().equals(card.attachedToId().orElse(null))) {
                                        actor.set(Attributes.UNLOCK_AT_END_OF_TURN, true);
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.AKUNANSE))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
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
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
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
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned Zip Line for +1 stealth");
                        })));
    }
}
