package net.vekn.vtes.cards.library.action;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardSubtypes;
import net.vekn.vtes.cards.CardTypes;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Full implementations and remediations for Action Cards Shard 8, Slice 4
 * ({@code 101903} <em>Sunrise Service</em> through {@code 102046} <em>Tumnimos</em>).
 */
public final class ActionShard8StubHelpersSunToTu {

    private static final String SUNRISE_SERVICE_UNBLOCKABLE = "101903:unblockable";
    private static final String PROGENY_SETUP = "101973:setup";
    private static final String TUMNIMOS_DISCIPLINE = "102046:discipline";
    private static final Set<String> BLEED_REDIRECT_REACTION_IDS = Set.of(
            "100516", "101256", "101259", "101577", "101949", "102030");

    private ActionShard8StubHelpersSunToTu() {
    }

    // =========================================================================
    // 61. 101903 Sunrise Service
    // =========================================================================

    /**
     * Builds {@code Sunrise Service} ({@code 101903}): Sabbat {@code +1} stealth undirected attach
     * + 1 unpreventable aggravated damage; when attached vampire declares an action, controller
     * may burn Sunrise Service to make that action unblockable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sunriseService(String id) {
        return CardBuilder.create(id)
                .name("Sunrise Service")
                .type(CardTypes.ACTION)
                .sect(Sect.SABBAT)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    StandardGameActions.applyNonCombatAggravatedDamage(game, action.actingMinion(), 1);
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":on_declare")
                        .name("Sunrise Service: Burn to Make Action Unblockable")
                        .onActionDeclared()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .optional(true)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null || !src.isInPlay() || src.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, src)
                                    || act.optionalBoolean(Attributes.SUNRISE_SERVICE_PROMPTED, false)) {
                                return;
                            }
                            act.set(Attributes.SUNRISE_SERVICE_PROMPTED, true);
                            StandardGameActions.openFollowUpPrompt(
                                    game, SUNRISE_SERVICE_UNBLOCKABLE, src.controllerId(), src.id(), act.id());
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(SUNRISE_SERVICE_UNBLOCKABLE)
                        .name("Sunrise Service: Burn to Make Action Unblockable")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(OptionChoiceArgument.yesNo(
                                Attributes.OPTION,
                                "Choose whether to burn Sunrise Service to make this action unblockable",
                                "Burn Sunrise Service (unblockable)",
                                "Keep Sunrise Service"))
                        .evaluate((game, av) -> {
                            if ("YES".equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(""))) {
                                View src = av.subject().orElse(null);
                                UUID actId = av.optionalId(Attributes.ACTION).orElse(null);
                                if (src != null && src.isInPlay() && !src.isAnyContested()
                                        && actId != null && game.hasView(actId)) {
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                    game.getView(actId, ActionView.class).set(Attributes.ACTION_UNBLOCKABLE, true);
                                    game.reconcile();
                                }
                            }
                        }));
    }

    // =========================================================================
    // 62. 101911 Suspension of Disbelief (Remediated)
    // =========================================================================

    /**
     * Builds {@code Suspension of Disbelief} ({@code 101911}): {@code [chi]} bleed {@code +1};
     * {@code [CHI]} bleed {@code +2} where minion cards that reduce the bleed or change the bleed
     * target cost +1 blood/life via a declarative {@link CostModifier} (zero mutation in
     * {@code baseStealth}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder suspensionOfDisbelief(String id) {
        return CardBuilder.create(id)
                .name("Suspension of Disbelief")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return delta(null, context);
                    }

                    @Override
                    public CostDelta delta(View source, CostContext ctx) {
                        if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.gameActionDefinition() == null) {
                            return CostDelta.ZERO;
                        }
                        ActionView act = ctx.game().view().currentAction().orElse(null);
                        if (act == null || !(id + "_2").equals(act.definition().id())) {
                            return CostDelta.ZERO;
                        }
                        String cardType = ctx.card().get(Card.TYPE);
                        if (cardType == null || "Master".equalsIgnoreCase(cardType)
                                || "Event".equalsIgnoreCase(cardType)) {
                            return CostDelta.ZERO;
                        }
                        boolean reducesOrRedirects = ctx.game().actionEffectDefinitions()
                                .findById(ctx.gameActionDefinition().id())
                                .map(eff -> eff.reducesBleed() || eff.changesBleedTarget())
                                .orElse(false)
                                || BLEED_REDIRECT_REACTION_IDS.contains(ctx.card().id());
                        return reducesOrRedirects ? CostDelta.blood(1) : CostDelta.ZERO;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .description("Bleed at +1 bleed")
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWith("chi"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .description("Bleed at +2 bleed; minion cards reducing or redirecting this bleed cost +1 blood/life")
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 63. 101946 Tattoo Signal (Remediated)
    // =========================================================================

    /**
     * Builds {@code Tattoo Signal} ({@code 101946}): {@code maxOnePerMinion}, {@code burnOption},
     * Seraph {@code +1} stealth attach; lock Tattoo Signal to unlock another ready Black Hand
     * vampire you control (properly guarded against {@code CANCEL_WINDOW}/{@code PAY_COST} and
     * revalidated at evaluation).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tattooSignal(String id) {
        BiPredicate<View, View> otherLockedBh = (host, v) -> host != null && v != null
                && !v.id().equals(host.id())
                && v.isInPlay() && !v.isAnyContested()
                && Objects.equals(host.controllerId(), v.controllerId())
                && isVampire().test(host.game(), v)
                && isReady().test(host.game(), v)
                && isLocked().test(host.game(), v)
                && isBlackHand().test(host.game(), v);
        return CardBuilder.create(id)
                .name("Tattoo Signal")
                .type(CardTypes.ACTION)
                .maxOnePerMinion()
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(ActionCardHelpers::attachPlayedActionToActor))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Tattoo Signal: Lock to Unlock Black Hand Vampire")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                notInWindow(GameWindow.CANCEL_WINDOW),
                                notInWindow(GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> provider != null && subject != null
                                && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && isReady().test(game, subject)
                                && game.views().anyMatch(v -> otherLockedBh.test(subject, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another locked ready Black Hand vampire you control to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    View host = av.subject().orElse(null);
                                    if (host == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> otherLockedBh.test(host, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View host = av.subject().orElse(null);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            if (host != null && target != null && otherLockedBh.test(host, target)) {
                                av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                                target.set(Attributes.LOCKED, false);
                                game.view().appendActionLogDetail(
                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                        "Locked Tattoo Signal to unlock " + target.optionalCard().map(Card::name).orElse("vampire"));
                                game.reconcile();
                            }
                        }));
    }

    // =========================================================================
    // 64. 101947 Taunt the Caged Beast
    // =========================================================================

    /**
     * Builds {@code Taunt the Caged Beast} ({@code 101947}): {@code [ani]} {@code (D)} enter combat
     * with a vampire + 1 optional maneuver; {@code [ANI]} undirected predator-vs-prey combat (prey
     * goes first per {@code [LSJ 20070319]}; sole ready survivor gains 4 blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tauntTheCagedBeast(String id) {
        BiPredicate<View, View> otherVamp = (actor, v) -> actor != null && v != null
                && !Objects.equals(actor.controllerId(), v.controllerId())
                && isVampire().test(actor.game(), v) && isReady().test(actor.game(), v)
                && !v.isAnyContested();
        return CardBuilder.create(id)
                .name("Taunt the Caged Beast")
                .type(CardTypes.ACTION)
                .disciplines("ani")
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":survivor")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .onCombatEnd((game, combat, eff) -> {
                            View a = combat.actingMinion();
                            View d = combat.defendingMinion();
                            boolean aReady = a != null && a.isInPlay() && !a.isAnyContested()
                                    && isReady().test(game, a)
                                    && combat.pendingRegionChange(a.id()).isEmpty();
                            boolean dReady = d != null && d.isInPlay() && !d.isAnyContested()
                                    && isReady().test(game, d)
                                    && combat.pendingRegionChange(d.id()).isEmpty();
                            if (aReady ^ dReady) {
                                View survivor = aReady ? a : d;
                                StandardGameActions.gainBloodCapped(survivor, 4);
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                        CombatCarryoverSpec.Target.ACTING_MINION, id + ":maneuver"))
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(ActionCardHelpers.otherReadyMinionArgument(otherVamp)
                                .withDescription("Choose another Methuselah's ready vampire to enter combat with"))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsOtherReadyMinion(otherVamp)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    PlayerView pred = ctrl.predator();
                                    PlayerView prey = ctrl.prey();
                                    if (pred == null || prey == null || pred.isOusted() || prey.isOusted()
                                            || pred.id().equals(prey.id())) {
                                        return;
                                    }
                                    View predV = action.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView)
                                            .filter(v -> isReadyVampireOf(game, pred.id(), v)).orElse(null);
                                    View preyV = action.optionalId(Attributes.TARGET_MINION_2)
                                            .filter(game::hasView).map(game::getView)
                                            .filter(v -> isReadyVampireOf(game, prey.id(), v)).orElse(null);
                                    if (predV == null || preyV == null) {
                                        return;
                                    }
                                    // [LSJ 20070319]: Prey goes first (actingMinion = preyV, defendingMinion = predV)
                                    CombatView combat = CombatView.createFromAction(
                                            game, action, preyV.id(), predV.id(), false);
                                    CombatEffectView eff = CombatEffectView.builder(game)
                                            .combatId(combat.id())
                                            .definitionId(id + ":survivor")
                                            .duration(CombatEffectDuration.COMBAT)
                                            .usesRemaining(-1)
                                            .index(combat.nextEffectSequence())
                                            .cardId(id)
                                            .build();
                                    combat.attachView(eff);
                                    combat.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire controlled by your predator")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    PlayerView pred = av.game().view().player(av.controllerId()).predator();
                                    if (pred == null || pred.isOusted()) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isReadyVampireOf(av.game(), pred.id(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose a ready vampire controlled by your prey")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    PlayerView prey = av.game().view().player(av.controllerId()).prey();
                                    if (prey == null || prey.isOusted()) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> isReadyVampireOf(av.game(), prey.id(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(isReadyAndUnlocked(), (game, subject) -> {
                            if (game == null || subject == null) {
                                return false;
                            }
                            PlayerView ctrl = game.view().player(subject.controllerId());
                            PlayerView pred = ctrl.predator();
                            PlayerView prey = ctrl.prey();
                            if (pred == null || prey == null || pred.isOusted() || prey.isOusted()
                                    || pred.id().equals(prey.id())) {
                                return false;
                            }
                            return game.views().anyMatch(v -> isReadyVampireOf(game, pred.id(), v))
                                    && game.views().anyMatch(v -> isReadyVampireOf(game, prey.id(), v));
                        }))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean isReadyVampireOf(Game game, UUID playerId, View v) {
        return v != null && v.isInPlay() && !v.isAnyContested()
                && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v) && isReady().test(game, v);
    }

    // =========================================================================
    // 65. 101954 Temptation
    // =========================================================================

    /**
     * Builds {@code Temptation} ({@code 101954}): 1 blood dynamic {@code (D)} ({@code [LSJ 20010828]})
     * attach to ready vampire keeping controller (starts with 0 at {@code [ser]} / 1 at {@code [SER]});
     * once per turn per copy during master phase add 1 counter ({@code [LSJ 20010227]}); during
     * minion phase instantaneously burn counters &ge; host blood (incl. {@code 0 >= 0}
     * {@code [LSJ 20010828-2]}) to unlock host and take temporary control until end of turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder temptation(String id) {
        BiPredicate<Game, View> readyVamp = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isVampire().test(g, v) && isReady().test(g, v);
        return CardBuilder.create(id)
                .name("Temptation")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .bloodCost(1)
                .survivesZeroCounters()
                .gameAction(temptationMode(0, vampireWith("ser"), readyVamp))
                .gameAction(temptationMode(1, vampireWithSuperior("ser"), readyVamp))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("Temptation: Add 1 Counter")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> game != null && provider != null
                                && subject instanceof PlayerView player
                                && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && !provider.isUsedThisTurn()
                                && player.id().equals(provider.controllerId())
                                && inPhase(Phase.MASTER).test(game, player)
                                && isActivePlayer().test(game, player)
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST
                                && game.view().currentGameAction().isEmpty())
                        .evaluate((game, av) -> av.provider().ifPresent(p -> {
                            p.markUsedThisTurn();
                            p.set(Attributes.COUNTERS, p.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Temptation: Burn Counters to Take Temporary Control")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || !(subject instanceof PlayerView player)
                                    || !provider.isInPlay() || provider.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, provider)
                                    || !player.id().equals(provider.controllerId())
                                    || !inPhase(Phase.MINION).test(game, player)
                                    || game.view().currentWindow() != GameWindow.MINION_PHASE_ACTION
                                    || !isActivePlayer().test(game, player)
                                    || game.view().currentAction().isPresent()
                                    || game.view().currentCombat().isPresent()
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            View host = provider.attachedTo().orElse(null);
                            if (host == null || !host.isInPlay() || host.isAnyContested()
                                    || !isReady().test(game, host)) {
                                return false;
                            }
                            return provider.optionalInteger(Attributes.COUNTERS, 0)
                                    >= host.optionalInteger(Attributes.BLOOD, 0);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(p -> {
                            View host = p.attachedTo().orElse(null);
                            PlayerView stealer = game.view().player(av.controllerId());
                            if (host == null || !host.isInPlay() || host.isAnyContested()) {
                                return;
                            }
                            p.set(Attributes.COUNTERS, 0);
                            host.set(Attributes.LOCKED, false);
                            UUID origCtrl = host.controllerId();
                            if (!stealer.id().equals(origCtrl) && !game.wouldSelfContest(stealer.id(), host)) {
                                CryptCardHelpers.transferMinionControl(game, host, stealer);
                                host.set(Attributes.TEMPORARY_CONTROL_RETURN_TO, origCtrl);
                                host.set(Attributes.TEMPORARY_CONTROL_STEALER, stealer.id());
                            }
                            game.reconcile();
                        })));
    }

    private static GameActionDefinitionBuilder temptationMode(
            int startCounters, BiPredicate<Game, View> assignable, BiPredicate<Game, View> readyVamp) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed((game, action) -> action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_MINION))
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> readyVamp.test(game, t))
                                .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                        game, action, target, c -> {
                                            c.set(Attributes.CONTROLLER, action.actingPlayerId());
                                            c.set(Attributes.COUNTERS, startCounters);
                                        }))))
                .argument(ActionCardHelpers.inPlayMinionArgument(readyVamp)
                        .withDescription("Choose a ready vampire to receive Temptation"))
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1), existsViewMatching(readyVamp)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 66. 101964 Thanks for the Donation
    // =========================================================================

    /**
     * Builds {@code Thanks for the Donation} ({@code 101964}): {@code +1} stealth undirected
     * targeting a card contested by acting player with another Methuselah; prey pays contest cost
     * in {@code StandardGameActions.payPermanentContest} ({@code [RTR 20010711]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thanksForTheDonation(String id) {
        BiPredicate<View, View> ownContested = (actor, v) -> actor != null && v != null
                && v.isAnyContested()
                && Objects.equals(actor.controllerId(), v.optionalId(Attributes.CONTROLLER).orElse(null))
                && actor.game().hasOtherPermanentContender(v);
        return CardBuilder.create(id)
                .name("Thanks for the Donation")
                .type(CardTypes.ACTION)
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(v -> ownContested.test(actor, v))
                                            .ifPresent(contested -> ActionCardHelpers.putActionCardInPlayOnController(
                                                    game, action, c -> c.set(
                                                            Attributes.THANKS_FOR_DONATION_TARGET, contested.id())));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card you are contesting with another Methuselah")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.CONTESTED, Region.IN_PLAY, Region.READY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> ownContested.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireWith("dom"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(ownContested)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(StandardGameActions.burnInPlayCardAction(id));
    }

    // =========================================================================
    // 67. 101971 Thin-Blooded Seer
    // =========================================================================

    /**
     * Builds {@code Thin-Blooded Seer} ({@code 101971}): 1 blood, 0 stealth, {@code putsVampireInPlay};
     * transforms into 1-cap non-unique clanless sterile vampire of actor's sect with
     * {@code MANDATORY_HUNT_THIS_TURN}, 2x pre-addition blood cost multiplier
     * ({@code [PIB 20150917]} / {@code [RTR 20070707]}), and unlock-phase lock to privately view
     * top 2 cards of any library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thinBloodedSeer(String id) {
        return CardBuilder.create(id)
                .name("Thin-Blooded Seer")
                .type(CardTypes.ACTION)
                .capacity(1)
                .bloodCost(1)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public int bloodMultiplier(View source, CostContext context) {
                        if (source == null || context == null || context.payingMinion() == null) {
                            return 1;
                        }
                        return source.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                && source.id().equals(context.payingMinion().id()) ? 2 : 1;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    action.sourceCard().ifPresent(card -> {
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.set(Attributes.BECAME_VAMPIRE, true);
                                        card.set(Attributes.NON_CONTESTING, true);
                                        card.set(Attributes.CAPACITY, 1);
                                        card.set(Attributes.BLOOD, 0);
                                        card.set(Attributes.CLAN, Clan.CAITIFF.displayName());
                                        card.set(Attributes.SECT, sect.name());
                                        card.set(Card.STERILE, true);
                                        card.set(Attributes.LOCKED, false);
                                        card.set(Attributes.MANDATORY_HUNT_THIS_TURN, true);
                                        card.moveTo(Region.READY);
                                        card.syncProvidedGameActions();
                                        game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                        game.reconcile();
                                    });
                                }))
                        .assignable(allOf(isVampire(), isNonSterile(), hasMaxCapacity(2)))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Thin-Blooded Seer: Lock to Peek Top 2 Library Cards")
                        .inPlayProvidedAbility()
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null && subject != null
                                && subject.optionalBoolean(Attributes.BECAME_VAMPIRE, false)
                                && isReadyAndUnlocked().test(game, subject)
                                && !subject.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, subject)
                                && inPhase(Phase.UNLOCK).test(game, subject)
                                && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                && isActivePlayer().test(game, subject)
                                && game.view().currentGameAction().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose a Methuselah whose top 2 library cards to privately view")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> av.game().view().players().stream()
                                        .filter(p -> !p.isOusted())
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View seer = av.subject().orElse(null);
                            UUID tpId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            if (seer == null || tpId == null || !game.hasView(tpId)) {
                                return;
                            }
                            seer.set(Attributes.LOCKED, true);
                            PlayerView peeker = game.view().player(av.controllerId());
                            List<CardView> top2 = game.view().player(tpId).library().stream().limit(2).toList();
                            for (CardView c : top2) {
                                c.set(Attributes.PRIVATE_PEEK_VIEWER, peeker.id());
                            }
                            peeker.set(Attributes.PEEKED_TOP_LIBRARY_CARDS,
                                    String.join(",", top2.stream().map(v -> v.id().toString()).toList()));
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // 69. 101973 Third Tradition: Progeny
    // =========================================================================

    /**
     * Builds {@code Third Tradition: Progeny} ({@code 101973}): Prince/Justicar 1 blood {@code +1}
     * stealth {@code putsVampireInPlay}; transforms into 1-cap non-unique Camarilla vampire of
     * actor's clan unable to act this turn, and opens resolution follow-up prompt
     * ({@code [PIB 20150418]}) to optionally attach a Master: Discipline card and move 0–2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thirdTraditionProgeny(String id) {
        return CardBuilder.create(id)
                .name("Third Tradition: Progeny")
                .type(CardTypes.ACTION)
                .capacity(1)
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    String clanName = evaluatedClan(actor)
                                            .map(Clan::displayName)
                                            .orElse(Clan.CAITIFF.displayName());
                                    action.sourceCard().ifPresent(card -> {
                                        card.set(Attributes.CONTROLLER, action.actingPlayerId());
                                        card.set(Attributes.BECAME_VAMPIRE, true);
                                        card.set(Attributes.NON_CONTESTING, true);
                                        card.set(Attributes.CAPACITY, 1);
                                        card.set(Attributes.BLOOD, 0);
                                        card.set(Attributes.CLAN, clanName);
                                        card.set(Attributes.SECT, Sect.CAMARILLA.name());
                                        card.set(Attributes.LOCKED, false);
                                        card.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                                        card.moveTo(Region.READY);
                                        card.syncProvidedGameActions();
                                        game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                        game.reconcile();
                                        StandardGameActions.openFollowUpPrompt(
                                                game, PROGENY_SETUP, action.actingPlayerId(), card.id(), action.id(),
                                                Map.of(Attributes.ACTING_MINION, actor.id().toString()));
                                    });
                                }))
                        .assignable(allOf(vampireWithTitle(Title.JUSTICAR, Title.PRINCE), isNonSterile()))
                        .usable(readyWithBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(PROGENY_SETUP)
                        .name("Third Tradition: Progeny — Attach Discipline & Move Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Master: Discipline card (optional) from hand, library, or ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND, Region.LIBRARY, Region.ASH_HEAP)
                                .selections(0, 1)
                                .candidates(av -> {
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    List<UUID> ids = new ArrayList<>();
                                    for (CardView c : ctrl.hand()) {
                                        if (c.optionalCard().map(Card::isDisciplineMaster).orElse(false)) {
                                            ids.add(c.id());
                                        }
                                    }
                                    for (CardView c : ctrl.library()) {
                                        if (c.optionalCard().map(Card::isDisciplineMaster).orElse(false)) {
                                            ids.add(c.id());
                                        }
                                    }
                                    for (CardView c : ctrl.ashHeap()) {
                                        if (c.optionalCard().map(Card::isDisciplineMaster).orElse(false)) {
                                            ids.add(c.id());
                                        }
                                    }
                                    return ids;
                                })
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose 0 to 2 blood to move from the acting vampire to the new vampire")
                                .unit("blood")
                                .min(0)
                                .max(av -> {
                                    UUID actorId = av.optionalId(Attributes.ACTING_MINION).orElse(null);
                                    int avail = (actorId != null && av.game().hasView(actorId))
                                            ? av.game().getView(actorId).optionalInteger(Attributes.BLOOD, 0)
                                            : 0;
                                    return Math.min(2, avail);
                                })
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View childe = av.subject().orElse(null);
                            View sire = av.optionalId(Attributes.ACTING_MINION)
                                    .filter(game::hasView).map(game::getView).orElse(null);
                            boolean fromHand = false;
                            boolean fromLib = false;
                            if (childe != null && childe.isInPlay()) {
                                View discCard = av.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView).map(game::getView)
                                        .filter(c -> c.optionalCard().map(Card::isDisciplineMaster).orElse(false))
                                        .orElse(null);
                                if (discCard != null) {
                                    Region origReg = discCard.optionalEnum(Attributes.REGION, Region.class, null);
                                    fromHand = origReg == Region.HAND;
                                    fromLib = origReg == Region.LIBRARY;
                                    discCard.set(Attributes.CONTROLLER, ctrl.id());
                                    discCard.moveTo(Region.IN_PLAY);
                                    childe.attachView(discCard);
                                    discCard.syncProvidedGameActions();
                                    game.view().fireTriggersNow(
                                            TriggerContext.of(TriggerType.CARD_ENTER_PLAY, discCard.id()));
                                }
                                int bloodToMove = Math.max(0, Math.min(2, av.optionalInteger(Attributes.AMOUNT, 0)));
                                if (sire != null && bloodToMove > 0
                                        && sire.optionalInteger(Attributes.BLOOD, 0) >= bloodToMove) {
                                    StandardGameActions.payBlood(sire, bloodToMove);
                                    StandardGameActions.gainBloodCapped(childe, bloodToMove);
                                }
                            }
                            ctrl.reconcile();
                            if (fromLib) {
                                ctrl.shuffle(ctrl.library());
                            }
                            if (fromHand) {
                                GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                            }
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }

    // =========================================================================
    // 70. 101977 Threading the Path of Orpheus (Remediated)
    // =========================================================================

    /**
     * Builds {@code Threading the Path of Orpheus} ({@code 101977}): {@code +1} stealth undirected
     * burn an opponent's card attached to a vampire you control and lock that vampire (hardened
     * with {@code !isAnyContested()} and resolution revalidation).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder threadingThePathOfOrpheus(String id) {
        BiPredicate<View, View> oppCardOnOwnVamp = (actor, card) -> {
            if (actor == null || card == null || !card.isInPlay() || card.isAnyContested()) {
                return false;
            }
            if (Objects.equals(actor.controllerId(), card.optionalId(Attributes.OWNER).orElse(null))) {
                return false;
            }
            View host = card.attachedTo().orElse(null);
            return host != null && host.isInPlay() && !host.isAnyContested()
                    && isVampire().test(actor.game(), host)
                    && Objects.equals(actor.controllerId(), host.controllerId());
        };
        return CardBuilder.create(id)
                .name("Threading the Path of Orpheus")
                .type(CardTypes.ACTION)
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(c -> oppCardOnOwnVamp.test(actor, c))
                                            .ifPresent(card -> {
                                                View host = card.attachedTo().orElse(null);
                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                                if (host != null) {
                                                    host.set(Attributes.LOCKED, true);
                                                }
                                                game.view().appendCurrentActionLogDetail(
                                                        "Burned " + card.optionalCard().map(Card::name).orElse("card")
                                                                + " and locked host vampire");
                                                game.reconcile();
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an opponent's card attached to a vampire you control to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> oppCardOnOwnVamp.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(oppCardOnOwnVamp)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 71. 101981 Thrones Crumble (Remediated)
    // =========================================================================

    /**
     * Builds {@code Thrones Crumble} ({@code 101981}): {@code +1} stealth dynamic {@code (D)}
     * burn 2 blood from a ready titled vampire ({@code [SER]} also locks them).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thronesCrumble(String id) {
        BiPredicate<Game, View> readyTitled = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isVampire().test(g, v) && isReady().test(g, v) && isTitled().test(g, v);
        return CardBuilder.create(id)
                .name("Thrones Crumble")
                .type(CardTypes.ACTION)
                .disciplines("ser")
                .gameAction(thronesCrumbleMode(false, vampireWith("ser"), readyTitled))
                .gameAction(thronesCrumbleMode(true, vampireWithSuperior("ser"), readyTitled));
    }

    private static GameActionDefinitionBuilder thronesCrumbleMode(
            boolean superior, BiPredicate<Game, View> assignable, BiPredicate<Game, View> readyTitled) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed((game, action) -> action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_MINION))
                        .resolveAction((game, action) -> action.targetMinion()
                                .filter(t -> readyTitled.test(game, t))
                                .ifPresent(target -> {
                                    ActionCardHelpers.burnUpToBlood(target, 2);
                                    if (superior) {
                                        target.set(Attributes.LOCKED, true);
                                    }
                                    game.view().appendCurrentActionLogDetail(
                                            "Burned up to 2 blood from " + target.optionalCard().map(Card::name).orElse("vampire")
                                                    + (superior ? " and locked" : ""));
                                })))
                .argument(ActionCardHelpers.inPlayMinionArgument(readyTitled)
                        .withDescription("Choose a ready titled vampire to burn 2 blood from"))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyTitled)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 73. 101997 Total Insanity
    // =========================================================================

    /**
     * Builds {@code Total Insanity} ({@code 101997}): dynamic {@code (D)} attach to ready ally or
     * younger vampire ({@code -1} stealth; {@code [DEM]} cannot play Action cards); gains 1 counter
     * during host's controller's unlock phase and burns at 3 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder totalInsanity(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> actor != null && v != null
                && ActionCardHelpers.allyOrYoungerReadyMinions(actor.game(), actor).stream()
                .anyMatch(cand -> cand.id().equals(v.id()));
        return CardBuilder.create(id)
                .name("Total Insanity")
                .type(CardTypes.ACTION)
                .disciplines("dem")
                .survivesZeroCounters()
                .attributeEffect(Attributes.STEALTH, -1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                        return current != null
                                ? current.alter("true", "Total Insanity [DEM]")
                                : net.vekn.vtes.views.Value.of("true", "Total Insanity [DEM]");
                    }

                    @Override
                    public String attribute() {
                        return Attributes.CANNOT_PLAY_ACTION_CARDS;
                    }

                    @Override
                    public String effectLevel() {
                        return Attributes.EFFECT_LEVEL_SUPERIOR;
                    }
                })
                .gameAction(totalInsanityMode(false, vampireWith("dem"), targetFilter))
                .gameAction(totalInsanityMode(true, vampireWithSuperior("dem"), targetFilter))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_counter")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            if (!src.isInPlay() || src.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, src)) {
                                return;
                            }
                            View host = src.attachedTo().orElse(null);
                            if (host == null || !Objects.equals(host.controllerId(), game.view().activePlayerId())) {
                                return;
                            }
                            int next = src.optionalInteger(Attributes.COUNTERS, 0) + 1;
                            if (next >= 3) {
                                StandardGameActions.burnPermanentToAshHeap(game, src);
                            } else {
                                src.set(Attributes.COUNTERS, next);
                            }
                            game.reconcile();
                        })));
    }

    private static GameActionDefinitionBuilder totalInsanityMode(
            boolean superior, BiPredicate<Game, View> assignable, BiPredicate<View, View> targetFilter) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed((game, action) -> action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_MINION))
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.targetMinion()
                                    .filter(t -> targetFilter.test(actor, t))
                                    .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                            game, action, target, c -> {
                                                c.set(Attributes.EFFECT_LEVEL,
                                                        superior ? Attributes.EFFECT_LEVEL_SUPERIOR
                                                                : Attributes.EFFECT_LEVEL_INFERIOR);
                                            }));
                        }))
                .argument(ActionCardHelpers.actorScopedMinionArgument(targetFilter)
                        .withDescription("Choose a ready ally or younger vampire to receive Total Insanity"))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(targetFilter)))
                .usable(StandardGameActions.handProviderUsable());
    }

    // =========================================================================
    // 75. 102007 Trainer
    // =========================================================================

    /**
     * Builds {@code Trainer} ({@code 102007}): {@code +1} stealth; {@code [ani]} {@code (D)} steal
     * another Methuselah's animal retainer; {@code [ANI]} attach (max 1 per minion) adding
     * {@code +1} blood cost to other vampires' {@code [ani]} cards and suppressing other minions'
     * animal retainers while bearer is acting or in combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trainer(String id) {
        BiPredicate<View, View> otherAnimalRetainer = (actor, v) -> actor != null && v != null
                && v.isInPlay() && !v.isAnyContested()
                && !Objects.equals(actor.controllerId(), v.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardTypes.RETAINER.equalsIgnoreCase(v.get(Card.TYPE))
                && v.optionalCard().map(c -> c.hasSubtype(CardSubtypes.ANIMAL)).orElse(false)
                && !actor.game().wouldSelfContest(actor.controllerId(), v)
                && LibraryCardSupport.canReceiveEquipmentOrRetainer(actor.game(), v, actor);
        return CardBuilder.create(id)
                .name("Trainer")
                .type(CardTypes.ACTION)
                .disciplines("ani")
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext ctx) {
                        if (source == null || ctx == null || ctx.game() == null
                                || ctx.payingMinion() == null || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                            return CostDelta.ZERO;
                        }
                        View host = source.attachedTo().orElse(null);
                        if (host == null || host.id().equals(ctx.payingMinion().id())
                                || !isTrainerHostActive(ctx.game(), host)) {
                            return CostDelta.ZERO;
                        }
                        boolean requiresAni = CardRequirements.cardRequiresDiscipline(
                                ctx.card(), ctx.gameActionDefinition(), "ani");
                        return requiresAni ? CostDelta.blood(1) : CostDelta.ZERO;
                    }
                })
                .combatModifier(new CombatModifier() {
                    @Override
                    public boolean suppressesPermanent(Game game, View source, View permanent) {
                        if (game == null || source == null || permanent == null
                                || !CardTypes.RETAINER.equalsIgnoreCase(permanent.get(Card.TYPE))
                                || !permanent.optionalCard().map(c -> c.hasSubtype(CardSubtypes.ANIMAL)).orElse(false)) {
                            return false;
                        }
                        View host = source.attachedTo().orElse(null);
                        if (host == null || !isTrainerHostActive(game, host)) {
                            return false;
                        }
                        return !permanent.attachedToId().map(host.id()::equals).orElse(false);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(r -> otherAnimalRetainer.test(actor, r))
                                            .ifPresent(ret -> LibraryCardSupport.transferEquipmentOrRetainer(
                                                    game, ret, actor));
                                }))
                        .argument(ActionCardHelpers.actorScopedCardArgument(otherAnimalRetainer)
                                .withDescription("Choose an animal retainer controlled by another Methuselah to steal"))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(otherAnimalRetainer)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    if (notHasAttachedCard(id).test(game, action.actingMinion())) {
                                        ActionCardHelpers.attachPlayedActionToActor(game, action);
                                    }
                                }))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static boolean isTrainerHostActive(Game game, View host) {
        if (game == null || host == null) {
            return false;
        }
        boolean acting = game.view().currentAction()
                .map(a -> host.id().equals(a.actingMinionId()))
                .orElse(false);
        boolean inCombat = game.view().currentCombat()
                .map(c -> c.isCombatant(host.id()))
                .orElse(false);
        return acting || inCombat;
    }

    // =========================================================================
    // 76. 102013 Travelers Obey the Tenets
    // =========================================================================

    /**
     * Builds {@code Travelers Obey the Tenets} ({@code 102013}): Magaji {@code +1} stealth max 1
     * per Methuselah; after a vampire succeeds at a directed action targeting controller (except
     * burning this card), acting vampire takes 1 unpreventable normal damage; vampire-only
     * {@code (D)} burn action taking no damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder travelersObeyTheTenets(String id) {
        return CardBuilder.create(id)
                .name("Travelers Obey the Tenets")
                .type(CardTypes.ACTION)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    UUID ctrlId = action.actingPlayerId();
                                    boolean alreadyHas = game.views().anyMatch(v -> v.isInPlay()
                                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                                    if (!alreadyHas) {
                                        ActionCardHelpers.putActionCardInPlayOnController(game, action, null);
                                    }
                                }))
                        .assignable(vampireWithTitle(Title.MAGAJI))
                        .usable(allOf(isReadyAndUnlocked(), (game, s) -> game != null && s != null
                                && game.views().noneMatch(v -> v.isInPlay()
                                        && s.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                        && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Travelers Obey the Tenets: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed((game, action) -> action != null
                                        && action.sourceCard()
                                        .map(src -> !action.actingPlayerId().equals(src.controllerId()))
                                        .orElse(false))
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(src -> {
                                    if (src.isInPlay() && !src.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, src)) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                    }
                                })))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && isReadyAndUnlocked().test(game, subject)))
                .trigger(TriggerDefinitionBuilder.create(id + ":punish_directed")
                        .name("Travelers Obey the Tenets: 1 Unpreventable Damage")
                        .onActionResolved()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            if (!src.isInPlay() || src.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, src)
                                    || context.actionOutcome().orElse(null) != ActionOutcome.SUCCESSFUL) {
                                return;
                            }
                            ActionView act = game.view().currentAction().orElse(null);
                            if (act == null || !act.isDirected()
                                    || (id + ":burn").equals(act.definition().id())) {
                                return;
                            }
                            View actor = act.actingMinion();
                            if (actor == null || !isVampire().test(game, actor) || !actor.isInPlay()) {
                                return;
                            }
                            UUID ctrlId = src.controllerId();
                            boolean targetedCtrl = act.effectiveTargetPlayerId().map(ctrlId::equals).orElse(false)
                                    || act.targetPlayerIds().contains(ctrlId);
                            if (targetedCtrl) {
                                MinionActionResolvers.inflictNonCombatDamage(game, src, actor, 1, false);
                            }
                        })));
    }

    // =========================================================================
    // 77. 102016 Treat the Sick Mind (Remediated)
    // =========================================================================

    /**
     * Builds {@code Treat the Sick Mind} ({@code 102016}): {@code [dem]} unlock locked ally or
     * younger vampire; {@code [obe]} unlock + gain 1 blood/life; {@code [OBE]} genuine
     * {@code .reaction().cancelWindow()} canceling a card played from hand (or as if from hand)
     * that would be put on another Methuselah's vampire with Dementation ({@code [LSJ 20061207]} /
     * {@code [LSJ 20060106]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder treatTheSickMind(String id) {
        BiPredicate<View, View> lockedAllyOrYounger = (actor, v) -> actor != null && v != null
                && v.isInPlay() && !v.isAnyContested()
                && isReady().test(actor.game(), v) && isLocked().test(actor.game(), v)
                && (isAlly().test(actor.game(), v)
                || (isVampire().test(actor.game(), v)
                && CardRequirements.effectiveCapacityForCardController(actor.game(), v, actor.controllerId())
                        < CardRequirements.effectiveCapacityForCardController(actor.game(), actor, actor.controllerId())));
        return CardBuilder.create(id)
                .name("Treat the Sick Mind")
                .type("Action / Reaction")
                .disciplines("dem obe")
                .gameAction(treatTheSickMindActionMode(false, vampireWith("dem"), lockedAllyOrYounger))
                .gameAction(treatTheSickMindActionMode(true, vampireWith("obe"), lockedAllyOrYounger))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction())
                        .cancelWindow()
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                (game, subject) -> isCancelWindowCardPutOnOtherDemVampire(game, subject)))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.cancelParent()));
    }

    private static GameActionDefinitionBuilder treatTheSickMindActionMode(
            boolean healOne, BiPredicate<Game, View> assignable, BiPredicate<View, View> filter) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed((game, action) -> action != null
                                && StandardGameActions.isTargetControlledByOtherPlayer(
                                        game, action, Attributes.TARGET_MINION))
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            action.targetMinion()
                                    .filter(t -> filter.test(actor, t))
                                    .ifPresent(target -> {
                                        target.set(Attributes.LOCKED, false);
                                        if (healOne) {
                                            if (isVampire().test(game, target)) {
                                                StandardGameActions.gainBloodCapped(target, 1);
                                            } else if (isAlly().test(game, target)) {
                                                ActionCardHelpers.healAllyLife(target, 1);
                                            }
                                        }
                                        game.view().appendCurrentActionLogDetail(
                                                "Unlocked " + target.optionalCard().map(Card::name).orElse("minion")
                                                        + (healOne ? " (+1 blood/life)" : ""));
                                    });
                        }))
                .argument(ActionCardHelpers.actorScopedMinionArgument(filter)
                        .withDescription("Choose a locked ready ally or younger vampire to unlock"))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), ActionCardHelpers.existsActorScopedView(filter)))
                .usable(StandardGameActions.handProviderUsable());
    }

    private static boolean isCancelWindowCardPutOnOtherDemVampire(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        GameActionView pending = game.view().currentGameAction().orElse(null);
        if (pending == null || !LibraryCardSupport.isCardPutOnMinion(game, pending)) {
            return false;
        }
        for (String key : List.of(Attributes.TARGET_MINION, Attributes.TARGET_CARD, Attributes.TARGET)) {
            UUID tid = pending.optionalId(key).orElse(null);
            if (tid != null && game.hasView(tid)) {
                View target = game.getView(tid);
                if (target.isInPlay() && !target.isAnyContested()
                        && isVampire().test(game, target)
                        && !Objects.equals(subject.controllerId(), target.controllerId())
                        && hasActualDiscipline("dem").test(game, target)) {
                    return true;
                }
            }
        }
        return false;
    }

    // =========================================================================
    // 78. 102024 The Trick of the Danya (Remediated)
    // =========================================================================

    /**
     * Builds {@code The Trick of the Danya} ({@code 102024}): Ravnos {@code +1} stealth
     * {@code (D)} move 1 blood from a vampire in prey's uncontrolled region to self or an
     * uncontrolled vampire you control (hardened with full resolution revalidation and GameLog).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theTrickOfTheDanya(String id) {
        return CardBuilder.create(id)
                .name("The Trick of the Danya")
                .type(CardTypes.ACTION)
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer();
                                    PlayerView prey = ctrl.prey();
                                    if (prey == null || prey.isOusted()) {
                                        return;
                                    }
                                    View src = action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView).map(game::getView)
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                    && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                            .orElse(null);
                                    if (src == null) {
                                        return;
                                    }
                                    View dst = action.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView).map(game::getView)
                                            .filter(v -> v.id().equals(ctrl.id())
                                                    || (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                    && ctrl.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                    && v.optionalCard().map(Card::isVampire).orElse(false)))
                                            .orElse(ctrl);
                                    StandardGameActions.payBlood(src, 1);
                                    if (dst.id().equals(ctrl.id())) {
                                        StandardGameActions.gainActingPlayerPool(action, 1);
                                    } else {
                                        StandardGameActions.gainBlood(dst, 1);
                                    }
                                    game.view().appendCurrentActionLogDetail(
                                            "Moved 1 blood from prey's uncontrolled minion");
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an uncontrolled minion in your prey's uncontrolled region with at least 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    PlayerView prey = av.game().view().player(av.controllerId()).prey();
                                    if (prey == null || prey.isOusted()) {
                                        return List.of();
                                    }
                                    return prey.uncontrolled().stream()
                                            .filter(c -> c.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose your pool or an uncontrolled vampire you control to receive 1 blood")
                                .entityTypes(EntityType.PLAYER, EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    List<UUID> ids = new ArrayList<>();
                                    ids.add(av.controllerId());
                                    av.game().view().player(av.controllerId()).uncontrolled().stream()
                                            .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                                            .map(View::id)
                                            .forEach(ids::add);
                                    return ids;
                                })
                                .build())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(1), (game, s) -> {
                            if (game == null || s == null) {
                                return false;
                            }
                            PlayerView prey = game.view().player(s.controllerId()).prey();
                            return prey != null && !prey.isOusted()
                                    && prey.uncontrolled().stream()
                                    .anyMatch(c -> c.optionalInteger(Attributes.BLOOD, 0) >= 1);
                        }))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 79. 102025 Triole's Revenge
    // =========================================================================

    /**
     * Builds {@code Triole's Revenge} ({@code 102025}): Brujah 2 blood {@code +1} stealth dynamic
     * {@code (D)} attach to ready Ventrue below full capacity; attached Ventrue must hunt as first
     * action each minion phase (and burns if resolving a hunt at full capacity in
     * {@code StandardMinionLifecycleActions.resolveHuntAction} per {@code [TOM 19951212-3]}); any
     * Ventrue may burn it as an undirected action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder triolesRevenge(String id) {
        BiPredicate<Game, View> hungryVentrue = (g, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isVampire().test(g, v) && isReady().test(g, v)
                && hasClan(Clan.VENTRUE).test(g, v)
                && v.optionalInteger(Attributes.BLOOD, 0) < v.integerValue(Attributes.CAPACITY, 0).value();
        return CardBuilder.create(id)
                .name("Triole's Revenge")
                .type(CardTypes.ACTION)
                .clan("Brujah")
                .bloodCost(2)
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> actionDefinitionProhibitionReason(
                            Game game, View source, View actor, String actionDefinitionId) {
                        if (source == null || actor == null
                                || !source.attachedToId().map(actor.id()::equals).orElse(false)
                                || !hasClan(Clan.VENTRUE).test(game, actor)
                                || actor.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false)) {
                            return Optional.empty();
                        }
                        boolean isHunt = StandardGameActions.HUNT.equals(actionDefinitionId)
                                || game.actionDefinitions().findById(actionDefinitionId)
                                .map(d -> d.actionKind() == ActionKind.HUNT)
                                .orElse(false);
                        return isHunt
                                ? Optional.empty()
                                : Optional.of("Triole's Revenge requires this Ventrue to hunt as its first action");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null
                                        && StandardGameActions.isTargetControlledByOtherPlayer(
                                                game, action, Attributes.TARGET_MINION))
                                .resolveAction((game, action) -> action.targetMinion()
                                        .filter(t -> hungryVentrue.test(game, t))
                                        .ifPresent(target -> ActionCardHelpers.attachActionCardToView(
                                                game, action, target, null))))
                        .argument(ActionCardHelpers.inPlayMinionArgument(hungryVentrue)
                                .withDescription("Choose a ready Ventrue with less blood than capacity"))
                        .assignable(vampireOfClan(Clan.BRUJAH))
                        .usable(allOf(readyWithBlood(2), existsViewMatching(hungryVentrue)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Triole's Revenge: Burn")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(false)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(src -> {
                                    if (src.isInPlay() && !src.isAnyContested()
                                            && !CombatModifier.isPermanentSuppressed(game, src)) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                    }
                                })))
                        .assignable(vampireOfClan(Clan.VENTRUE))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay() && !provider.isAnyContested()
                                && !CombatModifier.isPermanentSuppressed(game, provider)
                                && isReadyAndUnlocked().test(game, subject)));
    }

    // =========================================================================
    // 80. 102045 Truth of Blood
    // =========================================================================

    /**
     * Builds {@code Truth of Blood} ({@code 102045}): {@code [aus][qui]} bleed {@code +1} /
     * {@code [AUS][QUI]} bleed {@code +2}; if blocked, pre-{@code ACTION_BLOCKED} discard of 2
     * random cards with delayed replacement is enforced in {@code ActionView.applyTruthOfBloodBeforeBlock}
     * ({@code [ANK 20220116]} / {@code [LSJ 20091125]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder truthOfBlood(String id) {
        return CardBuilder.create(id)
                .name("Truth of Blood")
                .type(CardTypes.ACTION)
                .disciplines("aus qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithAll("aus", "qui"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireWithAllSuperior("aus", "qui"))
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    // =========================================================================
    // 81. 102046 Tumnimos
    // =========================================================================

    /**
     * Builds {@code Tumnimos} ({@code 102046}): Ravnos cap &ge; 5, 2 blood {@code +1} stealth
     * {@code putsVampireInPlay}; transforms into 2-cap non-unique Ravnos of actor's sect with
     * {@code [chi]} and {@code MANDATORY_HUNT_THIS_TURN}, and optionally attaches a Master:
     * Discipline card from hand (replacing drawn card).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tumnimos(String id) {
        return CardBuilder.create(id)
                .name("Tumnimos")
                .type(CardTypes.ACTION)
                .clan("Ravnos")
                .capacity(2)
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .putsVampireInPlay()
                                .resolveAction((game, action) -> {
                                    if (action.optionalBoolean(Attributes.FOLLOWUP_DONE, false)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    Sect sect = actor.enumValue(Attributes.SECT, Sect.class, Sect.INDEPENDENT).value();
                                    PlayerView ctrl = action.actingPlayer();
                                    action.sourceCard().ifPresent(card -> {
                                        card.set(Attributes.CONTROLLER, ctrl.id());
                                        card.set(Attributes.BECAME_VAMPIRE, true);
                                        card.set(Attributes.NON_CONTESTING, true);
                                        card.set(Attributes.CAPACITY, 2);
                                        card.set(Attributes.BLOOD, 0);
                                        card.set(Attributes.CLAN, Clan.RAVNOS.displayName());
                                        card.set(Attributes.SECT, sect.name());
                                        card.set(Disciplines.CHIMERSTRY, DisciplineLevel.INFERIOR);
                                        card.set(Attributes.LOCKED, false);
                                        card.set(Attributes.MANDATORY_HUNT_THIS_TURN, true);
                                        card.moveTo(Region.READY);
                                        card.syncProvidedGameActions();
                                        game.view().fireTriggersNow(
                                                TriggerContext.of(TriggerType.CARD_ENTER_PLAY, card.id()));
                                        game.reconcile();
                                        boolean hasDiscInHand = ctrl.hand().stream()
                                                .anyMatch(c -> c.optionalCard()
                                                        .map(Card::isDisciplineMaster)
                                                        .orElse(false));
                                        if (hasDiscInHand) {
                                            StandardGameActions.openFollowUpPrompt(
                                                    game, TUMNIMOS_DISCIPLINE, ctrl.id(), card.id(), action.id());
                                        }
                                    });
                                }))
                        .assignable(allOf(vampireOfClan(Clan.RAVNOS), isNonSterile(), hasMinCapacity(5)))
                        .usable(readyWithBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(TUMNIMOS_DISCIPLINE)
                        .name("Tumnimos: Optionally Attach Discipline Card from Hand")
                        .use()
                        .assignable(isPlayer())
                        .usable((g, s) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Master: Discipline card (optional) from your hand to attach")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 1)
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .filter(c -> c.optionalCard().map(Card::isDisciplineMaster).orElse(false))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View childe = av.subject().orElse(null);
                            if (childe != null && childe.isInPlay()) {
                                av.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                && c.optionalCard().map(Card::isDisciplineMaster).orElse(false))
                                        .ifPresent(disc -> {
                                            disc.set(Attributes.CONTROLLER, ctrl.id());
                                            disc.moveTo(Region.IN_PLAY);
                                            childe.attachView(disc);
                                            disc.syncProvidedGameActions();
                                            game.view().fireTriggersNow(
                                                    TriggerContext.of(TriggerType.CARD_ENTER_PLAY, disc.id()));
                                            ctrl.reconcile();
                                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                                        });
                            }
                            ActionShard8StubHelpersSaToSh.resumeParentAction(
                                    game, av.optionalId(Attributes.ACTION).orElse(null));
                        }));
    }
}
