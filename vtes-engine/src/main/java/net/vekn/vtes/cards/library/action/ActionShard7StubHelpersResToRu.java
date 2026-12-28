package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations for Action Shard 7 Res–Ru cards ({@code 101609} through {@code 101657}),
 * covering 9 newly implemented stubs plus deep remediations for {@code Restructure} ({@code 101615})
 * and {@code Revelations} ({@code 101627}).
 */
public final class ActionShard7StubHelpersResToRu {

    private static final String REVELATION_ECSTASY_STEAL = "101624:steal";
    private static final String REVELATIONS_DISCARD = "101627:discard";
    private static final Set<String> RESILIENT_MIND_DISCS = Set.of(
            "dem", "dom", "obe", "ser",
            Disciplines.DEMENTATION, Disciplines.DOMINATE, Disciplines.OBEAH, Disciplines.SERPENTIS);

    private ActionShard7StubHelpersResToRu() {
    }

    // =========================================================================
    // 1. 101609 Resilient Mind
    // =========================================================================

    /**
     * Builds {@code Resilient Mind} ({@code 101609}): {@code +1} stealth; {@code [for]} attach to
     * acting vampire; {@code [FOR]} also unlock after attaching. As another minion plays an action
     * or combat card requiring {@code [dem]}, {@code [dom]}, {@code [obe]}, or {@code [ser]}
     * (including {@code Form of Corruption} {@code 100770} per {@code [LSJ 20031223]}), bearer can
     * burn 1 blood so that card has no effect on them.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder resilientMind(String id) {
        return CardBuilder.create(id)
                .name("Resilient Mind")
                .type(CardTypes.ACTION)
                .disciplines("for")
                .gameAction(resilientMindPlayMode(false, vampireWith("for")))
                .gameAction(resilientMindPlayMode(true, vampireWithSuperior("for")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":protect")
                        .name("Resilient Mind: Burn 1 Blood for Protection")
                        .inPlayProvidedAbility()
                        .use()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                    || subject.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                    || !hasPriority().test(game, subject)) {
                                return false;
                            }
                            GameActionView current = game.view().currentGameAction().orElse(null);
                            if (current == null || current.provider().filter(View::isInPlay).isPresent()) {
                                return false;
                            }
                            GameActionType type = current.definition().type();
                            if (type != GameActionType.ACTION && type != GameActionType.COMBAT) {
                                return false;
                            }
                            // Must be played by ANOTHER minion.
                            UUID playingMinionId = current.subjectId().orElse(null);
                            if (playingMinionId == null || playingMinionId.equals(subject.id())) {
                                return false;
                            }
                            if (isAlreadyProtected(current, subject.id())) {
                                return false;
                            }
                            return requiresResilientMindDiscipline(current);
                        })
                        .evaluate((game, av) -> av.subject().ifPresent(host -> {
                            if (host.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(host, 1);
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                addProtectedId(parent, host.id());
                                parent.provider().ifPresent(card -> addProtectedId(card, host.id()));
                                // If the played action or combat card targets strictly this vampire, cancel its effect on them.
                                boolean targetsOnlyHost = Optional.of(host.id())
                                        .equals(parent.optionalId(Attributes.TARGET_MINION));
                                boolean isCombatVsHost = parent.definition().type() == GameActionType.COMBAT
                                        && game.view().currentCombat()
                                                .filter(c -> c.isCombatant(host.id()))
                                                .isPresent();
                                if (targetsOnlyHost || isCombatVsHost) {
                                    av.cancelParent();
                                }
                            }
                            game.reconcile();
                        })));
    }

    private static GameActionDefinitionBuilder resilientMindPlayMode(
            boolean superior, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (!actor.isInPlay() || actor.isAnyContested() || !isReady().test(game, actor)) {
                                return;
                            }
                            ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                    game, action, actor, actor.controllerId(), null);
                            if (superior) {
                                actor.set(Attributes.LOCKED, false);
                            }
                            game.reconcile();
                        }))
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    private static boolean requiresResilientMindDiscipline(GameActionView ga) {
        for (String d : ga.definition().requiredDisciplines()) {
            if (d != null && RESILIENT_MIND_DISCS.contains(d.toLowerCase())) {
                return true;
            }
        }
        return ga.provider()
                .flatMap(View::optionalCard)
                .map(c -> c.get(Disciplines.DEMENTATION) != null
                        || c.get(Disciplines.DOMINATE) != null
                        || c.get(Disciplines.OBEAH) != null
                        || c.get(Disciplines.SERPENTIS) != null)
                .orElse(false);
    }

    private static boolean isAlreadyProtected(View target, UUID minionId) {
        String raw = target.optionalString(Attributes.RESILIENT_MIND_PROTECTED).orElse("");
        return !raw.isBlank() && Arrays.asList(raw.split(",")).contains(minionId.toString());
    }

    private static void addProtectedId(View target, UUID minionId) {
        String existing = target.optionalString(Attributes.RESILIENT_MIND_PROTECTED).orElse("");
        String tok = minionId.toString();
        if (existing.isBlank()) {
            target.set(Attributes.RESILIENT_MIND_PROTECTED, tok);
        } else if (!Arrays.asList(existing.split(",")).contains(tok)) {
            target.set(Attributes.RESILIENT_MIND_PROTECTED, existing + "," + tok);
        }
    }

    // =========================================================================
    // 2. 101615 Restructure (Remediated: DOES_NOT_UNLOCK + unlock_pay + self-contest)
    // =========================================================================

    /**
     * Builds {@code Restructure} ({@code 101615}): 1 blood; {@code [dem]} dynamic-directed attach
     * to a ready ally (does not unlock as normal via passive {@code DOES_NOT_UNLOCK}; controller
     * can burn 1 pool during unlock phase via {@code 101615:unlock_pay} to unlock it);
     * {@code [DEM]} directed steal of another Methuselah's ready ally (cannot self-contest).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder restructure(String id) {
        BiPredicate<Game, View> readyAlly = (game, v) -> v != null
                && v.isInPlay() && !v.isAnyContested()
                && isAlly().test(game, v) && isReady().test(game, v);
        BiPredicate<View, View> oppAlly = (actor, v) -> v != null
                && v.isInPlay() && !v.isAnyContested()
                && isAlly().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId())
                && !actor.game().wouldSelfContest(actor.controllerId(), v);
        return ActionCardHelpers.actionCard(id, "Restructure", "dem", null, 1, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.DOES_NOT_UNLOCK, 1, "Restructure (does not unlock as normal)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(ally -> readyAlly.test(game, ally))
                                        .ifPresent(ally -> ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                game, action, ally, action.actingPlayerId(), null))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready ally to attach Restructure")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyAlly.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("dem"))
                        .usable(allOf(readyWithBlood(1), existsViewMatching(readyAlly)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(ally -> oppAlly.test(actor, ally))
                                            .ifPresent(ally -> MinionActionResolvers.transferAllyControl(
                                                    game, ally, action.actingPlayer()));
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(oppAlly)
                                .withDescription("Choose an ally controlled by another Methuselah to steal"))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(allOf(readyWithBlood(1),
                                ActionCardHelpers.existsActorScopedView_Wave16(oppAlly)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_pay")
                        .name("Restructure: Burn 1 Pool to Unlock Ally")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !inPhase(Phase.UNLOCK).test(game, subject)
                                    || !inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                    || !isActivePlayer().test(game, subject)
                                    || game.view().currentGameAction().isPresent()
                                    || !canPayPool(1).test(game, subject)) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            return host != null && host.isInPlay() && !host.isAnyContested()
                                    && subject.id().equals(host.controllerId())
                                    && isLocked().test(game, host);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            View host = provider.attachedTo().orElse(null);
                            if (host == null || !isLocked().test(game, host)) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.payPool(game, ctrl, 1);
                            host.set(Attributes.LOCKED, false);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 3. 101616 Resume the Coil
    // =========================================================================

    /**
     * Builds {@code Resume the Coil} ({@code 101616}): {@code +1} stealth rescue; {@code [nec]}
     * torpor self-rescue ({@code skipsCombatOnBlock}, 0 blood per {@code [ANK 20181017]}, fizzles
     * if left torpor per {@code [ANK 20220218]}); {@code [NEC]} dynamic-directed rescue of any
     * vampire in torpor (0 blood, fizzles if left torpor per {@code [ANK 20210124]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder resumeTheCoil(String id) {
        BiPredicate<Game, View> torporVamp = allOf(isVampire(), isInTorpor());
        return CardBuilder.create(id)
                .name("Resume the Coil")
                .type(CardTypes.ACTION)
                .disciplines("nec")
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
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isInTorpor(), isUnlocked()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(ActionCardHelpers.rescueTorporAction(0, 0, vampireWithSuperior("nec"), torporVamp));
    }

    // =========================================================================
    // 4. 101617 Resurrection
    // =========================================================================

    /**
     * Builds {@code Resurrection} ({@code 101617}): 1 blood, {@code +1} stealth
     * {@code allowsAshHeapTarget} 3-mode Choice action targeting cards burned from play since
     * controller's last turn ({@code [LSJ 20011216-1]}, {@code [LSJ 20020429]},
     * {@code [ANK 20200420-3]}): {@code [val]} ally/retainer from own ash heap to hand;
     * {@code [obe]} employ retainer from any ash heap ignoring requirements ({@code [LSJ 20100204]});
     * {@code [OBE]} put ally from any ash heap into ready unlocked and able to act
     * ({@code [LSJ 20100302-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder resurrection(String id) {
        BiPredicate<View, View> valTarget = (actor, c) -> isRecentBurnedInAshHeap(actor, c, true)
                && c.optionalCard().map(card -> card.isAlly() || isRetainerCard(card)).orElse(false);
        BiPredicate<View, View> obeRetainerTarget = (actor, c) -> isRecentBurnedInAshHeap(actor, c, false)
                && c.optionalCard().map(ActionShard7StubHelpersResToRu::isRetainerCard).orElse(false)
                && !actor.game().wouldSelfContest(actor.controllerId(), c)
                && LibraryCardSupport.canReceiveEquipmentOrRetainer(actor.game(), c, actor);
        BiPredicate<View, View> obeAllyTarget = (actor, c) -> isRecentBurnedInAshHeap(actor, c, false)
                && c.optionalCard().map(Card::isAlly).orElse(false)
                && !actor.game().wouldSelfContest(actor.controllerId(), c);

        return CardBuilder.create(id)
                .name("Resurrection")
                .type(CardTypes.ACTION)
                .disciplines("obe val")
                .bloodCost(1)
                // [val]: own ash heap ally or retainer -> hand
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> valTarget.test(actor, c))
                                            .ifPresent(card -> {
                                                card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                card.set(Attributes.INDEX, action.actingPlayer().hand().size());
                                                card.moveTo(Region.HAND);
                                                game.reconcile();
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an ally or retainer in your ash heap burned since your last turn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .map(a -> av.game().views()
                                                .filter(c -> valTarget.test(a, c))
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWith("val"))
                        .usable(allOf(readyWithBlood(1), ActionCardHelpers.existsActorScopedView_Wave16(valTarget)))
                        .usable(StandardGameActions.handProviderUsable()))
                // [obe]: any ash heap retainer -> employ onto acting vampire
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> obeRetainerTarget.test(actor, c))
                                            .ifPresent(ret -> {
                                                int life = Math.max(0, ret.optionalCard()
                                                        .map(c -> CardCostCalculator.parsePrintedCost(c, Card.LIFE))
                                                        .orElse(1));
                                                ret.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                ret.set(Attributes.LIFE, life);
                                                ret.set(Attributes.STARTING_LIFE, life);
                                                ret.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR);
                                                ret.moveTo(Region.IN_PLAY);
                                                actor.attachView(ret);
                                                game.checkContest(ret);
                                                ret.syncProvidedGameActions();
                                                game.view().fireTriggersNow(TriggerContext.of(
                                                        TriggerType.CARD_ENTER_PLAY, ret.id()));
                                                game.reconcile();
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a retainer in any ash heap burned since your last turn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .map(a -> av.game().views()
                                                .filter(c -> obeRetainerTarget.test(a, c))
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWith("obe"))
                        .usable(allOf(readyWithBlood(1),
                                ActionCardHelpers.existsActorScopedView_Wave16(obeRetainerTarget)))
                        .usable(StandardGameActions.handProviderUsable()))
                // [OBE]: any ash heap ally -> ready unlocked & able to act this turn
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .allowsAshHeapTarget()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> obeAllyTarget.test(actor, c))
                                            .ifPresent(ally -> {
                                                int life = Math.max(0, ally.optionalCard()
                                                        .map(c -> CardCostCalculator.parsePrintedCost(c, Card.LIFE))
                                                        .orElse(1));
                                                ally.set(Attributes.CONTROLLER, action.actingPlayerId());
                                                ally.set(Attributes.LOCKED, false);
                                                ally.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null);
                                                ally.set(Attributes.LIFE, life);
                                                ally.set(Attributes.STARTING_LIFE, life);
                                                ally.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR);
                                                ally.moveTo(Region.READY);
                                                game.checkContest(ally);
                                                ally.syncProvidedGameActions();
                                                game.view().fireTriggersNow(TriggerContext.of(
                                                        TriggerType.CARD_ENTER_PLAY, ally.id()));
                                                game.reconcile();
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an ally in any ash heap burned since your last turn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .map(a -> av.game().views()
                                                .filter(c -> obeAllyTarget.test(a, c))
                                                .map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(readyWithBlood(1),
                                ActionCardHelpers.existsActorScopedView_Wave16(obeAllyTarget)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean isRetainerCard(Card card) {
        return card != null && card.get(Card.TYPE) != null && card.get(Card.TYPE).contains(CardTypes.RETAINER);
    }

    private static boolean isRecentBurnedInAshHeap(View actor, View candidate, boolean ownOnly) {
        if (actor == null || candidate == null || actor.game() == null) {
            return false;
        }
        if (candidate.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
            return false;
        }
        if (ownOnly && !actor.controllerId().equals(candidate.ownerId())) {
            return false;
        }
        if (!candidate.optionalBoolean(Attributes.BURNED_FROM_PLAY, false)) {
            return false;
        }
        PlayerView ctrl = actor.game().view().player(actor.controllerId());
        String recent = ctrl.optionalString(Attributes.RECENT_BURNED_FROM_PLAY).orElse("");
        return !recent.isBlank() && Arrays.asList(recent.split(",")).contains(candidate.id().toString());
    }

    // =========================================================================
    // 5. 101618 Retain the Quick Blood
    // =========================================================================

    /**
     * Builds {@code Retain the Quick Blood} ({@code 101618}): {@code +1} stealth; attaches to
     * acting vampire storing {@code EFFECT_LEVEL_INFERIOR} / {@code EFFECT_LEVEL_SUPERIOR}; blood
     * spent to play {@code [cel]} or {@code [qui]} cards is placed on this card (wired in
     * {@code CardCostCalculator}); during controller's unlock phase, may move up to 1 ({@code [cel][qui]})
     * or up to 2 ({@code [CEL][QUI]}) blood from this card to the vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder retainTheQuickBlood(String id) {
        return CardBuilder.create(id)
                .name("Retain the Quick Blood")
                .type(CardTypes.ACTION)
                .disciplines("cel qui")
                .gameAction(retainPlayMode(Attributes.EFFECT_LEVEL_INFERIOR, vampireWithAll("cel", "qui")))
                .gameAction(retainPlayMode(Attributes.EFFECT_LEVEL_SUPERIOR, vampireWithAllSuperior("cel", "qui")))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Retain the Quick Blood: Move Blood to Vampire")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || provider.isUsedThisTurn()
                                    || !subject.id().equals(provider.controllerId())
                                    || !inPhase(Phase.UNLOCK).test(game, subject)
                                    || !inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                    || !isActivePlayer().test(game, subject)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            return provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                    && provider.attachedTo().filter(View::isInPlay).isPresent();
                        })
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(1)
                                .max(av -> av.provider()
                                        .map(p -> {
                                            int cap = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                    p.optionalString(Attributes.EFFECT_LEVEL).orElse(null)) ? 2 : 1;
                                            return Math.max(1, Math.min(cap, p.optionalInteger(Attributes.BLOOD, 0)));
                                        })
                                        .orElse(1))
                                .unit("blood")
                                .build()
                                .withDescription("Choose how much blood to move to the attached vampire"))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            View host = provider.attachedTo().orElse(null);
                            if (host == null || !host.isInPlay()) {
                                return;
                            }
                            int maxMove = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null)) ? 2 : 1;
                            int stored = provider.optionalInteger(Attributes.BLOOD, 0);
                            int move = Math.min(Math.max(0, av.optionalInteger(Attributes.AMOUNT, 1)),
                                    Math.min(maxMove, stored));
                            if (move > 0) {
                                provider.set(Attributes.BLOOD, stored - move);
                                StandardGameActions.gainBloodCapped(host, move);
                                provider.markUsedThisTurn();
                                game.reconcile();
                            }
                        })));
    }

    private static GameActionDefinitionBuilder retainPlayMode(
            String level, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            if (!actor.isInPlay() || actor.isAnyContested() || !isReady().test(game, actor)) {
                                return;
                            }
                            ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                    game, action, actor, actor.controllerId(), c -> {
                                        c.setEffectLevel(level);
                                        c.set(Attributes.BLOOD, 0);
                                    });
                        }))
                .assignable(assignable)
                .usable(isReadyAndUnlocked())
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 6. 101620 The Return to Innocence
    // =========================================================================

    /**
     * Builds {@code The Return to Innocence} ({@code 101620}): banned, 4 blood bleed action; if
     * bleed succeeds against your prey for {@code >= 1} pool, attaches to acting vampire; burns if
     * vampire loses any blood (wired in {@code View.set}), enters torpor, or prey is ousted (wired
     * in {@code GameEventHandler}); mandatory unlock-phase {@code 101620:unlock_remove} removes
     * vampire from game and burns {@code capacity} prey pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theReturnToInnocence(String id) {
        return CardBuilder.create(id)
                .name("The Return to Innocence")
                .type(CardTypes.ACTION)
                .bloodCost(4)
                .banned()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(0)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView prey = action.actingPlayer().prey();
                                    int poolBurned = StandardGameActions.resolveBleedAction(game, action);
                                    if (poolBurned < 1 || prey == null || prey.isOusted()) {
                                        return;
                                    }
                                    UUID effectiveTarget = action.targetPlayerId().orElse(null);
                                    if (!prey.id().equals(effectiveTarget)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    if (actor.isInPlay() && !actor.isAnyContested() && isReady().test(game, actor)) {
                                        ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                game, action, actor, action.actingPlayerId(),
                                                c -> c.set(Attributes.RETURN_TO_INNOCENCE_PREY_ID, prey.id()));
                                    }
                                }))
                        .assignable(isVampire())
                        .usable(readyWithBlood(4))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay()
                                        && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_remove")
                        .name("The Return to Innocence: Remove Vampire and Burn Prey Pool")
                        .inPlayProvidedAbility()
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.UNLOCK).test(game, subject)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && game.view().currentGameAction().isEmpty()
                                && provider.attachedTo().filter(View::isInPlay).isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            View host = provider.attachedTo().orElse(null);
                            PlayerView prey = game.view().player(av.controllerId()).prey();
                            if (host == null || !host.isInPlay()) {
                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                                return;
                            }
                            int cap = Math.max(0, host.integerValue(Attributes.CAPACITY, 0).value());
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            List.copyOf(host.attachedViews())
                                    .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
                            host.moveTo(Region.REMOVED);
                            if (prey != null && !prey.isOusted() && cap > 0) {
                                StandardGameActions.payPool(game, prey, cap);
                            }
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 7. 101624 Revelation of Ecstasy
    // =========================================================================

    /**
     * Builds {@code Revelation of Ecstasy} ({@code 101624}): {@code +1} stealth directed action;
     * {@code [ser]} lock a ready minion controlled by your prey (including already-locked minions
     * per {@code [ANK 20170303]}); {@code [SER]} also add 1 corruption counter and offer optional
     * steal at threshold ({@code [TOM 19960226-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder revelationOfEcstasy(String id) {
        BiPredicate<View, View> preyMinion = (actor, v) -> v != null
                && v.isInPlay() && !v.isAnyContested()
                && isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && ActionCardHelpers.isControlledByPrey(actor, v);
        return CardBuilder.create(id)
                .name("Revelation of Ecstasy")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .gameAction(revelationEcstasyMode(false, vampireWith("ser"), preyMinion))
                .gameAction(revelationEcstasyMode(true, vampireWithSuperior("ser"), preyMinion))
                .providedGameAction(GameActionDefinitionBuilder.create(REVELATION_ECSTASY_STEAL)
                        .name("Revelation of Ecstasy: Burn Corruption Counters to Steal Minion")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn corruption counters to take control of the minion")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("STEAL", "Burn corruption counters and take control"),
                                        new ArgumentPromptSpec.OptionItem("DECLINE", "Leave corruption counters")))
                                .build())
                        .evaluate((game, av) -> {
                            if ("STEAL".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                                UUID ctrlId = av.controllerId();
                                av.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(t -> t.isInPlay() && !t.isAnyContested()
                                                && !game.wouldSelfContest(ctrlId, t))
                                        .ifPresent(target -> {
                                            int threshold = corruptionThreshold(game, target);
                                            if (MinionActionResolvers.burnCorruptionCounters(target, ctrlId, threshold)) {
                                                if (isAlly().test(game, target)) {
                                                    MinionActionResolvers.transferAllyControl(
                                                            game, target, game.view().player(ctrlId));
                                                } else {
                                                    net.vekn.vtes.cards.crypt.CryptCardHelpers.transferMinionControl(
                                                            game, target, game.view().player(ctrlId));
                                                }
                                            }
                                        });
                            }
                            ActionShard7StubHelpersRaToRe.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    private static GameActionDefinitionBuilder revelationEcstasyMode(
            boolean superior, BiPredicate<Game, View> assignable, BiPredicate<View, View> preyMinion) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                return;
                            }
                            View actor = action.actingMinion();
                            UUID ctrlId = action.actingPlayerId();
                            action.targetMinion()
                                    .filter(t -> preyMinion.test(actor, t))
                                    .ifPresent(target -> {
                                        target.set(Attributes.LOCKED, true);
                                        if (superior) {
                                            MinionActionResolvers.addCorruptionCounter(target, ctrlId, 1);
                                            int threshold = corruptionThreshold(game, target);
                                            int count = MinionActionResolvers.corruptionCounters(target, ctrlId);
                                            if (count >= threshold && !game.wouldSelfContest(ctrlId, target)) {
                                                StandardGameActions.openFollowUpPrompt(
                                                        game, REVELATION_ECSTASY_STEAL, ctrlId, target.id(), action.id(),
                                                        Map.of(Attributes.TARGET_MINION, target.id().toString()));
                                            }
                                        }
                                        game.reconcile();
                                    });
                        }))
                .argument(ActionCardHelpers.actorScopedMinionArgument(preyMinion)
                        .withDescription("Choose a ready minion controlled by your prey to lock"))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView_Wave16(preyMinion)))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static int corruptionThreshold(Game game, View minion) {
        if (isVampire().test(game, minion)) {
            return Math.max(1, minion.integerValue(Attributes.CAPACITY, 1).value());
        }
        return Math.max(1, minion.optionalCard()
                .map(c -> Math.max(
                        CardCostCalculator.parsePrintedCost(c, Card.POOL_COST),
                        CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)))
                .orElse(1));
    }

    // =========================================================================
    // 8. 101627 Revelations (Remediated: Resolution Peek+Discard+Replace & Unattached [AUS])
    // =========================================================================

    /**
     * Builds {@code Revelations} ({@code 101627}): 1 blood, {@code +1} stealth; {@code [aus]}
     * directed against prey, peeks prey's hand at resolution (no declaration leak), discards 1
     * card, clears peek before prey draws replacement ({@code [LSJ 20100119]},
     * {@code [PIB 20121031]}); {@code [AUS]} puts unattached in play so dynamic prey plays with
     * an open hand (wired in {@code ClientStateSerializer}); any minion may burn it as an action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder revelations(String id) {
        return CardBuilder.create(id)
                .name("Revelations")
                .type(CardTypes.ACTION)
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    PlayerView prey = action.actingPlayer().prey();
                                    if (prey == null || prey.isOusted() || prey.hand().isEmpty()) {
                                        return;
                                    }
                                    action.sourceCard().ifPresent(src -> {
                                        src.set(Attributes.PRIVATE_PEEK_VIEWER, action.actingPlayerId());
                                        src.set(Attributes.PRIVATE_PEEK_HAND_TARGET, prey.id());
                                    });
                                    StandardGameActions.openFollowUpPrompt(
                                            game, REVELATIONS_DISCARD, action.actingPlayerId(),
                                            action.sourceCard().map(View::id).orElse(action.actingPlayerId()),
                                            action.id(),
                                            Map.of(Attributes.TARGET_PLAYER, prey.id().toString()));
                                }))
                        .evaluate((game, av) -> {
                            PlayerView prey = game.view().player(av.controllerId()).prey();
                            if (prey != null && !prey.isOusted()) {
                                av.set(Attributes.TARGET_PLAYER, prey.id());
                            }
                        })
                        .assignable(vampireWith("aus"))
                        .usable(allOf(
                                readyWithBlood(1),
                                (game, subject) -> {
                                    if (game == null || subject == null) {
                                        return false;
                                    }
                                    PlayerView prey = game.view().player(subject.controllerId()).prey();
                                    return prey != null && !prey.isOusted();
                                }))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
                                    card.moveTo(Region.IN_PLAY);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    game.view().fireTriggersNow(TriggerContext.of(
                                            TriggerType.CARD_ENTER_PLAY, card.id()));
                                    game.reconcile();
                                })))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(REVELATIONS_DISCARD)
                        .name("Revelations: Discard 1 Card from Prey's Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card from your prey's hand to discard")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.optionalId(Attributes.TARGET_PLAYER)
                                        .map(pid -> av.game().view().player(pid))
                                        .filter(p -> !p.isOusted())
                                        .map(p -> p.hand().stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> {
                            UUID preyId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            UUID parentId = av.optionalId(Attributes.ACTION).orElse(null);
                            // Clear private peek BEFORE replacement draw ([LSJ 20100119] [PIB 20121031]).
                            av.subject().ifPresent(src -> {
                                src.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                                src.set(Attributes.PRIVATE_PEEK_HAND_TARGET, (UUID) null);
                            });
                            if (preyId != null) {
                                PlayerView prey = game.view().player(preyId);
                                if (prey != null && !prey.isOusted()) {
                                    av.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                    && preyId.equals(c.controllerId()))
                                            .ifPresent(card -> {
                                                card.moveTo(Region.ASH_HEAP);
                                                prey.reconcile();
                                                GameEventHandler.enqueueDrawToHandSize(game, preyId);
                                            });
                                }
                            }
                            ActionShard7StubHelpersRaToRe.resumeParentAction(game, parentId);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Revelations: Burn Card")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_CARD))
                                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.TARGET_CARD))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> {
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                            game.reconcile();
                                        })))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> {
                            av.set(Attributes.TARGET_CARD, p.id());
                            if (!p.controllerId().equals(av.controllerId())) {
                                av.set(Attributes.TARGET_PLAYER, p.controllerId());
                            }
                        }))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null
                                && inPhase(Phase.MINION).test(game, subject)
                                && isReadyAndUnlocked().test(game, subject)));
    }

    // =========================================================================
    // 9. 101634 Riddle Phantastique
    // =========================================================================

    /**
     * Builds {@code Riddle Phantastique} ({@code 101634}): Kiasyd, 2 blood, Burn Option
     * ({@code [ANK 20240610]}); dynamic-directed attach to ready ally or younger non-Malkavian /
     * non-Malkavian-antitribu vampire (unusable if another copy is in play) with
     * {@code floor(actorCap / 2)} riddle counters (burns immediately if 0 per
     * {@code [LSJ 20070307]}); unlock-phase counter burn wired in
     * {@code StandardTriggers.attemptNormalUnlock}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder riddlePhantastique(String id) {
        BiPredicate<View, View> eligibleTarget = (actor, target) -> {
            if (actor == null || target == null || actor.game() == null) {
                return false;
            }
            Game game = actor.game();
            if (!target.isInPlay() || target.isAnyContested() || !isReady().test(game, target)) {
                return false;
            }
            if (isAlly().test(game, target)) {
                return true;
            }
            if (!isVampire().test(game, target)) {
                return false;
            }
            if (hasAnyClan(Clan.MALKAVIAN, Clan.MALKAVIAN_ANTITRIBU).test(game, target)) {
                return false;
            }
            return CardRequirements.effectiveCapacityForCardController(game, target, actor.controllerId())
                    < CardRequirements.effectiveCapacityForCardController(game, actor, actor.controllerId());
        };
        return CardBuilder.create(id)
                .name("Riddle Phantastique")
                .type(CardTypes.ACTION)
                .clan("Kiasyd")
                .bloodCost(2)
                .burnOption()
                .usesCounters()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> {
                                    if (isAnotherRiddleInPlay(game, id)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    int counters = Math.max(0, actor.integerValue(Attributes.CAPACITY, 0).value() / 2);
                                    action.targetMinion()
                                            .filter(t -> eligibleTarget.test(actor, t))
                                            .ifPresent(target -> {
                                                View card = action.sourceCard().orElse(null);
                                                if (card == null) {
                                                    return;
                                                }
                                                ActionShard5StubHelpersM.attachCardWithEnterPlay(
                                                        game, action, target, action.actingPlayerId(),
                                                        c -> c.set(Attributes.COUNTERS, counters));
                                                // [LSJ 20070307]: If put into play with 0 counters, burns immediately.
                                                if (counters <= 0 && card.isInPlay()) {
                                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                                    game.reconcile();
                                                }
                                            });
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(eligibleTarget)
                                .withDescription("Choose an ally or younger non-Malkavian vampire for Riddle Phantastique"))
                        .assignable(vampireOfClan(Clan.KIASYD))
                        .usable(allOf(
                                readyWithBlood(2),
                                (game, s) -> !isAnotherRiddleInPlay(game, id),
                                ActionCardHelpers.existsActorScopedView_Wave16(eligibleTarget)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean isAnotherRiddleInPlay(Game game, String id) {
        return game != null && game.views().anyMatch(v -> v.isInPlay()
                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    // =========================================================================
    // 10. 101638 Rise of the Fallen
    // =========================================================================

    /**
     * Builds {@code Rise of the Fallen} ({@code 101638}): Unique, Infernal minion, {@code +1}
     * stealth undirected action; puts unattached in play (prey burns 1 pool after resolution of
     * each action during which controller burned corruption counters, wired in
     * {@code GameEventHandler}); during any Methuselah's unlock phase, may burn a controlled
     * vampire with corruption counters to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder riseOfTheFallen(String id) {
        return CardBuilder.create(id)
                .name("Rise of the Fallen")
                .type(CardTypes.ACTION)
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                    card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    card.moveTo(Region.IN_PLAY);
                                    game.checkContest(card);
                                    card.syncProvidedGameActions();
                                    game.view().fireTriggersNow(TriggerContext.of(
                                            TriggerType.CARD_ENTER_PLAY, card.id()));
                                    game.reconcile();
                                })))
                        .assignable(allOf(isMinion(), isInfernal()))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Rise of the Fallen: Burn Corrupted Vampire to Burn This Card")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !provider.isInPlay()
                                    || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !inPhase(Phase.UNLOCK).test(game, subject)
                                    || !inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                    || !isActivePlayer().test(game, subject)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            return !controlledCorruptedVampires(game, subject.id()).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a controlled vampire with corruption counters to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> controlledCorruptedVampires(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> p.isInPlay() && !p.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, p))
                                .ifPresent(provider -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(v -> controlledCorruptedVampires(game, av.controllerId()).contains(v.id()))
                                        .ifPresent(vamp -> {
                                            StandardGameActions.burnPermanentToAshHeap(game, vamp);
                                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                                            game.reconcile();
                                        }))));
    }

    private static List<UUID> controlledCorruptedVampires(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && playerId.equals(v.controllerId())
                        && isVampire().test(game, v)
                        && StandardGameActions.totalCorruptionCounters(v) > 0)
                .map(View::id)
                .toList();
    }

    // =========================================================================
    // 11. 101657 Rubicon
    // =========================================================================

    /**
     * Builds {@code Rubicon} ({@code 101657}): titled vampire, {@code +1} stealth directed action
     * burning a ready uncontested younger non-titled vampire who burned one of controller's
     * non-Red List vampires since controller's last turn ({@code [LSJ 20020429]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rubicon(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> {
            if (actor == null || v == null || actor.game() == null) {
                return false;
            }
            Game game = actor.game();
            if (!v.isInPlay() || v.isAnyContested()
                    || !isVampire().test(game, v)
                    || !isReady().test(game, v)
                    || isTitled().test(game, v)) {
                return false;
            }
            if (CardRequirements.effectiveCapacityForCardController(game, v, actor.controllerId())
                    >= CardRequirements.effectiveCapacityForCardController(game, actor, actor.controllerId())) {
                return false;
            }
            PlayerView ctrl = game.view().player(actor.controllerId());
            String killers = ctrl.optionalString(Attributes.BURNED_NON_RED_LIST_VAMP_SINCE_LAST_TURN).orElse("");
            return !killers.isBlank() && Arrays.asList(killers.split(",")).contains(v.id().toString());
        };
        return CardBuilder.create(id)
                .name("Rubicon")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .requiresTitled(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.targetMinion()
                                            .filter(t -> targetFilter.test(actor, t))
                                            .ifPresent(target -> {
                                                StandardGameActions.burnPermanentToAshHeap(game, target);
                                                game.reconcile();
                                            });
                                }))
                        .argument(ActionCardHelpers.actorScopedMinionArgument(targetFilter)
                                .withDescription("Choose a younger non-titled vampire who burned your non-Red List vampire to burn"))
                        .assignable(allOf(isVampire(), isTitled()))
                        .usable(allOf(isReadyAndUnlocked(),
                                ActionCardHelpers.existsActorScopedView_Wave16(targetFilter)))
                        .usable(StandardGameActions.handProviderUsable()));
    }
}
