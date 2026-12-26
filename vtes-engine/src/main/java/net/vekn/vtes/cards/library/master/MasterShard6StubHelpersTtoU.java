package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.effects.EngineConstants;

import net.vekn.vtes.cards.WellKnownCards;

import net.vekn.vtes.cards.CardSubtypes;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.effects.arguments.OptionTokens;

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
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerPriority;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.*;

import java.util.*;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Full implementations for all 18 non-Trophy Master cards of Masters Shard 6, Slice 3
 * ({@code 102006 Tragic Love Affair} through {@code 102086 Using the Advantage}).
 */
public final class MasterShard6StubHelpersTtoU {



    private static final String TREATMENT_HOST_WAS_LOCKED = "treatmentHostWasLocked";
    private static final String TREATMENT_LAST_NORMAL_UNLOCK_TURN = "treatmentLastNormalUnlockTurn";


    private static final Set<String> IMBUED_CREEDS = Set.of(
            "avenger",
            "defender",
            "innocent",
            "judge",
            "martyr",
            "redeemer",
            "visionary",
            "imbued");

    private static final Set<String> IMBUED_VIRTUES = Set.of(
            Disciplines.DEFENSE,
            Disciplines.INNOCENCE,
            Disciplines.JUDGMENT,
            Disciplines.MARTYRDOM,
            Disciplines.REDEMPTION,
            Disciplines.VENGEANCE,
            Disciplines.VISION);

    private static final Set<String> IMBUED_REQUIRED_CARD_IDS = Set.of(
            "100067", // Angel of Berlin
            "100348", // The Church of Vindicated Faith
            "101231"  // Moise Kasavubu
    );

    private MasterShard6StubHelpersTtoU() {
    }

    /**
     * Registers all 18 non-Trophy Master cards of Shard 6, Slice 3 into {@code cards}.
     *
     * @param cards destination card map keyed by KRCG card ID
     */
    public static void register(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards map is null");
        add(cards, tragicLoveAffair("102006"));
        add(cards, transcendentLaibon("102009"));
        add(cards, theTreatment("102017"));
        add(cards, treatyOfLaibach("102018"));
        add(cards, tremereConvocation("102020"));
        add(cards, tributeToTheMaster("102023"));
        add(cards, trueFaith("102040"));
        add(cards, twilightCamp("102049"));
        add(cards, twistedForest("102050"));
        add(cards, twoWrongs("102052"));
        add(cards, unacceptableAppearance("102055"));
        add(cards, underworldHuntingGround("102066"));
        add(cards, unholySacrament("102345"));
        add(cards, unity("102074"));
        add(cards, universityHuntingGround("102075"));
        add(cards, unnaturalDisaster("102080"));
        add(cards, uptownHuntingGround("102084"));
        add(cards, usingTheAdvantage("102086"));
    }

    // =========================================================================
    // #65 — 102006 Tragic Love Affair
    // =========================================================================

    /**
     * Builds {@code Tragic Love Affair} ({@code 102006}): attach to any in-play Toreador (ready
     * or in torpor), locking that Toreador and preventing normal unlock during the unlock phase;
     * host's controller may burn 1 pool during their master phase to transfer this card to another
     * in-play Toreador (locking the new host); any Methuselah controlling the Edge may burn the
     * Edge to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tragicLoveAffair(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Tragic Love Affair")
                .type(CardTypes.MASTER)
                .attributeEffect(Attributes.DOES_NOT_UNLOCK, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !inPlayToreadorIds(game, null).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Toreador to receive Tragic Love Affair")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlayToreadorIds(av.game(), null))
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> isInPlayToreador(game, v))
                                .ifPresentOrElse(
                                        target -> {
                                            MasterCardHelpers.attachMasterTransferringController(game, av, target);
                                            target.set(Attributes.LOCKED, true);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":transfer")
                        .name("Tragic Love Affair: Burn 1 Pool to Transfer to Another Toreador")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && provider.attachedTo()
                                .filter(host -> host.isInPlay()
                                        && !host.isAnyContested()
                                        && player.id().equals(host.controllerId())
                                        && !inPlayToreadorIds(game, host.id()).isEmpty())
                                .isPresent())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another Toreador to transfer Tragic Love Affair to")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.provider()
                                        .flatMap(View::attachedTo)
                                        .map(host -> inPlayToreadorIds(av.game(), host.id()))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!isActiveInPlayPermanent(game, card)) {
                                return;
                            }
                            View oldHost = card.attachedTo().orElse(null);
                            UUID ctrlId = av.controllerId();
                            if (oldHost == null || !oldHost.isInPlay() || oldHost.isAnyContested()
                                    || !ctrlId.equals(oldHost.controllerId())) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(ctrlId);
                            if (ctrl == null || ctrl.isOusted() || ctrl.pool() < 1) {
                                return;
                            }
                            View newHost = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> !v.id().equals(oldHost.id()) && isInPlayToreador(game, v))
                                    .orElse(null);
                            if (newHost == null) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            UUID newCtrlId = newHost.optionalId(Attributes.CONTROLLER).orElse(ctrlId);
                            oldHost.detachView(card);
                            if (newCtrlId != null) {
                                card.set(Attributes.CONTROLLER, newCtrlId);
                            }
                            newHost.attachView(card);
                            newHost.set(Attributes.LOCKED, true);
                            card.syncProvidedGameActions();
                            oldHost.reconcile();
                            newHost.reconcile();
                            ctrl.reconcile();
                            if (newCtrlId != null && !newCtrlId.equals(ctrlId) && game.hasView(newCtrlId)) {
                                game.view().player(newCtrlId).reconcile();
                            }
                            GameEventHandler.enqueueCheckGameState(game);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_edge")
                        .name("Tragic Love Affair: Burn The Edge to Burn This Card")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && game.view().hasEdge(player.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveInPlayPermanent(game, card) || !game.view().hasEdge(ctrlId)) {
                                return;
                            }
                            game.view().clearEdge();
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // #66 — 102009 Transcendent Laibon
    // =========================================================================

    /**
     * Builds {@code Transcendent Laibon} ({@code 102009}): unique master with table-wide Burn
     * Option ({@code [LSJ 20110611-2]}, {@code [LSJ 20100203-2]}); attach to any ready Laibon
     * with at least three Aye and three Orun; host gains 1 blood during its controller's unlock
     * phase; allies and younger vampires must burn 1 blood or life to attempt to block host or
     * perform an action directed at host; burns automatically if host leaves ready or drops below
     * three Aye or three Orun.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder transcendentLaibon(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Transcendent Laibon")
                .type(CardTypes.MASTER)
                .unique()
                .sect(Sect.LAIBON)
                .burnOption()
                .burnOptionRequiredAttachments("100120:3,101331:3")
                .actionModifier(transcendentLaibonModifier())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_gain_blood")
                        .name("Transcendent Laibon: Gain 1 Blood During Unlock Phase")
                        .use()
                        .mandatory()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(id + ":unlock_gain_blood")
                                && subject instanceof PlayerView active
                                && provider.attachedTo()
                                .filter(host -> isEligibleTranscendentHost(game, host)
                                        && active.id().equals(host.controllerId()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .filter(src -> !src.isUsedThisTurn(id + ":unlock_gain_blood"))
                                .ifPresent(src -> src.attachedTo()
                                        .filter(host -> isEligibleTranscendentHost(game, host))
                                        .ifPresent(host -> {
                                            src.markUsedThisTurn(id + ":unlock_gain_blood");
                                            StandardGameActions.gainBloodCapped(host, 1);
                                            game.reconcile();
                                        }))))
                .trigger(TriggerDefinitionBuilder.create(id + ":ally_directed_life_cost")
                        .name("Transcendent Laibon: Ally Directed Action Burns 1 Life")
                        .onActionDeclared()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    View host = src.attachedTo().orElse(null);
                                    if (host == null || !isReadyUncontestedHost(game, host)) {
                                        return;
                                    }
                                    ActionView action = game.view().currentAction().orElse(null);
                                    if (action == null || !isActionDirectedAtHost(game, action, host)) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    if (actor == null || actor.id().equals(host.id())
                                            || !isNonVampireAlly(game, actor)) {
                                        return;
                                    }
                                    deductOneLifeFromAllyOrImbued(game, actor);
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_leave_ready")
                        .name("Transcendent Laibon: Burn When Host Leaves Ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(src -> burnTranscendentLaibonIfInvalid(game, src))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_card_leave_play")
                        .name("Transcendent Laibon: Burn When Aye or Orun Leaves Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> !src.id().equals(context.subjectId()))
                                .ifPresent(src -> burnTranscendentLaibonIfInvalid(game, src))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_state_check")
                        .name("Transcendent Laibon: State Check Host Validity")
                        .onStateCheck()
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(src -> burnTranscendentLaibonIfInvalid(game, src))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !eligibleTranscendentHosts(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Laibon with at least three Aye and three Orun")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleTranscendentHosts(av.game()))
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> isEligibleTranscendentHost(game, host))
                                .ifPresentOrElse(
                                        host -> {
                                            MasterCardHelpers.attachMasterTransferringController(game, av, host);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    // =========================================================================
    // #67 — 102017 The Treatment
    // =========================================================================

    /**
     * Builds {@code The Treatment} ({@code 102017}): Ravnos, 1 pool; attach to a ready or torpor
     * Prince who successfully bled you since your last turn ({@code [LSJ 20020429]}); each time
     * that host unlocks while still a Prince ({@code [LSJ 19980209]}), deals 1 unpreventable
     * environmental damage (doing nothing if in torpor with 0 blood per {@code [TOM 19960423]});
     * host Prince may burn this card as a {@code (D)} action requiring Prince
     * ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theTreatment(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        String burnActionId = id + ":burn";
        return CardBuilder.create(id)
                .name("The Treatment")
                .type(CardTypes.MASTER)
                .clan(Clan.RAVNOS)
                .poolCost(1)
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_phase_damage")
                        .name("The Treatment: Environmental Damage on Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST_CONTROLLER)
                        .matchSubject(true)
                        .priority(TriggerPriority.AFTER_STANDARD)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(src -> checkTreatmentHostUnlock(game, src))))
                .trigger(TriggerDefinitionBuilder.create(id + ":state_check_unlock")
                        .name("The Treatment: Track Host Lock State and Unlock Damage")
                        .onStateCheck()
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(src -> checkTreatmentHostUnlock(game, src))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(Clan.RAVNOS),
                                (game, subject) -> subject instanceof PlayerView player
                                        && !eligibleTreatmentPrinces(game, player).isEmpty()))
                        .usable(canPayCardPool(1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Prince who has successfully bled you since your last turn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.controller() instanceof PlayerView player
                                        ? eligibleTreatmentPrinces(av.game(), player)
                                        : List.of())
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = av.controller() instanceof PlayerView p ? p : null;
                            View target = ctrl == null ? null : av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> eligibleTreatmentPrinces(game, ctrl).contains(v.id()))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            View attached = av.provider().orElse(null);
                            if (attached != null) {
                                attached.moveTo(Region.IN_PLAY);
                                target.attachView(attached);
                                game.checkContest(attached);
                                attached.syncProvidedGameActions();
                                attached.set(TREATMENT_HOST_WAS_LOCKED,
                                        target.optionalBoolean(Attributes.LOCKED, false));
                            }
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(burnActionId)
                        .name("Burn The Treatment")
                        .action(ActionDefinition.builder(burnActionId)
                                .directed(true)
                                .requiresTitled(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> isActiveInPlayPermanent(game, c))
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                isVampire(),
                                hasTitle(Title.PRINCE)))
                        .usable((game, provider, subject) -> isActiveAttachedToSubject(game, provider, subject)));
    }

    // =========================================================================
    // #68 — 102018 Treaty of Laibach
    // =========================================================================

    /**
     * Builds {@code Treaty of Laibach} ({@code 102018}): unique master requiring both a ready
     * Ministry and a ready Tremere; dynamic discipline level override ({@code [tha] <-> [ser]},
     * raising or lowering per {@code [LSJ 20080205]}) is wired in
     * {@link CardRequirements#effectiveDisciplineLevel}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder treatyOfLaibach(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Treaty of Laibach")
                .type(CardTypes.MASTER)
                .unique()
                .clan("Ministry / Tremere")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(Clan.MINISTRY),
                                controlsReadyClan(Clan.TREMERE)))
                        .evaluate((game, av) -> {
                            StandardGameActions.putPlayedMasterInPlay(game, av, av.controller());
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #69 — 102020 Tremere Convocation
    // =========================================================================

    /**
     * Builds {@code Tremere Convocation} ({@code 102020}): unique Tremere master; Tremere get
     * {@code +1} stealth during actions requiring Blood Sorcery {@code [tha]}; basic {@code [tha]}
     * vampires play {@code [tha]} combat cards as if superior {@code [THA]} (wired in
     * {@link CardRequirements}); any minion may burn this card as a {@code (D)} action, with
     * Malkavians getting {@code -1} stealth during that burn action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tremereConvocation(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        String burnActionId = id + ":burn";
        return CardBuilder.create(id)
                .name("Tremere Convocation")
                .type(CardTypes.MASTER)
                .unique()
                .clan(Clan.TREMERE)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action == null || actingMinion == null || !isActiveInPlayPermanent(game, source)) {
                            return 0;
                        }
                        int delta = 0;
                        if (hasClan(Clan.TREMERE).test(game, actingMinion)
                                && ActionModifier.actionRequiresDiscipline(
                                game, action, Disciplines.BLOOD_SORCERY)) {
                            delta += 1;
                        }
                        if (burnActionId.equals(action.definition().id())
                                && hasClan(Clan.MALKAVIAN).test(game, actingMinion)) {
                            delta -= 1;
                        }
                        return delta;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(Clan.TREMERE))
                        .evaluate((game, av) -> {
                            StandardGameActions.putPlayedMasterInPlay(game, av, av.controller());
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(burnActionId)
                        .name("Burn Tremere Convocation")
                        .action(ActionDefinition.builder(burnActionId)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> isActiveInPlayPermanent(game, c))
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()));
    }

    // =========================================================================
    // #70 — 102023 Tribute to the Master
    // =========================================================================

    /**
     * Builds {@code Tribute to the Master} ({@code 102023}): move 1 blood from each uncontested
     * ready vampire you control to your pool (playable with zero ready vampires per
     * {@code [ANK 20210717]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tributeToTheMaster(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Tribute to the Master")
                .type(CardTypes.MASTER)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, actionView) -> {
                            PlayerView player = actionView.controller().as(PlayerView.class);
                            int gained = 0;
                            for (View v : game.views()
                                    .filter(v -> v.optionalId(Attributes.CONTROLLER)
                                            .map(player.id()::equals)
                                            .orElse(false))
                                    .filter(v -> !v.isAnyContested()
                                            && isVampire().test(game, v)
                                            && isReady().test(game, v)
                                            && v.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                    .toList()) {
                                StandardGameActions.payBlood(v, 1);
                                gained++;
                            }
                            if (gained > 0) {
                                player.set(Attributes.POOL, player.pool() + gained);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, actionView);
                        }));
    }

    // =========================================================================
    // #84 — 102040 True Faith
    // =========================================================================

    /**
     * Builds {@code True Faith} ({@code 102040}): unique master, 1 pool (plus 2 additional pool
     * when targeting a non-mortal minion instead of a mortal ally); targeting immunity against
     * {@code [dom]}/{@code [pre]} directed actions, infernal block/strike prohibitions, and
     * aggravated combat damage vs infernal minions are wired in Pass 6A; burns automatically if
     * the host becomes infernal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder trueFaith(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("True Faith")
                .type(CardTypes.MASTER)
                .unique()
                .poolCost(1)
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_if_infernal")
                        .name("True Faith: Burn If Host Becomes Infernal")
                        .onStateCheck()
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .ifPresent(src -> src.attachedTo()
                                        .filter(host -> isInfernal().test(game, host))
                                        .ifPresent(host -> StandardGameActions.burnPermanentToAshHeap(game, src)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && !eligibleTrueFaithTargets(game, provider, player).isEmpty())
                        .variablePoolCost((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .map(target -> isNonInfernalMortalAlly(game, target) ? 0 : 2)
                                .orElse(0))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a non-infernal minion you control to receive True Faith")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.controller() instanceof PlayerView player
                                        ? eligibleTrueFaithTargets(av.game(), av.provider().orElse(null), player)
                                        : List.of())
                                .build())
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isControlledNonInfernalMinion(game, ctrlId, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #85 — 102049 Twilight Camp
    // =========================================================================

    /**
     * Builds {@code Twilight Camp} ({@code 102049}): enters play with 4 blood counters
     * ({@code BURNS_AT_ZERO_BLOOD}); after controller influences a non-titled non-Anarch vampire
     * from uncontrolled to ready, offers optional prompt ({@code 102049:make_anarch}) to burn 1
     * blood from this card to make that vampire Anarch; master phase action
     * ({@code 102049:move_blood}) moves 1 blood from this card to an Anarch; burns at 0 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder twilightCamp(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        String makeAnarchId = id + ":make_anarch";
        return CardBuilder.create(id)
                .name("Twilight Camp")
                .type(CardTypes.MASTER)
                .makesAnarch()
                .usesCounters(Attributes.BLOOD)
                .burnsAtZeroBlood()
                .trigger(TriggerDefinitionBuilder.create(id + ":influence_anarch")
                        .name("Twilight Camp: Optionally Make Newly Influenced Vampire Anarch")
                        .onCardEnterPlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(camp -> isActiveInPlayPermanent(game, camp)
                                        && camp.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                .ifPresent(camp -> {
                                    UUID enteredId = context.subjectId();
                                    if (enteredId == null || !game.hasView(enteredId)) {
                                        return;
                                    }
                                    View entered = game.getView(enteredId);
                                    if (entered.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                            || entered.isAnyContested()
                                            || !camp.controllerId().equals(
                                            entered.optionalId(Attributes.CONTROLLER).orElse(null))
                                            || entered.optionalInteger(Attributes.MOVED_TO_READY_INFLUENCE_TURN, -1)
                                            != game.view().turnNumber()
                                            || !isVampire().test(game, entered)
                                            || isTitled().test(game, entered)
                                            || hasSect(Sect.ANARCH).test(game, entered)) {
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game,
                                            makeAnarchId,
                                            camp.controllerId(),
                                            camp.controllerId(),
                                            null,
                                            Map.of(
                                                    Attributes.TARGET_CARD, camp.id().toString(),
                                                    Attributes.TARGET_MINION, entered.id().toString()));
                                })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            StandardGameActions.putPlayedMasterInPlay(game, av, av.controller());
                            av.provider().ifPresent(camp -> camp.set(Attributes.BLOOD, 4));
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(makeAnarchId)
                        .name("Twilight Camp: Burn 1 Blood to Make Vampire Anarch")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 1 blood from Twilight Camp to make the vampire Anarch")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(
                                                OptionTokens.MAKE_ANARCH, "Burn 1 blood to make Anarch"),
                                        new ArgumentPromptSpec.OptionItem(
                                                OptionTokens.DECLINE, "Decline")))
                                .build())
                        .evaluate((game, av) -> {
                            String opt = av.mandatoryString(Attributes.OPTION).toUpperCase(Locale.ROOT);
                            if (!OptionTokens.MAKE_ANARCH.equals(opt)) {
                                return;
                            }
                            View camp = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .or(av::provider)
                                    .orElse(null);
                            View vamp = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (!isActiveInPlayPermanent(game, camp)
                                    || camp.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || vamp == null
                                    || !vamp.isInPlay()
                                    || vamp.isAnyContested()
                                    || !isVampire().test(game, vamp)
                                    || isTitled().test(game, vamp)
                                    || hasSect(Sect.ANARCH).test(game, vamp)) {
                                return;
                            }
                            int remaining = camp.optionalInteger(Attributes.BLOOD, 0) - 1;
                            camp.set(Attributes.BLOOD, Math.max(0, remaining));
                            vamp.set(Attributes.SECT, Sect.ANARCH);
                            if (remaining <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, camp);
                            }
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Twilight Camp: Move 1 Blood to an Anarch")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && provider.optionalInteger(Attributes.BLOOD, 0) >= 1
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !inPlayAnarchVampires(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an Anarch to receive 1 blood from Twilight Camp")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlayAnarchVampires(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(camp -> {
                            if (!isActiveInPlayPermanent(game, camp)
                                    || camp.optionalInteger(Attributes.BLOOD, 0) < 1
                                    || !av.controllerId().equals(camp.controllerId())) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isInPlayAnarchVampire(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            int remaining = camp.optionalInteger(Attributes.BLOOD, 0) - 1;
                            camp.set(Attributes.BLOOD, Math.max(0, remaining));
                            StandardGameActions.gainBloodCapped(target, 1);
                            if (remaining <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, camp);
                            }
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // #86 — 102050 Twisted Forest
    // =========================================================================

    /**
     * Builds {@code Twisted Forest} ({@code 102050}): unique Gangrel antitribu location, 2 pool;
     * lock to give a Gangrel antitribu you control {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder twistedForest(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Twisted Forest")
                .type(CardTypes.MASTER)
                .unique()
                .location()
                .clan(Clan.GANGREL_ANTITRIBU)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(
                        2,
                        controlsMinionMatching(allOf(isReady(), hasClan(Clan.GANGREL_ANTITRIBU)))))
                .providedGameAction(StandardGameActions.locationStealthUse(
                        StandardGameActions.TWISTED_FOREST_STEALTH,
                        "Twisted Forest",
                        hasClan(Clan.GANGREL_ANTITRIBU),
                        true));
    }

    // =========================================================================
    // #87 — 102052 Two Wrongs
    // =========================================================================

    /**
     * Builds {@code Two Wrongs} ({@code 102052}): out-of-turn Trifle master; playable in
     * {@link ActionState#BLOCKS_DECLINED} ({@code [LSJ 20061213]}, {@code [LSJ 19980105]}) when
     * bled by a minion controlled by a Methuselah other than your predator and the acting
     * minion's controller's prey is a valid bleed target ({@code [PIB 20130711]}); redirects the
     * bleed to that prey and arms {@link Attributes#TWO_WRONGS_CANCEL_REDIRECT} so the next
     * bleed-redirect card is canceled as played ({@code [ANK 20260216]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder twoWrongs(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Two Wrongs")
                .type(CardTypes.MASTER)
                .trifle()
                .subtype(CardSubtypes.OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                MasterShard6StubHelpersTtoU::isEligibleTwoWrongsWindow))
                        .evaluate((game, av) -> {
                            View ctrl = av.controller();
                            if (isEligibleTwoWrongsWindow(game, ctrl)) {
                                ActionView action = game.view().currentAction().orElse(null);
                                if (action != null) {
                                    PlayerView actorCtrl = game.view().player(action.actingPlayerId());
                                    UUID newTargetId = actorCtrl != null ? actorCtrl.preyId() : null;
                                    if (newTargetId != null) {
                                        action.changeTargetPlayer(newTargetId);
                                        action.set(Attributes.TWO_WRONGS_CANCEL_REDIRECT, true);
                                    }
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #88 — 102055 Unacceptable Appearance
    // =========================================================================

    /**
     * Builds {@code Unacceptable Appearance} ({@code 102055}): attach to any in-play uncontested
     * Nosferatu antitribu (ready or in torpor); passively makes the host a Pander; provides a
     * {@code (D)} enter-combat action ({@code 102055:enter_combat}) requiring Nosferatu antitribu
     * ({@code [LSJ 20080604]}) to any ready unlocked Nosferatu antitribu; provides a {@code (D)}
     * burn action ({@code 102055:burn}) costing 2 blood to the attached host.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unacceptableAppearance(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        String enterCombatId = id + ":enter_combat";
        String burnActionId = id + ":burn";
        return CardBuilder.create(id)
                .name("Unacceptable Appearance")
                .type(CardTypes.MASTER)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CLAN;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current.alter(Clan.PANDER.displayName(), "Unacceptable Appearance");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !inPlayNosferatuAntitribuIds(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Nosferatu antitribu to receive Unacceptable Appearance")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlayNosferatuAntitribuIds(av.game()))
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> isInPlayNosferatuAntitribu(game, v))
                                .ifPresentOrElse(
                                        target -> {
                                            MasterCardHelpers.attachMasterTransferringController(game, av, target);
                                            game.reconcile();
                                        },
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(enterCombatId)
                        .name("Unacceptable Appearance: Enter Combat With Attached Vampire")
                        .action(ActionDefinition.builder(enterCombatId)
                                .enterCombat()
                                .directed(true)
                                .requiredClans(Clan.NOSFERATU_ANTITRIBU)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .assignable(vampireOfClan(Clan.NOSFERATU_ANTITRIBU))
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                vampireOfClan(Clan.NOSFERATU_ANTITRIBU)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.attachedTo()
                                .filter(host -> !host.id().equals(subject.id())
                                        && host.isInPlay()
                                        && !host.isAnyContested()
                                        && isReady().test(game, host)
                                        && !isMinionImmuneToOtherPlayerAction(subject.controllerId(), host))
                                .isPresent())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose the vampire with Unacceptable Appearance to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.provider()
                                        .flatMap(View::attachedTo)
                                        .filter(host -> host.isInPlay()
                                                && !host.isAnyContested()
                                                && isReady().test(av.game(), host)
                                                && av.subjectId().map(sid -> !sid.equals(host.id())).orElse(true)
                                                && !isMinionImmuneToOtherPlayerAction(av.controllerId(), host)
                                                && !isBlockedByTargetingImmunity(av, host))
                                        .map(View::id)
                                        .map(List::of)
                                        .orElse(List.of()))
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(burnActionId)
                        .name("Burn Unacceptable Appearance")
                        .action(ActionDefinition.builder(burnActionId)
                                .directed(true)
                                .variableBloodCost((game, action) -> 2)
                                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(c -> isActiveInPlayPermanent(game, c))
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                isVampire(),
                                canPayBlood(2)))
                        .usable((game, provider, subject) -> isActiveAttachedToSubject(game, provider, subject)));
    }

    // =========================================================================
    // #89 — 102066 Underworld Hunting Ground
    // =========================================================================

    /**
     * Builds {@code Underworld Hunting Ground} ({@code 102066}): Banu Haqim unique hunting ground
     * location, 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder underworldHuntingGround(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Underworld Hunting Ground")
                .type(CardTypes.MASTER)
                .clan(Clan.BANU_HAQIM)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(Clan.BANU_HAQIM, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    // =========================================================================
    // #90 — 102345 Unholy Sacrament
    // =========================================================================

    /**
     * Builds {@code Unholy Sacrament} ({@code 102345}): 3 pool; add 3 blood to a titled Sabbat
     * vampire in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unholySacrament(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Unholy Sacrament")
                .type(CardTypes.MASTER)
                .poolCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(hasUncontrolledVampireMatching(allOf(hasSect(Sect.SABBAT), isTitled())))
                        .usable(canPayCardPool(3))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a titled Sabbat vampire in your uncontrolled region")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> uncontrolledTitledSabbatIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, actionView) -> {
                            actionView.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(target -> actionView.controllerId().equals(
                                            target.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && target.optionalEnum(Attributes.REGION, Region.class, null)
                                            == Region.UNCONTROLLED
                                            && isVampire().test(game, target)
                                            && hasSect(Sect.SABBAT).test(game, target)
                                            && isTitled().test(game, target))
                                    .ifPresent(target -> StandardGameActions.gainBlood(target, 3));
                            StandardGameActions.discardPlayedMasterCard(game, actionView);
                        }));
    }

    // =========================================================================
    // #91 — 102074 Unity
    // =========================================================================

    /**
     * Builds {@code Unity} ({@code 102074}): unique hunter-list master requiring a ready Visionary
     * Imbued; lock and burn 1 pool ({@code 102074:recycle}) to move two cards requiring an Imbued,
     * Creed, or Virtue from your ash heap to the top of your library, and optionally cut your
     * library at any chosen count ({@code [LSJ 20060413]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unity(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Unity")
                .type(CardTypes.MASTER)
                .unique()
                .hunterList()
                .clan(Clan.VISIONARY)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsMinionMatching(allOf(isReady(), isImbued(), hasClan(Clan.VISIONARY))))
                        .evaluate((game, av) -> {
                            StandardGameActions.putPlayedMasterInPlay(game, av, av.controller());
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":recycle")
                        .name("Unity: Lock and Burn 1 Pool to Recycle 2 Imbued Cards and Cut Library")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && subject instanceof PlayerView player
                                && eligibleUnityAshHeapCards(player).size() >= 2)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose two cards requiring an Imbued, Creed, or Virtue from your ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .selections(2, 2)
                                .candidates(av -> av.controller() instanceof PlayerView player
                                        ? eligibleUnityAshHeapCards(player)
                                        : List.of())
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description(
                                        "Choose how many cards to cut from the top of your library to the bottom (0 for no cut)")
                                .min(0)
                                .max(av -> av.controller() instanceof PlayerView player
                                        ? player.library().size() + 2
                                        : 0)
                                .unit("cards")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(unityCard -> {
                            PlayerView ctrl = av.controller() instanceof PlayerView p ? p : null;
                            if (ctrl == null
                                    || !isUnlockedActivePermanentControlledBy(game, unityCard, ctrl)
                                    || ctrl.pool() < 1) {
                                return;
                            }
                            List<UUID> selectedIds = parseDistinctUuids(
                                    av.optionalString(Attributes.TARGET_CARD).orElse(""));
                            if (selectedIds.size() != 2) {
                                return;
                            }
                            List<CardView> chosen = new ArrayList<>(2);
                            for (UUID cid : selectedIds) {
                                if (!game.hasView(cid) || !(game.getView(cid) instanceof CardView cardView)) {
                                    return;
                                }
                                if (cardView.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                                        || !ctrl.id().equals(cardView.ownerId())
                                        || !cardView.optionalCard()
                                        .map(MasterShard6StubHelpersTtoU::cardRequiresImbuedCreedOrVirtue)
                                        .orElse(false)) {
                                    return;
                                }
                                chosen.add(cardView);
                            }
                            unityCard.set(Attributes.LOCKED, true);
                            StandardGameActions.payPool(game, ctrl, 1);
                            List<CardView> existingLib = new ArrayList<>(ctrl.library());
                            existingLib.removeIf(c -> selectedIds.contains(c.id()));
                            for (int i = 0; i < chosen.size(); i++) {
                                CardView recycled = chosen.get(i);
                                recycled.moveTo(Region.LIBRARY);
                                recycled.set(Attributes.INDEX, i);
                            }
                            for (int i = 0; i < existingLib.size(); i++) {
                                existingLib.get(i).set(Attributes.INDEX, i + chosen.size());
                            }
                            ctrl.reconcile();
                            int cutCount = av.optionalInteger(Attributes.AMOUNT, 0);
                            cutLibrary(ctrl, cutCount);
                            ctrl.reconcile();
                            GameEventHandler.enqueueCheckGameState(game);
                        })));
    }

    // =========================================================================
    // #92 — 102075 University Hunting Ground
    // =========================================================================

    /**
     * Builds {@code University Hunting Ground} ({@code 102075}): Tremere antitribu unique hunting
     * ground location, 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder universityHuntingGround(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("University Hunting Ground")
                .type(CardTypes.MASTER)
                .clan(Clan.TREMERE_ANTITRIBU)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(Clan.TREMERE_ANTITRIBU, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    // =========================================================================
    // #93 — 102080 Unnatural Disaster
    // =========================================================================

    /**
     * Builds {@code Unnatural Disaster} ({@code 102080}): 2 pool; burn an uncontested in-play
     * location.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unnaturalDisaster(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Unnatural Disaster")
                .type(CardTypes.MASTER)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> !inPlayLocationIds(game).isEmpty())
                        .usable(canPayCardPool(2))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> inPlayLocationIds(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(loc -> loc.isInPlay()
                                            && !loc.isAnyContested()
                                            && loc.optionalCard().map(Card::isLocation).orElse(false))
                                    .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // #94 — 102084 Uptown Hunting Ground
    // =========================================================================

    /**
     * Builds {@code Uptown Hunting Ground} ({@code 102084}): Ventrue unique hunting ground
     * location, 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder uptownHuntingGround(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Uptown Hunting Ground")
                .type(CardTypes.MASTER)
                .clan(Clan.VENTRUE)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(Clan.VENTRUE, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    // =========================================================================
    // #95 — 102086 Using the Advantage
    // =========================================================================

    /**
     * Builds {@code Using the Advantage} ({@code 102086}): Nosferatu antitribu, 1 pool; during
     * your unlock phase, if you control The Edge, lock this card to gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder usingTheAdvantage(String id) {
        Objects.requireNonNull(id, EngineConstants.ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Using the Advantage")
                .type(CardTypes.MASTER)
                .clan(Clan.NOSFERATU_ANTITRIBU)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.NOSFERATU_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":edge_pool")
                        .name("Using the Advantage: Gain 1 Pool (With Edge)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer()
                                .test(game, provider, subject)
                                && game.view().hasEdge(subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveInPlayPermanent(game, card)
                                    || card.optionalBoolean(Attributes.LOCKED, false)
                                    || !ctrlId.equals(card.controllerId())
                                    || !game.view().hasEdge(ctrlId)) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            MasterCardHelpers.gainPool(game.view().player(ctrlId), 1);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // Private Card Resolvers & Shared Predicates
    // =========================================================================

    private static ActionModifier transcendentLaibonModifier() {
        return new ActionModifier() {
            @Override
            public int blockAttemptBloodOrLifeCost(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                if (!isActiveInPlayPermanent(game, source)
                        || actor == null
                        || candidateBlocker == null
                        || !actor.id().equals(source.attachedToId().orElse(null))
                        || !isReadyUncontestedHost(game, actor)) {
                    return 0;
                }
                return isAllyOrYoungerVampire(game, candidateBlocker, actor) ? 1 : 0;
            }

            @Override
            public Optional<String> validateActionAnnouncement(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!isActiveInPlayPermanent(game, source)
                        || action == null
                        || actingMinion == null) {
                    return Optional.empty();
                }
                View host = source.attachedTo().orElse(null);
                if (host == null
                        || !isReadyUncontestedHost(game, host)
                        || actingMinion.id().equals(host.id())
                        || !isActionDirectedAtHost(game, action, host)) {
                    return Optional.empty();
                }
                if (isNonVampireAlly(game, actingMinion)
                        && actingMinion.optionalInteger(Attributes.LIFE, 0) < 1) {
                    return Optional.of(
                            "Allies must burn 1 life to perform an action directed at Transcendent Laibon");
                }
                return Optional.empty();
            }

            @Override
            public int announcementBloodCost(
                    Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                if (!isActiveInPlayPermanent(game, source)
                        || action == null
                        || actingMinion == null) {
                    return 0;
                }
                View host = source.attachedTo().orElse(null);
                if (host == null
                        || !isReadyUncontestedHost(game, host)
                        || actingMinion.id().equals(host.id())
                        || !isActionDirectedAtHost(game, action, host)) {
                    return 0;
                }
                return isYoungerVampire(game, actingMinion, host) ? 1 : 0;
            }
        };
    }

    private static void burnTranscendentLaibonIfInvalid(Game game, View src) {
        if (src == null || !src.isInPlay() || src.isAnyContested()
                || src.optionalBoolean("transcendentBurning", false)) {
            return;
        }
        View host = src.attachedTo().orElse(null);
        if (host == null
                || !host.isInPlay()
                || host.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || countAttachedByCardId(host, WellKnownCards.AYE) < 3
                || countAttachedByCardId(host, WellKnownCards.ORUN) < 3) {
            src.set("transcendentBurning", true);
            StandardGameActions.burnPermanentToAshHeap(game, src);
            src.set("transcendentBurning", (String) null);
        }
    }

    private static void checkTreatmentHostUnlock(Game game, View treatment) {
        if (!isActiveInPlayPermanent(game, treatment)) {
            return;
        }
        View host = treatment.attachedTo().orElse(null);
        if (host == null || !host.isInPlay() || host.isAnyContested()) {
            return;
        }
        boolean nowLocked = host.optionalBoolean(Attributes.LOCKED, false);
        boolean wasLocked = treatment.optionalBoolean(TREATMENT_HOST_WAS_LOCKED, false);
        boolean unlockedNormally = host.optionalBoolean(Attributes.UNLOCKED_NORMALLY_THIS_TURN, false);
        int lastNormalUnlockTurn = treatment.optionalInteger(TREATMENT_LAST_NORMAL_UNLOCK_TURN, -1);
        int curTurn = game.view().turnNumber();

        if (wasLocked && !nowLocked) {
            treatment.set(TREATMENT_HOST_WAS_LOCKED, false);
            if (unlockedNormally && game.view().phase() == Phase.UNLOCK) {
                treatment.set(TREATMENT_LAST_NORMAL_UNLOCK_TURN, curTurn);
            }
            applyTreatmentEnvironmentalDamage(game, host);
        } else if (!wasLocked
                && !nowLocked
                && unlockedNormally
                && game.view().phase() == Phase.UNLOCK
                && lastNormalUnlockTurn != curTurn) {
            treatment.set(TREATMENT_LAST_NORMAL_UNLOCK_TURN, curTurn);
            applyTreatmentEnvironmentalDamage(game, host);
        } else if (nowLocked != wasLocked) {
            treatment.set(TREATMENT_HOST_WAS_LOCKED, nowLocked);
        }
    }

    private static void applyTreatmentEnvironmentalDamage(Game game, View host) {
        if (!hasTitle(Title.PRINCE).test(game, host)) {
            return;
        }
        int blood = host.optionalInteger(Attributes.BLOOD, 0);
        if (blood >= 1) {
            StandardGameActions.payBlood(host, 1);
        } else if (host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
            game.queue().push(Events.changeMinionRegion(
                    host.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        }
    }

    private static boolean isEligibleTwoWrongsWindow(Game game, View subject) {
        if (game == null || !(subject instanceof PlayerView defender) || defender.isOusted()) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.BLOCKS_DECLINED
                || action.actionKind() != ActionKind.BLEED
                || action.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false)) {
            return false;
        }
        if (!action.targetPlayerId().map(defender.id()::equals).orElse(false)) {
            return false;
        }
        UUID actorCtrlId = action.actingPlayerId();
        if (actorCtrlId == null || actorCtrlId.equals(defender.predatorId())) {
            return false;
        }
        if (!game.hasView(actorCtrlId)) {
            return false;
        }
        PlayerView actorCtrl = game.view().player(actorCtrlId);
        UUID newTargetId = actorCtrl != null ? actorCtrl.preyId() : null;
        if (newTargetId == null
                || newTargetId.equals(defender.id())
                || newTargetId.equals(actorCtrlId)
                || !game.hasView(newTargetId)) {
            return false;
        }
        PlayerView newTarget = game.view().player(newTargetId);
        return newTarget != null && !newTarget.isOusted();
    }

    private static boolean isInPlayToreador(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && hasClan(Clan.TOREADOR).test(game, v);
    }

    private static List<UUID> inPlayToreadorIds(Game game, UUID excludeId) {
        return game.views()
                .filter(v -> (excludeId == null || !excludeId.equals(v.id()))
                        && isInPlayToreador(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleTranscendentHost(Game game, View v) {
        return isReadyUncontestedHost(game, v)
                && isVampire().test(game, v)
                && hasSect(Sect.LAIBON).test(game, v)
                && countAttachedByCardId(v, WellKnownCards.AYE) >= 3
                && countAttachedByCardId(v, WellKnownCards.ORUN) >= 3;
    }

    private static List<UUID> eligibleTranscendentHosts(Game game) {
        return game.views()
                .filter(v -> isEligibleTranscendentHost(game, v))
                .map(View::id)
                .toList();
    }

    private static int countAttachedByCardId(View host, String cardId) {
        return (int) host.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static boolean isReadyUncontestedHost(Game game, View host) {
        return host != null
                && host.isInPlay()
                && !host.isAnyContested()
                && isReady().test(game, host);
    }

    private static boolean isActionDirectedAtHost(Game game, ActionView action, View host) {
        if (!action.isDirected()) {
            return false;
        }
        UUID hostId = host.id();
        if (action.targetMinionId().map(hostId::equals).orElse(false)
                || action.optionalId(Attributes.TARGET).map(hostId::equals).orElse(false)) {
            return true;
        }
        return action.targetCard()
                .map(tc -> hostId.equals(tc.id()) || tc.attachedToId().map(hostId::equals).orElse(false))
                .orElse(false);
    }

    private static boolean isNonVampireAlly(Game game, View minion) {
        return minion != null
                && !isVampire().test(game, minion)
                && isAlly().test(game, minion);
    }

    private static boolean isYoungerVampire(Game game, View candidate, View host) {
        return candidate != null
                && isVampire().test(game, candidate)
                && MasterCardHelpers.capacityOf(candidate) < MasterCardHelpers.capacityOf(host);
    }

    private static boolean isAllyOrYoungerVampire(Game game, View candidate, View host) {
        return isNonVampireAlly(game, candidate) || isYoungerVampire(game, candidate, host);
    }

    private static void deductOneLifeFromAllyOrImbued(Game game, View ally) {
        int remaining = Math.max(0, ally.optionalInteger(Attributes.LIFE, 0) - 1);
        ally.set(Attributes.LIFE, remaining);
        if (remaining <= 0) {
            if (isImbued().test(game, ally)) {
                ally.set(Attributes.LOCKED, false);
                ally.moveTo(Region.INCAPACITATED);
            } else {
                ally.burn(Region.ASH_HEAP);
            }
            ally.optionalId(Attributes.CONTROLLER)
                    .filter(game::hasView)
                    .map(game.view()::player)
                    .ifPresent(PlayerView::reconcile);
        }
    }

    private static List<UUID> eligibleTreatmentPrinces(Game game, PlayerView ctrl) {
        if (game == null || ctrl == null) {
            return List.of();
        }
        Set<UUID> recentBleeders = new LinkedHashSet<>(
                parseDistinctUuids(ctrl.optionalString(Attributes.RECENT_BLEEDERS).orElse("")));
        if (recentBleeders.isEmpty()) {
            return List.of();
        }
        return game.views()
                .filter(v -> recentBleeders.contains(v.id())
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && isVampire().test(game, v)
                        && hasTitle(Title.PRINCE).test(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isControlledNonInfernalMinion(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isMinion().test(game, v)
                && !isInfernal().test(game, v);
    }

    private static boolean isNonInfernalMortalAlly(Game game, View v) {
        if (v == null || isInfernal().test(game, v)) {
            return false;
        }
        if (v.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            return true;
        }
        if (!isAlly().test(game, v) || isImbued().test(game, v) || isVampire().test(game, v)) {
            return false;
        }
        if (hasTrait("mortal").test(game, v)) {
            return true;
        }
        String subtype = v.optionalString(Card.SUBTYPE)
                .or(() -> v.optionalCard().map(c -> c.get(Card.SUBTYPE)))
                .orElse("");
        return subtype.toLowerCase(Locale.ROOT).contains("mortal");
    }

    private static List<UUID> eligibleTrueFaithTargets(Game game, View provider, PlayerView ctrl) {
        boolean canPay1 = canPayCardPool(1).test(game, provider, ctrl);
        if (!canPay1) {
            return List.of();
        }
        boolean canPay3 = canPayCardPool(3).test(game, provider, ctrl);
        return game.views()
                .filter(v -> isControlledNonInfernalMinion(game, ctrl.id(), v))
                .filter(v -> canPay3 || isNonInfernalMortalAlly(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isInPlayAnarchVampire(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && hasSect(Sect.ANARCH).test(game, v);
    }

    private static List<UUID> inPlayAnarchVampires(Game game) {
        return game.views()
                .filter(v -> isInPlayAnarchVampire(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isInPlayNosferatuAntitribu(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && hasClan(Clan.NOSFERATU_ANTITRIBU).test(game, v);
    }

    private static List<UUID> inPlayNosferatuAntitribuIds(Game game) {
        return game.views()
                .filter(v -> isInPlayNosferatuAntitribu(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> uncontrolledTitledSabbatIds(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && isVampire().test(game, v)
                        && hasSect(Sect.SABBAT).test(game, v)
                        && isTitled().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> inPlayLocationIds(Game game) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && v.optionalCard().map(Card::isLocation).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleUnityAshHeapCards(PlayerView player) {
        return player.ashHeap().stream()
                .filter(c -> c.optionalCard()
                        .map(MasterShard6StubHelpersTtoU::cardRequiresImbuedCreedOrVirtue)
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static boolean cardRequiresImbuedCreedOrVirtue(Card card) {
        if (card == null || card.isCrypt()) {
            return false;
        }
        String type = card.get(Card.TYPE);
        if ("Conviction".equalsIgnoreCase(type) || "Power".equalsIgnoreCase(type)) {
            return true;
        }
        if (card.hasSubtype(CardSubtypes.HUNTER_LIST) || IMBUED_REQUIRED_CARD_IDS.contains(card.id())) {
            return true;
        }
        String convictionCost = card.get(Card.CONVICTION_COST);
        if (convictionCost != null && !convictionCost.isBlank()) {
            return true;
        }
        String clanRaw = card.get(Card.CLAN);
        if (clanRaw != null && !clanRaw.isBlank()) {
            for (String token : clanRaw.split("[/,]")) {
                if (IMBUED_CREEDS.contains(token.trim().toLowerCase(Locale.ROOT))) {
                    return true;
                }
            }
        }
        for (String virtue : IMBUED_VIRTUES) {
            if (MasterCardHelpers.requiresDiscipline(card, virtue)) {
                return true;
            }
        }
        return false;
    }

    private static void cutLibrary(PlayerView ctrl, int cutCount) {
        List<CardView> lib = new ArrayList<>(ctrl.library());
        if (cutCount <= 0 || cutCount >= lib.size()) {
            return;
        }
        List<CardView> rotated = new ArrayList<>(lib.size());
        rotated.addAll(lib.subList(cutCount, lib.size()));
        rotated.addAll(lib.subList(0, cutCount));
        for (int i = 0; i < rotated.size(); i++) {
            rotated.get(i).set(Attributes.INDEX, i);
        }
    }

    private static List<UUID> parseDistinctUuids(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        Set<UUID> parsed = new LinkedHashSet<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    parsed.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed tokens
                }
            }
        }
        return List.copyOf(parsed);
    }

    private static boolean isActiveInPlayPermanent(Game game, View view) {
        return game != null
                && view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }

    private static boolean isActiveAttachedToSubject(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && subject != null
                && !subject.isAnyContested()
                && provider.attachedToId().map(subject.id()::equals).orElse(false);
    }

    private static boolean isUnlockedActivePermanentControlledBy(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }
}
