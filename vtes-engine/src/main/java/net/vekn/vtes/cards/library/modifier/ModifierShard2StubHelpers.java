package net.vekn.vtes.cards.library.modifier;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ActionEffectConsumer;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.CombatContinuationActions;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Builders and helpers for the 25 Modifier library cards in Shard 2 (H–R)
 * implemented during Pass 2C, extracted from {@link ModifierCardsHtoR} to keep
 * every shard file well below the repository size limit.
 */
final class ModifierShard2StubHelpers {

    private static final String AYE_CARD_ID = "100120";
    private static final String FORCE_OF_WILL_CARD_ID = "100759";

    private ModifierShard2StubHelpers() {
    }

    /**
     * Builds {@code Hay Ride} ({@code 100899}): 1 blood; post-action; {@code [san]} choose a
     * Blood Brother of the same circle to play this action's action card from ash heap as next
     * action; {@code [SAN]} costs 1 fewer blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder hayRide(String id) {
        BiPredicate<Game, View> hasEligibleActionAndBrother = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null || findHayRideActionCard(action, subject.controllerId()) == null) {
                return false;
            }
            return !eligibleSameCircleBloodBrothers(game, subject).isEmpty();
        };

        EntityChoiceArgument chooseBrother = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ready Blood Brother of the same circle you control")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(1, 1)
                .candidates(av -> av.subject()
                        .map(s -> eligibleSameCircleBloodBrothers(av.game(), s))
                        .orElse(List.of()))
                .build();

        ActionEffectConsumer applyHayRide = (game, action, eff) -> {
            UUID chosenId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
            View actionCard = findHayRideActionCard(action, action.actingPlayerId());
            if (chosenId == null || actionCard == null || !game.hasView(chosenId)) {
                return;
            }
            PlayerView ctrl = action.actingPlayer();
            if (ctrl != null) {
                ctrl.set(Attributes.HAY_RIDE_CHOSEN_BB, chosenId);
                ctrl.set(Attributes.HAY_RIDE_ACTION_CARD, actionCard.id());
            }
        };

        return ModifierCardHelpers.modifierCard(id, "Hay Ride", "san", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach(applyHayRide))
                        .argument(chooseBrother)
                        .assignable(vampireWith("san"))
                        .usable(allOf(isReady(), canPayBlood(1), hasEligibleActionAndBrother)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach(applyHayRide))
                        .argument(chooseBrother)
                        .bloodCostDelta(-1)
                        .assignable(vampireWithSuperior("san"))
                        .usable(allOf(isReady(), canPayBlood(0), hasEligibleActionAndBrother)));
    }

    /**
     * Builds {@code Hidden Lurker} ({@code 100916}): non-acting ready unlocked vampire after
     * combat between controlled acting minion and blocking minion; {@code [obf]} lock this
     * vampire and enter combat with blocking minion (cannot strike round 1); {@code [OBF]} as
     * above with an optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder hiddenLurker(String id) {
        String noStrikeId = id + ":no_strike";
        String pressId = id + ":press";

        BiPredicate<Game, View> canLurk = (game, subject) -> {
            if (game == null || subject == null || CombatContinuationActions.hasQueuedCombat(game)) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null
                    || action.state() != ActionState.POST_BLOCK
                    || !action.actingPlayerId().equals(subject.controllerId())
                    || subject.id().equals(action.actingMinionId())) {
                return false;
            }
            View blocker = action.blockingMinion().orElse(null);
            return blocker != null
                    && blocker.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                    && !blocker.isAnyContested()
                    && blocker.optionalString(Attributes.TORPOR_INTERRUPTED_STEP).isEmpty();
        };

        return ModifierCardHelpers.modifierCard(id, "Hidden Lurker", "obf", 0)
                .combatEffect(CombatEffectDefinition.builder(noStrikeId)
                        .duration(CombatEffectDuration.ROUND)
                        .forbidsStrike((game, combat, eff, striker, candidate) ->
                                Optional.of(striker.id()).equals(eff.subjectId())
                                        ? Optional.of("Hidden Lurker prevents striking in the first round")
                                        : Optional.empty())
                        .build())
                .combatEffect(CombatEffectDefinition.builder(pressId)
                        .duration(CombatEffectDuration.COMBAT)
                        .pressGrant(PressGrant.builder(pressId)
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .usableAfterBlocking()
                                .onAttach((game, action, eff) -> applyHiddenLurker(
                                        game, action, eff, noStrikeId, pressId, false)))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReadyAndUnlocked(), canLurk)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .usableAfterBlocking()
                                .onAttach((game, action, eff) -> applyHiddenLurker(
                                        game, action, eff, noStrikeId, pressId, true)))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReadyAndUnlocked(), canLurk)));
    }

    /**
     * Builds {@code High Aye} ({@code 100924}): burn option; requires a Laibon with 3+ Aye;
     * +1 stealth (+2 if undirected); on success, optionally discard up to 2 cards and draw.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder highAye(String id) {
        String discardPromptId = id + ":discard";
        BiPredicate<Game, View> hasThreeAye = (game, subject) -> countAttachedAye(subject) >= 3;

        GameActionDefinition discardPrompt = GameActionDefinitionBuilder.create(discardPromptId)
                .name("High Aye: Discard Up to Two Cards")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose up to two cards from your hand to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND)
                        .selections(0, 2)
                        .candidates(av -> {
                            PlayerView ctrl = av.game().view().player(av.controllerId());
                            if (ctrl == null || ctrl.isOusted()) {
                                return List.of();
                            }
                            return ctrl.hand().stream().map(View::id).toList();
                        })
                        .build())
                .evaluate((game, av) -> {
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl == null || ctrl.isOusted()) {
                        return;
                    }
                    String raw = av.optionalString(Attributes.TARGET_CARD).orElse("");
                    if (raw.isBlank()) {
                        return;
                    }
                    int discarded = 0;
                    for (String token : raw.split(",")) {
                        UUID cardId = parseUuid(token);
                        if (cardId == null || !game.hasView(cardId) || discarded >= 2) {
                            continue;
                        }
                        CardView card = game.getView(cardId, CardView.class);
                        if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                && ctrl.id().equals(card.ownerId())) {
                            card.set(Attributes.INDEX, ctrl.ashHeap().size());
                            card.moveTo(Region.ASH_HEAP);
                            discarded++;
                        }
                    }
                    if (discarded > 0) {
                        ctrl.reconcile();
                        game.queue().push(Events.drawToHandsize(ctrl.id()));
                    }
                })
                .build();

        return ModifierCardHelpers.modifierCard(id, "High Aye", null, 0)
                .burnOption()
                .providedGameAction(discardPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from High Aye")
                                .conditionalDelta(
                                        Attributes.STEALTH,
                                        1,
                                        "+1 extra stealth from High Aye (undirected action)",
                                        (game, action, eff) -> !action.isDirected())
                                .onSuccess((game, action, eff) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl != null && !ctrl.isOusted() && !ctrl.hand().isEmpty()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, discardPromptId, ctrl.id(), ctrl.id(), action.id());
                                    }
                                }))
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), hasThreeAye))
                        .usable(allOf(isReady(), canGainStealth())));
    }

    /**
     * Builds {@code I am Legion} ({@code 100947}): 1 blood; {@code [dai]} +1 stealth;
     * {@code [dai][obf]} cancel an Auspex reaction as played (cost still paid);
     * {@code [DAI][OBF]} as above and/or gain 1 pool on successful action resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder iAmLegion(String id) {
        ActionEffectDefinition supPoolEff = ActionEffectDefinition.modifier()
                .id(id + ":sup_pool_eff")
                .onSuccess((game, action, eff) -> {
                    PlayerView ctrl = action.actingPlayer();
                    if (ctrl != null && !ctrl.isOusted()) {
                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                    }
                })
                .build();

        BiPredicate<Game, View> cancelAusReaction = (game, subject) -> isCancelWindowAusReaction(game);

        return ModifierCardHelpers.modifierCard(id, "I am Legion", "dai obf", 1)
                .actionEffectDefinition(supPoolEff)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from I am Legion"))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier()
                        .cancelWindow()
                        .assignable(vampireWithAll("dai", "obf"))
                        .usable(allOf(isReady(), isActingMinion(), canPayBlood(1), cancelAusReaction))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> cancelParentWithCostPaid(av)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_cancel")
                        .name("I am Legion [DAI][OBF] (Cancel Auspex Reaction & Gain 1 Pool)")
                        .modifier()
                        .cancelWindow()
                        .assignable(vampireWithAllSuperior("dai", "obf"))
                        .usable(allOf(isReady(), isActingMinion(), canPayBlood(1), cancelAusReaction))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            cancelParentWithCostPaid(av);
                            game.view().currentAction().ifPresent(ongoing ->
                                    ActionEffectView.createFrom(game, ongoing, av, supPoolEff));
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_pool")
                        .name("I am Legion [DAI][OBF] (Gain 1 Pool on Success)")
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    if (ctrl != null && !ctrl.isOusted()) {
                                        ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                    }
                                }))
                        .assignable(vampireWithAllSuperior("dai", "obf"))
                        .usable(allOf(isReady(), canPayBlood(1))));
    }

    /**
     * Builds {@code Igoli's Loyalty} ({@code 100950}): Ishtarri, 1 blood; playable during a
     * referendum before votes/ballots are cast; cycles clockwise from prey offering rising pool
     * to force all ready vampires of an accepting titled-vampire controller to vote FOR; on
     * tally, each vampire casting votes or ballots AGAINST burns 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder igolisLoyalty(String id) {
        String bidPromptId = id + ":bid";

        GameActionDefinition bidPrompt = GameActionDefinitionBuilder.create(bidPromptId)
                .name("Igoli's Loyalty: Accept Pool Offer or Decline")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to accept the pool offer and vote in favor or decline")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("ACCEPT", "Accept pool offer and vote IN FAVOR"),
                                new ArgumentPromptSpec.OptionItem("DECLINE", "Decline offer")))
                        .build())
                .evaluate((game, av) -> {
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (ref == null) {
                        return;
                    }
                    UUID bidderId = av.controllerId();
                    UUID ishtarriId = av.optionalId("igoliIshtarri").orElse(null);
                    int poolOffer = av.optionalInteger("igoliPoolOffer", 1);
                    String choice = av.optionalString(Attributes.OPTION).orElse("DECLINE");
                    if ("ACCEPT".equals(choice)) {
                        PlayerView bidder = game.view().player(bidderId);
                        if (bidder != null && !bidder.isOusted()) {
                            bidder.set(Attributes.POOL, bidder.pool() + poolOffer);
                            game.views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isAnyContested())
                                    .filter(v -> bidderId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> isVampire().test(game, v))
                                    .forEach(v -> ref.setForcedVoteSideAndRewriteExisting(v.id(), VoteSide.FOR));
                        }
                        return;
                    }
                    if (ishtarriId == null || !game.hasView(ishtarriId)) {
                        return;
                    }
                    View ishtarri = game.getView(ishtarriId);
                    if (ishtarri.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(ishtarri, 1);
                    UUID nextPlayer = nextClockwiseTitledController(game, bidderId);
                    if (nextPlayer == null) {
                        return;
                    }
                    UUID actionId = av.optionalId(Attributes.ACTION).orElse(null);
                    StandardGameActions.openFollowUpPrompt(
                            game, bidPromptId, nextPlayer, nextPlayer, actionId, Map.of(
                                    "igoliIshtarri", ishtarriId.toString(),
                                    "igoliPoolOffer", String.valueOf(poolOffer + 1)));
                })
                .build();

        return ModifierCardHelpers.modifierCard(id, "Igoli's Loyalty", null, 1)
                .clan("Ishtarri")
                .providedGameAction(bidPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> startIgoliBidding(
                                        game, action.id(), eff.subject().orElse(null), bidPromptId))
                                .onReferendumTally((game, ref, eff) -> burnAgainstVotersBlood(game, ref, 2)))
                        .assignable(vampireOfClan(Clan.ISHTARRI))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> inReferendumBeforeVotes(game)))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                startIgoliBidding(game, null, av.subject().orElse(null), bidPromptId);
                            }
                        }));
    }

    /**
     * Builds {@code Kindred Manipulation} ({@code 101051}): Ventrue antitribu, 1 blood;
     * usable during a non-auto-pass referendum; forces a younger vampire's votes and ballots
     * to a chosen side (rewriting any already cast).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder kindredManipulation(String id) {
        EntityChoiceArgument youngerVampArg = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a younger vampire whose votes and ballots you will change")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(1, 1)
                .candidates(av -> av.subject()
                        .map(s -> readyYoungerVampires(av.game(), s))
                        .orElse(List.of()))
                .build();

        OptionChoiceArgument sideArg = OptionChoiceArgument.builder(
                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                .description("Choose whether the target vampire casts votes and ballots FOR or AGAINST")
                .options(List.of(
                        new ArgumentPromptSpec.OptionItem("FOR", "For"),
                        new ArgumentPromptSpec.OptionItem("AGAINST", "Against")))
                .build();

        return ModifierCardHelpers.modifierCard(id, "Kindred Manipulation", null, 1)
                .clan("Ventrue antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> applyKindredManipulation(
                                        game,
                                        eff.optionalId(Attributes.TARGET_MINION).orElse(null),
                                        eff.optionalString(Attributes.OPTION).orElse(null))))
                        .argument(youngerVampArg)
                        .argument(sideArg)
                        .assignable(vampireOfClan(Clan.VENTRUE_ANTITRIBU))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> ModifierCardHelpers.inActiveNonAutoPassReferendum(game)
                                        && !readyYoungerVampires(game, subject).isEmpty()))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                applyKindredManipulation(
                                        game,
                                        av.optionalId(Attributes.TARGET_MINION).orElse(null),
                                        av.optionalString(Attributes.OPTION).orElse(null));
                            }
                        }));
    }

    /**
     * Builds {@code Lobotomy} ({@code 101116}): {@code [vic]}/{@code [VIC]}; usable during a
     * recruit ally action; on success attaches to the recruited ally (-1 bleed, untargetable by
     * {@code [dom]}/{@code [pre]} directed actions, cannot maneuver); {@code [vic]} locks the ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder lobotomy(String id) {
        BiPredicate<Game, View> isRecruitAlly = (game, subject) -> game != null
                && game.view().currentAction()
                .filter(a -> a.actionKind() == ActionKind.RECRUIT
                        || a.sourceCard().flatMap(View::optionalCard).map(Card::isAlly).orElse(false))
                .isPresent();

        return ModifierCardHelpers.modifierCard(id, "Lobotomy", "vic", 0)
                .attributeEffect(ModifierCardHelpers.deltaEffect(
                        Attributes.BLEED_AMOUNT, -1, "-1 bleed from Lobotomy"))
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CANNOT_MANEUVER_TO_LONG;
                    }

                    @Override
                    public Value<String> alter(Value<String> value) {
                        return value.alter("true", "Lobotomy (cannot maneuver)");
                    }
                })
                .untargetableByDirectedActionDisciplines("dom", "pre")
                .combatModifier(new CombatModifier() {
                    @Override
                    public boolean isManeuverToCloseForbidden(
                            Game game, CombatView combat, View source, View minion, View opponent) {
                        return source != null && minion != null
                                && source.attachedToId().map(minion.id()::equals).orElse(false);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> attachLobotomyToRecruitedAlly(
                                        game, action, eff, true)))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), isRecruitAlly)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onSuccess((game, action, eff) -> attachLobotomyToRecruitedAlly(
                                        game, action, eff, false)))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), isRecruitAlly)));
    }

    /**
     * Builds {@code Loose Cannon} ({@code 101122}): Anarch, 1 blood, as action is announced;
     * if blocked, before block resolution: {@code [dem]} lock a younger non-blocking vampire
     * controlled by blocker's controller; {@code [tha]} move 2 blood from a non-blocking vampire
     * controlled by blocker's controller to acting vampire; {@code [vic]} aggravated hand strikes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder looseCannon(String id) {
        String demPickId = id + ":dem_pick";
        String thaPickId = id + ":tha_pick";
        String aggId = id + ":agg";

        GameActionDefinition demPick = GameActionDefinitionBuilder.create(demPickId)
                .name("Loose Cannon [dem]: Lock Younger Non-Blocking Vampire")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a younger non-blocking vampire controlled by the blocking minion's controller to lock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(av -> looseCannonDemCandidates(
                                av.game(),
                                av.optionalId("lcBlockerCtrl").orElse(null),
                                av.optionalId("lcBlocker").orElse(null),
                                av.optionalInteger("lcActorCap", 0)))
                        .build())
                .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .ifPresent(v -> v.set(Attributes.LOCKED, true)))
                .build();

        GameActionDefinition thaPick = GameActionDefinitionBuilder.create(thaPickId)
                .name("Loose Cannon [tha]: Move 2 Blood to Acting Vampire")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a non-blocking vampire controlled by the blocking minion's controller to move 2 blood from")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(1, 1)
                        .candidates(av -> looseCannonThaCandidates(
                                av.game(),
                                av.optionalId("lcBlockerCtrl").orElse(null),
                                av.optionalId("lcBlocker").orElse(null)))
                        .build())
                .evaluate((game, av) -> {
                    UUID sourceId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    UUID actorId = av.optionalId("lcActor").orElse(null);
                    if (sourceId != null && actorId != null && game.hasView(sourceId) && game.hasView(actorId)) {
                        moveUpToBlood(game.getView(sourceId), game.getView(actorId), 2);
                    }
                })
                .build();

        return ModifierCardHelpers.modifierCard(id, "Loose Cannon", "dem tha vic", 1)
                .sect(Sect.ANARCH)
                .providedGameAction(demPick)
                .providedGameAction(thaPick)
                .combatEffect(CombatEffectDefinition.builder(aggId)
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .aggravatedHandDamage(true)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onBlockedBeforeCombat((game, action, eff) -> {
                                    View blocker = action.blockingMinion().orElse(null);
                                    View actor = action.actingMinion();
                                    if (blocker == null || actor == null) {
                                        return;
                                    }
                                    UUID blockerCtrl = blocker.controllerId();
                                    int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                    List<UUID> candidates = looseCannonDemCandidates(
                                            game, blockerCtrl, blocker.id(), actorCap);
                                    if (candidates.size() == 1) {
                                        game.getView(candidates.getFirst()).set(Attributes.LOCKED, true);
                                    } else if (candidates.size() > 1) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, demPickId, action.actingPlayerId(), action.actingPlayerId(),
                                                action.id(), Map.of(
                                                        "lcBlockerCtrl", blockerCtrl.toString(),
                                                        "lcBlocker", blocker.id().toString(),
                                                        "lcActorCap", String.valueOf(actorCap)));
                                    }
                                }))
                        .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onBlockedBeforeCombat((game, action, eff) -> {
                                    View blocker = action.blockingMinion().orElse(null);
                                    View actor = action.actingMinion();
                                    if (blocker == null || actor == null) {
                                        return;
                                    }
                                    UUID blockerCtrl = blocker.controllerId();
                                    List<UUID> candidates = looseCannonThaCandidates(
                                            game, blockerCtrl, blocker.id());
                                    if (candidates.size() == 1) {
                                        moveUpToBlood(game.getView(candidates.getFirst()), actor, 2);
                                    } else if (candidates.size() > 1) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game, thaPickId, action.actingPlayerId(), action.actingPlayerId(),
                                                action.id(), Map.of(
                                                        "lcBlockerCtrl", blockerCtrl.toString(),
                                                        "lcBlocker", blocker.id().toString(),
                                                        "lcActor", actor.id().toString()));
                                    }
                                }))
                        .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.onBlocked(
                                        CombatCarryoverSpec.Target.ACTING_MINION, aggId)))
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced())));
    }

    /**
     * Builds {@code Malleable Visage} ({@code 101159}): 1 blood; ready unlocked non-acting
     * vampire when blocked before block resolution; {@code [vic]} ally blocked, {@code [VIC]}
     * vampire blocked; unlocks acting minion, locks this vampire and blocker, and starts combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder malleableVisage(String id) {
        ActionEffectConsumer applyVisage = (game, action, eff) -> {
            View subject = eff.subject().orElse(null);
            View blocker = action.blockingMinion().orElse(null);
            if (subject == null || blocker == null) {
                return;
            }
            action.actingMinion().set(Attributes.LOCKED, false);
            subject.set(Attributes.LOCKED, true);
            blocker.set(Attributes.LOCKED, true);
            action.set(Attributes.SLAVE_INTERCEPTOR, subject.id());
            action.set(Attributes.POST_BLOCK_DONE, true);
            CombatView.createFromAction(game, action, subject.id(), blocker.id(), true);
        };

        return ModifierCardHelpers.modifierCard(id, "Malleable Visage", "vic", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onlyWhenBlocked()
                                .onAttach(applyVisage))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                canPayBlood(1),
                                hasBlockingMinion(),
                                malleableVisageUsable(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onlyWhenBlocked()
                                .onAttach(applyVisage))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                canPayBlood(1),
                                hasBlockingMinion(),
                                malleableVisageUsable(true))));
    }

    /**
     * Builds {@code Marked Path} ({@code 101169}): {@code [obf]}/{@code [OBF]}; usable after a
     * successful directed action; attaches to acting vampire and provides a burn-for-stealth
     * modifier (+1/+2 stealth) on future actions directed at the same non-controller Methuselah set.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder markedPath(String id) {
        String burnStealthId = id + ":burn_stealth";
        String burnStealthEffId = id + ":burn_stealth_eff";

        BiPredicate<Game, View> afterDirectedSuccess = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            return action != null
                    && action.outcome().orElse(null) == ActionOutcome.SUCCESSFUL
                    && action.isDirected()
                    && !nonControllerTargetSet(action, subject.controllerId()).isBlank();
        };

        ActionEffectDefinition burnStealthEff = ActionEffectDefinition.modifier()
                .id(burnStealthEffId)
                .conditionalDelta(Attributes.STEALTH, 1, "+1 stealth from Marked Path",
                        (game, action, eff) -> eff.optionalInteger("markedPathBonus", 1) == 1)
                .conditionalDelta(Attributes.STEALTH, 2, "+2 stealth from Marked Path",
                        (game, action, eff) -> eff.optionalInteger("markedPathBonus", 1) >= 2)
                .onAttach((game, action, eff) -> {
                    UUID cardId = eff.optionalId(Attributes.SOURCE_CARD).orElse(null);
                    if (cardId != null && game.hasView(cardId)) {
                        View card = game.getView(cardId);
                        int bonus = card.optionalInteger("markedPathBonus", 1);
                        eff.set("markedPathBonus", bonus);
                        game.queue().push(Events.burnPermanent(card.id(), Region.ASH_HEAP));
                    }
                })
                .build();

        GameActionDefinition burnStealthAction = GameActionDefinitionBuilder.create(burnStealthId)
                .name("Marked Path: Burn for Stealth")
                .modifier(burnStealthEff)
                .assignable(isVampire())
                .usable(allOf(isReady(), isActingMinion(), canGainStealth()))
                .usable((game, provider, subject) -> {
                    if (game == null || provider == null || subject == null
                            || !provider.isInPlay()
                            || provider.isAnyContested()
                            || !provider.attachedToId().map(subject.id()::equals).orElse(false)) {
                        return false;
                    }
                    String stored = provider.optionalString("markedPathTargets").orElse("");
                    if (stored.isBlank()) {
                        return false;
                    }
                    ActionView action = game.view().currentAction().orElse(null);
                    return action != null
                            && action.isDirected()
                            && stored.equals(nonControllerTargetSet(action, subject.controllerId()));
                })
                .build();

        return ModifierCardHelpers.modifierCard(id, "Marked Path", "obf", 0)
                .actionEffectDefinition(burnStealthEff)
                .providedGameAction(burnStealthAction)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> attachMarkedPath(game, action, eff, 1)))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), afterDirectedSuccess)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> attachMarkedPath(game, action, eff, 2)))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReady(), afterDirectedSuccess)));
    }

    /**
     * Builds {@code Mask of a Thousand Faces} ({@code 101179}): {@code [obf]} ready unlocked
     * non-acting vampire capable of taking the action (and compatible with all modifiers already
     * played by the acting minion) unlocks the acting minion, locks itself, and takes over the
     * action; {@code [OBF]} as above with +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder maskOfAThousandFaces(String id) {
        BiPredicate<Game, View> canMaskAction = ModifierShard2StubHelpers::canTakeOverWithMask;

        ActionEffectConsumer applyMask = (game, action, eff) -> {
            View subject = eff.subject().orElse(null);
            View oldActor = action.actingMinion();
            if (subject == null || oldActor == null) {
                return;
            }
            oldActor.set(Attributes.LOCKED, false);
            subject.set(Attributes.LOCKED, true);
            action.set(Attributes.ACTING_MINION, subject.id());
        };

        return ModifierCardHelpers.modifierCard(id, "Mask of a Thousand Faces", "obf", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach(applyMask))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReadyAndUnlocked(), canMaskAction)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Mask of a Thousand Faces")
                                .onAttach(applyMask))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReadyAndUnlocked(), canMaskAction)));
    }

    /**
     * Builds {@code Massassi's Honor} ({@code 101186}): Osebo; usable when blocked before combat;
     * chooses another ready unlocked Osebo capable of taking the action, puts this card in play,
     * stows other cards the acting Osebo played this action from ash heap onto this card for the
     * chosen Osebo to play as if from hand, and burns this card (and remaining stowed cards)
     * when that action resolves, the chosen Osebo leaves ready, or the phase ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder massassisHonor(String id) {
        EntityChoiceArgument chooseOsebo = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose another ready unlocked Osebo you control who could take this action")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(1, 1)
                .candidates(av -> av.game().view().currentAction()
                        .map(a -> eligibleMassassiOsebos(av.game(), a))
                        .orElse(List.of()))
                .build();

        return ModifierCardHelpers.modifierCard(id, "Massassi's Honor", null, 0)
                .clan("Osebo")
                .trigger(TriggerDefinitionBuilder.create(id + ":cleanup_action")
                        .type(TriggerType.ACTION_RESOLVED)
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(honorCard -> {
                            if (!honorCard.isInPlay()) {
                                return;
                            }
                            UUID origActionId = honorCard.optionalId("massassiOriginalActionId").orElse(null);
                            UUID resolvedActionId = ctx.actionViewId().orElse(null);
                            if (origActionId != null && origActionId.equals(resolvedActionId)) {
                                return;
                            }
                            UUID chosenId = game.view().optionalId(Attributes.MASSASSI_HONOR_ACTOR).orElse(null);
                            if (chosenId == null) {
                                burnMassassiHonorAndStowed(game, honorCard);
                                return;
                            }
                            if (resolvedActionId != null && game.hasView(resolvedActionId)) {
                                ActionView resolved = game.getView(resolvedActionId, ActionView.class);
                                if (chosenId.equals(resolved.actingMinionId())) {
                                    burnMassassiHonorAndStowed(game, honorCard);
                                }
                            }
                        }))
                        .build())
                .trigger(TriggerDefinitionBuilder.create(id + ":cleanup_leave")
                        .onMinionLeaveReady()
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(honorCard -> {
                            if (!honorCard.isInPlay()) {
                                return;
                            }
                            UUID chosenId = game.view().optionalId(Attributes.MASSASSI_HONOR_ACTOR).orElse(null);
                            if (chosenId != null && chosenId.equals(ctx.subjectId())) {
                                burnMassassiHonorAndStowed(game, honorCard);
                            }
                        }))
                        .build())
                .trigger(TriggerDefinitionBuilder.create(id + ":cleanup_phase")
                        .type(TriggerType.PHASE_END)
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(honorCard -> {
                            if (honorCard.isInPlay()) {
                                burnMassassiHonorAndStowed(game, honorCard);
                            }
                        }))
                        .build())
                .trigger(TriggerDefinitionBuilder.create(id + ":cleanup_burn")
                        .type(TriggerType.CARD_BURNED)
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(honorCard -> {
                            if (honorCard.id().equals(ctx.subjectId())) {
                                burnStowedCardsAndClearMassassi(game, honorCard);
                            }
                        }))
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach(ModifierShard2StubHelpers::applyMassassisHonor))
                        .argument(chooseOsebo)
                        .assignable(vampireOfClan(Clan.OSEBO))
                        .usable(allOf(
                                isReady(),
                                hasBlockingMinion(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> !eligibleMassassiOsebos(game, a).isEmpty())
                                        .orElse(false))));
    }

    /**
     * Builds {@code The Missing Voice} ({@code 101226}): {@code [cel]} (cap 5+) cap <= 4 vampires
     * get -1 intercept; {@code [mel]} allies and younger vampires get -1 intercept; {@code [MEL]}
     * +1 stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder theMissingVoice(String id) {
        return ModifierCardHelpers.modifierCard(id, "The Missing Voice", "mel cel", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from The Missing Voice (capacity 4 or less)",
                                        (game, action, eff) -> action.blockingMinion()
                                                .map(b -> isVampire().test(game, b)
                                                        && b.integerValue(Attributes.CAPACITY, 0).value() <= 4)
                                                .orElse(false)))
                        .assignable(allOf(vampireWith("cel"), hasMinCapacity(5)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from The Missing Voice (ally or younger vampire)",
                                        (game, action, eff) -> action.blockingMinion()
                                                .map(b -> isAlly().test(game, b)
                                                        || (isVampire().test(game, b)
                                                        && b.integerValue(Attributes.CAPACITY, 0).value()
                                                        < action.actingMinion()
                                                        .integerValue(Attributes.CAPACITY, 0).value()))
                                                .orElse(false)))
                        .assignable(vampireWith("mel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from The Missing Voice"))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReady(), canGainStealth())));
    }

    /**
     * Builds {@code Momentary Delay} ({@code 101236}): cap 7+; post-action (ready or torpor)
     * after action blocked by ally or cap <= 5 vampire with <= 1 combat round, < 3 blood lost,
     * combat not ended before press, and source action card still in ash heap/limbo; continues
     * action as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder momentaryDelay(String id) {
        return ModifierCardHelpers.modifierCard(id, "Momentary Delay", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    action.sourceCard().ifPresent(card -> {
                                        if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                            card.moveTo(Region.AS_IS_PLAYED);
                                            card.optionalId(Attributes.OWNER)
                                                    .map(game.view()::player)
                                                    .ifPresent(PlayerView::reconcile);
                                        }
                                    });
                                    UUID blockerId = action.blockingMinionId().orElse(null);
                                    action.set(Attributes.POST_ACTION_DONE, (String) null);
                                    action.set(Attributes.POST_BLOCK_DONE, (String) null);
                                    action.resumeSelectBlockersAfterCombat(blockerId);
                                }))
                        .assignable(allOf(isVampire(), hasMinCapacity(7)))
                        .usable(allOf(
                                anyOf(isReady(), isInTorpor()),
                                ModifierShard2StubHelpers::canPlayMomentaryDelay)));
    }

    /**
     * Builds {@code Mouthpiece} ({@code 101245}): {@code [dom]} +1 bleed (limited); {@code [DOM]}
     * ready non-acting vampire (locked allowed) grants acting minion basic {@code [dom]} as a
     * vampire until end of action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder mouthpiece(String id) {
        return ModifierCardHelpers.modifierCard(id, "Mouthpiece", "dom", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Mouthpiece"))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) ->
                                        action.set(Attributes.MOUTHPIECE_DOM_GRANT, true)))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentAction()
                                        .filter(a -> a.actingPlayerId().equals(subject.controllerId())
                                                && !subject.id().equals(a.actingMinionId()))
                                        .isPresent())));
    }

    /**
     * Builds {@code Neutral Guard} ({@code 101276}): 1 blood; as action is announced; {@code [for]}
     * vampires pay 1 blood to attempt to block; {@code [obe]} every combat round is long range;
     * {@code [OBE]} as {@code [obe]} plus allies and younger vampires cannot block.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder neutralGuard(String id) {
        return ModifierCardHelpers.modifierCard(id, "Neutral Guard", "obe for", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) ->
                                        action.addBlockAttemptCost("VAMPIRE_BLOOD:1")))
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) ->
                                        action.set(Attributes.NEUTRAL_GUARD_LONG_RANGE, true)))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) ->
                                        action.set(Attributes.NEUTRAL_GUARD_LONG_RANGE, true))
                                .forbidsBlock((game, action, eff, blocker) ->
                                        isAlly().test(game, blocker)
                                                || (isVampire().test(game, blocker)
                                                && blocker.integerValue(Attributes.CAPACITY, 0).value()
                                                < action.actingMinion()
                                                .integerValue(Attributes.CAPACITY, 0).value())))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced())));
    }

    /**
     * Builds {@code No Confidence} ({@code 101290}): NOT Anarch-requiring; post-action after a
     * successful action requiring an Anarch; attaches to a ready titled non-Anarch vampire
     * controlled by the target (or predator/prey if undirected); two copies strip the benefit
     * of title; burns if the acting vampire leaves ready.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder noConfidence(String id) {
        EntityChoiceArgument targetTitledArg = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ready titled non-Anarch vampire to receive No Confidence")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(1, 1)
                .candidates(av -> av.game().view().currentAction()
                        .map(a -> eligibleNoConfidenceTargets(av.game(), a))
                        .orElse(List.of()))
                .build();

        return ModifierCardHelpers.modifierCard(id, "No Confidence", null, 0)
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_actor_leave")
                        .onMinionLeaveReady()
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(card -> {
                            if (!card.isInPlay()) {
                                return;
                            }
                            UUID actorId = card.optionalId("noConfidenceActor").orElse(null);
                            if (actorId != null && actorId.equals(ctx.subjectId())) {
                                game.queue().push(Events.burnPermanent(card.id(), Region.ASH_HEAP));
                            }
                        }))
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    UUID targetId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    UUID cardId = eff.optionalId(Attributes.SOURCE_CARD).orElse(null);
                                    if (targetId == null || cardId == null
                                            || !game.hasView(targetId) || !game.hasView(cardId)) {
                                        return;
                                    }
                                    View target = game.getView(targetId);
                                    View card = game.getView(cardId);
                                    Title previousTitle = target.enumValue(Attributes.TITLE, Title.class, null).value();
                                    String city = target.optionalString(Attributes.CITY).orElse(null);
                                    String clan = target.optionalString(Attributes.CLAN).orElse(null);
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set("noConfidenceActor", action.actingMinionId());
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    if (CardRequirements.hasTwoNoConfidence(target) && previousTitle != null) {
                                        game.checkTitleContest(previousTitle, city, clan);
                                    }
                                    game.reconcile();
                                }))
                        .argument(targetTitledArg)
                        .assignable(isMinion())
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .filter(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .filter(a -> actionRequiresAnarch(game, a))
                                        .filter(a -> !eligibleNoConfidenceTargets(game, a).isEmpty())
                                        .isPresent())));
    }

    /**
     * Builds {@code Perfect Clarity} ({@code 101386}): 2 blood, as action is announced;
     * {@code [tha]} immune to {@code [dom]}/{@code [pre]} reaction cards; {@code [THA]} also
     * blocks opposing combatants from playing {@code [dom]}/{@code [pre]} combat cards.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder perfectClarity(String id) {
        return ModifierCardHelpers.modifierCard(id, "Perfect Clarity", "tha", 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) ->
                                        action.set(Attributes.PERFECT_CLARITY_IMMUNE, true)))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), canPayBlood(2), asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) -> {
                                    action.set(Attributes.PERFECT_CLARITY_IMMUNE, true);
                                    action.set(Attributes.PERFECT_CLARITY_NO_COMBAT_DOM_PRE, true);
                                }))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(isReady(), canPayBlood(2), asActionIsAnnounced())));
    }

    /**
     * Builds {@code Permanency} ({@code 101389}): {@code [chi]} returns the last non-canceled
     * Chimerstry action modifier played by this vampire from ash heap to hand (discard down);
     * {@code [CHI]} attaches to an in-play Chimerstry action card so it returns to hand instead
     * of burning.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder permanency(String id) {
        BiPredicate<Game, View> hasLastChiModifierInAsh = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null) {
                return false;
            }
            UUID lastChiId = action.optionalId(Attributes.LAST_CHI_MODIFIER_CARD).orElse(null);
            if (lastChiId == null || !game.hasView(lastChiId)) {
                return false;
            }
            View card = game.getView(lastChiId);
            return card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                    && action.actingPlayerId().equals(card.ownerId());
        };

        BiPredicate<Game, View> hasChiActionInPlay = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            return action != null && findPermanencyChiActionCard(game, action) != null;
        };

        return ModifierCardHelpers.modifierCard(id, "Permanency", "chi", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    UUID lastChiId = action.optionalId(Attributes.LAST_CHI_MODIFIER_CARD).orElse(null);
                                    if (lastChiId == null || !game.hasView(lastChiId)) {
                                        return;
                                    }
                                    View card = game.getView(lastChiId);
                                    if (card.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
                                        return;
                                    }
                                    PlayerView owner = card.optionalId(Attributes.OWNER)
                                            .map(game.view()::player)
                                            .orElse(null);
                                    if (owner == null) {
                                        return;
                                    }
                                    card.set(Attributes.INDEX, owner.hand().size());
                                    card.moveTo(Region.HAND);
                                    action.set(Attributes.LAST_CHI_MODIFIER_CARD, (UUID) null);
                                    owner.reconcile();
                                    markDiscardDownIfOverHandSize(owner);
                                }))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), hasLastChiModifierInAsh)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View targetCard = findPermanencyChiActionCard(game, action);
                                    UUID permId = eff.optionalId(Attributes.SOURCE_CARD).orElse(null);
                                    if (targetCard == null || permId == null || !game.hasView(permId)) {
                                        return;
                                    }
                                    View perm = game.getView(permId);
                                    perm.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    perm.moveTo(Region.IN_PLAY);
                                    targetCard.attachView(perm);
                                    game.reconcile();
                                }))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), hasChiActionInPlay)));
    }

    /**
     * Builds {@code Phantom Speaker} ({@code 101397}): only when blocked, before block resolution;
     * {@code [chi]} cancels block resolution (no combat, action still blocked); {@code [mel]} if
     * blocker is not an older vampire, block fails; {@code [MEL]} as {@code [mel]} and locks
     * blocker after resolution if action succeeds.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder phantomSpeaker(String id) {
        BiPredicate<Game, View> blockerNotOlder = (game, subject) -> game != null && subject != null
                && game.view().currentAction()
                .flatMap(ActionView::blockingMinion)
                .map(b -> !(isVampire().test(game, b)
                        && b.integerValue(Attributes.CAPACITY, 0).value()
                        > subject.integerValue(Attributes.CAPACITY, 0).value()))
                .orElse(false);

        return ModifierCardHelpers.modifierCard(id, "Phantom Speaker", "mel chi", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) ->
                                        action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true)))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> action.failCurrentBlock()))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(isReady(), hasBlockingMinion(), blockerNotOlder)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> {
                                    action.blockingMinionId().ifPresent(bid ->
                                            eff.set("phantomSpeakerBlocker", bid));
                                    action.failCurrentBlock();
                                })
                                .onSuccess((game, action, eff) -> eff.optionalId("phantomSpeakerBlocker")
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(b -> b.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.READY)
                                        .ifPresent(b -> b.set(Attributes.LOCKED, true))))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(isReady(), hasBlockingMinion(), blockerNotOlder)));
    }

    /**
     * Builds {@code Rant!} ({@code 101541}): ready Anarch, during referendum before votes/ballots;
     * enables each ready Anarch to burn 1 blood once for +1 vote ({@code 101541:rant_vote}); if
     * the referendum fails, acting vampire takes 2 unpreventable damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder rant(String id) {
        String rantVoteId = id + ":rant_vote";

        GameActionDefinition rantVote = GameActionDefinitionBuilder.create(rantVoteId)
                .name("Rant!: Burn 1 Blood for +1 Vote")
                .use()
                .allowOutOfTurn()
                .assignable(vampireOfSect(Sect.ANARCH))
                .usable(allOf(
                        isReady(),
                        hasRawBlood(1),
                        (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null
                                    || (ref.state() != ReferendumState.PRE_POLLING
                                    && ref.state() != ReferendumState.POLLING)
                                    || ref.optionalBoolean(Attributes.AUTO_PASSED, false)
                                    || !ref.optionalBoolean("rantActive", false)) {
                                return false;
                            }
                            return !hasUuidToken(ref.optionalString("rantUsedMinions").orElse(""), subject.id());
                        }))
                .evaluate((game, av) -> {
                    View subject = av.subject().orElse(null);
                    ReferendumView ref = game.view().currentReferendum().orElse(null);
                    if (subject == null || ref == null || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                        return;
                    }
                    StandardGameActions.payBlood(subject, 1);
                    ref.addMinionBonusVotes(subject.id(), 1);
                    String updated = appendUuidToken(ref.optionalString("rantUsedMinions").orElse(""), subject.id());
                    ref.set("rantUsedMinions", updated);
                })
                .build();

        return ModifierCardHelpers.modifierCard(id, "Rant!", null, 0)
                .sect(Sect.ANARCH)
                .providedGameAction(rantVote)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> game.view().currentReferendum()
                                        .ifPresent(ref -> ref.set("rantActive", true)))
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.FAILED) {
                                        eff.subject().ifPresent(actor -> MinionActionResolvers
                                                .inflictNonCombatDamage(game, actor, actor, 2, false));
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> inReferendumBeforeVotes(game)))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                game.view().currentReferendum()
                                        .ifPresent(ref -> ref.set("rantActive", true));
                            }
                        }));
    }

    /**
     * Builds {@code Rebirth} ({@code 101565}): Red List minion; usable when a diablerie action
     * succeeds (once per turn per vampire); prevents a blood hunt and unlocks the acting vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder rebirth(String id) {
        ActionEffectConsumer applyRebirth = (game, action, eff) -> {
            eff.subject().ifPresent(s -> ModifierCardHelpers.markUsedThisTurn(game, s, id));
            action.set(Attributes.NO_BLOOD_HUNT, true);
            if (action.state() == ActionState.POST_ACTION) {
                View actor = action.actingMinion();
                if (actor != null && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                    actor.set(Attributes.LOCKED, false);
                }
            }
        };

        ActionEffectConsumer unlockOnSuccess = (game, action, eff) -> {
            View actor = action.actingMinion();
            if (actor != null && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                actor.set(Attributes.LOCKED, false);
            }
        };

        return ModifierCardHelpers.modifierCard(id, "Rebirth", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(applyRebirth)
                                .onSuccess(unlockOnSuccess))
                        .assignable(allOf(isMinion(), isRedList()))
                        .usable(allOf(
                                isReady(),
                                ModifierCardHelpers.notUsedThisTurn(id),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .filter(a -> a.actionKind() == ActionKind.DIABLERIE
                                                && a.state() == ActionState.BLOCKS_DECLINED)
                                        .isPresent())))
                .gameAction(GameActionDefinitionBuilder.create(id + ":post")
                        .name("Rebirth (Post-Action)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach(applyRebirth))
                        .assignable(allOf(isMinion(), isRedList()))
                        .usable(allOf(
                                isReady(),
                                ModifierCardHelpers.notUsedThisTurn(id),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .filter(a -> a.actionKind() == ActionKind.DIABLERIE
                                                && a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                        .isPresent())));
    }

    /**
     * Builds {@code Red Herring} ({@code 101573}): 1 blood; {@code [chi]}/{@code [CHI]}; usable
     * when blocked before block resolution; unlocks acting vampire, returns source action card to
     * hand (discard down), prohibits controlled vampires from repeating the same action this turn,
     * ends the action unsuccessfully immediately, and at {@code [CHI]} locks the blocking minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder redHerring(String id) {
        return ModifierCardHelpers.modifierCard(id, "Red Herring", "chi", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> applyRedHerring(game, action, false)))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach((game, action, eff) -> applyRedHerring(game, action, true)))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), hasBlockingMinion())));
    }

    /**
     * Builds {@code The Red Question} ({@code 101575}): 1 blood, burn option; requires a
     * non-titled non-Anarch vampire; attaches to this vampire making them Anarch; burns if this
     * vampire's sect changes from Anarch.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder theRedQuestion(String id) {
        return ModifierCardHelpers.modifierCard(id, "The Red Question", null, 1)
                .burnOption()
                .trigger(TriggerDefinitionBuilder.create(id + ":sect_change_burn")
                        .type(TriggerType.STATE_CHECK)
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(card -> {
                            if (!card.isInPlay()) {
                                return;
                            }
                            View host = card.attachedTo().orElse(null);
                            if (host == null) {
                                return;
                            }
                            Sect currentSect = host.enumValue(Attributes.SECT, Sect.class, null).value();
                            if (currentSect != Sect.ANARCH) {
                                game.queue().push(Events.burnPermanent(card.id(), Region.ASH_HEAP));
                            }
                        }))
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> {
                                    View subject = eff.subject().orElse(null);
                                    UUID cardId = eff.optionalId(Attributes.SOURCE_CARD).orElse(null);
                                    if (subject == null || cardId == null || !game.hasView(cardId)) {
                                        return;
                                    }
                                    View card = game.getView(cardId);
                                    card.set(Attributes.CONTROLLER, subject.controllerId());
                                    card.moveTo(Region.IN_PLAY);
                                    subject.set(Attributes.SECT, Sect.ANARCH.name());
                                    subject.attachView(card);
                                    game.reconcile();
                                }))
                        .assignable(allOf(isVampire(), not(isTitled()), not(hasSect(Sect.ANARCH))))
                        .usable(allOf(isReady(), canPayBlood(1))));
    }

    /**
     * Builds {@code Revelation of Desire} ({@code 101622}): bleed action only; {@code [ser]}
     * +1 bleed (limited); {@code [SER]} burn 1 of your corruption counters from a minion controlled
     * by the target Methuselah for +3 bleed against that Methuselah (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder revelationOfDesire(String id) {
        EntityChoiceArgument corruptedMinionArg = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a minion controlled by the target Methuselah to burn one of your corruption counters from")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.TORPOR)
                .selections(1, 1)
                .candidates(av -> av.game().view().currentAction()
                        .map(a -> corruptedMinionsOfTarget(av.game(), a))
                        .orElse(List.of()))
                .build();

        return ModifierCardHelpers.modifierCard(id, "Revelation of Desire", "ser", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Revelation of Desire"))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .conditionalDelta(
                                        Attributes.BLEED_AMOUNT,
                                        3,
                                        "+3 bleed from Revelation of Desire",
                                        (game, action, eff) -> action.effectiveTargetPlayerId()
                                                .equals(eff.optionalId("revDesireTargetPlayer")))
                                .onAttach((game, action, eff) -> {
                                    UUID targetId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (targetId == null || !game.hasView(targetId)) {
                                        return;
                                    }
                                    View targetMinion = game.getView(targetId);
                                    if (MinionActionResolvers.burnCorruptionCounters(
                                            targetMinion, action.actingPlayerId(), 1)) {
                                        eff.set("revDesireTargetPlayer", targetMinion.controllerId());
                                    }
                                }))
                        .argument(corruptedMinionArg)
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(
                                isReady(),
                                isBleedAction(),
                                (game, subject) -> game != null && game.view().currentAction()
                                        .map(a -> !corruptedMinionsOfTarget(game, a).isEmpty())
                                        .orElse(false))));
    }

    // =========================================================================
    // Private helpers
    // =========================================================================

    private static View findHayRideActionCard(ActionView action, UUID ownerId) {
        if (action == null || ownerId == null) {
            return null;
        }
        View sourceCard = action.sourceCard().orElse(null);
        if (sourceCard == null || !ownerId.equals(sourceCard.ownerId())) {
            return null;
        }
        Region region = sourceCard.optionalEnum(Attributes.REGION, Region.class, null);
        if (region != Region.ASH_HEAP && region != Region.AS_IS_PLAYED) {
            return null;
        }
        Card card = sourceCard.optionalCard().orElse(null);
        return isActionCardType(card) ? sourceCard : null;
    }

    private static boolean isActionCardType(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if (type == null || type.isBlank()) {
            return false;
        }
        for (String part : type.split("/")) {
            if ("Action".equalsIgnoreCase(part.trim())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isActionOrPoliticalCardType(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if (type == null || type.isBlank()) {
            return false;
        }
        for (String part : type.split("/")) {
            String trimmed = part.trim();
            if ("Action".equalsIgnoreCase(trimmed) || "Political Action".equalsIgnoreCase(trimmed)) {
                return true;
            }
        }
        return false;
    }

    private static List<UUID> eligibleSameCircleBloodBrothers(Game game, View acting) {
        if (game == null || acting == null) {
            return List.of();
        }
        UUID ctrlId = acting.controllerId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> hasClan(Clan.BLOOD_BROTHER).test(game, v))
                .filter(v -> ActionModifier.sameBloodBrotherCircleForSanguinus(acting, v))
                .map(View::id)
                .toList();
    }

    private static void applyHiddenLurker(
            Game game,
            ActionView action,
            ActionEffectView eff,
            String noStrikeId,
            String pressId,
            boolean superior) {
        View subject = eff.subject().orElse(null);
        View blocker = action.blockingMinion().orElse(null);
        if (subject == null || blocker == null) {
            return;
        }
        subject.set(Attributes.LOCKED, true);
        action.set(Attributes.POST_BLOCK_DONE, true);
        action.set(Attributes.POCKET_OUT_OF_TIME_ACTIVE, (String) null);
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, (UUID) null);
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, (UUID) null);

        CombatView combat = CombatView.createFromAction(game, action, subject.id(), blocker.id(), false);
        UUID sourceCardId = eff.optionalId(Attributes.SOURCE_CARD).orElse(null);
        combat.attachEffect(noStrikeId, blocker.id(), sourceCardId, "100916");
        if (superior) {
            combat.attachEffect(pressId, subject.id(), sourceCardId, "100916");
        }
    }

    private static int countAttachedAye(View subject) {
        if (subject == null) {
            return 0;
        }
        return (int) subject.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && AYE_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static boolean isCancelWindowAusReaction(Game game) {
        if (game == null || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            return false;
        }
        GameActionView currentGa = game.view().currentGameAction().orElse(null);
        if (currentGa == null || currentGa.definition().type() != GameActionType.REACTION) {
            return false;
        }
        return CardRequirements.gameActionUsesAnyDiscipline(currentGa, Set.of("aus"));
    }

    private static void cancelParentWithCostPaid(GameActionView av) {
        GameActionView parent = av.parent();
        if (parent != null) {
            parent.set(Attributes.COST_STILL_PAID, true);
        }
        av.cancelParent();
    }

    private static boolean inReferendumBeforeVotes(Game game) {
        return game != null && game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.PRE_POLLING
                        || ref.state() == ReferendumState.POLLING)
                .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                .filter(ref -> ref.castVotes().isEmpty() && ref.castBallots().isEmpty())
                .isPresent();
    }

    private static void startIgoliBidding(Game game, UUID actionId, View ishtarri, String bidPromptId) {
        if (game == null || ishtarri == null) {
            return;
        }
        UUID firstBidder = nextClockwiseTitledController(game, ishtarri.controllerId());
        if (firstBidder == null) {
            return;
        }
        StandardGameActions.openFollowUpPrompt(
                game, bidPromptId, firstBidder, firstBidder, actionId, Map.of(
                        "igoliIshtarri", ishtarri.id().toString(),
                        "igoliPoolOffer", "1"));
    }

    private static UUID nextClockwiseTitledController(Game game, UUID afterPlayerId) {
        if (game == null || afterPlayerId == null) {
            return null;
        }
        PlayerView start = game.view().player(afterPlayerId);
        if (start == null) {
            return null;
        }
        Set<UUID> visited = new LinkedHashSet<>();
        UUID cursor = start.optionalId(Attributes.PREY).orElse(null);
        while (cursor != null && visited.add(cursor)) {
            PlayerView p = game.view().player(cursor);
            if (p == null) {
                break;
            }
            if (!p.isOusted() && hasReadyTitledVampire(game, cursor)) {
                return cursor;
            }
            cursor = p.optionalId(Attributes.PREY).orElse(null);
        }
        if (!start.isOusted() && hasReadyTitledVampire(game, afterPlayerId)) {
            return afterPlayerId;
        }
        return null;
    }

    private static boolean hasReadyTitledVampire(Game game, UUID playerId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .anyMatch(v -> isVampire().test(game, v) && isTitled().test(game, v));
    }

    private static void burnAgainstVotersBlood(Game game, ReferendumView ref, int amount) {
        if (game == null || ref == null || amount <= 0) {
            return;
        }
        Set<UUID> againstVampires = new LinkedHashSet<>();
        for (ReferendumView.CastVote entry : ref.castVotes()) {
            if (entry.side() == VoteSide.AGAINST && "MINION".equals(entry.kind()) && entry.sourceId() != null) {
                againstVampires.add(entry.sourceId());
            }
        }
        for (ReferendumView.CastBallotEntry ballot : ref.castBallots()) {
            if (ballot.side() == VoteSide.AGAINST && ballot.minionId() != null) {
                againstVampires.add(ballot.minionId());
            }
        }
        for (UUID vampId : againstVampires) {
            if (game.hasView(vampId)) {
                View vamp = game.getView(vampId);
                if (vamp.isInPlay() && isVampire().test(game, vamp)) {
                    StandardGameActions.payBlood(vamp, amount);
                }
            }
        }
    }

    private static List<UUID> readyYoungerVampires(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        int subjectCap = subject.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.id().equals(subject.id()))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < subjectCap)
                .map(View::id)
                .toList();
    }

    private static void applyKindredManipulation(Game game, UUID targetId, String option) {
        if (game == null || targetId == null || option == null || option.isBlank()) {
            return;
        }
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        if (ref == null) {
            return;
        }
        VoteSide side;
        try {
            side = VoteSide.valueOf(option.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return;
        }
        ref.setForcedVoteSideAndRewriteExisting(targetId, side);
    }

    private static void attachLobotomyToRecruitedAlly(
            Game game, ActionView action, ActionEffectView eff, boolean lockAlly) {
        UUID lobotomyId = eff.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (lobotomyId == null || !game.hasView(lobotomyId)) {
            return;
        }
        View ally = findRecruitedAlly(game, action);
        if (ally == null) {
            return;
        }
        View lobotomyCard = game.getView(lobotomyId);
        lobotomyCard.set(Attributes.CONTROLLER, ally.controllerId());
        lobotomyCard.moveTo(Region.IN_PLAY);
        ally.attachView(lobotomyCard);
        if (lockAlly) {
            ally.set(Attributes.LOCKED, true);
        }
        game.reconcile();
    }

    private static View findRecruitedAlly(Game game, ActionView action) {
        View sourceCard = action.sourceCard().orElse(null);
        if (sourceCard != null && isAlly().test(game, sourceCard)) {
            Region r = sourceCard.optionalEnum(Attributes.REGION, Region.class, null);
            if (r == Region.READY || r == Region.UNCONTROLLED) {
                return sourceCard;
            }
        }
        String sourceCardDefId = sourceCard != null
                ? sourceCard.optionalString(Attributes.CARD_ID).orElse(null)
                : action.optionalString(Attributes.CARD_ID).orElse(null);
        UUID actingPlayerId = action.actingPlayerId();
        return game.views()
                .filter(v -> {
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return r == Region.READY || r == Region.UNCONTROLLED;
                })
                .filter(v -> actingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isAlly().test(game, v))
                .filter(v -> sourceCardDefId == null
                        || sourceCardDefId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .reduce((first, second) -> second)
                .orElse(null);
    }

    private static List<UUID> looseCannonDemCandidates(
            Game game, UUID blockerCtrl, UUID blockerId, int actorCap) {
        if (game == null || blockerCtrl == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> blockerCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> blockerId == null || !v.id().equals(blockerId))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                .map(View::id)
                .toList();
    }

    private static List<UUID> looseCannonThaCandidates(Game game, UUID blockerCtrl, UUID blockerId) {
        if (game == null || blockerCtrl == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> blockerCtrl.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> blockerId == null || !v.id().equals(blockerId))
                .filter(v -> isVampire().test(game, v))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) > 0)
                .map(View::id)
                .toList();
    }

    private static void moveUpToBlood(View source, View recipient, int maxAmount) {
        if (source == null || recipient == null || maxAmount <= 0) {
            return;
        }
        int available = source.optionalInteger(Attributes.BLOOD, 0);
        int toMove = Math.min(maxAmount, available);
        if (toMove <= 0) {
            return;
        }
        StandardGameActions.payBlood(source, toMove);
        int recipientCap = recipient.integerValue(Attributes.CAPACITY, 0).value();
        int current = recipient.optionalInteger(Attributes.BLOOD, 0);
        int room = recipientCap > 0 ? Math.max(0, recipientCap - current) : toMove;
        int gain = Math.min(toMove, room);
        if (gain > 0) {
            StandardGameActions.gainBlood(recipient, gain);
        }
    }

    private static BiPredicate<Game, View> malleableVisageUsable(boolean forVampire) {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null
                    || !action.actingPlayerId().equals(subject.controllerId())
                    || subject.id().equals(action.actingMinionId())
                    || action.optionalId(Attributes.SLAVE_INTERCEPTOR).isPresent()) {
                return false;
            }
            View acting = action.actingMinion();
            return forVampire ? isVampire().test(game, acting) : isAlly().test(game, acting);
        };
    }

    private static String nonControllerTargetSet(ActionView action, UUID controllerId) {
        if (action == null || controllerId == null) {
            return "";
        }
        Set<String> targetPlayers = new TreeSet<>();
        action.effectiveTargetPlayerId()
                .filter(id -> !controllerId.equals(id))
                .ifPresent(id -> targetPlayers.add(id.toString()));
        action.targetPlayerId()
                .filter(id -> !controllerId.equals(id))
                .ifPresent(id -> targetPlayers.add(id.toString()));
        return String.join(",", targetPlayers);
    }

    private static void attachMarkedPath(Game game, ActionView action, ActionEffectView eff, int bonus) {
        View subject = eff.subject().orElse(null);
        UUID cardId = eff.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (subject == null || cardId == null || !game.hasView(cardId)) {
            return;
        }
        String targets = nonControllerTargetSet(action, subject.controllerId());
        if (targets.isBlank()) {
            return;
        }
        View card = game.getView(cardId);
        card.set(Attributes.CONTROLLER, subject.controllerId());
        card.set("markedPathTargets", targets);
        card.set("markedPathBonus", bonus);
        card.moveTo(Region.IN_PLAY);
        subject.attachView(card);
        game.reconcile();
    }

    private static boolean canTakeOverWithMask(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        if (game.view().currentReferendum().isPresent() || game.view().currentCombat().isPresent()) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || !action.actingPlayerId().equals(subject.controllerId())
                || subject.id().equals(action.actingMinionId())) {
            return false;
        }
        ActionState state = action.state();
        if (state != ActionState.AS_THE_ACTION_IS_ANNOUNCED
                && state != ActionState.MODIFY_ACTION
                && state != ActionState.SELECT_BLOCKERS
                && state != ActionState.BLOCK_ATTEMPT
                && state != ActionState.ACTION_BLOCKED
                && state != ActionState.BLOCKS_DECLINED) {
            return false;
        }
        // [LSJ 20020926]: Cannot mask an action granted by an equipment.
        View sourceCard = action.sourceCard().orElse(null);
        if (sourceCard != null
                && sourceCard.isInPlay()
                && sourceCard.optionalCard().map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE))).orElse(false)) {
            return false;
        }
        // [LSJ 20020927]: Cannot mask an action requiring a locked minion (e.g. Force of Will).
        if (FORCE_OF_WILL_CARD_ID.equals(action.optionalString(Attributes.CARD_ID).orElse(null))) {
            return false;
        }
        if (!minionCanPerformAction(game, action, subject)) {
            return false;
        }
        // [RTR 19980623]: Subject must be capable of playing every modifier already played by the acting minion.
        UUID oldActorId = action.actingMinionId();
        for (ActionEffectView eff : action.attachedEffects()) {
            if (eff.effectKind() != GameActionType.MODIFIER
                    || !Optional.of(oldActorId).equals(eff.subjectId())) {
                continue;
            }
            GameActionDefinition modDef = game.gameActionDefinitions()
                    .findById(eff.actionEffectDefinitionId()).orElse(null);
            if (modDef != null && !modDef.isAssignable(game, subject)) {
                return false;
            }
        }
        return true;
    }

    private static boolean minionCanPerformAction(Game game, ActionView action, View candidate) {
        if (game == null || action == null || candidate == null) {
            return false;
        }
        String defId = action.definition().id();
        GameActionDefinition def = game.gameActionDefinitions().findById(defId).orElse(null);
        if (def != null) {
            return def.isAssignable(game, candidate);
        }
        View sourceCard = action.sourceCard().orElse(null);
        if (sourceCard != null && sourceCard.optionalCard().isPresent()) {
            List<GameActionDefinition> actionDefs = sourceCard.optionalCard().get().gameActionIds().stream()
                    .map(id -> game.gameActionDefinitions().findById(id).orElse(null))
                    .filter(Objects::nonNull)
                    .filter(d -> d.type() == GameActionType.ACTION)
                    .toList();
            if (!actionDefs.isEmpty()) {
                return actionDefs.stream().anyMatch(d -> d.isAssignable(game, candidate));
            }
        }
        return isMinion().test(game, candidate);
    }

    private static List<UUID> eligibleMassassiOsebos(Game game, ActionView action) {
        if (game == null || action == null) {
            return List.of();
        }
        UUID ctrlId = action.actingPlayerId();
        UUID oldActorId = action.actingMinionId();
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> !v.id().equals(oldActorId))
                .filter(v -> hasClan(Clan.OSEBO).test(game, v))
                .filter(v -> minionCanPerformAction(game, action, v))
                .map(View::id)
                .toList();
    }

    private static void applyMassassisHonor(Game game, ActionView action, ActionEffectView eff) {
        UUID chosenId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        UUID honorCardId = eff.optionalId(Attributes.SOURCE_CARD).orElse(null);
        if (chosenId == null || honorCardId == null || !game.hasView(chosenId) || !game.hasView(honorCardId)) {
            return;
        }
        UUID actingPlayerId = action.actingPlayerId();
        View honorCard = game.getView(honorCardId);
        honorCard.set(Attributes.CONTROLLER, actingPlayerId);
        honorCard.set("massassiOriginalActionId", action.id());
        honorCard.moveTo(Region.IN_PLAY);

        Set<UUID> candidateCardIds = new LinkedHashSet<>(action.cardsPlayedByActor());
        action.sourceCardId().ifPresent(candidateCardIds::add);
        for (UUID playedId : candidateCardIds) {
            if (playedId.equals(honorCardId) || !game.hasView(playedId)) {
                continue;
            }
            View playedCard = game.getView(playedId);
            if (playedCard.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                    && actingPlayerId.equals(playedCard.ownerId())) {
                playedCard.set(Attributes.CONTROLLER, actingPlayerId);
                playedCard.set(Attributes.MASSASSI_STOWED_CARD, true);
                playedCard.moveTo(Region.IN_PLAY);
                honorCard.attachView(playedCard);
            }
        }

        String actionKey = action.optionalString(Attributes.CARD_ID)
                .orElseGet(() -> action.definition().id());
        game.view().set(Attributes.MASSASSI_HONOR_ACTOR, chosenId);
        game.view().set(Attributes.MASSASSI_HONOR_CARD, honorCard.id());
        game.view().set(Attributes.MASSASSI_HONOR_ACTION_KEY, actionKey);
        game.reconcile();
    }

    private static void burnMassassiHonorAndStowed(Game game, View honorCard) {
        burnStowedCardsAndClearMassassi(game, honorCard);
        if (honorCard.isInPlay()) {
            game.queue().push(Events.burnPermanent(honorCard.id(), Region.ASH_HEAP));
        }
    }

    private static void burnStowedCardsAndClearMassassi(Game game, View honorCard) {
        for (View attached : List.copyOf(honorCard.attachedViews())) {
            if (attached.optionalBoolean(Attributes.MASSASSI_STOWED_CARD, false)) {
                honorCard.detachView(attached);
                attached.set(Attributes.MASSASSI_STOWED_CARD, (String) null);
                PlayerView owner = attached.optionalId(Attributes.OWNER)
                        .map(game.view()::player)
                        .orElse(null);
                if (owner != null) {
                    attached.set(Attributes.INDEX, owner.ashHeap().size());
                }
                attached.moveTo(Region.ASH_HEAP);
                if (owner != null) {
                    owner.reconcile();
                }
            }
        }
        if (Optional.of(honorCard.id()).equals(game.view().optionalId(Attributes.MASSASSI_HONOR_CARD))) {
            game.view().set(Attributes.MASSASSI_HONOR_ACTOR, (UUID) null);
            game.view().set(Attributes.MASSASSI_HONOR_CARD, (UUID) null);
            game.view().set(Attributes.MASSASSI_HONOR_ACTION_KEY, (String) null);
        }
    }

    private static boolean canPlayMomentaryDelay(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null || action.outcome().orElse(null) != ActionOutcome.BLOCKED) {
            return false;
        }
        View blocker = action.blockingMinion().orElse(null);
        if (blocker == null) {
            return false;
        }
        boolean validBlocker = isAlly().test(game, blocker)
                || (isVampire().test(game, blocker)
                && blocker.integerValue(Attributes.CAPACITY, 0).value() <= 5);
        if (!validBlocker) {
            return false;
        }
        if (action.optionalInteger(Attributes.ACTION_COMBAT_ROUNDS, 0) > 1) {
            return false;
        }
        if (action.optionalBoolean(Attributes.ACTION_COMBAT_ENDED_BEFORE_PRESS, false)) {
            return false;
        }
        int currentBlood = subject.optionalInteger(Attributes.BLOOD, 0);
        int initialBlood = action.optionalInteger(Attributes.ACTION_ACTOR_INITIAL_BLOOD, currentBlood);
        if (Math.max(0, initialBlood - currentBlood) >= 3) {
            return false;
        }
        // [LSJ 20070808-1]: If an action card was used, it must still be in ash heap or limbo.
        View sourceCard = action.sourceCard().orElse(null);
        if (sourceCard != null) {
            Card card = sourceCard.optionalCard().orElse(null);
            if (isActionOrPoliticalCardType(card)) {
                Region region = sourceCard.optionalEnum(Attributes.REGION, Region.class, null);
                if (region != Region.ASH_HEAP && region != Region.AS_IS_PLAYED) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean actionRequiresAnarch(Game game, ActionView action) {
        if (game == null || action == null) {
            return false;
        }
        Card sourceCard = action.sourceCard().flatMap(View::optionalCard).orElse(null);
        if (sourceCard != null && Sect.ANARCH.name().equalsIgnoreCase(sourceCard.get(Attributes.SECT))) {
            return true;
        }
        // Also check non-Anarch cards whose action definition requires Anarch via card text/assignability
        // (e.g., Anarch Revolt / Anarch-only action definitions without card-level sect).
        GameActionDefinition def = game.gameActionDefinitions().findById(action.definition().id()).orElse(null);
        if (def != null && sourceCard != null) {
            String sect = sourceCard.get(Card.SECT);
            if (sect != null && Sect.ANARCH.name().equalsIgnoreCase(sect.trim())) {
                return true;
            }
        }
        return false;
    }

    private static List<UUID> eligibleNoConfidenceTargets(Game game, ActionView action) {
        if (game == null || action == null) {
            return List.of();
        }
        Set<UUID> allowedControllers = new LinkedHashSet<>();
        if (action.isDirected()) {
            action.effectiveTargetPlayerId().ifPresent(allowedControllers::add);
        } else {
            PlayerView actingPlayer = action.actingPlayer();
            if (actingPlayer != null) {
                actingPlayer.optionalId(Attributes.PREDATOR).ifPresent(allowedControllers::add);
                actingPlayer.optionalId(Attributes.PREY).ifPresent(allowedControllers::add);
            }
        }
        if (allowedControllers.isEmpty()) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> v.optionalId(Attributes.CONTROLLER).map(allowedControllers::contains).orElse(false))
                .filter(v -> isVampire().test(game, v)
                        && isTitled().test(game, v)
                        && !hasSect(Sect.ANARCH).test(game, v))
                .map(View::id)
                .toList();
    }

    private static View findPermanencyChiActionCard(Game game, ActionView action) {
        if (game == null || action == null) {
            return null;
        }
        UUID recordedId = action.optionalId(Attributes.LAST_CHI_IN_PLAY_ACTION_CARD).orElse(null);
        if (recordedId != null && game.hasView(recordedId)) {
            View v = game.getView(recordedId);
            if (isInPlayChiActionCard(v)) {
                return v;
            }
        }
        View sourceCard = action.sourceCard().orElse(null);
        return isInPlayChiActionCard(sourceCard) ? sourceCard : null;
    }

    private static boolean isInPlayChiActionCard(View v) {
        if (v == null || !v.isInPlay() || v.isAnyContested()) {
            return false;
        }
        Card card = v.optionalCard().orElse(null);
        return isActionCardType(card) && card.get(Disciplines.CHIMERSTRY) != null;
    }

    private static void applyRedHerring(Game game, ActionView action, boolean superior) {
        action.actingMinion().set(Attributes.LOCKED, false);
        action.sourceCard().ifPresent(sourceCard -> {
            Card card = sourceCard.optionalCard().orElse(null);
            Region region = sourceCard.optionalEnum(Attributes.REGION, Region.class, null);
            if (isActionOrPoliticalCardType(card)
                    && (region == Region.AS_IS_PLAYED || region == Region.ASH_HEAP)) {
                PlayerView owner = sourceCard.optionalId(Attributes.OWNER)
                        .map(game.view()::player)
                        .orElse(null);
                if (owner != null) {
                    sourceCard.set(Attributes.INDEX, owner.hand().size());
                    sourceCard.moveTo(Region.HAND);
                    owner.reconcile();
                    markDiscardDownIfOverHandSize(owner);
                }
            }
        });
        String actionKey = action.optionalString(Attributes.CARD_ID)
                .orElseGet(() -> action.definition().id());
        UUID actingPlayerId = action.actingPlayerId();
        game.views()
                .filter(View::isInPlay)
                .filter(v -> actingPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isVampire().test(game, v))
                .forEach(v -> addProhibitedActionKey(v, actionKey));
        if (superior) {
            action.blockingMinion().ifPresent(b -> b.set(Attributes.LOCKED, true));
        }
        action.endImmediatelyUnsuccessfully();
    }

    private static void addProhibitedActionKey(View minion, String actionKey) {
        if (minion == null || actionKey == null || actionKey.isBlank()) {
            return;
        }
        String existing = minion.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        if (existing.isBlank()) {
            minion.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, actionKey);
        } else if (!Arrays.asList(existing.split(",")).contains(actionKey)) {
            minion.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, existing + "," + actionKey);
        }
    }

    private static void markDiscardDownIfOverHandSize(PlayerView owner) {
        if (owner != null && owner.hand().size() > owner.handSize()) {
            owner.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
        }
    }

    private static List<UUID> corruptedMinionsOfTarget(Game game, ActionView action) {
        if (game == null || action == null) {
            return List.of();
        }
        UUID targetPlayerId = action.effectiveTargetPlayerId().orElse(null);
        if (targetPlayerId == null) {
            return List.of();
        }
        UUID actingPlayerId = action.actingPlayerId();
        return game.views()
                .filter(v -> {
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return r == Region.READY || r == Region.TORPOR;
                })
                .filter(v -> !v.isAnyContested())
                .filter(v -> targetPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> isMinion().test(game, v))
                .filter(v -> MinionActionResolvers.corruptionCounters(v, actingPlayerId) >= 1)
                .map(View::id)
                .toList();
    }

    private static UUID parseUuid(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static boolean hasUuidToken(String csv, UUID id) {
        if (csv == null || csv.isBlank() || id == null) {
            return false;
        }
        String target = id.toString();
        for (String token : csv.split(",")) {
            if (target.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    private static String appendUuidToken(String csv, UUID id) {
        if (id == null) {
            return csv == null ? "" : csv;
        }
        if (csv == null || csv.isBlank()) {
            return id.toString();
        }
        return hasUuidToken(csv, id) ? csv : csv + "," + id;
    }
}
