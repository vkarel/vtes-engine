package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasAttachedCardId;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Action library card registrations (37 cards, alphabetical: {@code Rampage} through
 * {@code Rutor's Hand}).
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
        add(cards, rapidHealing("101543"));
        add(cards, ActionShard7StubHelpersRaToRe.rastacourere("101546"));
        add(cards, ActionShard7StubHelpersRaToRe.rave("101549"));
        add(cards, ActionShard7StubHelpersRaToRe.rawRecruit("101554"));
        add(cards, rayzeelsSong("101555"));
        add(cards, ActionShard7StubHelpersRaToRe.reality("101560"));
        add(cards, recruitingParty("101568"));
        add(cards, recruitmentExercise("101570"));
        add(cards, ActionShard7StubHelpersRaToRe.recureOfTheHomeland("101571"));
        add(cards, redList("101574"));
        add(cards, ActionShard7StubHelpersRaToRe.redistribution("101579"));
        add(cards, ActionShard7StubHelpersRaToRe.reformation("101582"));
        add(cards, ActionShard7StubHelpersRaToRe.regeneration("101585"));
        add(cards, ActionShard7StubHelpersRaToRe.reindoctrination("101589"));
        add(cards, releaseOfTheShackledSoul("101593"));
        add(cards, ActionShard7StubHelpersRaToRe.renewedVigor("101603"));
        add(cards, ActionShard7StubHelpersRaToRe.repairTheUndeadFlesh("101604"));
        add(cards, ActionShard7StubHelpersResToRu.resilientMind("101609"));
        add(cards, restoration("101613"));
        add(cards, ActionShard7StubHelpersResToRu.restructure("101615"));
        add(cards, ActionShard7StubHelpersResToRu.resumeTheCoil("101616"));
        add(cards, ActionShard7StubHelpersResToRu.resurrection("101617"));
        add(cards, ActionShard7StubHelpersResToRu.retainTheQuickBlood("101618"));
        add(cards, ActionShard7StubHelpersResToRu.theReturnToInnocence("101620"));
        add(cards, reunionKamut("101621"));
        add(cards, ActionShard7StubHelpersResToRu.revelationOfEcstasy("101624"));
        add(cards, revelationOfTheSire("101625"));
        add(cards, ActionShard7StubHelpersResToRu.revelations("101627"));
        add(cards, rewilding("101632"));
        add(cards, ActionShard7StubHelpersResToRu.riddlePhantastique("101634"));
        add(cards, ActionShard7StubHelpersResToRu.riseOfTheFallen("101638"));
        add(cards, ritualChallenge("101641"));
        add(cards, rootOfVitality("101652"));
        add(cards, ActionShard7StubHelpersResToRu.rubicon("101657"));
    }

    /**
     * Registers part 2 of ActionCardsR (2 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, rumble("101661"));
        add(cards, rutorsHand("101664"));
    }

    /**
     * Builds {@code Rampage} ({@code 101539}): {@code [pot]} dynamic-directed location-burn
     * action (undirected &amp; +1 stealth if you control the location per {@code [LSJ 20090324]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rampage(String id) {
        BiPredicate<View, View> targetLocation = (actor, loc) -> loc != null
                && isLocationPermanent().test(actor.game(), loc)
                && (actor.controllerId().equals(loc.controllerId())
                        || slaveMayTakeDirectedAction().test(actor.game(), actor));
        return ActionCardHelpers.actionCard(id, "Rampage", "pot", null, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .burnsLocation()
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_CARD))
                                .baseStealth((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(loc -> action.actingPlayerId().equals(loc.controllerId()))
                                        .isPresent() ? 1 : 0)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(loc -> isLocationPermanent().test(game, loc))
                                        .ifPresent(loc -> {
                                            StandardGameActions.burnPermanentToAshHeap(game, loc);
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an in-play location to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY, Region.READY)
                                .candidates(av -> av.subject()
                                        .map(actor -> av.game().views()
                                                .filter(v -> targetLocation.test(actor, v))
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReadyAndUnlocked(),
                                ActionCardHelpers.existsActorScopedView(targetLocation)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Rapid Healing} ({@code 101543}): {@code +1} stealth torpor self-rescue
     * ({@code [LSJ 19980126]}, {@code [ANK 20181017]}, {@code [ANK 20220218]}); {@code [for]}
     * leave torpor; {@code [FOR]} also gain 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rapidHealing(String id) {
        return CardBuilder.create(id)
                .name("Rapid Healing")
                .type(CardTypes.ACTION)
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .rescue()
                                .baseStealth(1)
                                .directed(false)
                                .requiredActorRegion(Region.TORPOR)
                                .skipsCombatOnBlock(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                                        StandardGameActions.moveRescuedVampireToReady(game, actor);
                                    }
                                }))
                        .assignable(vampireWith("for"))
                        .usable(allOf(isInTorpor(), isUnlocked()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .rescue()
                                .baseStealth(1)
                                .directed(false)
                                .requiredActorRegion(Region.TORPOR)
                                .skipsCombatOnBlock(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                                        StandardGameActions.moveRescuedVampireToReady(game, actor);
                                        StandardGameActions.gainBloodCapped(actor, 1);
                                    }
                                }))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isInTorpor(), isUnlocked()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Rayzeel's Song} ({@code 101555}): {@code [ani]} burn 1 unreduced blood
     * ({@code [ANK 20210226]}) to unlock an ally; {@code [val]} Ⓓ bleed +1 bleed; {@code [VAL]}
     * +1 stealth add 1 life to damaged ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rayzeelsSong(String id) {
        BiPredicate<Game, View> lockedAlly = (game, v) -> v != null
                && v.isInPlay() && !v.isAnyContested()
                && isAlly().test(game, v) && isReady().test(game, v) && isLocked().test(game, v);
        BiPredicate<Game, View> damagedAlly = ActionCardHelpers::isDamagedAlly;
        return ActionCardHelpers.actionCard(id, "Rayzeel's Song", "val ani", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    if (actor.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    action.targetMinion()
                                            .filter(ally -> lockedAlly.test(game, ally))
                                            .ifPresent(ally -> {
                                                StandardGameActions.payBlood(actor, 1);
                                                ally.set(Attributes.LOCKED, false);
                                            });
                                }))
                        .argument(ActionCardHelpers.inPlayMinionArgument(lockedAlly)
                                .withDescription("Choose a locked ally to unlock"))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (g, s) -> s != null && s.optionalInteger(Attributes.BLOOD, 0) >= 1,
                                existsViewMatching(lockedAlly)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("val"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(ally -> ActionCardHelpers.healAllyLife(ally, 1))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(damagedAlly)
                                .withDescription("Choose a damaged ally to add 1 life"))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(damagedAlly)))
                        .usable(StandardGameActions.handProviderUsable()));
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
                                .resolveAction((game, action) -> action.actingPlayer()
                                        .uncontrolled().stream()
                                        .filter(c -> c.optionalCard()
                                                .map(card -> "Ventrue antitribu".equalsIgnoreCase(card.get(Card.CLAN)))
                                                .orElse(false))
                                        .forEach(c -> StandardGameActions.gainBlood(c, 1))))
                        .assignable(vampireOfClan(Clan.VENTRUE_ANTITRIBU))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Recruitment Exercise} ({@code 101570}): +1 stealth, requires Black Hand
     * vampire; draws 1 card from crypt (playable even with empty crypt per {@code [LSJ 20060620]})
     * via {@code drawCryptCard()}, reveals it, and adds 1 blood if it is a Black Hand vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder recruitmentExercise(String id) {
        return CardBuilder.create(id)
                .name("Recruitment Exercise")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    ctrl.drawCryptCard().ifPresent(drawn -> {
                                        String revealedName = drawn.optionalCard().map(Card::name).orElse("crypt card");
                                        boolean isBhVamp = isVampire().test(game, drawn)
                                                && isBlackHand().test(game, drawn);
                                        if (isBhVamp) {
                                            StandardGameActions.gainBlood(drawn, 1);
                                        }
                                        game.view().appendCurrentActionLogDetail(
                                                "Revealed " + revealedName + (isBhVamp ? " (+1 blood)" : ""));
                                        ctrl.reconcile();
                                    });
                                    game.reconcile();
                                }))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Red List} ({@code 101574}): ready titled non-Red List vampire; dynamic-directed
     * action marking a ready ally or ready younger vampire as Red List (chosen target cannot block
     * this action, wired in {@code ActionView.isBlockingForbiddenDirect}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder redList(String id) {
        return ActionCardHelpers.actionCard(id, "Red List", null, null, 0, 0, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .requiresTitled(true)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(t -> t.isInPlay() && !t.isAnyContested()
                                                    && isReady().test(game, t)
                                                    && (isAlly().test(game, t)
                                                            || (isVampire().test(game, t)
                                                                    && ActionCardHelpers.capacityOf_Wave20(t)
                                                                            < ActionCardHelpers.capacityOf_Wave20(actor))))
                                            .ifPresent(target -> {
                                                target.set(Attributes.RED_LIST_REMOVED_OVERRIDE, (String) null);
                                                target.set(Card.RED_LIST, Boolean.TRUE.toString());
                                                target.syncProvidedGameActions();
                                                game.reconcile();
                                            });
                                }))
                        .assignable(allOf(isVampire(), isTitled(), not(isRedList())))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, s) -> !ActionCardHelpers.allyOrYoungerReadyMinions(game, s).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready ally or younger vampire to mark Red List")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> ActionCardHelpers.allyOrYoungerReadyMinions(av.game(), s).stream()
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Release of the Shackled Soul} ({@code 101593}): cost 1; {@code [nec]} Ⓓ burn
     * an ally or retainer controlled by your prey; {@code [NEC]} as above with +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder releaseOfTheShackledSoul(String id) {
        BiPredicate<View, View> preyAllyOrRetainer = (actor, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ActionCardHelpers.isControlledByPrey(actor, v)
                && (isAlly().test(actor.game(), v) || ActionCardHelpers.isRetainer(v));
        return ActionCardHelpers.actionCard(id, "Release of the Shackled Soul", "nec", 1)
                .gameAction(releaseMode(0, vampireWith("nec"), preyAllyOrRetainer))
                .gameAction(releaseMode(1, vampireWithSuperior("nec"), preyAllyOrRetainer));
    }

    private static GameActionDefinitionBuilder releaseMode(
            int stealth, BiPredicate<Game, View> assignable, BiPredicate<View, View> preyAllyOrRetainer) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(t -> preyAllyOrRetainer.test(actor, t))
                                    .ifPresent(t -> {
                                        StandardGameActions.burnPermanentToAshHeap(game, t);
                                        game.reconcile();
                                    });
                        }))
                .argument(ActionCardHelpers.actorScopedCardArgument(preyAllyOrRetainer)
                        .withDescription("Choose an ally or retainer controlled by your prey to burn"))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView(preyAllyOrRetainer)))
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Restoration} ({@code 101613}): {@code +1} stealth; {@code [for]} gain 2 blood;
     * {@code [FOR]} gain 3 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder restoration(String id) {
        return CardBuilder.create(id)
                .name("Restoration")
                .type(CardTypes.ACTION)
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.gainBloodCapped(
                                        action.actingMinion(), 2)))
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.gainBloodCapped(
                                        action.actingMinion(), 3)))
                        .assignable(vampireWithSuperior("for"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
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
                .gameAction(ActionCardHelpers.addBloodToUncontrolledAction(
                        2, allOf(isVampire(), isBlackHand()), uncBlackHand));
    }

    /**
     * Builds {@code Revelation of the Sire} ({@code 101625}): 1 blood, non-sterile non-Caitiff
     * vampire; dynamic-directed attach to a younger Caitiff granting acting vampire's evaluated
     * clan via passive {@code AttributeEffect} (ordered with {@code clanOverrideSeq}) and
     * {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder revelationOfTheSire(String id) {
        return ActionCardHelpers.actionCard(id, "Revelation of the Sire", null, null, 1, 0, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.CAPACITY, 1, "Revelation of the Sire (+1 capacity)"))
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
                                                || "100353".equals(a.optionalString(Attributes.CARD_ID).orElse(null))
                                                || "100527".equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                        && a.optionalString(Attributes.CLAN).isPresent())
                                .max(Comparator.comparingInt(a -> a.optionalInteger("clanOverrideSeq", 0)))
                                .orElse(null);
                        if (winning == null || !provider.id().equals(winning.id())) {
                            return current;
                        }
                        return winning.optionalString(Attributes.CLAN)
                                .map(c -> current.alter(c, "Revelation of the Sire (" + c + ")"))
                                .orElse(current);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    String snapClan = evaluatedClan(actor).map(Clan::displayName).orElse("");
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(t -> isYoungerCaitiff(game, actor, t))
                                            .ifPresent(target -> {
                                                int seq = game.view().optionalInteger("clanOverrideCounter", 0) + 1;
                                                game.view().set("clanOverrideCounter", seq);
                                                ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                        game, action, target, action.actingPlayerId(), card -> {
                                                            if (!snapClan.isBlank()) {
                                                                card.set(Attributes.CLAN, snapClan);
                                                            }
                                                            card.set("clanOverrideSeq", seq);
                                                        });
                                                game.checkTitleContest(target);
                                                game.reconcile();
                                            });
                                }))
                        .assignable(allOf(isVampire(), isNonSterile(), hasNotClan(Clan.CAITIFF)))
                        .usable(allOf(readyWithBlood(1), (game, s) -> !youngerCaitiff(game, s).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a younger ready Caitiff to receive Revelation of the Sire")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(s -> youngerCaitiff(av.game(), s).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Rewilding} ({@code 101632}): Gangrel dynamic-directed location-burn action
     * (including own locations per {@code [LSJ 20090324]}); burns the location and 2 pool from its
     * controller.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rewilding(String id) {
        return CardBuilder.create(id)
                .name("Rewilding")
                .type(CardTypes.ACTION)
                .clan("Gangrel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .burnsLocation()
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_CARD))
                                .resolveAction(StandardGameActions::resolveRewildingAction))
                        .argument(MinionActionResolvers.burnAnyLocationTargetArgument())
                        .assignable(vampireOfClan(Clan.GANGREL))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isLocationPermanent())))
                        .usable(StandardGameActions.handProviderUsable()));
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
                .maxOnePerMinion()
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(vampireOfClan(Clan.GANGREL))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Root of Vitality} ({@code 101652}): +1 stealth; {@code [vic]} dynamic-directed
     * rescue a vampire from torpor; {@code [VIC]} dynamic-directed add 1 life to a damaged ally.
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
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(ally -> ActionCardHelpers.healAllyLife(ally, 1))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(damagedAlly)
                                .withDescription("Choose a damaged ally to add 1 life"))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(damagedAlly)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Rumble} ({@code 101661}): Sabbat vampire; Ⓓ enter combat with a ready minion
     * controlled by another Methuselah (+1 combat hand size synced via
     * {@code addCombatHandSizeBonus} / {@code syncCombatHandSizes}; end-of-action 1-pool burn if
     * acting vampire is not ready wired in {@code GameEventHandler} for both blocked and unblocked
     * outcomes).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rumble(String id) {
        BiPredicate<View, View> otherMinion = (actor, v) -> v != null
                && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId());
        return CardBuilder.create(id)
                .name("Rumble")
                .type(CardTypes.ACTION)
                .sect(Sect.SABBAT)
                .combatEffect(CombatEffectDefinition.builder(id + ":combat")
                        .duration(CombatEffectDuration.COMBAT)
                        .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                            combat.addCombatHandSizeBonus(s.controllerId(), 1);
                            combat.set("combatHadHandSizeEffect", true);
                            GameEventHandler.syncCombatHandSizes(game);
                        })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":combat"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(otherMinion)
                                .withDescription("Choose a ready minion controlled by another Methuselah to enter combat with"))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(),
                                ActionCardHelpers.existsActorScopedView_Wave16(otherMinion)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Rutor's Hand} ({@code 101664}): 1 blood, {@code +1} stealth, max 1 per
     * vampire; attaches locked to acting vampire dealing 1 aggravated damage (at {@code [THA]},
     * may burn 3 blood to be immune); once unlocked, lock to unlock vampire during minion phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rutorsHand(String id) {
        return CardBuilder.create(id)
                .name("Rutor's Hand")
                .type(CardTypes.ACTION)
                .disciplines("tha")
                .bloodCost(1)
                .maxOnePerMinion()
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Rutor's Hand [tha]")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveRutorsHand(
                                        game, action, false)))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(readyWithBlood(1), (game, subject) -> !hasAttachedCardId(subject, id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Rutor's Hand [THA]")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveRutorsHand(
                                        game, action, true)))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(readyWithBlood(1), (game, subject) -> !hasAttachedCardId(subject, id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Rutor's Hand: Lock to Unlock Vampire")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && Objects.equals(subject.id(), provider.attachedToId().orElse(null))
                                && Objects.equals(provider.controllerId(), subject.controllerId())
                                && isReady().test(game, subject)
                                && isLocked().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject)
                                && game.view().currentWindow() == GameWindow.MINION_PHASE_ACTION
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && subject.controllerId().equals(game.view().activePlayerId()))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                            av.subject().ifPresent(s -> s.set(Attributes.LOCKED, false));
                            game.reconcile();
                        }));
    }

    private static boolean isYoungerCaitiff(Game game, View actor, View target) {
        if (game == null || actor == null || target == null) {
            return false;
        }
        return target.isInPlay() && !target.isAnyContested()
                && isReady().test(game, target)
                && isVampire().test(game, target)
                && hasClan(Clan.CAITIFF).test(game, target)
                && CardRequirements.effectiveCapacityForCardController(game, target, actor.controllerId())
                        < CardRequirements.effectiveCapacityForCardController(game, actor, actor.controllerId());
    }

    private static List<View> youngerCaitiff(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isYoungerCaitiff(game, subject, v))
                .toList();
    }
}
