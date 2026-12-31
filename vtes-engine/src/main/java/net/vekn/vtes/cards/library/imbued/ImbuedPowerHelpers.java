package net.vekn.vtes.cards.library.imbued;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.*;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.definitions.*;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.*;

import java.util.*;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Shared helpers and Wave 1 card builders for Imbued {@code Power} library cards.
 * <p>
 * Implements VEKN Section 11.4 Imbued Power rules:
 * <ul>
 *   <li>Playing a Power card from hand is a {@code +1} stealth undirected minion-phase action.</li>
 *   <li>When the Power-play action succeeds, the Power attaches to the acting imbued and the
 *       imbued unlocks at the end of the action.</li>
 *   <li>An imbued may hold at most one copy of any given Power card.</li>
 *   <li>An imbued cannot hold more Power cards than the number of virtues it possesses.</li>
 *   <li>An imbued can hold at most {@link StandardGameActions#MAX_IMBUED_CONVICTIONS} (5)
 *       convictions.</li>
 * </ul>
 */
public final class ImbuedPowerHelpers {

    /**
     * All 7 Imbued virtue discipline names.
     */
    public static final List<String> VIRTUES = List.of(
            Disciplines.DEFENSE,
            Disciplines.INNOCENCE,
            Disciplines.JUDGMENT,
            Disciplines.MARTYRDOM,
            Disciplines.REDEMPTION,
            Disciplines.VENGEANCE,
            Disciplines.VISION
    );

    /**
     * Follow-up game action ID for {@code Respire} ({@code 101611}) optional conviction gain
     * after successfully inflicting 1 damage on a vampire with capacity less than 6.
     */
    public static final String RESPIRE_GAIN_CONVICTION = "101611:gain_conviction";

    private ImbuedPowerHelpers() {
    }

    /**
     * Returns standalone follow-up {@link GameActionDefinition}s used by Imbued Power cards.
     *
     * @return immutable list of follow-up game action definitions
     */
    public static List<GameActionDefinition> followUpDefinitions() {
        List<GameActionDefinition> all = new ArrayList<>();
        all.add(respireGainConvictionFollowUp());
        all.addAll(ImbuedPowersWave2.followUpDefinitions());
        return List.copyOf(all);
    }

    /**
     * Counts the number of distinct Imbued virtues currently possessed by {@code imbued}.
     *
     * @param game   current game instance
     * @param imbued candidate imbued view
     * @return virtue count ({@code >= 0})
     */
    public static int virtueCount(Game game, View imbued) {
        if (game == null || imbued == null) {
            return 0;
        }
        int count = 0;
        for (String virtue : VIRTUES) {
            if (hasDiscipline(virtue).test(game, imbued)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts the number of active in-play {@code Power} cards currently attached to {@code imbued}.
     *
     * @param imbued candidate imbued view
     * @return attached power count ({@code >= 0})
     */
    public static int attachedPowerCount(View imbued) {
        if (imbued == null) {
            return 0;
        }
        return (int) imbued.attachedViews().stream()
                .filter(v -> v.isActiveInPlay()
                        && v.optionalCard()
                        .map(c -> CardTypes.POWER.equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(false))
                .count();
    }

    /**
     * Returns {@code true} if {@code imbued} currently has an active in-play attached card with
     * KRCG card ID {@code cardId}.
     *
     * @param imbued host imbued view
     * @param cardId KRCG card ID
     * @return {@code true} when attached and active
     */
    public static boolean hasAttachedCardId(View imbued, String cardId) {
        if (imbued == null || cardId == null) {
            return false;
        }
        return imbued.attachedViews().stream()
                .anyMatch(v -> v.isActiveInPlay() && v.hasCardId(cardId));
    }

    /**
     * Returns {@code true} if {@code imbued} is legally allowed to attach a new copy of Power card
     * {@code powerCardId}: ready and uncontested, does not already have a copy of
     * {@code powerCardId}, and currently holds fewer Power cards than virtues.
     *
     * @param game        current game instance
     * @param imbued      acting imbued view
     * @param powerCardId KRCG card ID of the Power card being played
     * @return {@code true} when the imbued can attach this Power card
     */
    public static boolean canAttachPowerCard(Game game, View imbued, String powerCardId) {
        if (game == null || imbued == null || powerCardId == null
                || !imbued.isInReadyRegion() || imbued.isAnyContested()) {
            return false;
        }
        if (hasAttachedCardId(imbued, powerCardId)) {
            return false;
        }
        return attachedPowerCount(imbued) < virtueCount(game, imbued);
    }

    /**
     * Returns {@code true} if {@code provider} is an active in-play Power card attached to
     * {@code subject}.
     *
     * @param provider Power card view
     * @param subject  host imbued view
     * @return {@code true} when attached and active
     */
    public static boolean isAttachedPowerActive(View provider, View subject) {
        return provider != null
                && provider.isActiveInPlay()
                && subject != null
                && provider.attachedToId().map(subject.id()::equals).orElse(false);
    }

    /**
     * Returns {@code true} if {@code view} is a mortal minion (an Imbued or a Mortal ally).
     *
     * @param game current game instance
     * @param view candidate minion view
     * @return {@code true} when {@code view} is a mortal
     */
    public static boolean isMortal(Game game, View view) {
        if (game == null || view == null) {
            return false;
        }
        if (isImbued().test(game, view)) {
            return true;
        }
        if (!isAlly().test(game, view)) {
            return false;
        }
        if (view.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            return true;
        }
        String liveSubtype = view.optionalString(Card.SUBTYPE).orElse("");
        if (CardSubtypes.MORTAL.equalsIgnoreCase(liveSubtype)) {
            return true;
        }
        return view.optionalCard()
                .map(c -> c.hasSubtype(CardSubtypes.MORTAL))
                .orElse(false);
    }

    /**
     * Returns {@code true} if {@code card} is an Imbued {@code Conviction} library card.
     *
     * @param card card definition, may be {@code null}
     * @return {@code true} for Conviction cards
     */
    public static boolean isConvictionCard(Card card) {
        if (card == null) {
            return false;
        }
        String type = card.get(Card.TYPE);
        return type != null && (CardTypes.CONVICTION.equalsIgnoreCase(type)
                || type.contains(CardTypes.CONVICTION));
    }

    /**
     * Returns all Conviction card UUIDs in {@code player}'s hand and ash heap.
     *
     * @param player Methuselah view
     * @return list of candidate Conviction card UUIDs
     */
    public static List<UUID> handOrAshHeapConvictionIds(PlayerView player) {
        if (player == null || player.isOusted()) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>();
        player.hand().stream()
                .filter(c -> c.optionalCard().map(ImbuedPowerHelpers::isConvictionCard).orElse(false))
                .map(View::id)
                .forEach(ids::add);
        player.ashHeap().stream()
                .filter(c -> c.optionalCard().map(ImbuedPowerHelpers::isConvictionCard).orElse(false))
                .map(View::id)
                .forEach(ids::add);
        return ids;
    }

    /**
     * Moves a Conviction card from its controller's hand or ash heap onto {@code imbued} in play,
     * honoring the {@link StandardGameActions#MAX_IMBUED_CONVICTIONS} (5) conviction cap.
     *
     * @param game             current game instance
     * @param imbued           destination imbued in play
     * @param convictionCardId UUID of the Conviction card in hand or ash heap
     * @param actionLogId      optional action log entry UUID for recording a detail line
     * @return {@code true} if the Conviction card was attached
     */
    public static boolean moveConvictionFromHandOrAshHeap(
            Game game, View imbued, UUID convictionCardId, UUID actionLogId) {
        if (game == null || imbued == null || convictionCardId == null
                || !imbued.isInPlay() || imbued.isAnyContested()
                || !isImbued().test(game, imbued)
                || StandardGameActions.convictionCount(imbued) >= StandardGameActions.MAX_IMBUED_CONVICTIONS
                || !game.hasView(convictionCardId)) {
            return false;
        }
        View conv = game.getView(convictionCardId);
        Region reg = conv.optionalEnum(Attributes.REGION, Region.class, null);
        if (reg != Region.HAND && reg != Region.ASH_HEAP) {
            return false;
        }
        if (!conv.optionalCard().map(ImbuedPowerHelpers::isConvictionCard).orElse(false)) {
            return false;
        }
        String fromLabel = reg == Region.HAND ? "hand" : "ash heap";
        conv.set(Attributes.CONTROLLER, imbued.controllerId());
        conv.moveTo(Region.IN_PLAY);
        imbued.attachView(conv);
        conv.syncProvidedGameActions();
        game.reconcile();
        String convName = conv.optionalCard().map(Card::name).orElse("Conviction");
        String imbuedName = imbued.optionalCard().map(Card::name).orElse("Imbued");
        if (actionLogId != null) {
            game.view().appendActionLogDetail(
                    actionLogId, "moved " + convName + " from " + fromLabel + " to " + imbuedName);
        }
        return true;
    }

    /**
     * Builds the standard minion-phase {@code +1} stealth undirected attach action for playing a
     * {@code Power} card from hand onto a ready, unlocked Imbued meeting its virtue requirement.
     * On success, attaches the Power card and marks the acting Imbued to unlock at end of action.
     *
     * @param id     KRCG card ID of the Power card
     * @param name   display name of the Power card
     * @param virtue required 3-letter virtue code (e.g., {@code "jud"}, {@code "inn"})
     * @return configured {@link GameActionDefinitionBuilder}
     */
    public static GameActionDefinitionBuilder powerAttachAction(String id, String name, String virtue) {
        return GameActionDefinitionBuilder.create(id)
                .name("Put " + name + " in Play")
                .action(ActionDefinition.builder(id)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View card = action.sourceCard().orElse(null);
                            if (actor == null || !actor.isInReadyRegion() || card == null) {
                                return;
                            }
                            if (!canAttachPowerCard(game, actor, id)) {
                                return;
                            }
                            card.set(Attributes.CONTROLLER, actor.controllerId());
                            card.moveTo(Region.IN_PLAY);
                            actor.attachView(card);
                            card.registerTriggers();
                            card.syncProvidedGameActions();
                            action.set(Attributes.UNLOCK_IMBUED_AT_END_OF_ACTION, true);
                            game.reconcile();
                            String actorName = actor.optionalCard().map(Card::name).orElse("Imbued");
                            game.view().appendCurrentActionLogDetail(
                                    "put " + name + " in play on " + actorName);
                        }))
                .assignable(imbuedWith(virtue))
                .usable(StandardGameActions.handProviderUsable())
                .usable(allOf(
                        isReadyAndUnlocked(),
                        (game, subject) -> canAttachPowerCard(game, subject, id)));
    }

    /**
     * End-of-action cleanup hook invoked by {@link net.vekn.vtes.events.GameEventHandler} whenever
     * an {@link ActionView} finishes:
     * <ul>
     *   <li>Unlocks an Imbued that successfully played a Power card.</li>
     *   <li>Burns all {@code Surge} ({@code 101908}) counters on all minions in play.</li>
     *   <li>Clears {@code Donate} ({@code 100575}) action-scoped strength bonuses.</li>
     * </ul>
     *
     * @param game   current game instance
     * @param action closing action view
     */
    public static void onActionClosed(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        if (action.optionalBoolean(Attributes.UNLOCK_IMBUED_AT_END_OF_ACTION, false)) {
            action.set(Attributes.UNLOCK_IMBUED_AT_END_OF_ACTION, (String) null);
            View actor = action.actingMinion();
            if (actor != null && actor.isInReadyRegion() && !actor.isAnyContested()) {
                actor.set(Attributes.LOCKED, false);
            }
        }
        for (View v : game.views().toList()) {
            if (v.optionalInteger(Attributes.SURGE_COUNTERS, 0) > 0) {
                v.set(Attributes.SURGE_COUNTERS, (String) null);
            }
            if (v.optionalInteger(Attributes.DONATE_STRENGTH_BONUS, 0) != 0) {
                v.set(Attributes.DONATE_STRENGTH_BONUS, (String) null);
            }
        }
    }

    // =========================================================================
    // Wave 1 Power Card Builders (7 Cards)
    // =========================================================================

    /**
     * Builds {@code Discern} ({@code 100551}):
     * {@code [REACTION] +1 intercept. Only usable when a monster is acting.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder discern(String id) {
        return CardBuilder.create(id)
                .name("Discern")
                .type(CardTypes.POWER)
                .disciplines("jud")
                .gameAction(powerAttachAction(id, "Discern", "jud"))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Discern: +1 Intercept vs Monster")
                        .reaction(ActionEffectDefinition.reaction(id + ":intercept")
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Discern"))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && isReady().test(game, subject)
                                && !subject.isUsedInAction(id + ":intercept")
                                && game.view().currentAction()
                                .map(ActionView::actingMinion)
                                .map(actor -> isMonster().test(game, actor))
                                .orElse(false)
                                && canGainIntercept().test(game, subject))
                        .evaluate((game, av) -> av.subject()
                                .ifPresent(s -> s.markUsedInAction(id + ":intercept"))));
    }

    /**
     * Builds {@code Illuminate} ({@code 100953}):
     * {@code All imbued get +1 intercept when blocking monsters (not cumulative with any other
     * Illuminate in play, nor with The Unmasking). Any monster may enter combat with this imbued
     * as a (D) action. Burn this card during your next unlock phase or if this imbued leaves the
     * ready region.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder illuminate(String id) {
        String enterCombatId = id + ":enter_combat";
        return CardBuilder.create(id)
                .name("Illuminate")
                .type(CardTypes.POWER)
                .disciplines("inn")
                .actionModifier(ActionModifier.blockerIntercept((game, action, source, actor, blocker) -> {
                    if (source == null || !source.isActiveInPlay()
                            || !isImbued().test(game, blocker)
                            || !isMonster().test(game, actor)) {
                        return 0;
                    }
                    // Non-cumulative with other Illuminate copies: only canonical first active copy applies
                    String firstId = game.activeInPlayViewsWithCardId(id)
                            .map(v -> v.id().toString())
                            .min(String::compareTo)
                            .orElse(null);
                    if (!source.id().toString().equals(firstId)) {
                        return 0;
                    }
                    // Non-cumulative with The Unmasking (102079) when The Unmasking applies
                    if (game.activeInPlayViewsWithCardId("102079").findAny().isPresent()
                            && isAlly().test(game, blocker)
                            && isVampire().test(game, actor)) {
                        return 0;
                    }
                    return 1;
                }))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_unlock")
                        .name("Illuminate: Burn During Controller's Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isActiveInPlay)
                                .ifPresent(card -> {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    game.reconcile();
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_leave_ready")
                        .name("Illuminate: Burn When Host Leaves Ready Region")
                        .onMinionLeaveReady()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isActiveInPlay)
                                .ifPresent(card -> {
                                    UUID hostId = card.attachedToId().orElse(null);
                                    if (hostId != null && hostId.equals(context.subjectId())
                                            && (!game.hasView(hostId)
                                            || !game.getView(hostId).isInReadyRegion())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                        game.reconcile();
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_state_check")
                        .name("Illuminate: Burn If Host Not Ready")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isActiveInPlay)
                                .ifPresent(card -> {
                                    UUID hostId = card.attachedToId().orElse(null);
                                    if (hostId != null && (!game.hasView(hostId)
                                            || !game.getView(hostId).isInReadyRegion())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                        game.reconcile();
                                    }
                                })))
                .gameAction(powerAttachAction(id, "Illuminate", "inn"))
                .providedGameAction(GameActionDefinitionBuilder.create(enterCombatId)
                        .name("Illuminate: Enter Combat with Illuminated Imbued (D)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(enterCombatId)
                                .enterCombat()
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose the illuminated imbued to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.provider()
                                        .flatMap(View::attachedTo)
                                        .filter(h -> h.isInReadyRegion() && !h.isAnyContested())
                                        .map(h -> List.of(h.id()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isMonster())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isActiveInPlay()
                                && subject != null
                                && provider.attachedTo()
                                .filter(h -> h.isInReadyRegion()
                                        && !h.isAnyContested()
                                        && !h.id().equals(subject.id()))
                                .isPresent()));
    }

    /**
     * Builds {@code Inspire} ({@code 100991}):
     * {@code [ACTION] [1 CONVICTION] +1 stealth action. Add a counter to an imbued in your
     * uncontrolled region or move the conviction [1 CONVICTION] you paid for this action from
     * your ash heap to any imbued in play.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder inspire(String id) {
        String uncActionId = id + ":uncontrolled";
        String moveActionId = id + ":move_conviction";
        return CardBuilder.create(id)
                .name("Inspire")
                .type(CardTypes.POWER)
                .disciplines("inn")
                .gameAction(powerAttachAction(id, "Inspire", "inn"))
                .providedGameAction(GameActionDefinitionBuilder.create(uncActionId)
                        .name("Inspire: +1 Counter to Uncontrolled Imbued (+1 Stealth, 1 Conviction)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(uncActionId)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    if (actor == null || StandardGameActions.convictionCount(actor) < 1
                                            || target == null
                                            || !target.isInRegion(Region.UNCONTROLLED)
                                            || !actor.controllerId().equals(target.controllerId())
                                            || !isImbued().test(game, target)) {
                                        return;
                                    }
                                    StandardGameActions.payConviction(actor, 1);
                                    int next = target.optionalInteger(Attributes.BLOOD, 0) + 1;
                                    target.set(Attributes.BLOOD, next);
                                    String tName = target.optionalCard().map(Card::name).orElse("Imbued");
                                    game.view().appendCurrentActionLogDetail(
                                            "added 1 counter to uncontrolled " + tName);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an imbued in your uncontrolled region to add 1 counter to")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.subject()
                                        .map(actor -> uncontrolledImbuedIds(av.game(), actor.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isImbued())
                        .usable(allOf(isReadyAndUnlocked(), canPayConviction(1)))
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && !uncontrolledImbuedIds(game, subject.controllerId()).isEmpty()))
                .providedGameAction(GameActionDefinitionBuilder.create(moveActionId)
                        .name("Inspire: Move Paid Conviction to Imbued in Play (+1 Stealth, 1 Conviction)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(moveActionId)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    if (actor == null || !hasAttachedConvictionCard(actor)
                                            || target == null
                                            || !target.isInPlay() || target.isAnyContested()
                                            || !isImbued().test(game, target)) {
                                        return;
                                    }
                                    List<UUID> burned = StandardGameActions.payConvictionReturningCards(
                                            actor, 1, true);
                                    if (!burned.isEmpty()
                                            && StandardGameActions.convictionCount(target)
                                            < StandardGameActions.MAX_IMBUED_CONVICTIONS) {
                                        moveConvictionFromHandOrAshHeap(
                                                game, target, burned.getFirst(),
                                                action.optionalId(Attributes.ACTION_LOG_ID).orElse(null));
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an imbued in play to receive the paid Conviction card")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.INCAPACITATED)
                                .candidates(av -> inPlayImbuedEligibleForConvictionIds(av.game()))
                                .build())
                        .assignable(isImbued())
                        .usable(allOf(isReadyAndUnlocked(), canPayConviction(1)))
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && hasAttachedConvictionCard(subject)
                                && !inPlayImbuedEligibleForConvictionIds(game).isEmpty()));
    }

    /**
     * Builds {@code Project} ({@code 101492}):
     * {@code [ACTION MODIFIER] [1 CONVICTION] Only usable as the action is announced. Vampires
     * with capacity less than 7 and monster allies who cost less than 4 pool cannot block this
     * action.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder project(String id) {
        String modId = id + ":modifier";
        return CardBuilder.create(id)
                .name("Project")
                .type(CardTypes.POWER)
                .disciplines("mar")
                .actionModifier(ActionModifier.forbidBlock((game, action, source, actor, blocker) -> {
                    if (source == null || !source.isActiveInPlay()
                            || action == null || blocker == null) {
                        return false;
                    }
                    boolean projectActive = action.attachedEffects().stream()
                            .anyMatch(e -> modId.equals(e.definition().id()));
                    if (!projectActive) {
                        return false;
                    }
                    if (isVampire().test(game, blocker)) {
                        return blocker.integerValue(Attributes.CAPACITY, 0).value() < 7;
                    }
                    if (isAlly().test(game, blocker) && isMonster().test(game, blocker)) {
                        int poolCost = blocker.optionalCard()
                                .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST))
                                .orElse(0);
                        return poolCost < 4;
                    }
                    return false;
                }))
                .gameAction(powerAttachAction(id, "Project", "mar"))
                .providedGameAction(GameActionDefinitionBuilder.create(modId)
                        .name("Project: Restrict Small Monster Blockers (1 Conviction)")
                        .modifier(ActionEffectDefinition.modifier(modId)
                                .asActionIsAnnounced())
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && isReady().test(game, subject)
                                && isActingMinion().test(game, subject)
                                && canPayConviction(1).test(game, subject)
                                && !subject.isUsedInAction(modId))
                        .evaluate((game, av) -> av.subject().ifPresent(s -> {
                            StandardGameActions.payConviction(s, 1);
                            s.markUsedInAction(modId);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "vampires < 7 cap and monster allies < 4 pool cost cannot block");
                        })));
    }

    /**
     * Builds {@code Rejuvenate} ({@code 101592}):
     * {@code During your unlock phase, if this imbued has fewer life than his or her starting
     * amount, he or she gains 1 life. [ACTION] [1 CONVICTION] +1 stealth action. Add 1 blood to
     * a vampire or 1 life to any other ally, not to exceed starting life.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder rejuvenate(String id) {
        return CardBuilder.create(id)
                .name("Rejuvenate")
                .type(CardTypes.POWER)
                .disciplines("def")
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_heal")
                        .name("Rejuvenate: Gain 1 Life During Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isActiveInPlay)
                                .flatMap(View::attachedTo)
                                .filter(host -> host.isInReadyRegion() && !host.isAnyContested())
                                .ifPresent(host -> {
                                    int life = host.optionalInteger(Attributes.LIFE, 0);
                                    int starting = startingLife(host);
                                    if (life < starting) {
                                        host.set(Attributes.LIFE, life + 1);
                                        String hostName = host.optionalCard().map(Card::name).orElse("Imbued");
                                        game.view().recordActionStatusLog(
                                                host.controllerId(),
                                                host.id(),
                                                id + ":unlock_heal",
                                                "Rejuvenate",
                                                hostName + " gained 1 life (" + (life + 1) + "/" + starting + ")");
                                    }
                                })))
                .gameAction(powerAttachAction(id, "Rejuvenate", "def"))
                .providedGameAction(rejuvenateOrRespireHealAction(id, "Rejuvenate"));
    }

    /**
     * Builds {@code Respire} ({@code 101611}):
     * {@code [ACTION] (D) Inflict 1 damage on a vampire with capacity less than 6. If this action
     * is successful, you may move 1 conviction [1 CONVICTION] from your hand or ash heap to this
     * imbued. [ACTION] [1 CONVICTION] +1 stealth action. Add 1 blood to a vampire or 1 life to
     * any other ally, not to exceed starting life.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder respire(String id) {
        String damageActionId = id + ":damage";
        return CardBuilder.create(id)
                .name("Respire")
                .type(CardTypes.POWER)
                .disciplines("red")
                .gameAction(powerAttachAction(id, "Respire", "red"))
                .providedGameAction(GameActionDefinitionBuilder.create(damageActionId)
                        .name("Respire: Inflict 1 Damage on Vampire < 6 Cap (D)")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(damageActionId)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    if (actor == null || target == null || !target.isInReadyRegion()) {
                                        return;
                                    }
                                    MinionActionResolvers.inflictNonCombatDamage(game, actor, target, 1, false);
                                    PlayerView ctrl = game.view().player(actor.controllerId());
                                    if (actor.isInReadyRegion()
                                            && StandardGameActions.convictionCount(actor)
                                            < StandardGameActions.MAX_IMBUED_CONVICTIONS
                                            && !handOrAshHeapConvictionIds(ctrl).isEmpty()) {
                                        action.set("actionBodyResolved", true);
                                        StandardGameActions.openFollowUpPrompt(
                                                game, RESPIRE_GAIN_CONVICTION, actor.controllerId(),
                                                actor.id(), null);
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with capacity less than 6 to inflict 1 damage on")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> respireDamageTargetIds(av.game()))
                                .build())
                        .assignable(isImbued())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && !respireDamageTargetIds(game).isEmpty()))
                .providedGameAction(rejuvenateOrRespireHealAction(id, "Respire"));
    }

    /**
     * Builds {@code Vigilance} ({@code 102120}):
     * {@code [ACTION MODIFIER] Only usable at the end of a successful action (after resolving
     * the action). Unlock this imbued. [REACTION] [1 CONVICTION] Only usable by a locked imbued.
     * Unlock this imbued.}
     *
     * @param id KRCG card ID
     * @return configured card builder
     */
    static CardBuilder vigilance(String id) {
        String modId = id + ":post_action_unlock";
        String rxnId = id + ":wake_unlock";
        return CardBuilder.create(id)
                .name("Vigilance")
                .type(CardTypes.POWER)
                .disciplines("jud")
                .gameAction(powerAttachAction(id, "Vigilance", "jud"))
                .providedGameAction(GameActionDefinitionBuilder.create(modId)
                        .name("Vigilance: Unlock After Successful Action")
                        .modifier(ActionEffectDefinition.modifier(modId)
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    if (actor != null && actor.isInReadyRegion()) {
                                        actor.set(Attributes.LOCKED, false);
                                    }
                                }))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && isReady().test(game, subject)
                                && isLocked().test(game, subject)
                                && isActingMinion().test(game, subject)
                                && !subject.isUsedInAction(modId)
                                && game.view().currentAction()
                                .filter(a -> a.state() == ActionState.POST_ACTION
                                        && a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                .isPresent())
                        .evaluate((game, av) -> av.subject()
                                .ifPresent(s -> s.markUsedInAction(modId))))
                .providedGameAction(GameActionDefinitionBuilder.create(rxnId)
                        .name("Vigilance: Unlock Locked Imbued (1 Conviction)")
                        .reaction(ActionEffectDefinition.reaction(rxnId)
                                .wakesSubject()
                                .onAttach((game, action, eff) -> eff.subject()
                                        .filter(View::isInReadyRegion)
                                        .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                        .assignable(isImbued())
                        .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                                && isReady().test(game, subject)
                                && isLocked().test(game, subject)
                                && canPayConviction(1).test(game, subject)
                                && !subject.isUsedInAction(rxnId))
                        .evaluate((game, av) -> av.subject().ifPresent(s -> {
                            StandardGameActions.payConviction(s, 1);
                            s.set(Attributes.LOCKED, false);
                            s.markUsedInAction(rxnId);
                        })));
    }

    // =========================================================================
    // Shared Internal Helpers
    // =========================================================================

    /**
     * Shared {@code [ACTION] [1 CONVICTION] +1 stealth action} for {@code Rejuvenate} ({@code 101592})
     * and {@code Respire} ({@code 101611}): add 1 blood to a vampire or 1 life to any other ally,
     * not to exceed starting life.
     */
    private static GameActionDefinitionBuilder rejuvenateOrRespireHealAction(String id, String cardName) {
        String healId = id + ":heal";
        return GameActionDefinitionBuilder.create(healId)
                .name(cardName + ": Add 1 Blood to Vampire or 1 Life to Other Ally (+1 Stealth, 1 Conviction)")
                .inPlayProvidedAbility()
                .action(ActionDefinition.builder(healId)
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            View actor = action.actingMinion();
                            View target = action.targetMinion().orElse(null);
                            if (actor == null || StandardGameActions.convictionCount(actor) < 1
                                    || target == null || !target.isInPlay() || target.isAnyContested()) {
                                return;
                            }
                            StandardGameActions.payConviction(actor, 1);
                            String tName = target.optionalCard().map(Card::name).orElse("minion");
                            if (isVampire().test(game, target)) {
                                int cur = target.optionalInteger(Attributes.BLOOD, 0);
                                target.set(Attributes.BLOOD, cur + 1);
                                game.view().appendCurrentActionLogDetail("added 1 blood to " + tName);
                            } else if (!target.id().equals(actor.id())
                                    && (isAlly().test(game, target) || isImbued().test(game, target))) {
                                int cur = target.optionalInteger(Attributes.LIFE, 0);
                                int max = startingLife(target);
                                if (cur < max) {
                                    target.set(Attributes.LIFE, cur + 1);
                                    game.view().appendCurrentActionLogDetail("added 1 life to " + tName);
                                }
                            }
                        }))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                        .description("Choose a vampire to gain 1 blood or another ally to gain 1 life")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY, Region.TORPOR, Region.INCAPACITATED)
                        .candidates(av -> av.subject()
                                .map(actor -> healTargetIds(av.game(), actor.id()))
                                .orElse(List.of()))
                        .build())
                .assignable(isImbued())
                .usable(allOf(isReadyAndUnlocked(), canPayConviction(1)))
                .usable((game, provider, subject) -> isAttachedPowerActive(provider, subject)
                        && !healTargetIds(game, subject.id()).isEmpty());
    }

    private static GameActionDefinition respireGainConvictionFollowUp() {
        return GameActionDefinitionBuilder.create(RESPIRE_GAIN_CONVICTION)
                .name("Respire: Move 1 Conviction from Hand or Ash Heap")
                .use()
                .assignable(isImbued())
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Conviction card from your hand or ash heap to move to this imbued")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.HAND, Region.ASH_HEAP)
                        .minSelections(av -> 0)
                        .candidates(av -> av.subject()
                                .map(s -> handOrAshHeapConvictionIds(av.game().view().player(s.controllerId())))
                                .orElse(List.of()))
                        .build())
                .evaluate((game, av) -> {
                    View imbued = av.subject().orElse(null);
                    UUID convId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (imbued != null && convId != null) {
                        moveConvictionFromHandOrAshHeap(
                                game, imbued, convId,
                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null));
                    }
                    game.view().currentAction()
                            .filter(act -> act.state() == ActionState.RESOLVING)
                            .ifPresent(act -> game.queue().push(
                                    net.vekn.vtes.events.Events.resolveAction(act.id())));
                })
                .build();
    }

    private static int startingLife(View minion) {
        int explicit = minion.optionalInteger(Attributes.STARTING_LIFE, 0);
        if (explicit > 0) {
            return explicit;
        }
        return minion.optionalCard()
                .map(c -> {
                    String raw = c.get(Card.LIFE);
                    if (raw == null || raw.isBlank()) {
                        raw = c.get(Card.CAPACITY);
                    }
                    if (raw == null || raw.isBlank()) {
                        return 0;
                    }
                    try {
                        return Integer.parseInt(raw.trim());
                    } catch (NumberFormatException ignored) {
                        return 0;
                    }
                })
                .orElse(0);
    }

    private static boolean hasAttachedConvictionCard(View imbued) {
        return imbued != null && imbued.attachedViews().stream()
                .anyMatch(v -> v.isActiveInPlay()
                        && v.optionalCard().map(ImbuedPowerHelpers::isConvictionCard).orElse(false));
    }

    private static List<UUID> uncontrolledImbuedIds(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInRegion(Region.UNCONTROLLED)
                        && controllerId.equals(v.optionalControllerId().orElse(null))
                        && isImbued().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> inPlayImbuedEligibleForConvictionIds(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isActiveInPlay()
                        && isImbued().test(game, v)
                        && StandardGameActions.convictionCount(v)
                        < StandardGameActions.MAX_IMBUED_CONVICTIONS)
                .map(View::id)
                .toList();
    }

    private static List<UUID> respireDamageTargetIds(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInReadyRegion()
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < 6)
                .map(View::id)
                .toList();
    }

    private static List<UUID> healTargetIds(Game game, UUID actorId) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested())
                .filter(v -> {
                    if (isVampire().test(game, v)) {
                        return true;
                    }
                    return !v.id().equals(actorId)
                            && (isAlly().test(game, v) || isImbued().test(game, v))
                            && v.optionalInteger(Attributes.LIFE, 0) < startingLife(v);
                })
                .map(View::id)
                .toList();
    }
}
