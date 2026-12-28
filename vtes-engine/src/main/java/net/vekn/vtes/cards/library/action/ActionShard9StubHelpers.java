package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Helper builders implementing all stubbed and complex Action cards in Action Shard 9
 * ({@link ActionCardsUtoZ}, cards {@code U} through {@code Z}).
 */
final class ActionShard9StubHelpers {

    private ActionShard9StubHelpers() {
    }

    // =========================================================================
    // 1. 102056 Unburdening the Bestial Soul
    // =========================================================================

    /**
     * Builds {@code Unburdening the Bestial Soul} ({@code 102056}):
     * {@code [ani]} +1 stealth undirected move 1+ blood from actor to another in-play vampire;
     * {@code [obe]} as {@code [ani]} + unlock actor;
     * {@code [OBE]} 0 stealth {@code (D)} attach to ready ally or younger vampire (cannot act,
     * block, or play reaction cards; during attached minion's unlock phase, burn this card unless
     * the acting vampire burns 2 blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder unburdeningTheBestialSoul(String id) {
        String upkeepPromptId = id + ":upkeep";
        BiPredicate<View, View> otherInPlayVampire = (actor, v) -> v != null
                && actor != null
                && !v.id().equals(actor.id())
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(actor.game(), v);
        BiPredicate<View, View> allyOrYoungerVampire = (actor, v) -> v != null
                && actor != null
                && !v.id().equals(actor.id())
                && isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && (isAlly().test(actor.game(), v)
                || (isVampire().test(actor.game(), v)
                && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor)));

        return CardBuilder.create(id)
                .name("Unburdening the Bestial Soul")
                .type(CardTypes.ACTION)
                .disciplines("obe ani")
                .attributeEffect(Attributes.CANNOT_ACT, "true")
                .attributeEffect(Attributes.CANNOT_BLOCK, "true")
                .attributeEffect(Attributes.CANNOT_PLAY_REACTION_CARDS, "true")
                .gameAction(unburdeningMoveBloodAction(vampireWith("ani"), false, otherInPlayVampire))
                .gameAction(unburdeningMoveBloodAction(vampireWith("obe"), true, otherInPlayVampire))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    View card = action.sourceCard().orElse(null);
                                    if (actor == null || target == null || card == null
                                            || !allyOrYoungerVampire.test(actor, target)) {
                                        return;
                                    }
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.set(Attributes.UNBURDENING_CASTER_ID, actor.id());
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    game.view().fireTriggersNow(TriggerContext.of(
                                            TriggerType.CARD_ENTER_PLAY, card.id()));
                                    action.actingPlayer().reconcile();
                                    game.reconcile();
                                    game.view().appendCurrentActionLogDetail(
                                            "attached Unburdening the Bestial Soul to "
                                                    + target.optionalCard().map(Card::name).orElse("minion"));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready ally or younger vampire")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> allyOrYoungerVampire.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                                && game.views().anyMatch(v -> allyOrYoungerVampire.test(subject, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_upkeep")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST_CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> {
                                    View host = src.attachedTo().orElse(null);
                                    if (host == null || !host.isInPlay()) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                        return;
                                    }
                                    if (!host.controllerId().equals(game.view().activePlayerId())) {
                                        return;
                                    }
                                    View caster = src.optionalId(Attributes.UNBURDENING_CASTER_ID)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> c.isInPlay() && !c.isAnyContested())
                                            .orElse(null);
                                    if (caster == null || caster.optionalInteger(Attributes.BLOOD, 0) < 2) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                        game.view().appendCurrentActionLogDetail(
                                                "Unburdening the Bestial Soul burned (caster unable to burn 2 blood)");
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, upkeepPromptId, caster.controllerId(), src.id(), null);
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(upkeepPromptId)
                        .name("Unburdening the Bestial Soul: Unlock Phase Upkeep")
                        .use()
                        .allowOutOfTurn()
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 2 blood from the caster to keep Unburdening the Bestial Soul")
                                .options(av -> List.of(
                                        new ArgumentPromptSpec.OptionItem(
                                                "BURN_2_BLOOD", "Burn 2 blood to keep Unburdening the Bestial Soul"),
                                        new ArgumentPromptSpec.OptionItem(
                                                "BURN_CARD", "Burn Unburdening the Bestial Soul")))
                                .build())
                        .evaluate((game, av) -> {
                            View card = av.subject().orElse(null);
                            if (card == null || !card.isInPlay()) {
                                return;
                            }
                            String choice = av.optionalString(Attributes.OPTION).orElse("BURN_CARD");
                            View caster = card.optionalId(Attributes.UNBURDENING_CASTER_ID)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> c.isInPlay() && !c.isAnyContested())
                                    .orElse(null);
                            if ("BURN_2_BLOOD".equals(choice)
                                    && caster != null
                                    && caster.optionalInteger(Attributes.BLOOD, 0) >= 2) {
                                StandardGameActions.payBlood(caster, 2);
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "burned 2 blood to maintain Unburdening the Bestial Soul");
                            } else {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "burned Unburdening the Bestial Soul");
                            }
                        }));
    }

    private static GameActionDefinitionBuilder unburdeningMoveBloodAction(
            BiPredicate<Game, View> assignable,
            boolean unlockActor,
            BiPredicate<View, View> otherInPlayVampire) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (actor == null || !actor.isInPlay() || actor.isAnyContested()) {
                                return;
                            }
                            if (target != null && otherInPlayVampire.test(actor, target)) {
                                int requested = action.optionalInteger(Attributes.AMOUNT, 1);
                                int move = Math.min(Math.max(0, requested),
                                        actor.optionalInteger(Attributes.BLOOD, 0));
                                if (move > 0) {
                                    StandardGameActions.payBlood(actor, move);
                                    StandardGameActions.gainBloodCapped(target, move);
                                    game.view().appendCurrentActionLogDetail(
                                            "moved " + move + " blood to "
                                                    + target.optionalCard().map(Card::name).orElse("vampire"));
                                }
                            }
                            if (unlockActor && actor.isInPlay() && !actor.isAnyContested()) {
                                actor.set(Attributes.LOCKED, false);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose another vampire to move blood to")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR)
                        .candidates(av -> {
                            View actor = av.subject().orElse(null);
                            if (actor == null) {
                                return List.of();
                            }
                            return av.game().views()
                                    .filter(v -> otherInPlayVampire.test(actor, v))
                                    .map(View::id)
                                    .toList();
                        })
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose amount of blood to move")
                        .min(av -> 1)
                        .max(av -> av.subject()
                                .map(a -> Math.max(1, a.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(1))
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), (game, subject) -> subject != null
                        && game.views().anyMatch(v -> otherInPlayVampire.test(subject, v))))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 2. 102063 Under Siege (Remediated)
    // =========================================================================

    /**
     * Builds {@code Under Siege} ({@code 102063}): Sabbat, unique, 1 pool, +1 stealth undirected;
     * requires a titled Sabbat vampire; enters play with 3 counters; once each action a controlled
     * Sabbat vampire can burn 1 counter to unlock and attempt to block with +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder underSiege(String id) {
        return CardBuilder.create(id)
                .name("Under Siege")
                .type(CardTypes.ACTION)
                .sect(Sect.SABBAT)
                .unique()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .requiredSect(Sect.SABBAT)
                                .requiresTitled(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .ifPresent(card -> {
                                            PlayerView player = action.actingPlayer();
                                            card.set(Attributes.CONTROLLER, player.id());
                                            card.set(Attributes.COUNTERS, 3);
                                            card.moveTo(Region.IN_PLAY);
                                            player.attachView(card);
                                            game.checkContest(card);
                                            card.syncProvidedGameActions();
                                            game.view().fireTriggersNow(TriggerContext.of(
                                                    TriggerType.CARD_ENTER_PLAY, card.id()));
                                            player.reconcile();
                                            game.reconcile();
                                        })))
                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":block")
                        .name("Under Siege: Burn 1 Counter to Unlock and Block with +1 Intercept")
                        .use()
                        .allowOutOfTurn()
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject != null && !subject.isAnyContested(),
                                hasActiveAction(),
                                not(inWindow(GameWindow.CANCEL_WINDOW)),
                                not(hasActiveCombat()),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty(),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCK_ATTEMPT),
                                hasImpulse(),
                                not(isActingPlayer()),
                                (game, subject) -> {
                                    if (game == null || subject == null) {
                                        return false;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null || action.isUsedInAction(id)) {
                                        return false;
                                    }
                                    if (action.state() == ActionState.BLOCK_ATTEMPT) {
                                        // [ANK 20181122-2]: Can be used by a vampire already attempting to block.
                                        return action.blockingMinionId()
                                                .map(subject.id()::equals)
                                                .orElse(false);
                                    }
                                    UUID ctrlId = subject.controllerId();
                                    // [LSJ 20010714-2], [ANK 20180623]: Respect normal block restrictions and costs.
                                    return !action.hasDeclinedBlocks(ctrlId)
                                            && !action.hasAttemptedBlock(subject.id())
                                            && !action.isBlockingForbidden(subject)
                                            && action.canMinionPayBlockAttemptCosts(subject)
                                            && (action.currentBlockingPlayerId()
                                            .map(ctrlId::equals)
                                            .orElse(false)
                                            || (action.isCrossTableBlockWindowOpen()
                                            && !action.isNormalBlockingPlayer(ctrlId)
                                            && action.allowsPassiveCrossTableBlock(subject)));
                                }))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && provider.controllerId().equals(subject.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject()
                                .ifPresent(vamp -> game.view().currentAction()
                                        .ifPresent(action -> {
                                            action.markUsedInAction(id);
                                            int remaining = card.optionalInteger(Attributes.COUNTERS, 0) - 1;
                                            if (remaining <= 0) {
                                                card.set(Attributes.COUNTERS, 0);
                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                            } else {
                                                card.set(Attributes.COUNTERS, remaining);
                                            }
                                            vamp.set(Attributes.LOCKED, false);
                                            if (action.state() == ActionState.SELECT_BLOCKERS) {
                                                action.declareBlockFromReaction(vamp);
                                            }
                                            action.set(Attributes.INTERCEPT,
                                                    action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                                            game.view().appendActionLogDetail(
                                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                    "burned 1 counter from Under Siege (+1 intercept)");
                                        })))));
    }

    // =========================================================================
    // 3. 102067 Undue Influence
    // =========================================================================

    /**
     * Builds {@code Undue Influence} ({@code 102067}): Anarch, +1 stealth, requires at least 1
     * uncontrolled vampire ({@code [LSJ 20060623]}), affected by BCAN on all 3 modes
     * ({@code [ANK 20240118-2] [LSJ 20060414]}):
     * {@code [chi]} {@code (D)} move 1 blood from any uncontrolled crypt card to chosen vampire;
     * {@code [pre]} {@code (D)} bleed and if successful add 1 blood to chosen vampire;
     * {@code [qui]} add 1 blood to chosen vampire and move to ready if blood &ge; capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder undueInfluence(String id) {
        return CardBuilder.create(id)
                .name("Undue Influence")
                .type(CardTypes.ACTION)
                .sect(Sect.ANARCH)
                .disciplines("chi pre qui")
                // [chi]: (D) Move 1 blood from a crypt card in any uncontrolled region to chosen vampire.
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .affectsUncontrolledVampire()
                                .directed((game, action) -> {
                                    if (game == null || action == null) {
                                        return true;
                                    }
                                    UUID srcId = action.optionalId(Attributes.TARGET_CARD_2).orElse(null);
                                    if (srcId != null && game.hasView(srcId)) {
                                        View src = game.getView(srcId);
                                        UUID srcCtrl = src.controllerId();
                                        if (!srcCtrl.equals(action.actingPlayerId())) {
                                            action.set(Attributes.TARGET_PLAYER, srcCtrl);
                                            return true;
                                        }
                                    }
                                    return false;
                                })
                                .resolveAction((game, action) -> {
                                    UUID chosenId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
                                    UUID srcId = action.optionalId(Attributes.TARGET_CARD_2).orElse(null);
                                    if (chosenId == null || srcId == null
                                            || !game.hasView(chosenId) || !game.hasView(srcId)) {
                                        return;
                                    }
                                    View chosen = game.getView(chosenId);
                                    View src = game.getView(srcId);
                                    if (chosen.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                            || src.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                            || !action.actingPlayerId().equals(chosen.controllerId())) {
                                        return;
                                    }
                                    int srcBlood = src.optionalInteger(Attributes.BLOOD, 0);
                                    if (srcBlood >= 1) {
                                        StandardGameActions.payBlood(src, 1);
                                        chosen.set(Attributes.BLOOD, chosen.optionalInteger(Attributes.BLOOD, 0) + 1);
                                        game.view().appendCurrentActionLogDetail(
                                                "moved 1 blood to uncontrolled vampire "
                                                        + chosen.optionalCard().map(Card::name).orElse("vampire"));
                                    }
                                }))
                        .argument(ownUncontrolledVampireArg())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose an uncontrolled crypt card to move 1 blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                                    return av.game().views()
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.UNCONTROLLED
                                                    && v.optionalCard().map(Card::isCrypt).orElse(false)
                                                    && v.optionalInteger(Attributes.BLOOD, 0) >= 1
                                                    && (chosenId == null || !chosenId.equals(v.id())))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> hasUndueInfluenceChiPair(game, subject)))
                        .usable(StandardGameActions.handProviderUsable()))
                // [pre]: (D) Bleed. If successful, add 1 blood to chosen uncontrolled vampire.
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .bleed()
                                .affectsUncontrolledVampire()
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveBleedAction(game, action);
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.UNCONTROLLED
                                                    && action.actingPlayerId().equals(v.controllerId()))
                                            .ifPresent(chosen -> {
                                                chosen.set(Attributes.BLOOD,
                                                        chosen.optionalInteger(Attributes.BLOOD, 0) + 1);
                                                game.view().appendCurrentActionLogDetail(
                                                        "added 1 blood to uncontrolled vampire "
                                                                + chosen.optionalCard().map(Card::name)
                                                                .orElse("vampire"));
                                            });
                                }))
                        .argument(ownUncontrolledVampireArg())
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && !ownUncontrolledVampires(game, subject.controllerId()).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                // [qui]: Add 1 blood to chosen uncontrolled vampire; if blood >= capacity, move to ready.
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .affectsUncontrolledVampire()
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.UNCONTROLLED
                                                && action.actingPlayerId().equals(v.controllerId()))
                                        .ifPresent(chosen -> {
                                            int newBlood = chosen.optionalInteger(Attributes.BLOOD, 0) + 1;
                                            chosen.set(Attributes.BLOOD, newBlood);
                                            int cap = ActionCardHelpers.capacityOf(chosen);
                                            if (cap > 0 && newBlood >= cap) {
                                                chosen.set(Attributes.LOCKED, false);
                                                chosen.moveTo(Region.READY);
                                                game.checkContest(chosen);
                                                game.checkTitleContest(chosen);
                                                chosen.syncProvidedGameActions();
                                                game.view().fireTriggersNow(TriggerContext.of(
                                                        TriggerType.CARD_ENTER_PLAY, chosen.id()));
                                                action.actingPlayer().reconcile();
                                                game.reconcile();
                                                game.view().appendCurrentActionLogDetail(
                                                        "added 1 blood and moved "
                                                                + chosen.optionalCard().map(Card::name)
                                                                .orElse("vampire") + " to ready region");
                                            } else {
                                                game.view().appendCurrentActionLogDetail(
                                                        "added 1 blood to uncontrolled vampire "
                                                                + chosen.optionalCard().map(Card::name)
                                                                .orElse("vampire"));
                                            }
                                        })))
                        .argument(ownUncontrolledVampireArg())
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && !ownUncontrolledVampires(game, subject.controllerId()).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static List<View> ownUncontrolledVampires(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && controllerId.equals(v.controllerId())
                        && v.optionalCard().map(Card::isVampire).orElse(false))
                .toList();
    }

    private static boolean hasUndueInfluenceChiPair(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        List<View> own = ownUncontrolledVampires(game, subject.controllerId());
        if (own.isEmpty()) {
            return false;
        }
        return own.stream().anyMatch(chosen -> game.views().anyMatch(src ->
                src.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && src.optionalCard().map(Card::isCrypt).orElse(false)
                        && src.optionalInteger(Attributes.BLOOD, 0) >= 1
                        && !src.id().equals(chosen.id())));
    }

    private static EntityChoiceArgument ownUncontrolledVampireArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a vampire in your uncontrolled region")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.UNCONTROLLED)
                .candidates(av -> ownUncontrolledVampires(av.game(), av.controllerId()).stream()
                        .map(View::id)
                        .toList())
                .build();
    }

    // =========================================================================
    // 4. 102076 Unleash Hell's Fury
    // =========================================================================

    /**
     * Builds {@code Unleash Hell's Fury} ({@code 102076}): Daimoinon, unique, 2 pool, burn option,
     * requires an infernal vampire; {@code [dai]} +1 stealth undirected put in play; {@code [DAI]}
     * as above + unlock actor; provided block ability acting as a virtual 9-capacity 0-blood
     * infernal vampire with +2 intercept that inflicts 1 unpreventable environmental aggravated
     * damage and burns on successful block (pre-{@code ACTION_BLOCKED}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder unleashHellsFury(String id) {
        return CardBuilder.create(id)
                .name("Unleash Hell's Fury")
                .type(CardTypes.ACTION)
                .unique()
                .disciplines("dai")
                .poolCost(2)
                .burnOption()
                .gameAction(unleashHellsFuryPlayAction(vampireWith("dai"), false))
                .gameAction(unleashHellsFuryPlayAction(vampireWithSuperior("dai"), true))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":block")
                        .name("Unleash Hell's Fury: Attempt to Block (+2 Intercept)")
                        .inPlayProvidedAbility()
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !(subject instanceof PlayerView player)) {
                                return false;
                            }
                            if (!provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !player.id().equals(provider.controllerId())) {
                                return false;
                            }
                            if (game.view().currentGameAction().isPresent()
                                    || inWindow(GameWindow.CANCEL_WINDOW).test(game, player)
                                    || hasActiveCombat().test(game, player)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || action.state() != ActionState.SELECT_BLOCKERS
                                    || action.actingPlayerId().equals(player.id())) {
                                return false;
                            }
                            if (!action.impulsePlayerId().map(player.id()::equals).orElse(false)) {
                                return false;
                            }
                            // Only actions directed at controller or a card controller controls.
                            boolean directedAtController = action.isDirected()
                                    && (action.effectiveTargetPlayerId().map(player.id()::equals).orElse(false)
                                    || action.targetPlayerIds().contains(player.id()));
                            if (!directedAtController) {
                                return false;
                            }
                            if (!action.currentBlockingPlayerId().map(player.id()::equals).orElse(false)) {
                                return false;
                            }
                            // [LSJ 20100210]: Can attempt to block even if locked.
                            // [ANK 20230226] [LSJ 19970707]: Virtual 0-blood vampire cost check.
                            return !action.hasDeclinedBlocks(player.id())
                                    && !action.hasAttemptedBlock(provider.id())
                                    && !action.isBlockingForbidden(provider)
                                    && action.canMinionPayBlockAttemptCosts(provider);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(card ->
                                game.view().currentAction().ifPresent(action -> {
                                    action.declareBlockFromReaction(card);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "Unleash Hell's Fury attempted to block (+2 intercept)");
                                }))));
    }

    private static GameActionDefinitionBuilder unleashHellsFuryPlayAction(
            BiPredicate<Game, View> discReq, boolean unlockActor) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                            PlayerView player = action.actingPlayer();
                            card.set(Attributes.CONTROLLER, player.id());
                            card.moveTo(Region.IN_PLAY);
                            player.attachView(card);
                            game.checkContest(card);
                            card.syncProvidedGameActions();
                            game.view().fireTriggersNow(TriggerContext.of(
                                    TriggerType.CARD_ENTER_PLAY, card.id()));
                            if (unlockActor && action.actingMinion().isInPlay()
                                    && !action.actingMinion().isAnyContested()) {
                                action.actingMinion().set(Attributes.LOCKED, false);
                            }
                            player.reconcile();
                            game.reconcile();
                        })))
                .assignable(allOf(discReq, isInfernal()))
                .usable(readyWithPool(2))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 5. 102082 Unwholesome Bond
    // =========================================================================

    /**
     * Builds {@code Unwholesome Bond} ({@code 102082}): Sanguinus, +1 stealth undirected:
     * {@code [san]} actor gains {@code X + 1} blood where {@code X} is ready, unlocked Blood
     * Brothers of the same circle; {@code [SAN]} add 1 blood to each Blood Brother in own
     * uncontrolled region of the same circle (wildcard circle actors such as Angelo choose one
     * circle or one unique-circle uncontrolled Blood Brother per {@code [LSJ 20050927] [ANK 20211113]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder unwholesomeBond(String id) {
        String chooseInfPrompt = id + ":choose_circle_inf";
        String chooseSupPrompt = id + ":choose_circle_sup";
        return CardBuilder.create(id)
                .name("Unwholesome Bond")
                .type(CardTypes.ACTION)
                .disciplines("san")
                // [san]: Gain X+1 blood (X = ready unlocked uncontested Blood Brothers of same circle).
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    if (actor == null || !actor.isInPlay() || actor.isAnyContested()) {
                                        return;
                                    }
                                    if (isWildcardCircleActor(game, actor)) {
                                        Map<String, List<View>> buckets = groupBloodBrothersByCircle(
                                                readyUnlockedBloodBrothers(game));
                                        if (buckets.size() > 1) {
                                            StandardGameActions.openFollowUpPrompt(
                                                    game, chooseInfPrompt, action.actingPlayerId(),
                                                    actor.id(), action.id());
                                            return;
                                        }
                                        int x = buckets.isEmpty() ? 0 : buckets.values().iterator().next().size();
                                        applyUnwholesomeBondGain(game, actor, x);
                                        return;
                                    }
                                    int x = (int) readyUnlockedBloodBrothers(game).stream()
                                            .filter(v -> sameExplicitCircle(actor, v))
                                            .count();
                                    applyUnwholesomeBondGain(game, actor, x);
                                }))
                        .assignable(vampireWith("san"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                // [SAN]: Add 1 blood to each Blood Brother of same circle in controller's uncontrolled region.
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    if (actor == null || !actor.isInPlay() || actor.isAnyContested()) {
                                        return;
                                    }
                                    List<View> ownUnc = uncontrolledBloodBrothers(game, action.actingPlayerId());
                                    if (isWildcardCircleActor(game, actor)) {
                                        Map<String, List<View>> buckets = groupBloodBrothersByCircle(ownUnc);
                                        if (buckets.size() > 1) {
                                            StandardGameActions.openFollowUpPrompt(
                                                    game, chooseSupPrompt, action.actingPlayerId(),
                                                    actor.id(), action.id());
                                            return;
                                        }
                                        if (!buckets.isEmpty()) {
                                            addBloodToUncontrolledList(game, buckets.values().iterator().next());
                                        }
                                        return;
                                    }
                                    List<View> matching = ownUnc.stream()
                                            .filter(v -> sameExplicitCircle(actor, v))
                                            .toList();
                                    addBloodToUncontrolledList(game, matching);
                                }))
                        .assignable(vampireWithSuperior("san"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(chooseInfPrompt)
                        .name("Unwholesome Bond: Choose Blood Brother Circle")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a Blood Brothers circle to count")
                                .options(av -> circleBucketOptions(
                                        groupBloodBrothersByCircle(readyUnlockedBloodBrothers(av.game()))))
                                .build())
                        .evaluate((game, av) -> {
                            View actor = av.subject().orElse(null);
                            String key = av.optionalString(Attributes.OPTION).orElse("");
                            if (actor != null && actor.isInPlay() && !actor.isAnyContested()) {
                                Map<String, List<View>> buckets = groupBloodBrothersByCircle(
                                        readyUnlockedBloodBrothers(game));
                                int x = buckets.getOrDefault(key, List.of()).size();
                                applyUnwholesomeBondGain(game, actor, x);
                            }
                            resumeFollowUpAction(game, av);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(chooseSupPrompt)
                        .name("Unwholesome Bond: Choose Uncontrolled Blood Brother Circle")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a Blood Brothers circle in your uncontrolled region")
                                .options(av -> circleBucketOptions(
                                        groupBloodBrothersByCircle(
                                                uncontrolledBloodBrothers(av.game(), av.controllerId()))))
                                .build())
                        .evaluate((game, av) -> {
                            String key = av.optionalString(Attributes.OPTION).orElse("");
                            Map<String, List<View>> buckets = groupBloodBrothersByCircle(
                                    uncontrolledBloodBrothers(game, av.controllerId()));
                            addBloodToUncontrolledList(game, buckets.getOrDefault(key, List.of()));
                            resumeFollowUpAction(game, av);
                        }));
    }

    private static boolean isWildcardCircleActor(Game game, View actor) {
        return actor != null
                && !actor.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, actor)
                && actor.booleanValue(Attributes.WILDCARD_BLOOD_BROTHER_CIRCLE, false).value();
    }

    private static List<View> readyUnlockedBloodBrothers(Game game) {
        return game.views()
                .filter(v -> isVampire().test(game, v)
                        && isReady().test(game, v)
                        && !v.isAnyContested()
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && hasClan(Clan.BLOOD_BROTHER).test(game, v))
                .toList();
    }

    private static List<View> uncontrolledBloodBrothers(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && controllerId.equals(v.controllerId())
                        && v.optionalCard().map(Card::isVampire).orElse(false)
                        && v.optionalCard()
                        .map(c -> clansMatch(Clan.BLOOD_BROTHER.displayName(), c.get(Card.CLAN)))
                        .orElse(false))
                .toList();
    }

    private static String explicitCircleKey(View v) {
        String raw = v.optionalString(Attributes.NEW_BLOOD_CIRCLE)
                .filter(s -> !s.isBlank())
                .or(() -> v.optionalString(Card.SUBTYPE).filter(s -> !s.isBlank()))
                .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)).filter(s -> !s.isBlank()))
                .orElse(null);
        if (raw == null || BloodBrotherCircle.UNIQUE_TOKEN.equalsIgnoreCase(raw.trim())) {
            return BloodBrotherCircle.UNIQUE_CIRCLE_PREFIX + v.id();
        }
        String normalized = BloodBrotherCircle.normalize(raw.trim());
        return normalized != null ? normalized : (BloodBrotherCircle.UNIQUE_CIRCLE_PREFIX + v.id());
    }

    private static boolean sameExplicitCircle(View a, View b) {
        if (a == null || b == null) {
            return false;
        }
        if (a.id().equals(b.id())) {
            return true;
        }
        String keyA = explicitCircleKey(a);
        String keyB = explicitCircleKey(b);
        return keyA.equalsIgnoreCase(keyB);
    }

    private static Map<String, List<View>> groupBloodBrothersByCircle(List<View> vampires) {
        Map<String, List<View>> buckets = new LinkedHashMap<>();
        for (View v : vampires) {
            String key = explicitCircleKey(v);
            buckets.computeIfAbsent(key, k -> new ArrayList<>()).add(v);
        }
        return buckets;
    }

    private static List<ArgumentPromptSpec.OptionItem> circleBucketOptions(Map<String, List<View>> buckets) {
        List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
        for (Map.Entry<String, List<View>> e : buckets.entrySet()) {
            String key = e.getKey();
            List<View> members = e.getValue();
            String label;
            if (key.startsWith(BloodBrotherCircle.UNIQUE_CIRCLE_PREFIX)) {
                String name = members.isEmpty() ? key
                        : members.get(0).optionalCard().map(Card::name).orElse("Vampire");
                label = name + " (unique circle)";
            } else {
                label = BloodBrotherCircle.fromName(key)
                        .map(BloodBrotherCircle::circleLabel)
                        .orElse(key) + " (" + members.size() + ")";
            }
            items.add(new ArgumentPromptSpec.OptionItem(key, label));
        }
        return items;
    }

    private static void applyUnwholesomeBondGain(Game game, View actor, int x) {
        int gain = x + 1;
        StandardGameActions.gainBloodCapped(actor, gain);
        game.view().appendCurrentActionLogDetail(
                "gained " + gain + " blood from Unwholesome Bond (X=" + x + ")");
    }

    private static void addBloodToUncontrolledList(Game game, List<View> vampires) {
        for (View v : vampires) {
            v.set(Attributes.BLOOD, v.optionalInteger(Attributes.BLOOD, 0) + 1);
        }
        if (!vampires.isEmpty()) {
            game.view().appendCurrentActionLogDetail(
                    "added 1 blood to " + vampires.size() + " uncontrolled Blood Brother(s)");
        }
    }

    // =========================================================================
    // 6. 102093 Vaticination (Remediated)
    // =========================================================================

    /**
     * Builds {@code Vaticination} ({@code 102093}): True Brujah, burn option, +3 stealth, directed
     * at all other non-ousted Methuselahs; at resolution reveals all Methuselahs' hands privately
     * to the acting player, clears the temporary peek before discarding and replacing
     * ({@code [PIB 20121031]}), and discards the chosen card with normal replacement draw.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder vaticination(String id) {
        String discardPromptId = id + ":discard";
        return ActionCardHelpers.actionCard(id, "Vaticination", null, "True Brujah", 0, false, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(3)
                                .directed((game, action) -> {
                                    if (game == null || action == null) {
                                        return true;
                                    }
                                    List<String> others = game.view().players().stream()
                                            .filter(p -> !p.isOusted() && !p.id().equals(action.actingPlayerId()))
                                            .map(p -> p.id().toString())
                                            .toList();
                                    if (!others.isEmpty()) {
                                        action.set(Attributes.TARGET_PLAYERS, String.join(",", others));
                                    }
                                    return true;
                                })
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    boolean anyHandCard = game.view().players().stream()
                                            .filter(p -> !p.isOusted())
                                            .anyMatch(p -> !p.hand().isEmpty());
                                    if (!anyHandCard) {
                                        return;
                                    }
                                    game.view().set(Attributes.PEEK_ALL_HANDS_PROMPT, action.actingPlayerId());
                                    StandardGameActions.openFollowUpPrompt(
                                            game, discardPromptId, action.actingPlayerId(),
                                            action.actingMinionId(), action.id());
                                }))
                        .assignable(vampireOfClan(Clan.TRUE_BRUJAH))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable((game, provider, subject) -> game != null && game.view().players().stream()
                                .filter(p -> !p.isOusted())
                                .flatMap(p -> p.hand().stream())
                                .anyMatch(c -> provider == null || !provider.id().equals(c.id()))))
                .providedGameAction(GameActionDefinitionBuilder.create(discardPromptId)
                        .name("Vaticination: Discard a Card from Any Hand")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card from any Methuselah's hand to discard")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .flatMap(p -> p.hand().stream())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            // [PIB 20121031]: Clear private hand peek BEFORE discarding & replacement draw.
                            game.view().set(Attributes.PEEK_ALL_HANDS_PROMPT, (UUID) null);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND)
                                    .ifPresent(card -> {
                                        PlayerView owner = game.view().player(card.controllerId());
                                        String cardName = card.optionalCard().map(Card::name).orElse("card");
                                        owner.discardCard(card.id());
                                        game.view().appendActionLogDetail(
                                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                "discarded " + cardName + " via Vaticination");
                                    });
                            resumeFollowUpAction(game, av);
                        }));
    }

    // =========================================================================
    // 7. 102094 Vaulderie
    // =========================================================================

    /**
     * Builds {@code Vaulderie} ({@code 102094}): requires Archbishop, Priscus, Cardinal, or Regent;
     * +1 stealth undirected attach to actor; burn when a Sabbat vampire attempts to block this
     * vampire to fail the block attempt (that minion cannot attempt to block this action again).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder vaulderie(String id) {
        return CardBuilder.create(id)
                .name("Vaulderie")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(vampireWithTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.PRISCUS, Title.REGENT))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_block")
                        .name("Vaulderie: Burn to Fail Sabbat Block Attempt")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)) {
                                return false;
                            }
                            if (game.view().currentGameAction().isPresent()
                                    || inWindow(GameWindow.CANCEL_WINDOW).test(game, subject)
                                    || hasActiveCombat().test(game, subject)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null
                                    || !subject.id().equals(action.actingMinionId())
                                    || action.state() != ActionState.BLOCK_ATTEMPT
                                    || !action.impulsePlayerId().map(subject.controllerId()::equals).orElse(false)) {
                                return false;
                            }
                            return action.blockingMinion()
                                    .filter(b -> vampireOfSect(Sect.SABBAT).test(game, b))
                                    .isPresent();
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(card ->
                                game.view().currentAction().ifPresent(action -> {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    action.failCurrentBlock();
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "burned Vaulderie to fail Sabbat block attempt");
                                }))));
    }

    // =========================================================================
    // 8. 102118 Victim of Habit
    // =========================================================================

    /**
     * Builds {@code Victim of Habit} ({@code 102118}): 1 blood, +1 stealth undirected put in play
     * and choose a card name in prey's ash heap (persists across prey oust {@code [ANK 20230103]});
     * during any Methuselah's unlock phase, lock to remove 1–3 copies of the chosen card from
     * current prey's ash heap (prey burns 1 pool only if 3 copies removed {@code [LSJ 20050408-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder victimOfHabit(String id) {
        String chooseNamePrompt = id + ":choose_name";
        return CardBuilder.create(id)
                .name("Victim of Habit")
                .type(CardTypes.ACTION)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    action.sourceCard().ifPresent(card -> {
                                        PlayerView player = action.actingPlayer();
                                        card.set(Attributes.CONTROLLER, player.id());
                                        card.moveTo(Region.IN_PLAY);
                                        player.attachView(card);
                                        game.checkContest(card);
                                        card.syncProvidedGameActions();
                                        game.view().fireTriggersNow(TriggerContext.of(
                                                TriggerType.CARD_ENTER_PLAY, card.id()));
                                        player.reconcile();
                                        game.reconcile();
                                        PlayerView prey = player.prey();
                                        if (prey != null && !prey.isOusted() && !prey.ashHeap().isEmpty()) {
                                            StandardGameActions.openFollowUpPrompt(
                                                    game, chooseNamePrompt, player.id(), card.id(), action.id());
                                        }
                                    });
                                }))
                        .assignable(isVampire())
                        .usable(allOf(readyWithBlood(1), (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            PlayerView prey = game.view().player(subject.controllerId()).prey();
                            return prey != null && !prey.isOusted() && !prey.ashHeap().isEmpty();
                        }))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(chooseNamePrompt)
                        .name("Victim of Habit: Choose Card Name in Prey's Ash Heap")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose a card name from your prey's ash heap")
                                .options(av -> {
                                    PlayerView prey = av.game().view().player(av.controllerId()).prey();
                                    if (prey == null || prey.isOusted()) {
                                        return List.of();
                                    }
                                    Set<String> names = new LinkedHashSet<>();
                                    for (CardView c : prey.ashHeap()) {
                                        c.optionalCard().map(Card::name).filter(n -> !n.isBlank()).ifPresent(names::add);
                                    }
                                    return names.stream()
                                            .map(n -> new ArgumentPromptSpec.OptionItem(n, n))
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            String chosen = av.optionalString(Attributes.OPTION).orElse("");
                            av.subject().filter(View::isInPlay).ifPresent(card -> {
                                if (!chosen.isBlank()) {
                                    card.set(Attributes.OPTION, chosen);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "chose card name \"" + chosen + "\" for Victim of Habit");
                                }
                            });
                            resumeFollowUpAction(game, av);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":remove")
                        .name("Victim of Habit: Lock to Remove Copies from Prey's Ash Heap")
                        .inPlayProvidedAbility()
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !(subject instanceof PlayerView player)) {
                                return false;
                            }
                            if (!provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || !player.id().equals(provider.controllerId())) {
                                return false;
                            }
                            if (!inPhase(Phase.UNLOCK).test(game, player)
                                    || !inWindow(GameWindow.UNLOCK_PHASE).test(game, player)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            return !matchingPreyAshHeapCards(game, provider, player).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose up to three copies of the named card in your prey's ash heap to remove")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(1, 3)
                                .maxSelections(av -> {
                                    View provider = av.provider().orElse(null);
                                    PlayerView player = av.game().view().player(av.controllerId());
                                    int count = matchingPreyAshHeapCards(av.game(), provider, player).size();
                                    return Math.max(1, Math.min(3, count));
                                })
                                .candidates(av -> {
                                    View provider = av.provider().orElse(null);
                                    PlayerView player = av.game().view().player(av.controllerId());
                                    return matchingPreyAshHeapCards(av.game(), provider, player).stream()
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView player = game.view().player(av.controllerId());
                            PlayerView prey = player.prey();
                            String chosenName = card.optionalString(Attributes.OPTION).orElse("");
                            card.set(Attributes.LOCKED, true);
                            if (prey == null || prey.isOusted() || chosenName.isBlank()) {
                                return;
                            }
                            List<UUID> selected = parseUuidCsv(av.optionalString(Attributes.TARGET_CARD).orElse(""));
                            int removed = 0;
                            for (UUID cid : selected) {
                                if (removed >= 3 || !game.hasView(cid)) {
                                    continue;
                                }
                                View target = game.getView(cid);
                                if (target.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                        && prey.id().equals(target.controllerId())
                                        && target.optionalCard()
                                        .map(c -> chosenName.equalsIgnoreCase(c.name()))
                                        .orElse(false)) {
                                    target.moveTo(Region.REMOVED);
                                    removed++;
                                }
                            }
                            prey.reconcile();
                            // [LSJ 20050408-2]: Prey burns 1 pool ONLY if 3 copies were removed.
                            if (removed >= 3) {
                                StandardGameActions.payPool(game, prey, 1);
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "removed 3 copies of " + chosenName + " (prey burned 1 pool)");
                            } else if (removed > 0) {
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "removed " + removed + " copy(ies) of " + chosenName + " (no pool burned)");
                            }
                        })));
    }

    private static List<CardView> matchingPreyAshHeapCards(Game game, View provider, PlayerView controller) {
        if (game == null || provider == null || controller == null) {
            return List.of();
        }
        String chosenName = provider.optionalString(Attributes.OPTION).orElse("");
        if (chosenName.isBlank()) {
            return List.of();
        }
        PlayerView prey = controller.prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return prey.ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> chosenName.equalsIgnoreCase(card.name())).orElse(false))
                .toList();
    }

    // =========================================================================
    // 9. 102125 Visionquest
    // =========================================================================

    /**
     * Builds {@code Visionquest} ({@code 102125}): Ahrimane, +1 stealth undirected; attach to
     * acting Ahrimane granting +1 level of Spiritus {@code [spi]}; if blocked, acting Ahrimane
     * does not unlock as normal during their next unlock phase ({@code [LSJ 20050114]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder visionquest(String id) {
        return CardBuilder.create(id)
                .name("Visionquest")
                .type(CardTypes.ACTION)
                .clan("Ahrimane")
                .disciplineEffect("spi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor)
                                .onBlocked((game, action, blocker) -> {
                                    action.actingMinion().set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    game.view().appendCurrentActionLogDetail(
                                            "Visionquest blocked: acting Ahrimane will not unlock as normal next turn");
                                }))
                        .assignable(vampireOfClan(Clan.AHRIMANE))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 10. 102135 Vulture's Buffet
    // =========================================================================

    /**
     * Builds {@code Vulture's Buffet} ({@code 102135}): {@code [obf]}/{@code [spi]}/{@code [SPI]}
     * +1 stealth undirected hunt action ({@code [ANK 20200421] [LSJ 20010627] [ANK 20180202]});
     * requires and removes a minion or retainer in any ash heap ({@code [ANK 20200420-3]}), hunts
     * (+1 hunt at {@code [spi]}/{@code [SPI]}, +1 pool at {@code [SPI]}), and unlocks the acting
     * vampire if the hunt is successful.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder vulturesBuffet(String id) {
        return CardBuilder.create(id)
                .name("Vulture's Buffet")
                .type(CardTypes.ACTION)
                .disciplines("spi obf")
                .gameAction(vulturesBuffetMode(vampireWith("obf"), 0, false))
                .gameAction(vulturesBuffetMode(vampireWith("spi"), 1, false))
                .gameAction(vulturesBuffetMode(vampireWithSuperior("spi"), 1, true));
    }

    private static GameActionDefinitionBuilder vulturesBuffetMode(
            BiPredicate<Game, View> assignable, int bonusHunt, boolean gainPool) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .actionKind(ActionKind.HUNT)
                        .baseStealth(1)
                        .directed(false)
                        .allowsAshHeapTarget()
                        .resolveAction((game, action) -> {
                            UUID targetId = action.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            View target = game.getView(targetId);
                            if (!isAshHeapMinionOrRetainer(target)) {
                                return;
                            }
                            UUID targetOwnerId = target.controllerId();
                            String targetName = target.optionalCard().map(Card::name).orElse("card");
                            target.moveTo(Region.REMOVED);
                            game.view().player(targetOwnerId).reconcile();
                            game.view().appendCurrentActionLogDetail(
                                    "removed " + targetName + " from ash heap for Vulture's Buffet");
                            if (bonusHunt > 0) {
                                action.set(Attributes.HUNT_AMOUNT,
                                        action.optionalInteger(Attributes.HUNT_AMOUNT, 0) + bonusHunt);
                            }
                            StandardGameActions.resolveHuntAction(game, action);
                            if (gainPool) {
                                StandardGameActions.gainActingPlayerPool(action, 1);
                            }
                            View actor = action.actingMinion();
                            if (actor.isInPlay() && !actor.isAnyContested()) {
                                actor.set(Attributes.LOCKED, false);
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a minion or retainer in any ash heap to remove from the game")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.ASH_HEAP)
                        .candidates(av -> av.game().views()
                                .filter(ActionShard9StubHelpers::isAshHeapMinionOrRetainer)
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> subject != null
                                && !"true".equalsIgnoreCase(subject.value(Attributes.CANNOT_HUNT).value()),
                        (game, subject) -> game != null
                                && game.views().anyMatch(ActionShard9StubHelpers::isAshHeapMinionOrRetainer)))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static boolean isAshHeapMinionOrRetainer(View v) {
        if (v == null || v.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
            return false;
        }
        return v.optionalCard()
                .map(c -> c.isVampire() || c.isAlly() || c.isImbued()
                        || CardTypes.RETAINER.equals(c.get(Card.TYPE)))
                .orElse(false);
    }

    // =========================================================================
    // 11. 102146 Warding the Beast
    // =========================================================================

    /**
     * Builds {@code Warding the Beast} ({@code 102146}):
     * {@code [pre]} +1 stealth undirected unlock a younger non-infernal vampire;
     * {@code [val]} +1 stealth undirected rescue a non-infernal vampire from torpor (0 blood cost
     * {@code [ANK 20181017]}, fizzles as successful if no longer in torpor {@code [ANK 20210124]});
     * {@code [VAL]} {@code (D)} diablerize a vampire in torpor (only Baali, Tremere, and Tremere
     * antitribu vampires may cast votes or ballots in favor of the Blood Hunt).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder wardingTheBeast(String id) {
        BiPredicate<View, View> youngerLockedNonInfernal = (actor, v) -> v != null
                && actor != null
                && !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !v.isAnyContested()
                && v.optionalBoolean(Attributes.LOCKED, false)
                && !isInfernal().test(actor.game(), v)
                && ActionCardHelpers.capacityOf(v) < ActionCardHelpers.capacityOf(actor);
        BiPredicate<Game, View> torporNonInfernalVampire = (game, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && !isInfernal().test(game, v);
        BiPredicate<Game, View> torporAnyVampire = (game, v) -> v != null
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && !v.isAnyContested()
                && isVampire().test(game, v);

        return CardBuilder.create(id)
                .name("Warding the Beast")
                .type(CardTypes.ACTION)
                .disciplines("val pre")
                // [pre]: +1 stealth undirected unlock a younger non-infernal vampire.
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> isVampire().test(game, t)
                                                && isReady().test(game, t)
                                                && !t.isAnyContested()
                                                && !isInfernal().test(game, t))
                                        .ifPresent(target -> {
                                            target.set(Attributes.LOCKED, false);
                                            game.view().appendCurrentActionLogDetail(
                                                    "unlocked " + target.optionalCard().map(Card::name)
                                                            .orElse("vampire"));
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a younger non-infernal vampire to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> youngerLockedNonInfernal.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> subject != null
                                && game.views().anyMatch(v -> youngerLockedNonInfernal.test(subject, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                // [val]: +1 stealth undirected rescue a non-infernal vampire from torpor (no blood paid).
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        // [ANK 20210124]: Fizzles as successful if target left torpor.
                                        .filter(t -> torporNonInfernalVampire.test(game, t))
                                        .ifPresent(target -> {
                                            target.set(Attributes.LOCKED, false);
                                            target.moveTo(Region.READY);
                                            game.checkContest(target);
                                            game.checkTitleContest(target);
                                            target.syncProvidedGameActions();
                                            game.view().player(target.controllerId()).reconcile();
                                            game.reconcile();
                                            game.view().appendCurrentActionLogDetail(
                                                    "rescued " + target.optionalCard().map(Card::name)
                                                            .orElse("vampire") + " from torpor (no blood paid)");
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a non-infernal vampire in torpor to rescue")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> torporNonInfernalVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(torporNonInfernalVampire)))
                        .usable(StandardGameActions.handProviderUsable()))
                // [VAL]: (D) Diablerize a vampire in torpor with restricted Blood Hunt FOR votes.
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .diablerie()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    if (target == null || !torporAnyVampire.test(game, target)) {
                                        return;
                                    }
                                    action.set(Attributes.BLOOD_HUNT_FOR_VOTES_ALLOWED_CLANS,
                                            "Baali,Tremere,Tremere antitribu");
                                    StandardMinionLifecycleActions.resolveDiablerieAction(game, action);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in torpor to diablerize")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> torporAnyVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(torporAnyVampire)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 12. 102165 Web of Knives Recruit
    // =========================================================================

    /**
     * Builds {@code Web of Knives Recruit} ({@code 102165}): Banu Haqim, 1 pool, +1 stealth
     * undirected (NOT a put-vampire-in-play action per {@code [LSJ 20060616-2]}); enters
     * controller's uncontrolled region with 3 training counters; during controller's unlock phase,
     * burn 1 training counter (at most 2 copies per unlock phase); after the last counter is
     * burned, moves to ready region as a 3-capacity non-unique Independent Banu Haqim with
     * {@code cel}, {@code obf}, {@code pot}, {@code qui}, 3 blood, and Blood Cursed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder webOfKnivesRecruit(String id) {
        return CardBuilder.create(id)
                .name("Web of Knives Recruit")
                .type(CardTypes.ACTION)
                .clan("Banu Haqim")
                .capacity(3)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                    PlayerView player = action.actingPlayer();
                                    card.set(Attributes.CONTROLLER, player.id());
                                    card.set(Attributes.COUNTERS, 3);
                                    card.moveTo(Region.UNCONTROLLED);
                                    card.syncProvidedGameActions();
                                    player.reconcile();
                                    game.reconcile();
                                    game.view().appendCurrentActionLogDetail(
                                            "put Web of Knives Recruit in uncontrolled region with 3 training counters");
                                })))
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(readyWithPool(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_counter")
                        .name("Web of Knives Recruit: Burn 1 Training Counter")
                        .use()
                        .mandatory()
                        .allowOutOfPlayProvider()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !(subject instanceof PlayerView player)) {
                                return false;
                            }
                            if (provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED
                                    || !player.id().equals(provider.controllerId())
                                    || provider.optionalInteger(Attributes.COUNTERS, 0) <= 0
                                    || provider.isUsedThisTurn()) {
                                return false;
                            }
                            if (!inPhase(Phase.UNLOCK).test(game, player)
                                    || !inWindow(GameWindow.UNLOCK_PHASE).test(game, player)
                                    || !isActivePlayer().test(game, player)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            return player.optionalInteger(Attributes.WEB_OF_KNIVES_BURNED_THIS_UNLOCK, 0) < 2;
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView player = game.view().player(av.controllerId());
                            player.set(Attributes.WEB_OF_KNIVES_BURNED_THIS_UNLOCK,
                                    player.optionalInteger(Attributes.WEB_OF_KNIVES_BURNED_THIS_UNLOCK, 0) + 1);
                            card.markUsedThisTurn();
                            int remaining = card.optionalInteger(Attributes.COUNTERS, 0) - 1;
                            if (remaining > 0) {
                                card.set(Attributes.COUNTERS, remaining);
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "burned 1 training counter from Web of Knives Recruit ("
                                                + remaining + " remaining)");
                            } else {
                                card.set(Attributes.COUNTERS, (String) null);
                                card.set(Attributes.BECAME_VAMPIRE, true);
                                card.set(Attributes.NON_CONTESTING, true);
                                card.set(Attributes.CAPACITY, 3);
                                card.set(Attributes.CLAN, Clan.BANU_HAQIM.displayName());
                                card.set(Attributes.SECT, Sect.INDEPENDENT.name());
                                card.set(Card.BLOOD_CURSED, "true");
                                card.set(Disciplines.CELERITY, DisciplineLevel.INFERIOR.name());
                                card.set(Disciplines.OBFUSCATE, DisciplineLevel.INFERIOR.name());
                                card.set(Disciplines.POTENCE, DisciplineLevel.INFERIOR.name());
                                card.set(Disciplines.QUIETUS, DisciplineLevel.INFERIOR.name());
                                card.set(Attributes.BLOOD, 3);
                                card.set(Attributes.LOCKED, false);
                                card.moveTo(Region.READY);
                                card.syncProvidedGameActions();
                                game.view().fireTriggersNow(TriggerContext.of(
                                        TriggerType.CARD_ENTER_PLAY, card.id()));
                                player.reconcile();
                                game.reconcile();
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "Web of Knives Recruit entered ready region as a 3-capacity Banu Haqim vampire");
                            }
                        })));
    }

    // =========================================================================
    // 13. 102181 The Wildebeest
    // =========================================================================

    /**
     * Builds {@code The Wildebeest} ({@code 102181}): Ahrimane, 1 blood, +1 stealth undirected,
     * max 1 per vampire; attaches to acting Ahrimane and burns any retainers currently attached;
     * grants +1 strength, -1 stealth, optional maneuver each combat, cannot use equipment
     * ({@link Attributes#CANNOT_USE_EQUIPMENT}), and cannot have retainers
     * ({@link Attributes#CANNOT_HAVE_RETAINERS}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder theWildebeest(String id) {
        return CardBuilder.create(id)
                .name("The Wildebeest")
                .type(CardTypes.ACTION)
                .clan("Ahrimane")
                .bloodCost(1)
                .maxOnePerMinion()
                .attributeEffect(Attributes.STRENGTH, 1)
                .attributeEffect(Attributes.STEALTH, -1)
                .attributeEffect(Attributes.CANNOT_USE_EQUIPMENT, "true")
                .attributeEffect(Attributes.CANNOT_HAVE_RETAINERS, "true")
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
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
                                            && actor.id().equals(card.attachedToId().orElse(null))) {
                                        List<View> retainers = actor.attachedViews().stream()
                                                .filter(att -> att.isInPlay()
                                                        && att.optionalCard()
                                                        .map(c -> CardTypes.RETAINER.equals(c.get(Card.TYPE)))
                                                        .orElse(false))
                                                .toList();
                                        for (View ret : retainers) {
                                            StandardGameActions.burnPermanentToAshHeap(game, ret);
                                        }
                                        if (!retainers.isEmpty()) {
                                            game.view().appendCurrentActionLogDetail(
                                                    "burned " + retainers.size() + " retainer(s) on The Wildebeest host");
                                        }
                                    }
                                }))
                        .assignable(vampireOfClan(Clan.AHRIMANE))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 14. 102182 Will of the Council
    // =========================================================================

    /**
     * Builds {@code Will of the Council} ({@code 102182}): requires ready Primogen, +1 stealth
     * undirected, max 1 per vampire; attaches to acting Primogen:
     * (1) during the referendum of a political action, burn 1 blood for +1 vote;
     * (2) burn to play a card requiring a Prince as if a Prince (via
     * {@link net.vekn.vtes.cards.CardRequirements#hasWillOfTheCouncilPrincePlay} and
     * {@link GameActionView#initGameAction});
     * (3) burn when a Prince enters torpor to receive (and contest) that Prince's city title.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder willOfTheCouncil(String id) {
        String stealPrincePrompt = id + ":steal_prince";
        return CardBuilder.create(id)
                .name("Will of the Council")
                .type(CardTypes.ACTION)
                .maxOnePerMinion()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(vampireWithTitle(Title.PRIMOGEN))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                // (1) During the referendum of a political action, burn 1 blood to gain +1 vote.
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote")
                        .name("Will of the Council: Burn 1 Blood for +1 Vote")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !hasTitle(Title.PRIMOGEN).test(game, subject)
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return false;
                            }
                            if (game.view().currentGameAction().isPresent()
                                    || inWindow(GameWindow.CANCEL_WINDOW).test(game, subject)) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null || ref.isBloodHunt()) {
                                return false;
                            }
                            return (ref.state() == ReferendumState.PRE_POLLING
                                    || ref.state() == ReferendumState.POLLING)
                                    && ref.impulsePlayerId().map(subject.controllerId()::equals).orElse(false);
                        })
                        .evaluate((game, av) -> av.subject().ifPresent(vamp ->
                                game.view().currentReferendum().ifPresent(ref -> {
                                    StandardGameActions.payBlood(vamp, 1);
                                    String existing = ref.optionalString(Attributes.MINION_BONUS_VOTES).orElse("");
                                    String token = vamp.id() + ":1";
                                    ref.set(Attributes.MINION_BONUS_VOTES,
                                            existing.isBlank() ? token : existing + "," + token);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "burned 1 blood for +1 vote via Will of the Council");
                                }))))
                // (3) When a Prince enters torpor, offer to burn Will of the Council to claim their title.
                .trigger(TriggerDefinitionBuilder.create(id + ":prince_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> {
                                    View host = src.attachedTo().orElse(null);
                                    if (host == null || !isReady().test(game, host)
                                            || host.isAnyContested()
                                            || !hasTitle(Title.PRIMOGEN).test(game, host)) {
                                        return;
                                    }
                                    UUID torporId = context.subjectId();
                                    if (torporId == null || !game.hasView(torporId) || torporId.equals(host.id())) {
                                        return;
                                    }
                                    View prince = game.getView(torporId);
                                    if (!hasActualTitle(Title.PRINCE).test(game, prince)) {
                                        return;
                                    }
                                    String city = resolveCityOfVampire(prince);
                                    Map<String, String> extra = new LinkedHashMap<>();
                                    extra.put(Attributes.TARGET_MINION, prince.id().toString());
                                    if (city != null && !city.isBlank()) {
                                        extra.put(Attributes.CITY, city);
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game, stealPrincePrompt, host.controllerId(), src.id(), null, extra);
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(stealPrincePrompt)
                        .name("Will of the Council: Claim Prince Title")
                        .use()
                        .allowOutOfTurn()
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn Will of the Council to claim the Prince title")
                                .options(av -> {
                                    String city = av.optionalString(Attributes.CITY).orElse("");
                                    String claimLabel = city.isBlank()
                                            ? "Burn Will of the Council to become Prince"
                                            : "Burn Will of the Council to become Prince of " + city;
                                    return List.of(
                                            new ArgumentPromptSpec.OptionItem("CLAIM", claimLabel),
                                            new ArgumentPromptSpec.OptionItem("DECLINE", "Decline"));
                                })
                                .build())
                        .evaluate((game, av) -> {
                            String choice = av.optionalString(Attributes.OPTION).orElse("DECLINE");
                            if (!"CLAIM".equals(choice)) {
                                return;
                            }
                            View card = av.subject().orElse(null);
                            if (card == null || !card.isInPlay()) {
                                return;
                            }
                            View host = card.attachedTo().orElse(null);
                            if (host == null || !isReady().test(game, host) || host.isAnyContested()) {
                                return;
                            }
                            String city = av.optionalString(Attributes.CITY).orElse(null);
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            host.set(Attributes.TITLE, Title.PRINCE.name());
                            if (city != null && !city.isBlank()) {
                                host.set(Attributes.CITY, city);
                            }
                            game.checkTitleContest(host);
                            game.reconcile();
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned Will of the Council to claim Prince"
                                            + (city != null && !city.isBlank() ? " of " + city : ""));
                        }));
    }

    private static String resolveCityOfVampire(View view) {
        return Optional.ofNullable(view.value(Attributes.CITY, null).value())
                .filter(s -> !s.isBlank())
                .or(() -> view.optionalString(Attributes.CITY).filter(s -> !s.isBlank()))
                .or(() -> view.optionalCard().map(c -> c.get(Card.CITY)).filter(s -> !s.isBlank()))
                .or(() -> view.attachedViews().stream()
                        .map(att -> Optional.ofNullable(att.value(Attributes.CITY, null).value())
                                .filter(s -> !s.isBlank())
                                .or(() -> att.optionalString(Attributes.CITY).filter(s -> !s.isBlank()))
                                .or(() -> att.optionalCard().map(c -> c.get(Card.CITY)).filter(s -> !s.isBlank()))
                                .orElse(null))
                        .filter(Objects::nonNull)
                        .findFirst())
                .orElse(null);
    }

    // =========================================================================
    // 15. 102206 Zillah's Tears
    // =========================================================================

    /**
     * Builds {@code Zillah's Tears} ({@code 102206}): Sabbat, +1 stealth undirected, max 1 per
     * vampire; attach to acting Sabbat vampire and gain 1 blood; the bearer can burn this card any
     * time after this turn ends ({@code turnNumber > ENTERED_PLAY_TURN}) to unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    static CardBuilder zillahsTears(String id) {
        return CardBuilder.create(id)
                .name("Zillah's Tears")
                .type(CardTypes.ACTION)
                .sect(Sect.SABBAT)
                .maxOnePerMinion()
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
                                        card.set(Attributes.ENTERED_PLAY_TURN, game.view().turnNumber());
                                        StandardGameActions.gainBloodCapped(actor, 1);
                                        game.view().appendCurrentActionLogDetail(
                                                "gained 1 blood from Zillah's Tears");
                                    }
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Zillah's Tears: Burn to Unlock")
                        .use()
                        .allowOutOfTurn()
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || !subject.optionalBoolean(Attributes.LOCKED, false)) {
                                return false;
                            }
                            if (game.view().currentGameAction().isPresent()
                                    || inWindow(GameWindow.CANCEL_WINDOW).test(game, subject)) {
                                return false;
                            }
                            int enteredTurn = provider.optionalInteger(
                                    Attributes.ENTERED_PLAY_TURN, Integer.MAX_VALUE);
                            return game.view().turnNumber() > enteredTurn;
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject().ifPresent(vamp -> {
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            vamp.set(Attributes.LOCKED, false);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned Zillah's Tears to unlock");
                        }))));
    }

    // =========================================================================
    // Shared Utilities
    // =========================================================================

    private static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    result.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed tokens.
                }
            }
        }
        return result;
    }

    private static void resumeFollowUpAction(Game game, GameActionView av) {
        av.optionalId(Attributes.ACTION)
                .filter(game::hasView)
                .map(aid -> game.getView(aid, ActionView.class))
                .ifPresent(act -> {
                    act.set(Attributes.FOLLOWUP_DONE, true);
                    game.queue().push(Events.resolveAction(act.id()));
                });
    }
}
