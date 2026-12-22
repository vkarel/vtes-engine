package net.vekn.vtes.cards.library.modifier;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.arguments.AllocationArgument;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.effects.standard.CombatContinuationActions;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Builders and helpers for the 28 Modifier library cards in Shard 3 (S–Z)
 * implemented during Pass 3C, extracted from {@link ModifierCardsStoZ} to keep
 * every shard file well below the repository size limit.
 */
final class ModifierShard3StubHelpers {

    private static final String BLOOD_BROTHERS_CLAN = "Blood Brother";
    private static final String TRANSFUSION_SUP_USED_THIS_TURN =
            MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("transfusionSupUsedThisTurn");
    private static final String STRANGE_DAY_PLAYED_THIS_GAME = "strangeDayPlayedThisGame";
    private static final String WALK_THROUGH_ARCADIA_FORCED_COIN = "walkThroughArcadiaForcedCoin";

    private ModifierShard3StubHelpers() {
    }

    /**
     * Builds {@code Safe Passage} ({@code 101673}): {@code [for]} allies get -1 intercept this
     * action; {@code [obe]} as {@code [for]} plus reaction cards (not reaction powers) cost +1
     * blood or life this action; {@code [OBE]} as {@code [obe]} plus attach to this vampire
     * (directed actions targeting this vampire cost +1 blood or life; burn during host
     * controller's unlock phase).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder safePassage(String id) {
        CostModifier reactionCardSurcharge = ctx -> {
            if (ctx == null
                    || ctx.actionType() != GameActionType.REACTION
                    || ctx.card() == null) {
                return CostModifier.CostDelta.ZERO;
            }
            String cardType = ctx.card().get(Card.TYPE);
            if (cardType == null || !cardType.contains("Reaction") || cardType.contains("Power")) {
                return CostModifier.CostDelta.ZERO;
            }
            if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
                return CostModifier.CostDelta.ZERO;
            }
            return CostModifier.CostDelta.blood(1);
        };

        CostModifier directedHostSurcharge = new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (source == null || ctx == null || ctx.game() == null
                        || !source.isInPlay() || source.isContested()
                        || ctx.actionType() != GameActionType.ACTION
                        || ctx.payingMinion() == null) {
                    return CostDelta.ZERO;
                }
                UUID hostId = source.attachedToId().orElse(null);
                if (hostId == null) {
                    return CostDelta.ZERO;
                }
                ActionView action = ctx.game().view().currentAction().orElse(null);
                if (action == null
                        || !action.isDirected()
                        || !ctx.payingMinion().id().equals(action.actingMinionId())) {
                    return CostDelta.ZERO;
                }
                return action.targetMinion().filter(t -> hostId.equals(t.id())).isPresent()
                        ? CostDelta.blood(1)
                        : CostDelta.ZERO;
            }
        };

        ActionModifier directedHostAnnounceCheck = new ActionModifier() {
            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (source == null || !source.isInPlay() || source.isContested()
                        || !action.isDirected()) {
                    return Optional.empty();
                }
                UUID hostId = source.attachedToId().orElse(null);
                if (hostId == null || action.targetMinion().filter(t -> hostId.equals(t.id())).isEmpty()) {
                    return Optional.empty();
                }
                int available = CardRequirements.paysBloodWithLife(actingMinion)
                        ? actingMinion.optionalInteger(Attributes.LIFE, 0)
                        : actingMinion.optionalInteger(Attributes.BLOOD, 0);
                return available < 1
                        ? Optional.of("Actions directed at this vampire cost +1 blood or life (Safe Passage)")
                        : Optional.empty();
            }
        };

        return ModifierCardHelpers.modifierCard(id, "Safe Passage", "obe for", 0)
                .costModifier(directedHostSurcharge)
                .actionModifier(directedHostAnnounceCheck)
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_burn")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(card -> {
                            if (!card.isInPlay()) {
                                return;
                            }
                            UUID ctrlId = card.attachedTo()
                                    .map(View::controllerId)
                                    .orElseGet(card::controllerId);
                            if (ctrlId != null && ctrlId.equals(game.view().activePlayerId())) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            }
                        }))
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept for allies from Safe Passage",
                                        (game, action, eff) -> action.blockingMinion()
                                                .filter(b -> isAlly().test(game, b))
                                                .isPresent()))
                        .assignable(vampireWith("for"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept for allies from Safe Passage",
                                        (game, action, eff) -> action.blockingMinion()
                                                .filter(b -> isAlly().test(game, b))
                                                .isPresent())
                                .costModifier(reactionCardSurcharge))
                        .assignable(vampireWith("obe"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept for allies from Safe Passage",
                                        (game, action, eff) -> action.blockingMinion()
                                                .filter(b -> isAlly().test(game, b))
                                                .isPresent())
                                .costModifier(reactionCardSurcharge)
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    View card = eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    if (actor != null && card != null) {
                                        card.set(Attributes.CONTROLLER, actor.controllerId());
                                        card.moveTo(Region.IN_PLAY);
                                        actor.attachView(card);
                                        game.reconcile();
                                    }
                                }))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(isReady()));
    }

    /**
     * Builds {@code Scrying of Secrets} ({@code 101702}): 1 blood; post-action after a successful
     * bleed; {@code [aus]} look at the next 7 cards in the target Methuselah's library;
     * {@code [AUS]} as above and discard your choice of one bleed-capable action card among them.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder scryingOfSecrets(String id) {
        String discardPromptId = id + ":discard";

        BiPredicate<Game, View> afterSuccessfulBleed = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null
                    || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                    || action.actionKind() != ActionKind.BLEED
                    || action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) < 1) {
                return false;
            }
            PlayerView target = resolveActionTargetPlayer(game, action);
            return target != null && !target.isOusted() && !target.library().isEmpty();
        };

        GameActionDefinition discardPrompt = GameActionDefinitionBuilder.create(discardPromptId)
                .name("Scrying of Secrets: Discard Bleed Action Card")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a bleed action card from the top 7 cards of the target library to discard")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.LIBRARY)
                        .selections(1, 1)
                        .candidates(av -> parseUuidList(av.optionalString("scryingCandidates").orElse("")))
                        .build())
                .evaluate((game, av) -> {
                    UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    UUID targetPlayerId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                    if (chosenId == null || targetPlayerId == null
                            || !game.hasView(chosenId) || !game.hasView(targetPlayerId)) {
                        return;
                    }
                    PlayerView target = game.view().player(targetPlayerId);
                    View card = game.getView(chosenId);
                    if (target != null && !target.isOusted()
                            && card.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                            && target.id().equals(card.ownerId())) {
                        card.set(Attributes.INDEX, target.ashHeap().size());
                        card.moveTo(Region.ASH_HEAP);
                        reindexRegion(target.library());
                        target.reconcile();
                    }
                })
                .build();

        return ModifierCardHelpers.modifierCard(id, "Scrying of Secrets", "aus", 1)
                .providedGameAction(discardPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> applyScryingOfSecrets(game, action, false, discardPromptId)))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReady(), canPayBlood(1), afterSuccessfulBleed)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> applyScryingOfSecrets(game, action, true, discardPromptId)))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(isReady(), canPayBlood(1), afterSuccessfulBleed)));
    }

    /**
     * Builds {@code Shell Game} ({@code 101764}): Blood Brothers; as action is announced;
     * {@code [san]} lock X other ready same-circle Blood Brothers you control for +X stealth
     * (even if not needed) and unlock up to 1 on success; {@code [SAN]} unlock up to 2 on success.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder shellGame(String id) {
        String unlockInfId = id + ":unlock_inf";
        String unlockSupId = id + ":unlock_sup";

        GameActionDefinition unlockInf = buildShellGameUnlockPrompt(unlockInfId, 1);
        GameActionDefinition unlockSup = buildShellGameUnlockPrompt(unlockSupId, 2);

        EntityChoiceArgument chooseBrothers = EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                .description("Choose ready unlocked Blood Brothers of the same circle you control to lock for stealth")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(1, 10)
                .candidates(av -> av.subject()
                        .map(s -> otherReadyUnlockedControlledCircleBBs(av.game(), s))
                        .orElse(List.of()))
                .build();

        AttributeEffect dynamicStealth = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STEALTH;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                int bonus = provider != null ? provider.optionalInteger("shellGameStealth", 0) : 0;
                if (bonus <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null
                        ? Conversions.optionalInteger(current.value()).orElse(0)
                        : 0;
                String desc = "+" + bonus + " stealth from Shell Game";
                return current != null
                        ? current.alter(String.valueOf(base + bonus), desc)
                        : Value.of(String.valueOf(base + bonus), desc);
            }
        };

        BiPredicate<Game, View> hasBrothersToLock = (game, subject) ->
                !otherReadyUnlockedControlledCircleBBs(game, subject).isEmpty();

        ActionEffectConsumer onAttach = (game, action, eff) -> {
            List<UUID> chosen = parseUuidList(eff.optionalString(Attributes.TARGET_MINIONS).orElse(""));
            List<UUID> locked = new ArrayList<>();
            for (UUID bbId : chosen) {
                if (game.hasView(bbId)) {
                    View bb = game.getView(bbId);
                    if (!bb.optionalBoolean(Attributes.LOCKED, false)) {
                        bb.set(Attributes.LOCKED, true);
                        locked.add(bbId);
                    }
                }
            }
            eff.set("shellGameLocked", formatUuidList(locked));
            eff.set("shellGameStealth", locked.size());
        };

        return ModifierCardHelpers.modifierCard(id, "Shell Game", "san", 0)
                .providedGameAction(unlockInf)
                .providedGameAction(unlockSup)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
                                .attributeEffect(dynamicStealth)
                                .onAttach(onAttach)
                                .onSuccess((game, action, eff) -> openShellGameUnlockPrompt(
                                        game, action, eff, unlockInfId)))
                        .argument(chooseBrothers)
                        .assignable(allOf(vampireWith("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReady(), asActionIsAnnounced(), hasBrothersToLock)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .evenIfNotNeeded()
                                .attributeEffect(dynamicStealth)
                                .onAttach(onAttach)
                                .onSuccess((game, action, eff) -> openShellGameUnlockPrompt(
                                        game, action, eff, unlockSupId)))
                        .argument(chooseBrothers)
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReady(), asActionIsAnnounced(), hasBrothersToLock)));
    }

    /**
     * Builds {@code Shroud Mastery} ({@code 101773}): {@code [nec]} non-acting ready vampire gives
     * acting wraith +1 stealth; {@code [NEC]} as an action to recruit or employ a wraith is
     * announced, unlock this vampire after resolution if successful.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder shroudMastery(String id) {
        BiPredicate<Game, View> actingMinionIsWraith = (game, subject) -> game != null
                && game.view().currentAction()
                .map(ActionView::actingMinion)
                .map(ModifierShard3StubHelpers::isWraithView)
                .orElse(false);

        BiPredicate<Game, View> recruitingOrEmployingWraith = (game, subject) -> game != null
                && game.view().currentAction()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(ModifierShard3StubHelpers::isWraithAllyOrRetainerCard)
                .orElse(false);

        return ModifierCardHelpers.modifierCard(id, "Shroud Mastery", "nec", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Shroud Mastery"))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), actingMinionIsWraith, canGrantStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onSuccess((game, action, eff) -> action.actingMinion().set(Attributes.LOCKED, false)))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReady(), asActionIsAnnounced(), recruitingOrEmployingWraith)));
    }

    /**
     * Builds {@code Shroudsight} ({@code 101776}): as an action requiring {@code [nec]} or
     * Giovanni is announced; {@code [nec]} after resolution (successful or not) may move the
     * action card used for this action from ash heap to top of library; {@code [NEC]} may move any
     * card played during this action from ash heap to top of library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder shroudsight(String id) {
        String topPromptId = id + ":top";

        BiPredicate<Game, View> isNecOrGiovanniAction = (game, subject) -> {
            if (game == null) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null) {
                return false;
            }
            if (ActionModifier.actionCardRequiresDiscipline(game, action, Disciplines.NECROMANCY)) {
                return true;
            }
            return action.sourceCard()
                    .flatMap(View::optionalCard)
                    .map(c -> c.get(Disciplines.NECROMANCY) != null
                            || "Giovanni".equalsIgnoreCase(c.get(Card.CLAN)))
                    .orElse(false);
        };

        GameActionDefinition topPrompt = GameActionDefinitionBuilder.create(topPromptId)
                .name("Shroudsight: Move Card to Top of Library")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a card from your ash heap to move to the top of your library")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .selections(0, 1)
                        .candidates(av -> parseUuidList(av.optionalString("shroudsightCandidates").orElse("")))
                        .build())
                .evaluate((game, av) -> {
                    UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (chosenId == null || ctrl == null || ctrl.isOusted() || !game.hasView(chosenId)) {
                        return;
                    }
                    View card = game.getView(chosenId);
                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                            && ctrl.id().equals(card.ownerId())) {
                        List<CardView> existingLib = new ArrayList<>(ctrl.library());
                        for (int i = 0; i < existingLib.size(); i++) {
                            existingLib.get(i).set(Attributes.INDEX, i + 1);
                        }
                        card.set(Attributes.INDEX, 0);
                        card.moveTo(Region.LIBRARY);
                        ctrl.reconcile();
                    }
                })
                .build();

        return ModifierCardHelpers.modifierCard(id, "Shroudsight", "nec", 0)
                .providedGameAction(topPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onResolution((game, action, eff) ->
                                        openShroudsightPrompt(game, action, false, topPromptId)))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReady(), asActionIsAnnounced(), isNecOrGiovanniAction)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onResolution((game, action, eff) ->
                                        openShroudsightPrompt(game, action, true, topPromptId)))
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(isReady(), asActionIsAnnounced(), isNecOrGiovanniAction)));
    }

    /**
     * Builds {@code Siren's Lure} ({@code 101786}): {@code [cel]} burn 2 raw blood for +1 stealth;
     * {@code [mel]} non-acting ready unlocked vampire during block attempt fails the block, forbids
     * re-blocking, locks both self and blocker, and queues combat after action resolution;
     * {@code [MEL]} as {@code [mel]} without locking self.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder sirensLure(String id) {
        BiPredicate<Game, View> canLure = (game, subject) -> game != null
                && !CombatContinuationActions.hasQueuedCombat(game);

        return ModifierCardHelpers.modifierCard(id, "Siren's Lure", "mel cel", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Siren's Lure")
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 2))))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(isReady(), hasRawBlood(2), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> applySirensLure(game, action, eff, true)))
                        .assignable(vampireWith("mel"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                canLure)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .onAttach((game, action, eff) -> applySirensLure(game, action, eff, false)))
                        .assignable(vampireWithSuperior("mel"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                canLure)));
    }

    /**
     * Builds {@code Skin of the Chameleon} ({@code 101794}): 1 blood; {@code [tha]} as action is
     * announced, optional maneuver or press if blocked; {@code [vis]} +1 stealth plus optional
     * maneuver or press if blocked; {@code [VIS]} +2 stealth plus optional maneuver or press if
     * blocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder skinOfTheChameleon(String id) {
        String manPressId = id + ":man_press";
        return ModifierCardHelpers.modifierCard(id, "Skin of the Chameleon", "vis tha", 1)
                .combatEffect(CombatEffectDefinition.builder(manPressId)
                        .duration(CombatEffectDuration.UNTIL_USED)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder(manPressId + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .pressGrant(PressGrant.builder(manPressId + ":press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .combatCarryover(CombatCarryoverSpec.onFirstBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, manPressId)))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Skin of the Chameleon")
                                .combatCarryover(CombatCarryoverSpec.onFirstBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, manPressId)))
                        .assignable(vampireWith("vis"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Skin of the Chameleon")
                                .combatCarryover(CombatCarryoverSpec.onFirstBlocked(
                                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, manPressId)))
                        .assignable(vampireWithSuperior("vis"))
                        .usable(allOf(isReady(), canPayBlood(1))));
    }

    /**
     * Builds {@code Sleep Unseen} ({@code 101804}): 1 blood; post-action after a successful action;
     * attach to acting vampire forbidding directed actions by minions without {@code [aus]}
     * ({@code [obf]}) or superior {@code [AUS]} ({@code [OBF]}); burn during controller's next
     * unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder sleepUnseen(String id) {
        return ModifierCardHelpers.modifierCard(id, "Sleep Unseen", "obf", 1)
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_burn")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(card -> {
                            if (!card.isInPlay()) {
                                return;
                            }
                            UUID ctrlId = card.attachedTo()
                                    .map(View::controllerId)
                                    .orElseGet(card::controllerId);
                            if (ctrlId != null && ctrlId.equals(game.view().activePlayerId())) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            }
                        }))
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> attachSleepUnseen(
                                        game, action, eff, Attributes.EFFECT_LEVEL_INFERIOR)))
                        .assignable(vampireWith("obf"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), canPayBlood(1), ModifierCardHelpers.outcomeIs(ActionOutcome.SUCCESSFUL))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> attachSleepUnseen(
                                        game, action, eff, Attributes.EFFECT_LEVEL_SUPERIOR)))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), canPayBlood(1), ModifierCardHelpers.outcomeIs(ActionOutcome.SUCCESSFUL))));
    }

    /**
     * Builds {@code Squirrel Balance} ({@code 101858}): 1 blood; {@code [cel]} as action is
     * announced, round 1 of block combat starts at long range; {@code [spi]} blockers without
     * Flight or Spiritus get -1 intercept; {@code [SPI]} -2 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder squirrelBalance(String id) {
        return ModifierCardHelpers.modifierCard(id, "Squirrel Balance", "spi cel", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) ->
                                        action.set(Attributes.SQUIRREL_BALANCE_LONG_RANGE, true)))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Squirrel Balance",
                                        (game, action, eff) -> action.blockingMinion()
                                                .filter(b -> !hasDiscipline("fli").test(game, b)
                                                        && !hasDiscipline("spi").test(game, b))
                                                .isPresent()))
                        .assignable(vampireWith("spi"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -2,
                                        "-2 intercept from Squirrel Balance",
                                        (game, action, eff) -> action.blockingMinion()
                                                .filter(b -> !hasDiscipline("fli").test(game, b)
                                                        && !hasDiscipline("spi").test(game, b))
                                                .isPresent()))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(allOf(isReady(), canPayBlood(1))));
    }

    /**
     * Builds {@code Stiff Contempt} ({@code 101870}): Samedi, free; as action is announced,
     * vampires must burn 1 blood to attempt to block this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder stiffContempt(String id) {
        return ModifierCardHelpers.modifierCard(id, "Stiff Contempt", null, 0)
                .clan("Samedi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) -> action.addBlockAttemptCost("VAMPIRE_BLOOD:1")))
                        .assignable(vampireOfClan(Clan.SAMEDI))
                        .usable(allOf(isReady(), asActionIsAnnounced())));
    }

    /**
     * Builds {@code Stone Travel} ({@code 101875}): {@code [obt]} burn 1 raw blood for +1 stealth;
     * {@code [myt]} +1 stealth; {@code [MYT]} +1 stealth and may choose to cancel resulting combat
     * if blocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder stoneTravel(String id) {
        String cancelCombatId = id + ":cancel_combat";

        GameActionDefinition cancelCombatPrompt = GameActionDefinitionBuilder.create(cancelCombatId)
                .name("Stone Travel: Cancel Resulting Combat")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to cancel the resulting combat from Stone Travel")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("CANCEL", "Cancel resulting combat"),
                                new ArgumentPromptSpec.OptionItem("FIGHT", "Proceed to combat")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse("FIGHT");
                    av.optionalId(Attributes.ACTION).ifPresent(parentId -> {
                        if ("CANCEL".equalsIgnoreCase(choice) && game.hasView(parentId)) {
                            ActionView parent = game.getView(parentId, ActionView.class);
                            parent.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                        }
                        game.queue().push(Events.resolveAction(parentId));
                    });
                })
                .build();

        return ModifierCardHelpers.modifierCard(id, "Stone Travel", "myt obt", 0)
                .providedGameAction(cancelCombatPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Stone Travel")
                                .onAttach((game, action, eff) -> eff.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1))))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), hasRawBlood(1), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Stone Travel"))
                        .assignable(vampireWith("myt"))
                        .usable(allOf(isReady(), canGainStealth())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .evenIfNotNeeded()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Stone Travel")
                                .onBlockedBeforeCombat((game, action, eff) -> StandardGameActions.openFollowUpPrompt(
                                        game,
                                        cancelCombatId,
                                        action.actingPlayerId(),
                                        action.actingMinionId(),
                                        action.id())))
                        .assignable(vampireWithSuperior("myt"))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Strange Day} ({@code 101880}): 2 blood, Laibon; as action is announced,
     * vampires cannot block this action; only one Strange Day can be played in a game.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder strangeDay(String id) {
        return ModifierCardHelpers.modifierCard(id, "Strange Day", null, 2)
                .sect(Sect.LAIBON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) ->
                                        game.view().set(STRANGE_DAY_PLAYED_THIS_GAME, true))
                                .forbidsBlock((game, action, eff, blocker) -> isVampire().test(game, blocker)))
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(2),
                                asActionIsAnnounced(),
                                (game, s) -> !game.view().optionalBoolean(STRANGE_DAY_PLAYED_THIS_GAME, false))));
    }

    /**
     * Builds {@code Succulent Vitae} ({@code 101894}): usable when about to successfully hunt
     * ({@code BLOCKS_DECLINED} with {@code huntAmount > 0}); {@code [qui]} attach to this vampire
     * (burn to reduce cost of a card requiring Quietus they play by 1 blood); {@code [QUI]} also
     * +1 hunt this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder succulentVitae(String id) {
        BiPredicate<Game, View> aboutToSuccessfullyHunt = (game, subject) -> game != null
                && ModifierCardHelpers.isHuntAction().test(game, subject)
                && inActionState(ActionState.BLOCKS_DECLINED).test(game, subject)
                && game.view().currentAction().map(a -> a.huntAmount() > 0).orElse(false);

        ActionEffectConsumer attachToActor = (game, action, eff) -> {
            View actor = action.actingMinion();
            View card = eff.optionalId(Attributes.SOURCE_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .orElse(null);
            if (actor != null && card != null) {
                card.set(Attributes.CONTROLLER, actor.controllerId());
                card.moveTo(Region.IN_PLAY);
                actor.attachView(card);
                game.reconcile();
            }
        };

        CostModifier.AlternateCostSource quietusDiscountSource = new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                if (context == null || context.payingMinion() == null || !cardRequiresQuietus(context.card())) {
                    return 0;
                }
                boolean attached = context.payingMinion().attachedViews().stream()
                        .anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                return attached ? 1 : 0;
            }
        };

        return ModifierCardHelpers.modifierCard(id, "Succulent Vitae", "qui", 0)
                .alternateCostSource(quietusDiscountSource)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_discount")
                        .name("Succulent Vitae: Burn to Reduce Quietus Card Cost (-1 Blood)")
                        .use()
                        .usableInPayCost()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (provider == null || !provider.isInPlay() || provider.isContested()
                                    || subject == null || !subject.id().equals(provider.controllerId())
                                    || game.view().currentWindow() != GameWindow.PAY_COST) {
                                return false;
                            }
                            GameActionView payCost = CardCostCalculator.findActivePayCostView(game).orElse(null);
                            if (payCost == null
                                    || payCost.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) <= 0) {
                                return false;
                            }
                            UUID hostId = provider.attachedToId().orElse(null);
                            UUID payingMinionId = payCost.optionalId(Attributes.COST_PAYING_MINION).orElse(null);
                            if (hostId == null || !hostId.equals(payingMinionId)) {
                                return false;
                            }
                            Card sourceCard = payCost.optionalId(Attributes.COST_SOURCE_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .flatMap(View::optionalCard)
                                    .orElse(null);
                            return cardRequiresQuietus(sourceCard);
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            GameActionView payCost = CardCostCalculator.findActivePayCostView(game).orElse(null);
                            if (!(provider instanceof CardView cv) || payCost == null) {
                                return;
                            }
                            int remBlood = payCost.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0);
                            if (remBlood <= 0) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, cv);
                            CardCostCalculator.reduceRemainingCost(game, 1, 0);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach(attachToActor))
                        .assignable(vampireWith("qui"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), aboutToSuccessfullyHunt)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.HUNT_AMOUNT, 1, "+1 hunt from Succulent Vitae")
                                .onAttach(attachToActor))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(isReady(), aboutToSuccessfullyHunt)));
    }

    /**
     * Builds {@code Suppressing Fire} ({@code 101907}): non-acting ready unlocked minion with a
     * gun; blocking minion gets -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder suppressingFire(String id) {
        BiPredicate<Game, View> hasEquippedGun = (game, subject) -> subject != null
                && subject.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && v.optionalCard()
                        .filter(c -> !Boolean.parseBoolean(c.get(Attributes.NOT_GUN)))
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                        .orElse(false));

        return ModifierCardHelpers.modifierCard(id, "Suppressing Fire", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Suppressing Fire",
                                        StandardGameActions.currentBlockAttemptActive()))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                hasEquippedGun,
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion())));
    }

    /**
     * Builds {@code Tainted Spring} ({@code 101925}): 1 blood; as an action to recruit or employ
     * an animal is announced; {@code [ani]} on success animal ally gets +1 strength or
     * damage-dealing animal retainer inflicts +1 damage; {@code [ANI]} also +1 starting life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder taintedSpring(String id) {
        BiPredicate<Game, View> recruitingOrEmployingAnimal = (game, subject) -> game != null
                && game.view().currentAction()
                .flatMap(ActionView::sourceCard)
                .flatMap(View::optionalCard)
                .map(ModifierShard3StubHelpers::isAnimalAllyOrRetainerCard)
                .orElse(false);

        return ModifierCardHelpers.modifierCard(id, "Tainted Spring", "ani", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onSuccess((game, action, eff) -> applyTaintedSpring(game, action, false)))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced(), recruitingOrEmployingAnimal)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onSuccess((game, action, eff) -> applyTaintedSpring(game, action, true)))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced(), recruitingOrEmployingAnimal)));
    }

    /**
     * Builds {@code Tangle Atropos' Hand} ({@code 101935}): 1 blood; during block attempt;
     * {@code [pot]} cancel action and unlock this vampire without locking blocker;
     * {@code [tem]} also return played action card to hand (discard down afterward);
     * {@code [TEM]} also +1 stealth during next action this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder tangleAtroposHand(String id) {
        BiPredicate<Game, View> duringBlockAttempt = allOf(
                isReady(), canPayBlood(1), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion());

        return ModifierCardHelpers.modifierCard(id, "Tangle Atropos' Hand", "tem pot", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> applyTangleAtropos(game, action, false, false)))
                        .assignable(vampireWith("pot"))
                        .usable(duringBlockAttempt))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> applyTangleAtropos(game, action, true, false)))
                        .assignable(vampireWith("tem"))
                        .usable(duringBlockAttempt))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onAttach((game, action, eff) -> applyTangleAtropos(game, action, true, true)))
                        .assignable(vampireWithSuperior("tem"))
                        .usable(duringBlockAttempt));
    }

    /**
     * Builds {@code Those Who Endure Judge} ({@code 101975}): 1 blood, Laibon with capacity > 4;
     * as action is announced, +2 votes in any referendum during this action (including blood hunts);
     * younger blocking vampire burns 1 blood before combat or the block fails and action continues
     * as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder thoseWhoEndureJudge(String id) {
        return ModifierCardHelpers.modifierCard(id, "Those Who Endure Judge", null, 1)
                .sect(Sect.LAIBON)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onAttach((game, action, eff) -> action.set("thoseWhoEndureJudgeVotes", true))
                                .onBlockedBeforeCombat((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    View blocker = action.blockingMinion().orElse(null);
                                    if (actor == null || blocker == null
                                            || !LibraryCardSupport.isYoungerVampire(game, blocker, actor)) {
                                        return;
                                    }
                                    if (blocker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(blocker, 1);
                                    } else {
                                        action.continueAfterBlock();
                                    }
                                }))
                        .assignable(allOf(vampireOfSect(Sect.LAIBON), hasMinCapacity(5)))
                        .usable(allOf(isReady(), canPayBlood(1), asActionIsAnnounced())));
    }

    /**
     * Builds {@code Transfusion} ({@code 102011}): 1 blood; {@code [nec]} post-action after
     * successful action, add 1 blood to a ready vampire; {@code [thn]} add 1 life to a ghoul or
     * 1 blood to a ready vampire; {@code [THN]} after combat if ready and dealt non-environmental
     * damage to opposing minion, add 1 transfusion counter (at 3, burn them to steal opposing
     * minion; max 1 superior per turn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder transfusion(String id) {
        EntityChoiceArgument chooseVampireOrGhoul = EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ready vampire or a ghoul to gain 1 blood or life")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.IN_PLAY)
                .selections(1, 1)
                .candidates(av -> av.game().views()
                        .filter(v -> isReadyVampireOrGhoul(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();

        BiPredicate<Game, View> hasVampireOrGhoul = (game, subject) -> game != null
                && game.views().anyMatch(v -> isReadyVampireOrGhoul(game, v));

        BiPredicate<Game, View> canPlaySupTransfusion = (game, subject) -> {
            if (game == null || subject == null
                    || game.view().optionalBoolean(TRANSFUSION_SUP_USED_THIS_TURN, false)) {
                return false;
            }
            ActionView action = game.view().currentAction().orElse(null);
            if (action == null) {
                return false;
            }
            UUID damagedId = action.optionalId(Attributes.TRANSFUSION_DAMAGED_OPPONENT).orElse(null);
            if (damagedId == null || !game.hasView(damagedId)) {
                return false;
            }
            View damaged = game.getView(damagedId);
            Region r = damaged.optionalEnum(Attributes.REGION, Region.class, null);
            return (r == Region.READY || r == Region.TORPOR) && !damaged.isContested();
        };

        ActionEffectConsumer applySupTransfusion = (game, action, eff) -> {
            game.view().set(TRANSFUSION_SUP_USED_THIS_TURN, true);
            UUID damagedId = action.optionalId(Attributes.TRANSFUSION_DAMAGED_OPPONENT).orElse(null);
            if (damagedId == null || !game.hasView(damagedId)) {
                return;
            }
            View opponent = game.getView(damagedId);
            UUID ctrlId = action.actingPlayerId();
            int updated = incrementPlayerCounter(opponent, Attributes.TRANSFUSION_COUNTERS, ctrlId, 1);
            if (updated >= 3) {
                clearPlayerCounter(opponent, Attributes.TRANSFUSION_COUNTERS, ctrlId);
                opponent.set(Attributes.CONTROLLER, ctrlId);
                game.reconcile();
            }
        };

        return ModifierCardHelpers.modifierCard(id, "Transfusion", "thn nec", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(t -> StandardGameActions.gainBloodCapped(t, 1))))
                        .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))
                        .assignable(vampireWith("nec"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                ModifierCardHelpers.outcomeIs(ActionOutcome.SUCCESSFUL),
                                existsViewMatching(allOf(isVampire(), isReady())))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(t -> {
                                            if (isVampire().test(game, t)) {
                                                StandardGameActions.gainBloodCapped(t, 1);
                                            } else {
                                                t.set(Attributes.LIFE, t.optionalInteger(Attributes.LIFE, 0) + 1);
                                            }
                                        })))
                        .argument(chooseVampireOrGhoul)
                        .assignable(vampireWith("thn"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                ModifierCardHelpers.outcomeIs(ActionOutcome.SUCCESSFUL),
                                hasVampireOrGhoul)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_post_block")
                        .name("Transfusion [THN] (After Blocked Combat)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usableAfterBlocking()
                                .onAttach(applySupTransfusion))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(1), canPlaySupTransfusion)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_post_action")
                        .name("Transfusion [THN] (After Combat Resolution)")
                        .modifier(ActionEffectDefinition.modifier()
                                .usablePostAction()
                                .onAttach(applySupTransfusion))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(1), canPlaySupTransfusion)));
    }

    /**
     * Builds {@code Trochomancy} ({@code 102026}): bleed action only; {@code [nec]} remove 13
     * cards from target Methuselah's ash heap for +1 bleed (limited); {@code [aus][nec]} remove 7
     * for +1 bleed (limited); {@code [AUS][NEC]} remove 7 for +2 bleed (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder trochomancy(String id) {
        return ModifierCardHelpers.modifierCard(id, "Trochomancy", "aus nec", 0)
                .gameAction(trochomancyMode(13, 1, vampireWith("nec")))
                .gameAction(trochomancyMode(7, 1, vampireWithAll("aus", "nec")))
                .gameAction(trochomancyMode(7, 2, vampireWithAllSuperior("aus", "nec")));
    }

    /**
     * Builds {@code Uncontrolled Impulse} ({@code 102059}): Ishtarri, 1 blood; +2 stealth; not
     * usable if any non-mandatory actions have been performed this turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder uncontrolledImpulse(String id) {
        return ModifierCardHelpers.modifierCard(id, "Uncontrolled Impulse", null, 1)
                .clan("Ishtarri")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 2, "+2 stealth from Uncontrolled Impulse"))
                        .assignable(vampireOfClan(Clan.ISHTARRI))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                canGainStealth(),
                                (game, s) -> game != null && game.view().currentAction()
                                        .map(a -> !a.optionalBoolean("hadPriorNonMandatoryAction", false))
                                        .orElse(false))));
    }

    /**
     * Builds {@code Under the Skin} ({@code 102064}): during a non-auto-passing referendum before
     * votes and ballots are cast; {@code [aus][pre]} choose a younger vampire to abstain;
     * {@code [AUS][PRE]} also lock that vampire at the end of the action if the referendum passes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder underTheSkin(String id) {
        BiPredicate<Game, View> beforeVotesWithYounger = (game, subject) -> game != null
                && subject != null
                && inReferendumBeforeVotes(game)
                && hasReadyYoungerVampire(game, subject);

        return ModifierCardHelpers.modifierCard(id, "Under the Skin", "aus pre", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.forceAbstain(tid, "Under the Skin")))))
                        .argument(StandardGameActions.youngerReadyVampireTargetArgument(Attributes.TARGET_MINION))
                        .assignable(vampireWithAll("aus", "pre"))
                        .usable(allOf(isReady(), beforeVotesWithYounger))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                av.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.forceAbstain(tid, "Under the Skin")));
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableInStandaloneReferendum()
                                .onAttach((game, action, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.forceAbstain(tid, "Under the Skin"))))
                                .onReferendumResolved((game, ref, eff) -> {
                                    if (ref.outcome().orElse(null) == ReferendumOutcome.PASSED) {
                                        eff.set("underTheSkinRefPassed", true);
                                    }
                                })
                                .onResolution((game, action, eff) -> {
                                    if (eff.optionalBoolean("underTheSkinRefPassed", false)
                                            || action.optionalBoolean("lastReferendumPassed", false)) {
                                        eff.optionalId(Attributes.TARGET_MINION)
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(target -> target.set(Attributes.LOCKED, true));
                                    }
                                }))
                        .argument(StandardGameActions.youngerReadyVampireTargetArgument(Attributes.TARGET_MINION))
                        .assignable(vampireWithAllSuperior("aus", "pre"))
                        .usable(allOf(isReady(), beforeVotesWithYounger))
                        .evaluate((game, av) -> {
                            if (game.view().currentAction().isEmpty()) {
                                av.optionalId(Attributes.TARGET_MINION)
                                        .ifPresent(tid -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.forceAbstain(tid, "Under the Skin")));
                            }
                        }));
    }

    /**
     * Builds {@code Unleash the Hounds} ({@code 102077}): bleed action only; {@code [dom]} +1
     * bleed (limited); {@code [vis]} +1 bleed (limited); {@code [VIS]} unique slave Gargoyle gets
     * +1 bleed per ready vampire of the enslaving clan you control (limited).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder unleashTheHounds(String id) {
        BiPredicate<Game, View> isUniqueSlaveGargoyle = (game, subject) -> {
            if (subject == null || !hasClan(Clan.GARGOYLE).test(game, subject)) {
                return false;
            }
            boolean unique = subject.optionalCard().map(Card::isUnique).orElse(false);
            return unique && slaveClanOf(subject) != null;
        };

        return ModifierCardHelpers.modifierCard(id, "Unleash the Hounds", "vis dom", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Unleash the Hounds"))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Unleash the Hounds"))
                        .assignable(vampireWith("vis"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    Clan slaveClan = Clan.fromName(slaveClanOf(actor)).orElse(null);
                                    int count = slaveClan == null ? 0 : (int) game.views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                            .filter(v -> !v.isContested())
                                            .filter(v -> action.actingPlayerId().equals(v.controllerId()))
                                            .filter(v -> isVampire().test(game, v))
                                            .filter(v -> hasClan(slaveClan).test(game, v))
                                            .count();
                                    eff.set(Attributes.BLEED_AMOUNT, count);
                                }))
                        .assignable(allOf(vampireWithSuperior("vis"), isUniqueSlaveGargoyle))
                        .usable(allOf(isReady(), isBleedAction())));
    }

    /**
     * Builds {@code Venenation} ({@code 102104}): 1 blood; only when blocked before block
     * resolution; {@code [ser]} put 1 corruption counter on blocker and if your counters >=
     * capacity/cost may burn them to steal blocker (no combat); {@code [SER]} costs 1 fewer blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder venenation(String id) {
        String stealPromptId = id + ":steal";

        GameActionDefinition stealPrompt = GameActionDefinitionBuilder.create(stealPromptId)
                .name("Venenation: Steal Blocking Minion")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to burn corruption counters to steal the blocking minion")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("STEAL", "Burn corruption counters and steal the blocking minion"),
                                new ArgumentPromptSpec.OptionItem("DECLINE", "Keep corruption counters and proceed to combat")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse("DECLINE");
                    if (!"STEAL".equalsIgnoreCase(choice)) {
                        return;
                    }
                    UUID blockerId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    UUID actingPlayerId = av.controllerId();
                    if (blockerId == null || actingPlayerId == null || !game.hasView(blockerId)) {
                        return;
                    }
                    View blocker = game.getView(blockerId);
                    int count = MinionActionResolvers.corruptionCounters(blocker, actingPlayerId);
                    int threshold = corruptionStealThreshold(game, blocker);
                    if (count >= threshold && count > 0) {
                        MinionActionResolvers.burnCorruptionCounters(blocker, actingPlayerId, count);
                        blocker.set(Attributes.CONTROLLER, actingPlayerId);
                        av.optionalId(Attributes.ACTION)
                                .filter(game::hasView)
                                .map(aid -> game.getView(aid, ActionView.class))
                                .ifPresent(act -> act.set(Attributes.SKIP_COMBAT_ON_BLOCK, true));
                        game.reconcile();
                    }
                })
                .build();

        ActionEffectConsumer applyVenenation = (game, action, eff) -> {
            View blocker = action.blockingMinion().orElse(null);
            if (blocker == null) {
                return;
            }
            UUID actingPlayerId = action.actingPlayerId();
            MinionActionResolvers.addCorruptionCounter(blocker, actingPlayerId, 1);
            int count = MinionActionResolvers.corruptionCounters(blocker, actingPlayerId);
            int threshold = corruptionStealThreshold(game, blocker);
            if (count >= threshold) {
                StandardGameActions.openFollowUpPrompt(
                        game,
                        stealPromptId,
                        actingPlayerId,
                        actingPlayerId,
                        action.id(),
                        Map.of(Attributes.TARGET_MINION, blocker.id().toString()));
            }
        };

        return ModifierCardHelpers.modifierCard(id, "Venenation", "ser", 1)
                .providedGameAction(stealPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach(applyVenenation))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), hasBlockingMinion())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .onlyWhenBlocked()
                                .onAttach(applyVenenation))
                        .bloodCostDelta(-1)
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(0), hasBlockingMinion())));
    }

    /**
     * Builds {@code Walk of Caine} ({@code 102138}): Blood Brothers, bleed action only;
     * {@code [san]} as bleed action is announced, choose X ready same-circle Blood Brothers you
     * control with blood >= 1 including this one, each burns 1 blood for +X bleed (limited);
     * {@code [SAN]} usable any time before resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder walkOfCaine(String id) {
        EntityChoiceArgument chooseOtherBrothers = EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                .description("Choose other ready same-circle Blood Brothers with blood to burn 1 blood for additional bleed")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(0, 10)
                .candidates(av -> av.subject()
                        .map(s -> otherReadyControlledCircleBBsWithBlood(av.game(), s))
                        .orElse(List.of()))
                .build();

        ActionEffectConsumer applyWalkOfCaine = (game, action, eff) -> {
            View actor = eff.subject().orElseGet(action::actingMinion);
            Set<UUID> toBurn = new LinkedHashSet<>();
            if (actor != null && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                toBurn.add(actor.id());
            }
            for (UUID otherId : parseUuidList(eff.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                if (game.hasView(otherId)) {
                    View other = game.getView(otherId);
                    if (other.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                        toBurn.add(otherId);
                    }
                }
            }
            int burned = 0;
            for (UUID vid : toBurn) {
                View v = game.getView(vid);
                if (v.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                    StandardGameActions.payBlood(v, 1);
                    burned++;
                }
            }
            eff.set(Attributes.BLEED_AMOUNT, burned);
        };

        return ModifierCardHelpers.modifierCard(id, "Walk of Caine", "san", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .limitedBleed()
                                .onAttach(applyWalkOfCaine))
                        .argument(chooseOtherBrothers)
                        .assignable(allOf(vampireWith("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReady(), isBleedAction(), asActionIsAnnounced(), hasRawBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .onAttach(applyWalkOfCaine))
                        .argument(chooseOtherBrothers)
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReady(), isBleedAction(), hasRawBlood(1))));
    }

    /**
     * Builds {@code Walk through Arcadia} ({@code 102140}): Malkavian antitribu, 1 blood; flip a
     * coin — heads: action is unblockable; tails: acting vampire takes 1 unpreventable
     * environmental damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder walkThroughArcadia(String id) {
        return ModifierCardHelpers.modifierCard(id, "Walk through Arcadia", null, 1)
                .clan("Malkavian antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .forbidsBlock((game, action, eff, blocker) ->
                                        eff.optionalBoolean("arcadiaUnblockable", false))
                                .onAttach((game, action, eff) -> {
                                    String forced = game.view().optionalString(WALK_THROUGH_ARCADIA_FORCED_COIN)
                                            .orElse(null);
                                    boolean heads;
                                    if ("HEADS".equalsIgnoreCase(forced)) {
                                        heads = true;
                                    } else if ("TAILS".equalsIgnoreCase(forced)) {
                                        heads = false;
                                    } else {
                                        heads = ThreadLocalRandom.current().nextBoolean();
                                    }
                                    if (heads) {
                                        eff.set("arcadiaUnblockable", true);
                                        if (action.blockingMinion().isPresent()) {
                                            action.failCurrentBlock();
                                        }
                                    } else {
                                        View actor = action.actingMinion();
                                        if (actor != null) {
                                            LibraryCardSupport.applyUnpreventableDamage(game, actor, 1);
                                        }
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.MALKAVIAN_ANTITRIBU))
                        .usable(allOf(isReady(), canPayBlood(1))));
    }

    /**
     * Builds {@code Weigh the Heart} ({@code 102168}): {@code [aus][ser]} bleed action +1 bleed
     * (limited); {@code [AUS][SER]} as a directed action is announced, on success put 1 corruption
     * counter on a minion controlled by (any of) the target Methuselah(s).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder weighTheHeart(String id) {
        String corruptPromptId = id + ":corrupt";

        GameActionDefinition corruptPrompt = GameActionDefinitionBuilder.create(corruptPromptId)
                .name("Weigh the Heart: Put Corruption Counter")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a minion controlled by the target Methuselah to receive a corruption counter")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .selections(1, 1)
                        .candidates(av -> parseUuidList(av.optionalString("weighCandidates").orElse("")))
                        .build())
                .evaluate((game, av) -> {
                    UUID chosenId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                    if (chosenId != null && game.hasView(chosenId)) {
                        MinionActionResolvers.addCorruptionCounter(game.getView(chosenId), av.controllerId(), 1);
                    }
                })
                .build();

        return ModifierCardHelpers.modifierCard(id, "Weigh the Heart", "aus ser", 0)
                .providedGameAction(corruptPrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .limitedBleed()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Weigh the Heart"))
                        .assignable(vampireWithAll("aus", "ser"))
                        .usable(allOf(isReady(), isBleedAction())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .onSuccess((game, action, eff) -> {
                                    List<UUID> candidates = targetMethuselahMinions(game, action);
                                    if (!candidates.isEmpty()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                corruptPromptId,
                                                action.actingPlayerId(),
                                                action.actingPlayerId(),
                                                action.id(),
                                                Map.of("weighCandidates", formatUuidList(candidates)));
                                    }
                                }))
                        .assignable(vampireWithAllSuperior("aus", "ser"))
                        .usable(allOf(isReady(), asActionIsAnnounced(), isDirectedAction())));
    }

    /**
     * Builds {@code Will-o'-the-Wisp} ({@code 102183}): X blood (X >= 0); {@code [chi]} allocate
     * X+1 points among 1+ minions (each gets -1 intercept per point); {@code [CHI]} as action is
     * announced, choose X-1 allies or younger vampires that cannot block or play reaction cards
     * this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder willOTheWisp(String id) {
        NumberRangeArgument chooseX = NumberRangeArgument.builder(Attributes.AMOUNT)
                .description("Choose the amount of blood to spend on Will-o'-the-Wisp")
                .min(0)
                .max(av -> av.subject().map(s -> s.optionalInteger(Attributes.BLOOD, 0)).orElse(0))
                .unit("blood")
                .build();

        AllocationArgument allocatePenalties = AllocationArgument.builder(Attributes.ALLOCATIONS)
                .description("Choose how to allocate intercept penalty points among minions")
                .targetEntityTypes(EntityType.MINION, EntityType.CARD)
                .candidates(av -> av.game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                        .filter(v -> !v.isContested())
                        .filter(v -> isMinion().test(av.game(), v))
                        .map(View::id)
                        .toList())
                .exactTotal(av -> av.optionalInteger(Attributes.AMOUNT, 0) + 1)
                .minTargets(1)
                .unit("intercept penalty")
                .build();

        AttributeEffect dynamicInterceptPenalty = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.INTERCEPT;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View provider, View host, Value<String> current) {
                if (!(host instanceof ActionView action) || provider == null) {
                    return current;
                }
                UUID blockerId = action.blockingMinionId().orElse(null);
                if (blockerId == null) {
                    return current;
                }
                Map<UUID, Integer> allocs = parsePlayerCountMap(
                        provider.optionalString(Attributes.ALLOCATIONS).orElse(""));
                int penalty = allocs.getOrDefault(blockerId, 0);
                if (penalty <= 0) {
                    return current;
                }
                int base = current != null && current.value() != null
                        ? Conversions.optionalInteger(current.value()).orElse(0)
                        : 0;
                String desc = "-" + penalty + " intercept from Will-o'-the-Wisp";
                return current != null
                        ? current.alter(String.valueOf(base - penalty), desc)
                        : Value.of(String.valueOf(base - penalty), desc);
            }
        };

        EntityChoiceArgument chooseSilencedMinions = EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                .description("Choose allies or younger vampires that cannot block or play reaction cards this action")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .minSelections(av -> {
                    int desired = Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0) - 1);
                    return Math.min(desired, eligibleWillOTheWispTargets(av).size());
                })
                .maxSelections(av -> Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0) - 1))
                .candidates(ModifierShard3StubHelpers::eligibleWillOTheWispTargets)
                .build();

        return ModifierCardHelpers.modifierCard(id, "Will-o'-the-Wisp", "chi", 0)
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .attributeEffect(dynamicInterceptPenalty))
                        .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                        .argument(chooseX)
                        .argument(allocatePenalties)
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), existsViewMatching(allOf(isMinion(), isReady())))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) ->
                                        parseUuidList(eff.optionalString(Attributes.TARGET_MINIONS).orElse(""))
                                                .contains(blocker.id()))
                                .onAttach((game, action, eff) -> {
                                    for (UUID tid : parseUuidList(
                                            eff.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                                        if (game.hasView(tid)) {
                                            TimedMinionRestrictions.apply(
                                                    game.getView(tid),
                                                    MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                    EffectDuration.END_OF_ACTION,
                                                    action.actingPlayerId(),
                                                    id);
                                        }
                                    }
                                }))
                        .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                        .argument(chooseX)
                        .argument(chooseSilencedMinions)
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), asActionIsAnnounced())));
    }

    /**
     * Builds {@code Zapaderin} ({@code 102204}): Ravnos, 1 blood; non-acting ready unlocked
     * Ravnos; allies and vampires younger than this modifying Ravnos get -1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder zapaderin(String id) {
        return ModifierCardHelpers.modifierCard(id, "Zapaderin", null, 1)
                .clan("Ravnos")
                .gameAction(GameActionDefinitionBuilder.create()
                        .modifier(ActionEffectDefinition.modifier()
                                .usableByNonActingMinion()
                                .conditionalDelta(
                                        Attributes.INTERCEPT,
                                        -1,
                                        "-1 intercept from Zapaderin",
                                        (game, action, eff) -> {
                                            View blocker = action.blockingMinion().orElse(null);
                                            View subject = eff.subject().orElse(null);
                                            if (blocker == null) {
                                                return false;
                                            }
                                            return isAlly().test(game, blocker)
                                                    || (subject != null
                                                    && LibraryCardSupport.isYoungerVampire(game, blocker, subject));
                                        }))
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))));
    }

    // ---- Shared internal helpers ----

    private static void applyScryingOfSecrets(
            Game game, ActionView action, boolean superior, String discardPromptId) {
        PlayerView target = resolveActionTargetPlayer(game, action);
        if (target == null || target.isOusted()) {
            return;
        }
        List<CardView> lib = new ArrayList<>(target.library());
        lib.sort(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)));
        int limit = Math.min(7, lib.size());
        List<UUID> bleedActions = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            CardView c = lib.get(i);
            c.set(Attributes.PRIVATE_PEEK_VIEWER, action.actingPlayerId());
            if (superior && isBleedCapableActionCard(game, c.optionalCard().orElse(null))) {
                bleedActions.add(c.id());
            }
        }
        if (superior && !bleedActions.isEmpty()) {
            StandardGameActions.openFollowUpPrompt(
                    game,
                    discardPromptId,
                    action.actingPlayerId(),
                    action.actingPlayerId(),
                    action.id(),
                    Map.of(
                            Attributes.TARGET_PLAYER, target.id().toString(),
                            "scryingCandidates", formatUuidList(bleedActions)));
        }
    }

    private static boolean isBleedCapableActionCard(Game game, Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if (type == null || !type.contains("Action")
                || type.contains("Action Modifier")
                || type.contains("Political Action")) {
            return false;
        }
        if (card.get(Card.BLEED) != null) {
            return true;
        }
        for (String gaId : card.gameActionIds()) {
            ActionDefinition ad = game.actionDefinitions().findById(gaId).orElse(null);
            if (ad != null && ad.actionKind() == ActionKind.BLEED) {
                return true;
            }
        }
        return false;
    }

    private static GameActionDefinition buildShellGameUnlockPrompt(String promptId, int maxUnlock) {
        return GameActionDefinitionBuilder.create(promptId)
                .name("Shell Game: Unlock Blood Brothers")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                        .description(maxUnlock == 1
                                ? "Choose up to 1 locked Blood Brother to unlock"
                                : "Choose up to 2 locked Blood Brothers to unlock")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .selections(0, maxUnlock)
                        .candidates(av -> parseUuidList(av.optionalString("shellGameCandidates").orElse("")))
                        .build())
                .evaluate((game, av) -> {
                    int unlocked = 0;
                    for (UUID bbId : parseUuidList(av.optionalString(Attributes.TARGET_MINIONS).orElse(""))) {
                        if (unlocked >= maxUnlock) {
                            break;
                        }
                        if (game.hasView(bbId)) {
                            View bb = game.getView(bbId);
                            if (bb.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && av.controllerId().equals(bb.controllerId())) {
                                bb.set(Attributes.LOCKED, false);
                                unlocked++;
                            }
                        }
                    }
                })
                .build();
    }

    private static void openShellGameUnlockPrompt(
            Game game, ActionView action, ActionEffectView eff, String promptId) {
        List<UUID> candidates = parseUuidList(eff.optionalString("shellGameLocked").orElse("")).stream()
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> action.actingPlayerId().equals(v.controllerId()))
                .filter(v -> v.optionalBoolean(Attributes.LOCKED, false))
                .map(View::id)
                .toList();
        if (!candidates.isEmpty()) {
            StandardGameActions.openFollowUpPrompt(
                    game,
                    promptId,
                    action.actingPlayerId(),
                    action.actingPlayerId(),
                    action.id(),
                    Map.of("shellGameCandidates", formatUuidList(candidates)));
        }
    }

    private static List<UUID> otherReadyUnlockedControlledCircleBBs(Game game, View subject) {
        if (game == null || subject == null || !hasClan(Clan.BLOOD_BROTHER).test(game, subject)) {
            return List.of();
        }
        UUID ctrlId = subject.controllerId();
        return game.views()
                .filter(v -> !v.id().equals(subject.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> !v.optionalBoolean(Attributes.LOCKED, false))
                .filter(v -> ctrlId.equals(v.controllerId()))
                .filter(v -> hasClan(Clan.BLOOD_BROTHER).test(game, v))
                .filter(v -> ActionModifier.sameBloodBrotherCircleForSanguinus(subject, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> otherReadyControlledCircleBBsWithBlood(Game game, View subject) {
        if (game == null || subject == null || !hasClan(Clan.BLOOD_BROTHER).test(game, subject)) {
            return List.of();
        }
        UUID ctrlId = subject.controllerId();
        return game.views()
                .filter(v -> !v.id().equals(subject.id()))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> ctrlId.equals(v.controllerId()))
                .filter(v -> v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                .filter(v -> hasClan(Clan.BLOOD_BROTHER).test(game, v))
                .filter(v -> ActionModifier.sameBloodBrotherCircleForSanguinus(subject, v))
                .map(View::id)
                .toList();
    }

    private static void openShroudsightPrompt(
            Game game, ActionView action, boolean superior, String topPromptId) {
        PlayerView ctrl = action.actingPlayer();
        if (ctrl == null || ctrl.isOusted()) {
            return;
        }
        Set<UUID> candidateIds = new LinkedHashSet<>();
        action.sourceCardId().ifPresent(candidateIds::add);
        if (superior) {
            candidateIds.addAll(action.cardsPlayedByActor());
        }
        List<UUID> inAshHeap = candidateIds.stream()
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                .filter(v -> ctrl.id().equals(v.ownerId()))
                .map(View::id)
                .toList();
        if (!inAshHeap.isEmpty()) {
            StandardGameActions.openFollowUpPrompt(
                    game,
                    topPromptId,
                    ctrl.id(),
                    ctrl.id(),
                    action.id(),
                    Map.of("shroudsightCandidates", formatUuidList(inAshHeap)));
        }
    }

    private static void applySirensLure(Game game, ActionView action, ActionEffectView eff, boolean lockSubject) {
        View subject = eff.subject().orElse(null);
        View blocker = action.blockingMinion().orElse(null);
        if (subject != null && lockSubject) {
            subject.set(Attributes.LOCKED, true);
        }
        if (blocker != null) {
            blocker.set(Attributes.LOCKED, true);
        }
        if (subject != null && blocker != null) {
            game.view().set(Attributes.QUEUED_COMBAT_ACTING, subject.id());
            game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, blocker.id());
            game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, action.id());
            game.view().set("queuedCombatAfterAction", true);
        }
        action.failCurrentBlock();
    }

    private static void attachSleepUnseen(Game game, ActionView action, ActionEffectView eff, String level) {
        View actor = action.actingMinion();
        View card = eff.optionalId(Attributes.SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (actor != null && card != null) {
            card.set(Attributes.CONTROLLER, actor.controllerId());
            card.setEffectLevel(level);
            card.moveTo(Region.IN_PLAY);
            actor.attachView(card);
            game.reconcile();
        }
    }

    private static void applyTaintedSpring(Game game, ActionView action, boolean superior) {
        View source = action.sourceCard().orElse(null);
        if (source == null) {
            return;
        }
        Card card = source.optionalCard().orElse(null);
        if (!isAnimalAllyOrRetainerCard(card)) {
            return;
        }
        if (card.isAlly()) {
            source.set(Attributes.STRENGTH, source.optionalInteger(Attributes.STRENGTH, 0) + 1);
        } else {
            source.set("retainerDamageBonus", source.optionalInteger("retainerDamageBonus", 0) + 1);
        }
        if (superior) {
            int life = source.optionalInteger(Attributes.LIFE, 0);
            int startingLife = source.optionalInteger(Attributes.STARTING_LIFE, life);
            source.set(Attributes.LIFE, life + 1);
            source.set(Attributes.STARTING_LIFE, startingLife + 1);
        }
    }

    private static void applyTangleAtropos(
            Game game, ActionView action, boolean returnActionCard, boolean grantNextStealth) {
        View actor = action.actingMinion();
        if (actor != null) {
            actor.set(Attributes.LOCKED, false);
            if (grantNextStealth) {
                actor.set(Attributes.NEXT_ACTION_STEALTH_BONUS,
                        actor.optionalInteger(Attributes.NEXT_ACTION_STEALTH_BONUS, 0) + 1);
            }
        }
        if (returnActionCard) {
            action.sourceCard().ifPresent(source -> {
                Region r = source.optionalEnum(Attributes.REGION, Region.class, null);
                boolean isCardFromHand = source.optionalCard().map(c -> !c.isCrypt()).orElse(false);
                if (isCardFromHand && (r == Region.AS_IS_PLAYED || r == Region.ASH_HEAP)) {
                    PlayerView owner = game.view().player(source.ownerId());
                    if (owner != null && !owner.isOusted()) {
                        source.set(Attributes.INDEX, owner.hand().size());
                        source.moveTo(Region.HAND);
                        owner.reconcile();
                        if (owner.hand().size() > owner.effectiveHandSize()) {
                            owner.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                        }
                    }
                }
            });
        }
        action.endImmediatelyUnsuccessfully();
    }

    private static GameActionDefinitionBuilder trochomancyMode(
            int removeCount, int bleedBonus, BiPredicate<Game, View> assignable) {
        EntityChoiceArgument chooseAshCards = EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose " + removeCount + " cards from the target Methuselah's ash heap to remove")
                .entityTypes(EntityType.CARD)
                .regions(Region.ASH_HEAP)
                .selections(removeCount, removeCount)
                .candidates(av -> targetBleedAshHeap(av.game()).stream().map(View::id).toList())
                .build();

        return GameActionDefinitionBuilder.create()
                .modifier(ActionEffectDefinition.modifier()
                        .limitedBleed()
                        .delta(Attributes.BLEED_AMOUNT, bleedBonus,
                                "+" + bleedBonus + " bleed from Trochomancy")
                        .onAttach((game, action, eff) -> {
                            PlayerView target = resolveActionTargetPlayer(game, action);
                            for (UUID cid : parseUuidList(eff.optionalString(Attributes.TARGET_CARD).orElse(""))) {
                                if (game.hasView(cid)) {
                                    View card = game.getView(cid);
                                    if (card.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP) {
                                        card.moveTo(Region.REMOVED);
                                    }
                                }
                            }
                            if (target != null) {
                                target.reconcile();
                            }
                        }))
                .argument(chooseAshCards)
                .assignable(assignable)
                .usable(allOf(
                        isReady(),
                        isBleedAction(),
                        (game, s) -> targetBleedAshHeap(game).size() >= removeCount));
    }

    private static List<CardView> targetBleedAshHeap(Game game) {
        if (game == null) {
            return List.of();
        }
        ActionView action = game.view().currentAction().orElse(null);
        PlayerView target = resolveActionTargetPlayer(game, action);
        return target != null && !target.isOusted() ? target.ashHeap() : List.of();
    }

    private static List<UUID> targetMethuselahMinions(Game game, ActionView action) {
        Set<UUID> targetPlayers = new LinkedHashSet<>();
        action.effectiveTargetPlayerId().ifPresent(targetPlayers::add);
        action.targetMinion().ifPresent(m -> targetPlayers.add(m.controllerId()));
        action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .map(View::controllerId)
                .ifPresent(targetPlayers::add);
        if (targetPlayers.isEmpty()) {
            return List.of();
        }
        return game.views()
                .filter(v -> {
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return (r == Region.READY || r == Region.TORPOR) && !v.isContested();
                })
                .filter(v -> targetPlayers.contains(v.controllerId()))
                .filter(v -> isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleWillOTheWispTargets(GameActionView av) {
        if (av == null) {
            return List.of();
        }
        Game game = av.game();
        View actor = av.subject().orElse(null);
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isContested())
                .filter(v -> isAlly().test(game, v)
                        || (actor != null && LibraryCardSupport.isYoungerVampire(game, v, actor)))
                .map(View::id)
                .toList();
    }

    private static boolean inReferendumBeforeVotes(Game game) {
        return game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.PRE_POLLING
                        || ref.state() == ReferendumState.POLLING)
                .filter(ref -> !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                .filter(ref -> ref.castVotes().isEmpty() && ref.castBallots().isEmpty())
                .isPresent();
    }

    private static boolean hasReadyYoungerVampire(Game game, View actor) {
        return game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isContested()
                        && LibraryCardSupport.isYoungerVampire(game, v, actor));
    }

    private static boolean isWraithView(View view) {
        if (view == null) {
            return false;
        }
        return view.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return sub != null && sub.toLowerCase(Locale.ROOT).contains("wraith");
                })
                .orElse(false);
    }

    private static boolean isWraithAllyOrRetainerCard(Card card) {
        if (card == null) {
            return false;
        }
        String sub = card.get(Card.SUBTYPE);
        if (sub == null || !sub.toLowerCase(Locale.ROOT).contains("wraith")) {
            return false;
        }
        return card.isAlly() || "Retainer".equalsIgnoreCase(card.get(Card.TYPE));
    }

    private static boolean isAnimalAllyOrRetainerCard(Card card) {
        if (card == null) {
            return false;
        }
        String sub = card.get(Card.SUBTYPE);
        if (sub == null || !sub.toLowerCase(Locale.ROOT).contains("animal")) {
            return false;
        }
        return card.isAlly() || "Retainer".equalsIgnoreCase(card.get(Card.TYPE));
    }

    private static boolean isReadyVampireOrGhoul(Game game, View v) {
        if (v == null || v.isContested()) {
            return false;
        }
        Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
        if (r == Region.READY && isVampire().test(game, v)) {
            return true;
        }
        boolean isGhoul = v.optionalCard()
                .map(c -> {
                    String sub = c.get(Card.SUBTYPE);
                    return sub != null && sub.toLowerCase(Locale.ROOT).contains("ghoul");
                })
                .orElse(false);
        return isGhoul && (r == Region.READY || r == Region.IN_PLAY);
    }

    private static boolean cardRequiresQuietus(Card card) {
        return card != null && card.get(Disciplines.QUIETUS) != null;
    }

    private static String slaveClanOf(View view) {
        if (view == null) {
            return null;
        }
        String entityClan = view.optionalString(Card.SLAVE_CLAN).orElse(null);
        if (entityClan != null && !entityClan.isBlank()) {
            return entityClan;
        }
        return view.optionalCard()
                .map(c -> c.get(Card.SLAVE_CLAN))
                .filter(s -> s != null && !s.isBlank())
                .orElse(null);
    }

    private static int corruptionStealThreshold(Game game, View minion) {
        if (isVampire().test(game, minion)) {
            return minion.integerValue(Attributes.CAPACITY, 0).value();
        }
        Card card = minion.optionalCard().orElse(null);
        if (card == null) {
            return 1;
        }
        int blood = Conversions.optionalInteger(card.get(Card.BLOOD_COST)).orElse(0);
        int pool = Conversions.optionalInteger(card.get(Card.POOL_COST)).orElse(0);
        return Math.max(0, blood + pool);
    }

    private static PlayerView resolveActionTargetPlayer(Game game, ActionView action) {
        if (game == null || action == null) {
            return null;
        }
        return action.targetPlayer()
                .or(() -> action.effectiveTargetPlayerId()
                        .filter(game::hasView)
                        .map(pid -> game.getView(pid, PlayerView.class)))
                .orElse(null);
    }

    private static int incrementPlayerCounter(View target, String attr, UUID playerId, int delta) {
        Map<UUID, Integer> map = parsePlayerCountMap(target.optionalString(attr).orElse(""));
        int next = map.merge(playerId, delta, Integer::sum);
        writePlayerCountMap(target, attr, map);
        return next;
    }

    private static void clearPlayerCounter(View target, String attr, UUID playerId) {
        Map<UUID, Integer> map = parsePlayerCountMap(target.optionalString(attr).orElse(""));
        map.remove(playerId);
        writePlayerCountMap(target, attr, map);
    }

    private static void writePlayerCountMap(View target, String attr, Map<UUID, Integer> map) {
        String serialized = map.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(Collectors.joining(","));
        target.set(attr, serialized.isEmpty() ? null : serialized);
    }

    private static Map<UUID, Integer> parsePlayerCountMap(String raw) {
        Map<UUID, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",")) {
            String trimmed = entry.trim();
            int sep = trimmed.indexOf(':');
            if (sep <= 0 || sep >= trimmed.length() - 1) {
                continue;
            }
            try {
                UUID id = UUID.fromString(trimmed.substring(0, sep).trim());
                int count = Integer.parseInt(trimmed.substring(sep + 1).trim());
                if (count > 0) {
                    result.merge(id, count, Integer::sum);
                }
            } catch (IllegalArgumentException ignored) {
                // ignore malformed entry
            }
        }
        return result;
    }

    private static List<UUID> parseUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                result.add(UUID.fromString(trimmed));
            } catch (IllegalArgumentException ignored) {
                // ignore invalid token
            }
        }
        return result;
    }

    private static String formatUuidList(Collection<UUID> ids) {
        return ids.stream().map(UUID::toString).collect(Collectors.joining(","));
    }

    private static void reindexRegion(List<CardView> cards) {
        List<CardView> sorted = new ArrayList<>(cards);
        sorted.sort(Comparator.comparingInt(c -> c.optionalInteger(Attributes.INDEX, 0)));
        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).set(Attributes.INDEX, i);
        }
    }
}
