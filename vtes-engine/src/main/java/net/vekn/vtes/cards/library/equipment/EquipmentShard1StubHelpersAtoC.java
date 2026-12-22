package net.vekn.vtes.cards.library.equipment;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.CombatContinuationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MarkerLifetime;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerPriority;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasActualDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasAnyClan;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithTitle;

/**
 * Factory methods and shared rules hooks for Slice 1 ({@code 100001}–{@code 100394}) Equipment
 * stubs and substantive remediations in {@link EquipmentCardsAtoR}.
 * <p>
 * All mutable per-card state is stored exclusively in serializable {@code Entity} attributes so
 * game state remains round-trip serializable at all times.
 */
public final class EquipmentShard1StubHelpersAtoC {

    /**
     * Action attribute storing the UUID of the {@code Ambulance} ({@code 100045}) that continued
     * the action after combat, so the card burns immediately if blocked again.
     */
    public static final String AMBULANCE_CONTINUED_BY = "ambulanceContinuedBy";

    /**
     * Action attribute marking that the acting player declined to lock {@code Ambulance}
     * ({@code 100045}) after this combat.
     */
    public static final String AMBULANCE_CONTINUE_DECLINED = "ambulanceContinueDeclined";

    /**
     * Bearer attribute marking that {@code Amulet of Temporal Perception} ({@code 100048}) has
     * pre-paid 1 blood for the next {@code [tem]} card played this turn (auto-clears at turn end).
     */
    public static final String AMULET_TEMPORAL_PREPAID = MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("amuletTemporalPrepaid");

    /**
     * Per-instance usage key for {@code Amulet of Temporal Perception} ({@code 100048}).
     */
    public static final String AMULET_TEMPORAL_USAGE_KEY = "100048:tem";

    /**
     * Card attribute storing the chosen target vampire UUID on {@code Baleful Doll} ({@code 100127}).
     */
    public static final String BALEFUL_DOLL_TARGET = "balefulDollTarget";

    /**
     * Action attribute preventing duplicate pre-block burns by {@code Banshee Ironwail} ({@code 100133}).
     */
    public static final String BANSHEE_IRONWAIL_BURNED = "bansheeIronwailBurned";

    /**
     * Card attribute storing the acting vampire UUID that placed {@code Bloodstone} ({@code 100223}).
     */
    public static final String BLOODSTONE_PLACER = "bloodstonePlacer";

    /**
     * Action definition identifier for {@code Camera Phone}'s directed bleed action ({@code 100287}).
     */
    public static final String CAMERA_PHONE_BLEED_ACTION_ID = "100287:bleed";

    /**
     * Card attribute storing the chosen ready minion UUID on {@code Canopic Jar} ({@code 100291}).
     */
    public static final String CANOPIC_JAR_TARGET = "canopicJarTarget";

    /**
     * Follow-up prompt attribute storing remaining younger vampire UUIDs (CSV) for
     * {@code Codex of the Damned} ({@code 100373}) diablerie Discipline fetches.
     */
    public static final String CODEX_DAMNED_RECIPIENTS = "codexDamnedRecipients";

    /**
     * Follow-up prompt boolean attribute tracking whether library was searched during a
     * {@code Codex of the Damned} ({@code 100373}) diablerie chain.
     */
    public static final String CODEX_DAMNED_SEARCHED_LIBRARY = "codexDamnedSearchedLibrary";

    /**
     * Action attribute marking that {@code Concoction of Vitality} ({@code 100394}) was burned for
     * the action, forbidding the acting vampire from playing Discipline cards until the action completes.
     */
    public static final String CONCOCTION_FORBID_DISCIPLINES = "concoctionForbidDisciplines";

    private static final String CARD_AMBULANCE = "100045";
    private static final String CARD_AMULET_TEMPORAL = "100048";
    private static final String CARD_BANSHEE_IRONWAIL = "100133";
    private static final String CARD_BERETTA_9MM = "100152";
    private static final String CARD_BOOK_OF_GOING_FORTH = "100239";
    private static final String CARD_BUNDI = "100267";
    private static final String CARD_CAMERA_PHONE = "100287";
    private static final String CARD_CANOPIC_JAR = "100291";
    private static final String HAVEN_SUBTYPE = "Haven";
    private static final String CARD_NON_EQUIP_ALLY = "102326";

    private EquipmentShard1StubHelpersAtoC() {
    }

    // =========================================================================
    // 1.1–1.41 Card Builders (Alphabetical)
    // =========================================================================

    /**
     * Builds {@code Agate Talisman} ({@code 100024}): max 1 per vampire; equippable by any minion
     * ({@code [LSJ 20030607]}); only usable by a vampire with capacity 4 or more to lock during
     * polling before votes and Priscus ballots are cast for {@code +1} vote.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder agateTalisman(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Agate Talisman")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 0, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote")
                        .name("Agate Talisman: Lock for +1 Vote")
                        .use()
                        .allowOutOfTurn()
                        .assignable(allOf(isVampire(), hasMinCapacity(4)))
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || subject.isAnyContested()
                                    || provider.optionalBoolean(Attributes.LOCKED, false)
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            return ref != null
                                    && ref.state() == ReferendumState.POLLING
                                    && ref.castVotesFor() == 0
                                    && ref.castVotesAgainst() == 0
                                    && ref.ballotsFor() == 0
                                    && ref.ballotsAgainst() == 0
                                    && Optional.of(subject.controllerId()).equals(ref.impulsePlayerId());
                        })
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true));
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref != null) {
                                av.subject().ifPresent(bearer -> ref.addMinionBonusVotes(bearer.id(), 1));
                            }
                        }));
    }

    /**
     * Builds {@code Ambulance} ({@code 100045}): Vehicle, 1 pool, max 1 vehicle per minion; after
     * a combat between this acting minion and a blocking minion, you may lock Ambulance to continue
     * the action as if unblocked (burning it before other effects if blocked again); bearer may
     * lock Ambulance to attempt to burn an incapacitated Imbued as a {@code +1} stealth
     * {@code (D)} action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder ambulance(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String continuePromptId = id + ":continue_action";

        GameActionDefinition continuePrompt = GameActionDefinitionBuilder.create(continuePromptId)
                .name("Ambulance: Lock to Continue Action as If Unblocked")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to lock Ambulance to continue the action as if unblocked")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem("CONTINUE", "Lock Ambulance and continue action"),
                                new ArgumentPromptSpec.OptionItem("DECLINE", "Do not lock Ambulance")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION).orElse("DECLINE");
                    UUID ambulanceId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                    UUID actionId = av.optionalId(Attributes.ACTION).orElse(null);
                    if (actionId == null || !game.hasView(actionId)) {
                        return;
                    }
                    ActionView action = game.getView(actionId, ActionView.class);
                    if ("CONTINUE".equalsIgnoreCase(choice)
                            && ambulanceId != null
                            && game.hasView(ambulanceId)) {
                        View ambulance = game.getView(ambulanceId);
                        View actor = action.actingMinion();
                        if (LibraryCardSupport.isAttachedReadyBearer(game, ambulance, actor)
                                && !ambulance.optionalBoolean(Attributes.LOCKED, false)
                                && action.outcome().orElse(null) == ActionOutcome.BLOCKED
                                && canContinueActionCard(game, action)) {
                            ambulance.set(Attributes.LOCKED, true);
                            action.set(AMBULANCE_CONTINUED_BY, ambulance.id());
                            action.continueAsIfUnblocked();
                            return;
                        }
                    }
                    action.set(AMBULANCE_CONTINUE_DECLINED, true);
                    game.queue().push(Events.resolveAction(action.id()));
                })
                .build();

        BiPredicate<Game, View> isIncapacitatedImbued = (game, v) -> v != null
                && !v.isAnyContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.INCAPACITATED
                && isImbued().test(game, v);

        return CardBuilder.create(id)
                .name("Ambulance")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .vehicle()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 1, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(readyWithPool(1), not(CardRequirements.hasAttachedVehicle())))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(continuePrompt)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_imbued")
                        .name("Ambulance: Lock to Burn Incapacitated Imbued (+1 Stealth)")
                        .action(ActionDefinition.builder(id + ":burn_imbued")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_MINION)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(target -> isIncapacitatedImbued.test(game, target))
                                        .ifPresent(target -> StandardGameActions.burnPermanentToAshHeap(game, target))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an incapacitated Imbued to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.INCAPACITATED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isIncapacitatedImbued.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(
                                game, provider, subject)
                                && isUnlocked().test(game, subject)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && game.views().anyMatch(v -> isIncapacitatedImbued.test(game, v)))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true))))
                .trigger(TriggerDefinitionBuilder.create(id + ":reblock_burn")
                        .name("Ambulance: Burn If Continued Action Is Blocked Again")
                        .onBlockSucceeded()
                        .priority(TriggerPriority.BEFORE_STANDARD)
                        .effect((game, trigger, context) -> {
                            ActionView action = context.actionViewId()
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .orElseGet(() -> game.view().currentAction().orElse(null));
                            if (action != null) {
                                burnContinuedAmbulanceOnReblock(game, action);
                            }
                        }));
    }

    /**
     * Builds {@code Amulet of Temporal Perception} ({@code 100048}): Unique equipment, 0 cost;
     * once each turn ({@code [ANK 20180719-4]}), this vampire can burn 1 blood to play a card
     * requiring Temporis {@code [tem]} as if they had basic Temporis (without actually gaining
     * Temporis per {@code [LSJ 19980303]} or stacking to superior per {@code [ANK 20180111]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder amuletOfTemporalPerception(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Amulet of Temporal Perception", 0, true, isMinion(), false, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use_temporis")
                        .name("Amulet of Temporal Perception: Burn 1 Blood for Basic [tem] Play")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(
                                game, provider, subject)
                                && !subject.isAnyContested()
                                && !provider.isUsedThisTurn(AMULET_TEMPORAL_USAGE_KEY)
                                && !hasPrepaidAmuletThisTurn(game, subject)
                                && canPayBlood(1).test(game, subject)
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST)
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            if (provider == null || subject == null || !canPayBlood(1).test(game, subject)) {
                                return;
                            }
                            StandardGameActions.payBlood(subject, 1);
                            provider.markUsedThisTurn(AMULET_TEMPORAL_USAGE_KEY);
                            subject.set(AMULET_TEMPORAL_PREPAID, true);
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":clear_turn")
                        .name("Amulet of Temporal Perception: Clear Unused Pre-Paid Flag at Turn End")
                        .onTurnEnd()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .flatMap(View::attachedTo)
                                .ifPresent(host -> host.set(AMULET_TEMPORAL_PREPAID, (String) null))));
    }

    /**
     * Builds {@code An Anarch Manifesto} ({@code 100053}): 0 cost, max 1 per minion; the Anarch
     * bearer gets {@code +1} stealth on actions requiring an Anarch; titled non-Anarch vampires
     * get {@code +1} strength in combat with this minion.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder anAnarchManifesto(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("An Anarch Manifesto")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (!isAttachedUsableEquipment(source, actingMinion)
                                || !hasSect(Sect.ANARCH).test(game, actingMinion)) {
                            return 0;
                        }
                        return actionRequiresAnarch(game, action) ? 1 : 0;
                    }
                })
                .combatModifier(new CombatModifier() {
                    @Override
                    public int strengthDelta(
                            Game game, CombatView combat, View source, View minion, View opponent) {
                        if (opponent == null || !isAttachedTo(source, opponent)) {
                            return 0;
                        }
                        return isVampire().test(game, minion)
                                && isTitled().test(game, minion)
                                && !hasSect(Sect.ANARCH).test(game, minion)
                                ? 1
                                : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 0, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code The Ancestor's Talisman} ({@code 100063}): Unique, Banu Haqim, 0 cost;
     * mandatory {@code +1} intercept for the bearer during actions requiring {@code [dom]} or
     * {@code [pre]} ({@code [RTR 19980707]}, {@code [ANK 20180719-3]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder theAncestorsTalisman(String id) {
        Objects.requireNonNull(id, "Card id is null");
        Set<String> tracked = Set.of("dom", "pre");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "The Ancestor's Talisman", 0, 0, true, false, false,
                        Clan.BANU_HAQIM, vampireOfClan(Clan.BANU_HAQIM), null)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (!isAttachedUsableEquipment(source, blocker)) {
                            return 0;
                        }
                        return actionRequiresAnyDiscipline(game, action, tracked) ? 1 : 0;
                    }
                });
    }

    /**
     * Builds {@code The Ankara Citadel, Turkey} ({@code 100071}): Unique Equipment-Location
     * ({@code [LSJ 20080114]}, {@code [RTR 19960112]}), Tremere, 2 blood; non-action-modifier
     * cards costing blood cost this vampire half as much blood rounded down (division applied
     * before addition/subtraction per {@code [RTR 20070707]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder theAnkaraCitadelTurkey(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "The Ankara Citadel, Turkey", 0, 2, true, true, false,
                        Clan.TREMERE, vampireOfClan(Clan.TREMERE), null)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (source == null || context == null || context.game() == null
                                || context.card() == null || context.payingMinion() == null) {
                            return CostDelta.ZERO;
                        }
                        if (!isAttachedTo(source, context.payingMinion())
                                || !isVampire().test(context.game(), context.payingMinion())) {
                            return CostDelta.ZERO;
                        }
                        if (context.sourceCardView() != null && context.sourceCardView().isInPlay()) {
                            return CostDelta.ZERO;
                        }
                        if (context.actionType() == GameActionType.MODIFIER
                                || (context.actionType() == null
                                && LibraryCardSupport.hasCardType(context.card(), "Action Modifier"))) {
                            return CostDelta.ZERO;
                        }
                        int baseBlood = Math.max(0, context.baseBloodCost() + context.variableBloodCost());
                        if (baseBlood <= 0) {
                            return CostDelta.ZERO;
                        }
                        int halved = baseBlood / 2;
                        return CostDelta.blood(-(baseBlood - halved));
                    }
                });
    }

    /**
     * Builds {@code Argent Baton} ({@code 100086}): Unique melee weapon, 0 cost;
     * {@code Strike: strength+1} close damage, or against an opposing werewolf, a ranged strike
     * burning 4 life from that werewolf.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder argentBaton(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String werewolfStrikeId = id + ":werewolf_strike";
        StrikeDefinition werewolfStrike = StrikeDefinition.builder(werewolfStrikeId, StrikeKind.SPECIAL)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    if (oppId != null && game.hasView(oppId)) {
                        View opp = game.getView(oppId);
                        if (CryptCardHelpers.isWerewolf(opp)) {
                            LibraryCardSupport.burnBloodOrLife(game, opp, 4);
                        }
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(id, "Argent Baton", 0, true, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(
                                StrikeDefinition.meleeBonus(id + ":strike", 1, DamageType.NORMAL, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatEffect(CombatEffectDefinition.builder(werewolfStrikeId)
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .strikeDefinition(werewolfStrike))
                .combatModifier(new CombatModifier() {
                    @Override
                    public Optional<String> strikeDeclarationProhibitionReason(
                            Game game,
                            CombatView combat,
                            View source,
                            View striker,
                            StrikeCandidate candidate) {
                        if (!werewolfStrikeId.equals(candidate.strikeDefinitionId())) {
                            return Optional.empty();
                        }
                        if (!isAttachedTo(source, striker)) {
                            return Optional.of("Argent Baton is not attached to this minion");
                        }
                        if (combat.isWeaponForbidden(striker.id())
                                || combat.isEquipmentLockedUntilNextRound(source)
                                || (combat.round() == 1 && Optional.of(source.id()).equals(
                                combat.optionalId(Attributes.GIFT_OF_BELLONA_DISABLED_WEAPON)))) {
                            return Optional.of("Argent Baton cannot be used to strike right now");
                        }
                        UUID oppId = combat.opposingMinionId(striker.id());
                        if (oppId == null || !game.hasView(oppId)
                                || !CryptCardHelpers.isWerewolf(game.getView(oppId))) {
                            return Optional.of("Argent Baton's ranged strike is only usable against a werewolf");
                        }
                        return Optional.empty();
                    }
                });
    }

    /**
     * Builds {@code Baleful Doll} ({@code 100127}): Unique, {@code [nec]}, 1 blood;
     * {@code [nec]} choose prey's vampire or {@code [NEC]} choose any Methuselah's vampire on
     * equip; bearer can lock themselves and burn this equipment during their unlock phase to burn
     * 3 blood from the chosen vampire ({@code [PIB 20151009]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder balefulDoll(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<View, View> preyVampireFilter = (actor, v) -> {
            if (actor == null || v == null || !isInPlayOrTorporVampire(actor.game(), v)) {
                return false;
            }
            PlayerView ctrl = actor.game().view().player(actor.controllerId());
            if (ctrl == null || ctrl.isOusted() || ctrl.prey() == null || ctrl.prey().isOusted()) {
                return false;
            }
            return ctrl.prey().id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null));
        };
        BiPredicate<Game, View> anyVampireFilter = EquipmentShard1StubHelpersAtoC::isInPlayOrTorporVampire;

        return CardBuilder.create(id)
                .name("Baleful Doll")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .unique()
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf")
                        .name("Baleful Doll [nec]")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveAttachCard(
                                            game, action, 1, 0, 0, Attributes.EFFECT_LEVEL_INFERIOR);
                                    stampTargetAttribute(action, BALEFUL_DOLL_TARGET);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire controlled by your prey")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    View actor = av.subject().orElse(null);
                                    if (actor == null) {
                                        return List.of();
                                    }
                                    return av.game().views()
                                            .filter(v -> preyVampireFilter.test(actor, v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .assignable(vampireWith("nec"))
                        .usable(allOf(readyWithBlood(1),
                                LibraryCardSupport.existsActorScopedView(preyVampireFilter)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Baleful Doll [NEC]")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveAttachCard(
                                            game, action, 1, 0, 0, Attributes.EFFECT_LEVEL_SUPERIOR);
                                    stampTargetAttribute(action, BALEFUL_DOLL_TARGET);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire controlled by any Methuselah")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> anyVampireFilter.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("nec"))
                        .usable(allOf(readyWithBlood(1),
                                (game, actor) -> game.views().anyMatch(v -> anyVampireFilter.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_blood")
                        .name("Baleful Doll: Lock Bearer & Burn to Burn 3 Blood")
                        .use()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || subject.isAnyContested()
                                    || !isUnlocked().test(game, subject)
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().phase() != Phase.UNLOCK
                                    || game.view().currentWindow() != GameWindow.UNLOCK_PHASE
                                    || !subject.controllerId().equals(game.view().activePlayerId())) {
                                return false;
                            }
                            return provider.optionalId(BALEFUL_DOLL_TARGET)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .map(target -> isInPlayOrTorporVampire(game, target))
                                    .orElse(false);
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            if (provider == null || subject == null) {
                                return;
                            }
                            UUID targetId = provider.optionalId(BALEFUL_DOLL_TARGET).orElse(null);
                            subject.set(Attributes.LOCKED, true);
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            if (targetId != null && game.hasView(targetId)) {
                                View target = game.getView(targetId);
                                if (isInPlayOrTorporVampire(game, target)) {
                                    LibraryCardSupport.burnUpToBlood(target, 3);
                                }
                            }
                        }));
    }

    /**
     * Builds {@code Banshee Ironwail} ({@code 100133}): Unique melee weapon, 2 pool;
     * {@code strength+2} damage each strike (aggravated vs Kiasyd); bearer gets {@code -1} stealth
     * on each action; when bearer blocks an action, the acting minion burns 1 blood or life before
     * combat or any other effect ({@code [ANK 20210627]}, {@code [LSJ 19971215]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder bansheeIronwail(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.CLOSE_ONLY)
                .bonusDamage(2)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 2);
                    if (amount <= 0) {
                        return;
                    }
                    UUID targetId = combat.opposingMinionId(striker.id());
                    View target = targetId != null && game.hasView(targetId) ? game.getView(targetId) : null;
                    DamageType dmgType = (target != null && hasClan(Clan.KIASYD).test(game, target))
                            ? DamageType.AGGRAVATED
                            : DamageType.NORMAL;
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(targetId)
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .damageType(dmgType)
                            .initialAmount(amount)
                            .weaponEntityId(source != null ? source.id() : null)
                            .build());
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(id, "Banshee Ironwail", 2, true, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        return isAttachedUsableEquipment(source, actingMinion) ? -1 : 0;
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":block_burn")
                        .name("Banshee Ironwail: Acting Minion Burns 1 Blood or Life on Block")
                        .onBlockSucceeded()
                        .priority(TriggerPriority.BEFORE_STANDARD)
                        .effect((game, trigger, context) -> {
                            ActionView action = context.actionViewId()
                                    .filter(game::hasView)
                                    .map(aid -> game.getView(aid, ActionView.class))
                                    .orElseGet(() -> game.view().currentAction().orElse(null));
                            View blocker = context.blockerId()
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (action != null && blocker != null) {
                                applyBansheeIronwailPreBlockBurn(game, action, blocker);
                            }
                        }));
    }

    /**
     * Builds {@code Beretta 9mm} ({@code 100152}): Gun, 1 pool; {@code Strike: 1R} damage, or if
     * bearer has another Beretta 9mm in play, {@code Strike: 2R} damage with 1 optional maneuver
     * each combat (max 1 Beretta 9mm maneuver per round; respects {@code [LSJ 20021028]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder beretta9mm(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .fixedDamage(1)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int dmg = (source != null && hasAnotherBeretta(game, striker, source)) ? 2 : 1;
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(striker.id()))
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(dmg)
                            .weaponEntityId(source != null ? source.id() : null)
                            .build());
                })
                .build();

        ManeuverGrant dualManeuver = ManeuverGrant.builder(id + ":maneuver")
                .direction(CombatRangeDirection.EITHER)
                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                .usableWhen((game, combatView, minion, source) -> {
                    if (!(combatView instanceof CombatView combat)
                            || minion == null || source == null
                            || !hasAnotherBeretta(game, minion, source)) {
                        return false;
                    }
                    boolean usedBerettaThisRound = combat.committedStrikeSource(minion.id())
                            .filter(game::hasView)
                            .map(game::getView)
                            .map(v -> CARD_BERETTA_9MM.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .orElse(false);
                    return !usedBerettaThisRound;
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(id, "Beretta 9mm", 1, false, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(strike)
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .maneuverGrant(dualManeuver));
    }

    /**
     * Builds {@code Blade of Enoch} ({@code 100176}): Unique melee weapon, 1 pool; equippable by
     * any minion ({@code [LSJ 20030607]}), only usable by a vampire with capacity 6+;
     * {@code strength+1} damage (aggravated vs Brujah or Brujah antitribu); frenzy immunity only
     * while bearer is a vampire with capacity 6+.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder bladeOfEnoch(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.CLOSE_ONLY)
                .bonusDamage(1)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                    if (amount <= 0) {
                        return;
                    }
                    UUID targetId = combat.opposingMinionId(striker.id());
                    View target = targetId != null && game.hasView(targetId) ? game.getView(targetId) : null;
                    DamageType dmgType = (target != null
                            && hasAnyClan(Clan.BRUJAH, Clan.BRUJAH_ANTITRIBU).test(game, target))
                            ? DamageType.AGGRAVATED
                            : DamageType.NORMAL;
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(targetId)
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .damageType(dmgType)
                            .initialAmount(amount)
                            .weaponEntityId(source != null ? source.id() : null)
                            .build());
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(id, "Blade of Enoch", 1, true, isMinion(), false, null)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.FRENZY_IMMUNE;
                    }

                    @Override
                    public boolean test(View host) {
                        return host != null
                                && isVampire().test(host.game(), host)
                                && hasMinCapacity(6).test(host.game(), host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        String desc = "Immune to frenzy cards (Blade of Enoch)";
                        return current != null
                                ? current.alter(Boolean.TRUE.toString(), desc)
                                : Value.of(Boolean.TRUE.toString(), desc);
                    }
                })
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatModifier(new CombatModifier() {
                    @Override
                    public Optional<String> strikeDeclarationProhibitionReason(
                            Game game,
                            CombatView combat,
                            View source,
                            View striker,
                            StrikeCandidate candidate) {
                        if (candidate.weaponCardId() == null || !candidate.weaponCardId().equals(source.id())) {
                            return Optional.empty();
                        }
                        if (!isVampire().test(game, striker) || !hasMinCapacity(6).test(game, striker)) {
                            return Optional.of("Blade of Enoch is only usable by a vampire with capacity 6 or more");
                        }
                        return Optional.empty();
                    }
                });
    }

    /**
     * Builds {@code Blood Shield} ({@code 100209}): Unique, Osebo, 2 pool; bearer may prevent 1
     * damage from an opposing minion's strike each round; if preventing damage from a hand strike
     * made by a vampire with capacity 6 or less, that vampire immediately burns 2 blood
     * ({@code [LSJ 20090528-1]}, {@code [ANK 20180719-3]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder bloodShield(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String preventId = id + ":prevent";
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Blood Shield", 2, 0, true, false, false,
                        Clan.OSEBO, vampireOfClan(Clan.OSEBO), null)
                .combatEffect(CombatEffectDefinition.builder(preventId)
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .preventionSpec(DamagePreventionSpec.builder(preventId)
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                .packetMatcher((game, combat, packet) -> packet.sourceKind() == DamageSourceKind.MINION
                                        && Objects.equals(packet.sourceEntityId(),
                                        combat.opposingMinionId(packet.targetMinionId())))
                                .build())
                        .onPreventedPacket((game, combat, effectView, packet, preventedAmount) -> {
                            if (preventedAmount <= 0 || !packet.fromHandStrike()
                                    || packet.sourceEntityId() == null || !game.hasView(packet.sourceEntityId())) {
                                return;
                            }
                            View striker = game.getView(packet.sourceEntityId());
                            if (isVampire().test(game, striker) && LibraryCardSupport.capacityOf(striker) <= 6) {
                                LibraryCardSupport.burnUpToBlood(striker, 2);
                            }
                        }));
    }

    /**
     * Builds {@code Blood Tears of Kephran} ({@code 100212}): Unique equipment, 0 cost; vampire
     * bearer may burn it in combat to prevent 2 points of damage (via {@link DamagePreventionSpec},
     * automatically enforcing {@code !isEquipmentForbidden}, {@code !equipmentUnpreventable},
     * impulse, packet choice, and multi-packet splitting) or burn it outside combat to gain 2 blood
     * (capped at capacity).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder bloodTearsOfKephran(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String preventId = id + ":prevent";
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Blood Tears of Kephran", 0, true, isMinion(), false, null)
                .combatEffect(CombatEffectDefinition.builder(preventId)
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .preventionSpec(DamagePreventionSpec.builder(preventId)
                                .amount(2)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(
                                        DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .packetMatcher((game, combat, packet) -> packet.targetMinionId() != null
                                        && game.hasView(packet.targetMinionId())
                                        && isVampire().test(game, game.getView(packet.targetMinionId())))
                                .build())
                        .onPreventedPacket((game, combat, effectView, packet, preventedAmount) -> {
                            if (preventedAmount > 0) {
                                effectView.sourceCardId()
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                            }
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Blood Tears of Kephran: Burn to Gain 2 Blood")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(
                                game, provider, subject)
                                && !subject.isAnyContested()
                                && game.view().currentGameAction().isEmpty()
                                && game.view().currentCombat().isEmpty()
                                && subject.controllerId().equals(game.view().activePlayerId())
                                && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                                && game.view().currentWindow() != GameWindow.PAY_COST)
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 2));
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }));
    }

    /**
     * Builds {@code Bloodstone} ({@code 100223}): 0 cost; put this equipment on any minion
     * ({@code +1} stealth {@code (D)} action if controlled by another Methuselah, keeping
     * {@link ActionKind#EQUIP} per {@code [ANK 20230408]} and normal-play scoping per
     * {@code [LSJ 20090824]}); the acting vampire gets {@code +2} intercept when attempting to
     * block the bearer.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder bloodstone(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> eligibleHost = (game, v) -> v != null
                && !v.isAnyContested()
                && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                && isMinion().test(game, v)
                && !v.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                && !v.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()
                && !CARD_NON_EQUIP_ALLY.equals(v.optionalString(Attributes.CARD_ID).orElse(null));

        return CardBuilder.create(id)
                .name("Bloodstone")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (actor == null || blocker == null || !isAttachedTo(source, actor)) {
                            return 0;
                        }
                        return isVampire().test(game, blocker)
                                && source.optionalId(BLOODSTONE_PLACER).map(blocker.id()::equals).orElse(false)
                                ? 2
                                : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed((game, action) -> {
                                    if (game == null || action == null) {
                                        return false;
                                    }
                                    UUID targetId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    if (targetId == null || !game.hasView(targetId)) {
                                        return false;
                                    }
                                    UUID targetCtrl = game.getView(targetId)
                                            .optionalId(Attributes.CONTROLLER).orElse(null);
                                    return targetCtrl != null && !targetCtrl.equals(action.actingPlayerId());
                                })
                                .resolveAction((game, action) -> {
                                    View card = action.sourceCard().orElse(null);
                                    if (card == null) {
                                        return;
                                    }
                                    View actor = action.actingMinion();
                                    View target = action.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(actor);
                                    if (!eligibleHost.test(game, target)) {
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                        return;
                                    }
                                    UUID oldCtrlId = card.optionalId(Attributes.CONTROLLER).orElse(null);
                                    UUID newCtrlId = target.controllerId();
                                    card.set(Attributes.CONTROLLER, newCtrlId);
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    if (isVampire().test(game, actor)) {
                                        card.set(BLOODSTONE_PLACER, actor.id());
                                    }
                                    game.checkContest(card);
                                    if (oldCtrlId != null && game.hasView(oldCtrlId)) {
                                        game.view().player(oldCtrlId).reconcile();
                                    }
                                    if (newCtrlId != null && game.hasView(newCtrlId)) {
                                        game.view().player(newCtrlId).reconcile();
                                    }
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion to put Bloodstone on")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> eligibleHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, actor) -> game.views().anyMatch(v -> eligibleHost.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Body Bag} ({@code 100229}): Haven equipment, 0 cost, max 1 haven per minion;
     * equippable by any minion ({@code [LSJ 20030607]}); if the Anarch bearer is ready, they can
     * burn 2 blood before a block attempt ({@code [ANK 20260316]}) to cause a directed action
     * targeting them to fail (reaching resolution so NRA and post-action cards still apply).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder bodyBag(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Body Bag")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .subtype(HAVEN_SUBTYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 0, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), not(hasAttachedHaven())))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Body Bag: Burn 2 Blood to Fail Directed Action")
                        .use()
                        .allowOutOfTurn()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || subject.isAnyContested()
                                    || !hasSect(Sect.ANARCH).test(game, subject)
                                    || !canPayBlood(2).test(game, subject)
                                    || game.view().currentGameAction().isPresent()
                                    || game.view().currentCombat().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || !action.isDirected()) {
                                return false;
                            }
                            ActionState state = action.state();
                            boolean beforeBlockAttempt = state == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                    || state == ActionState.MODIFY_ACTION
                                    || state == ActionState.SELECT_BLOCKERS;
                            if (!beforeBlockAttempt) {
                                return false;
                            }
                            boolean targetsBearer = action.targetMinionId().map(subject.id()::equals).orElse(false)
                                    || action.optionalId(Attributes.TARGET).map(subject.id()::equals).orElse(false);
                            return targetsBearer
                                    && Optional.of(subject.controllerId()).equals(action.impulsePlayerId());
                        })
                        .evaluate((game, av) -> {
                            View subject = av.subject().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (subject == null || action == null || !canPayBlood(2).test(game, subject)) {
                                return;
                            }
                            StandardGameActions.payBlood(subject, 2);
                            action.failFromEffect();
                        }));
    }

    /**
     * Builds {@code Bomb} ({@code 100233}): {@code 5R} non-gun weapon strike inflicting 5
     * environmental damage on the bearer and burning after strike resolution (does not burn on
     * {@code Strike: Combat Ends}); plus a {@code (D)} action to burn an in-play location and burn
     * this Bomb ({@code [RTR 19960221]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder bomb(String id) {
        Objects.requireNonNull(id, "Card id is null");
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.BOTH_RANGES)
                .fixedDamage(5)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() != StrikeKind.DODGE) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(5)
                                .weaponEntityId(source != null ? source.id() : null)
                                .build());
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(striker.id())
                            .sourceKind(DamageSourceKind.CARD)
                            .sourceEntityId(source != null ? source.id() : striker.id())
                            .sourceCardId(id)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(5)
                            .build());
                    if (source != null) {
                        StandardGameActions.burnPermanentToAshHeap(game, source);
                    }
                })
                .build();
        BiPredicate<Game, View> isInPlayLocation = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && v.optionalCard().map(Card::isLocation).orElse(false);

        return EquipmentCardHelpers.baseEquipBuilder(id, "Bomb", 1, false, isMinion(), false, null)
                .notGun()
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.RANGED))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_location")
                        .name("Bomb: Burn Location")
                        .action(ActionDefinition.builder()
                                .baseStealth(0)
                                .directed(true)
                                .burnsLocation()
                                .resolveAction((game, action) -> {
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(v -> isInPlayLocation.test(game, v))
                                            .ifPresent(loc -> StandardGameActions.burnPermanentToAshHeap(game, loc));
                                    action.sourceCard()
                                            .filter(View::isInPlay)
                                            .ifPresent(bombView -> StandardGameActions.burnPermanentToAshHeap(
                                                    game, bombView));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location in play to burn")
                                .entityTypes(EntityType.PERMANENT, EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isInPlayLocation.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(
                                game, provider, subject)
                                && isUnlocked().test(game, subject)
                                && game.views().anyMatch(v -> isInPlayLocation.test(game, v))));
    }

    /**
     * Builds {@code The Book of Going Forth by Night} ({@code 100239}): Unique, 1 pool; vampire
     * bearer gets superior Serpentis {@code [SER]}; if an opposing non-Imbued ally in combat would
     * be burned, instead steal and lock it (gaining 1 life if at 0 life per
     * {@code [TOM 19960226-1]} and {@code [ANK 20220816]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder theBookOfGoingForthByNight(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "The Book of Going Forth by Night", 1, true, isMinion(), false, null)
                .attributeEffect(Disciplines.SERPENTIS, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host));
    }

    /**
     * Builds {@code Bowl of Convergence} ({@code 100243}): Unique, 0 cost; bearer with
     * {@code [aus]} gets {@code +1} intercept; bearer with {@code [AUS]} can burn 1 blood during an
     * action to get an additional {@code +1} intercept (scoped to the current block attempt via
     * attached {@link ActionEffectDefinition} and resetting {@code CONSECUTIVE_PASSES}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder bowlOfConvergence(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String interceptEffectId = id + ":aus_intercept_effect";
        return CardBuilder.create(id)
                .name("Bowl of Convergence")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .unique()
                .attributeEffect(Attributes.INTERCEPT, 1,
                        host -> host != null && hasDiscipline("aus").test(host.game(), host))
                .actionEffectDefinition(ActionEffectDefinition.reaction(interceptEffectId)
                        .delta(Attributes.INTERCEPT, 1, "Bowl of Convergence [AUS]: +1 intercept")
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 0, 0, null)))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":aus_intercept")
                        .name("Bowl of Convergence [AUS]: Burn 1 Blood for +1 Intercept")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> {
                            if (game == null || provider == null || subject == null
                                    || !subject.id().equals(provider.controllerId())
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            UUID bearerId = provider.attachedToId().orElse(null);
                            if (bearerId == null || !game.hasView(bearerId)) {
                                return false;
                            }
                            View bearer = game.getView(bearerId);
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, bearer)
                                    || bearer.isAnyContested()
                                    || !hasSuperiorDiscipline("aus").test(game, bearer)
                                    || !canPayBlood(1).test(game, bearer)) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return action != null
                                    && action.state() == ActionState.BLOCK_ATTEMPT
                                    && Optional.of(subject.id()).equals(action.impulsePlayerId())
                                    && bearerId.equals(action.blockingMinionId().orElse(null))
                                    && action.stealth() > action.intercept()
                                    && !action.optionalBoolean(Attributes.DIN_OF_THE_DAMNED_ACTIVE, false);
                        })
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            UUID bearerId = provider.attachedToId().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (bearerId == null || !game.hasView(bearerId) || action == null) {
                                return;
                            }
                            View bearer = game.getView(bearerId);
                            if (!canPayBlood(1).test(game, bearer)) {
                                return;
                            }
                            StandardGameActions.payBlood(bearer, 1);
                            ActionEffectView.builder(game)
                                    .actionId(action.id())
                                    .actionEffectDefinitionId(interceptEffectId)
                                    .cardId(id)
                                    .effectKind(GameActionType.REACTION)
                                    .subjectId(bearer.id())
                                    .effectPlayerId(provider.controllerId())
                                    .blockAttempt(action.blockAttempt())
                                    .index(action.attachedEffects().size())
                                    .attribute(Attributes.SOURCE_CARD, provider.id().toString())
                                    .build();
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                            action.reconcile();
                        })));
    }

    /**
     * Builds {@code Bundi} ({@code 100267}): Melee weapon, 2 pool; dual hand+melee weapon strike
     * at {@code +1} damage inheriting hand-strike bonuses, damage type, and {@code fromHandStrike}
     * ({@code [LSJ 20071020]}, {@code [LSJ 20080702-1]}); bearer may prevent 1 damage from each
     * melee weapon strike made against them ({@code [LSJ 19971215]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder bundi(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String preventId = id + ":prevent";
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                .allowedRanges(EquipmentCardHelpers.CLOSE_ONLY)
                .bonusDamage(1)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id())
                            + combat.handStrikeDamageBonus(striker.id()) + 1);
                    if (amount <= 0) {
                        return;
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(striker.id()))
                            .sourceKind(DamageSourceKind.MINION)
                            .sourceEntityId(striker.id())
                            .sourceCardId(id)
                            .damageType(combat.handStrikeDamageType(striker.id()))
                            .initialAmount(amount)
                            .fromHandStrike(true)
                            .weaponEntityId(source != null ? source.id() : null)
                            .build());
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(id, "Bundi", 2, false, isMinion(), false, null)
                .weapon(WeaponDefinition.builder(strike).weaponType(WeaponDefinition.WeaponType.MELEE))
                .combatEffect(CombatEffectDefinition.builder(preventId)
                        .duration(CombatEffectDuration.COMBAT)
                        .autoAttachInCombat(true)
                        .preventionSpec(DamagePreventionSpec.builder(preventId)
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.UNLIMITED)
                                .packetMatcher((game, combat, packet) -> {
                                    if (!isOpposingMeleeWeaponStrikePacket(game, combat, packet)) {
                                        return false;
                                    }
                                    View target = game.hasView(packet.targetMinionId())
                                            ? game.getView(packet.targetMinionId()) : null;
                                    int activeBundis = countActiveBundis(game, target);
                                    int usedOnPacket = combat.optionalInteger(
                                            bundiPacketCountKey(packet.packetId()), 0);
                                    return usedOnPacket < activeBundis;
                                })
                                .build())
                        .onPreventedPacket((game, combat, effectView, packet, preventedAmount) -> {
                            if (preventedAmount > 0) {
                                String key = bundiPacketCountKey(packet.packetId());
                                combat.set(key, combat.optionalInteger(key, 0) + 1);
                            }
                        }));
    }

    /**
     * Builds {@code Camera Phone} ({@code 100287}): Electronic equipment, 0 cost; directed bleed
     * action at {@code +1} bleed where no other equipment can increase the bleed amount of this
     * action ({@code [RTR 19960221]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder cameraPhone(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(id, "Camera Phone", 0, false, isMinion(), false, null)
                .electronic()
                .providedGameAction(GameActionDefinitionBuilder.create(CAMERA_PHONE_BLEED_ACTION_ID)
                        .name("Camera Phone: Bleed (+1 Bleed)")
                        .action(ActionDefinition.builder(CAMERA_PHONE_BLEED_ACTION_ID)
                                .bleed()
                                .baseBleed(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(
                                game, provider, subject)
                                && isUnlocked().test(game, subject)));
    }

    /**
     * Builds {@code Canopic Jar} ({@code 100291}): {@code [ser]}, 0 cost; choose a ready minion on
     * equip; bearer gets {@code +1} intercept against the chosen minion; if bearer blocks the
     * chosen minion, bearer may burn this equipment before block resolution to cancel combat and
     * unlock (and at {@code [SER]}, the chosen minion burns 1 blood or life after this equipment is
     * burned).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder canopicJar(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> isReadyMinion = (game, v) -> v != null
                && !v.isAnyContested()
                && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && isMinion().test(game, v);

        return CardBuilder.create(id)
                .name("Canopic Jar")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .disciplines("ser")
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (actor == null || !isAttachedUsableEquipment(source, blocker)) {
                            return 0;
                        }
                        return source.optionalId(CANOPIC_JAR_TARGET).map(actor.id()::equals).orElse(false)
                                ? 1
                                : 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf")
                        .name("Canopic Jar [ser]")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveAttachCard(
                                            game, action, 0, 0, 0, Attributes.EFFECT_LEVEL_INFERIOR);
                                    stampTargetAttribute(action, CANOPIC_JAR_TARGET);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReadyMinion.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, actor) -> game.views().anyMatch(v -> isReadyMinion.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup")
                        .name("Canopic Jar [SER]")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.resolveAttachCard(
                                            game, action, 0, 0, 0, Attributes.EFFECT_LEVEL_SUPERIOR);
                                    stampTargetAttribute(action, CANOPIC_JAR_TARGET);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReadyMinion.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, actor) -> game.views().anyMatch(v -> isReadyMinion.test(game, v))))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_combat")
                        .name("Canopic Jar: Burn to Cancel Combat and Unlock")
                        .reaction(ActionEffectDefinition.reaction(id + ":cancel_combat")
                                .onlyWhenBlocked()
                                .skipsBlockerLock((game, action, eff) -> true))
                        .usableByLockedMinion()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || subject.isAnyContested()
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return action != null
                                    && action.state() == ActionState.ACTION_BLOCKED
                                    && action.blockingMinionId().map(subject.id()::equals).orElse(false)
                                    && provider.optionalId(CANOPIC_JAR_TARGET)
                                    .map(action.actingMinionId()::equals).orElse(false)
                                    && Optional.of(subject.controllerId()).equals(action.impulsePlayerId());
                        })
                        .evaluate((game, av) -> {
                            View provider = av.provider().orElse(null);
                            View subject = av.subject().orElse(null);
                            ActionView action = game.view().currentAction().orElse(null);
                            if (provider == null || subject == null || action == null) {
                                return;
                            }
                            boolean superior = Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                    provider.optionalString(Attributes.EFFECT_LEVEL).orElse(null));
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                            action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true);
                            subject.set(Attributes.LOCKED, false);
                            if (superior) {
                                View actor = action.actingMinion();
                                if (actor != null && actor.isInPlay()) {
                                    LibraryCardSupport.burnBloodOrLife(game, actor, 1);
                                }
                            }
                        }));
    }

    /**
     * Builds {@code Catacombs} ({@code 100306}): Unique Equipment-Location
     * ({@code [LSJ 20080114]}, {@code [RTR 19960112]}), 1 blood; equippable by any minion; when
     * attempting to rescue a vampire from torpor, the vampire with this location gets {@code +1}
     * stealth and burns 1 less blood if successful (discount applies regardless of payer per
     * {@code [PIB 20110918]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder catacombs(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Catacombs", 0, 1, true, true, false, null, isMinion(), null)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        return action.actionKind() == ActionKind.RESCUE
                                && isAttachedTo(source, actingMinion)
                                && isVampire().test(game, actingMinion)
                                ? 1
                                : 0;
                    }
                })
                .rescueCostModifier((game, source, actor, target) ->
                        actor != null && isAttachedTo(source, actor) && isVampire().test(game, actor)
                                ? -1
                                : 0);
    }

    /**
     * Builds {@code Chalice of Kinship} ({@code 100319}): Unique equipment, 1 pool; requires a
     * ready Priscus, Cardinal, or Regent controlled by the Methuselah; the Priscus, Cardinal, or
     * Regent bearer may give each other ready Sabbat vampire you control 1 blood as a {@code +1}
     * stealth action requiring a title ({@code [LSJ 20080604]}, {@code [RTR 19960221]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder chaliceOfKinship(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> titledReq = vampireWithTitle(Title.CARDINAL, Title.PRISCUS, Title.REGENT);
        BiPredicate<Game, View> controlsReadyTitled = controlsReadyVampireWithTitle(
                Title.PRISCUS, Title.CARDINAL, Title.REGENT);

        return CardBuilder.create(id)
                .name("Chalice of Kinship")
                .type(EquipmentCardHelpers.EQUIPMENT_TYPE)
                .unique()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveAttachCard(
                                        game, action, 0, 1, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(readyWithPool(1), controlsReadyTitled))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood")
                        .name("Chalice of Kinship: +1 Blood to Other Ready Sabbat")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .requiresTitled(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    UUID ctrlId = actor.controllerId();
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.READY)
                                            .filter(v -> !v.id().equals(actor.id()))
                                            .filter(v -> ctrlId.equals(
                                                    v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(game, v)
                                                    && hasSect(Sect.SABBAT).test(game, v))
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, 1));
                                }))
                        .assignable(titledReq)
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(
                                game, provider, subject)
                                && isUnlocked().test(game, subject)));
    }

    /**
     * Builds {@code Changeling Skin Mask} ({@code 100325}): Unique equipment, 1 pool; vampire
     * bearer has superior Obfuscate {@code [OBF]} (not optional per {@code [RTR 19980707]});
     * blocking vampire bearer may burn it for {@code +2} intercept on the current action.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder changelingSkinMask(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Changeling Skin Mask", 1, true, isMinion(), false, null)
                .attributeEffect(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR,
                        host -> host != null && isVampire().test(host.game(), host))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Changeling Skin Mask: Burn for +2 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.INTERCEPT, 2, "Changeling Skin Mask: +2 intercept")))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(
                                game, provider, subject)
                                && !subject.isAnyContested()
                                && game.view().currentAction()
                                .filter(a -> a.blockingMinionId().map(subject.id()::equals).orElse(false))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Cloak of the Abalone} ({@code 100361}): Unique equipment, 0 cost; Toreador and
     * Toreador antitribu cannot block the bearer.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder cloakOfTheAbalone(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Cloak of the Abalone", 0, true, isMinion(), false, null)
                .actionModifier(cloakOfTheAbaloneModifier());
    }

    /**
     * Builds {@code Codex of the Damned} ({@code 100373}): Unique equipment, 0 cost; while the
     * bearer has Blood Sorcery {@code [tha]}, they are considered to have superior Blood Sorcery
     * {@code [THA]}; each time the bearer with Blood Sorcery commits diablerie, each other ready
     * vampire you control gains 1 blood, and each one younger than the victim may receive a
     * {@code Master: Discipline} card from your ash heap, hand, or library (shuffle afterward).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder codexOfTheDamned(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String fetchPromptId = id + ":fetch_discipline";

        GameActionDefinition fetchPrompt = GameActionDefinitionBuilder.create(fetchPromptId)
                .name("Codex of the Damned: Fetch Master: Discipline Card")
                .use()
                .allowOutOfTurn()
                .assignable(isVampire())
                .usable((game, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .description("Choose a Master: Discipline card from your ash heap, hand, or library (optional)")
                        .entityTypes(EntityType.CARD)
                        .regions(Region.ASH_HEAP, Region.HAND, Region.LIBRARY)
                        .selections(0, 1)
                        .candidates(av -> {
                            View recipient = av.subject().orElse(null);
                            if (recipient == null || !(av.controller() instanceof PlayerView player)) {
                                return List.of();
                            }
                            return eligibleMasterDisciplineCardIds(av.game(), player, recipient);
                        })
                        .build())
                .evaluate((game, av) -> {
                    View recipient = av.subject().orElse(null);
                    PlayerView player = av.controller() instanceof PlayerView pv ? pv : null;
                    boolean searchedLib = av.optionalBoolean(CODEX_DAMNED_SEARCHED_LIBRARY, false)
                            || (player != null && player.library().stream()
                            .anyMatch(c -> isEligibleMasterDisciplineFor(game, c, recipient)));

                    av.optionalId(Attributes.TARGET_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(c -> recipient != null && isEligibleMasterDisciplineFor(game, c, recipient))
                            .ifPresent(discCard -> {
                                discCard.moveTo(Region.IN_PLAY);
                                recipient.attachView(discCard);
                                game.checkContest(discCard);
                                if (player != null) {
                                    player.reconcile();
                                }
                                game.reconcile();
                            });

                    List<UUID> remaining = LibraryCardSupport.parseUuidCsv(
                            av.optionalString(CODEX_DAMNED_RECIPIENTS).orElse(""));
                    if (player != null && !remaining.isEmpty()) {
                        openNextCodexFetchPrompt(game, fetchPromptId, player, remaining, searchedLib);
                    } else if (searchedLib && player != null) {
                        player.shuffle(player.library());
                        player.reconcile();
                    }
                })
                .build();

        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Codex of the Damned", 0, true, isMinion(), false, null)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Disciplines.THAUMATURGY;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        if (host == null || current == null || !isVampire().test(host.game(), host)) {
                            return current;
                        }
                        if (DisciplineLevel.INFERIOR.name().equals(current.value())) {
                            return current.alter(DisciplineLevel.SUPERIOR.name(),
                                    "Codex of the Damned: superior [THA]");
                        }
                        return current;
                    }
                })
                .providedGameAction(fetchPrompt)
                .trigger(TriggerDefinitionBuilder.create(id + ":diablerie")
                        .name("Codex of the Damned: Blood and Discipline Fetch on Diablerie")
                        .onDiablerieCompleted()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(codex -> codex.isInPlay()
                                        && !codex.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, codex))
                                .ifPresent(codex -> {
                                    UUID diableristId = context.diableristId().orElse(context.subjectId());
                                    if (diableristId == null || !game.hasView(diableristId)) {
                                        return;
                                    }
                                    View diablerist = game.getView(diableristId);
                                    if (!isAttachedUsableEquipment(codex, diablerist)
                                            || !hasActualDiscipline("tha").test(game, diablerist)) {
                                        return;
                                    }
                                    UUID ctrlId = diablerist.controllerId();
                                    PlayerView ctrl = game.view().player(ctrlId);
                                    int victimCap = context.victimCapacity();
                                    List<View> otherReadyVampires = game.views()
                                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.READY)
                                            .filter(v -> !v.id().equals(diablerist.id()))
                                            .filter(v -> ctrlId.equals(
                                                    v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> isVampire().test(game, v))
                                            .toList();
                                    List<UUID> youngerIds = new ArrayList<>();
                                    for (View other : otherReadyVampires) {
                                        StandardGameActions.gainBloodCapped(other, 1);
                                        if (LibraryCardSupport.capacityOf(other) < victimCap) {
                                            youngerIds.add(other.id());
                                        }
                                    }
                                    if (ctrl != null && !youngerIds.isEmpty()) {
                                        openNextCodexFetchPrompt(game, fetchPromptId, ctrl, youngerIds, false);
                                    }
                                })));
    }

    /**
     * Builds {@code Codex of the Edenic Groundskeepers} ({@code 100374}): Unique, 1 pool; bearer
     * gets {@code -2} stealth during bleed actions; bearer may bleed as a {@code (D)} action that
     * costs 1 blood (declared via {@code variableBloodCost} through {@code PAY_COST}); gets
     * {@code +3} bleed if target Methuselah controls no ready unlocked minions
     * ({@code [RTR 19960221]}).
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder codexOfTheEdenicGroundskeepers(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Codex of the Edenic Groundskeepers", 1, true, isMinion(), false, null)
                .actionModifier(codexBleedAndStealthModifier())
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Codex of the Edenic Groundskeepers: Bleed (1 Blood)")
                        .action(ActionDefinition.builder(id + ":bleed")
                                .bleed()
                                .directed(true)
                                .variableBloodCost((game, action) -> 1)
                                .resolveAction((game, action) ->
                                        StandardGameActions.bleedActionDefinition().resolve(game, action))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> LibraryCardSupport.isAttachedReadyBearer(
                                game, provider, subject)
                                && isUnlocked().test(game, subject)
                                && canPayBlood(1).test(game, subject)));
    }

    /**
     * Builds {@code Concoction of Vitality} ({@code 100394}): Unique equipment, 1 pool; when the
     * vampire bearer announces an action (including a Discipline action per {@code [LSJ 20100402]}),
     * they may burn this card to prevent vampires from blocking that action while forbidding the
     * acting vampire from playing cards requiring Disciplines until the action completes.
     *
     * @param id KRCG card identifier, must not be null
     * @return configured {@link CardBuilder}
     */
    static CardBuilder concoctionOfVitality(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String allDisciplinesCsv = String.join(",", Disciplines.ALL);
        return EquipmentCardHelpers.baseEquipBuilder(
                        id, "Concoction of Vitality", 1, true, isMinion(), false, null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unblockable")
                        .name("Concoction of Vitality: Burn to Prevent Vampires Blocking")
                        .modifier(ActionEffectDefinition.modifier(id + ":burn_unblockable")
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, effectView, candidateBlocker) ->
                                        isVampire().test(game, candidateBlocker))
                                .onAttach((game, action, effectView) -> {
                                    action.set(CONCOCTION_FORBID_DISCIPLINES, true);
                                    action.set(Attributes.FORBIDDEN_ACTION_DISCIPLINES, allDisciplinesCsv);
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> {
                            if (!LibraryCardSupport.isAttachedReadyBearer(game, provider, subject)
                                    || subject.isAnyContested()
                                    || game.view().currentGameAction().isPresent()) {
                                return false;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            return action != null
                                    && action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                                    && subject.id().equals(action.actingMinionId())
                                    && Optional.of(subject.controllerId()).equals(action.impulsePlayerId());
                        })
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    // =========================================================================
    // Public Static Hooks for LibraryActionModifiers & Engine Integration
    // =========================================================================

    /**
     * Returns the {@link ActionModifier} for {@code Cloak of the Abalone} ({@code 100361}),
     * forbidding Toreador and Toreador antitribu from blocking the bearer.
     *
     * @return reusable {@link ActionModifier}
     */
    public static ActionModifier cloakOfTheAbaloneModifier() {
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return actor != null
                        && isAttachedUsableEquipment(source, actor)
                        && hasAnyClan(Clan.TOREADOR, Clan.TOREADOR_ANTITRIBU).test(game, candidateBlocker);
            }
        };
    }

    /**
     * Returns the remediated {@link ActionModifier} for {@code Codex of the Edenic Groundskeepers}
     * ({@code 100374}): {@code -2} stealth during bleed actions, and {@code +3} bleed on
     * {@code 100374:bleed} when target Methuselah controls no ready uncontested unlocked minions.
     *
     * @return reusable {@link ActionModifier}
     */
    public static ActionModifier codexBleedAndStealthModifier() {
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return action.actionKind() == ActionKind.BLEED
                        && isAttachedUsableEquipment(source, actingMinion)
                        ? -2
                        : 0;
            }

            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (!"100374:bleed".equals(action.definition().id())
                        || !isAttachedUsableEquipment(source, actingMinion)
                        || targetPlayer == null) {
                    return 0;
                }
                boolean noReadyUnlockedMinion = game.views().noneMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && targetPlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && !v.optionalBoolean(Attributes.LOCKED, false)
                                && isMinion().test(game, v));
                return noReadyUnlockedMinion ? 3 : 0;
            }
        };
    }

    /**
     * Opens the optional post-combat {@code Ambulance} ({@code 100045}) lock-to-continue prompt
     * when combat between the acting minion and the blocking minion concludes while an unlocked
     * Ambulance is attached to the ready acting minion and the blocked action card can still
     * continue ({@code [LSJ 20070808-1]}).
     *
     * @param game              current game instance
     * @param actingMinionId    combatant acting minion UUID
     * @param defendingMinionId combatant defending minion UUID
     * @param action            parent blocked action view, may be null
     * @return {@code true} if the follow-up prompt was opened and combat-end should pause
     */
    public static boolean openAmbulanceContinuePromptIfApplicable(
            Game game,
            UUID actingMinionId,
            UUID defendingMinionId,
            ActionView action) {
        if (game == null || action == null
                || action.outcome().orElse(null) != ActionOutcome.BLOCKED
                || action.optionalBoolean(AMBULANCE_CONTINUE_DECLINED, false)
                || CombatContinuationActions.hasQueuedCombat(game)
                || game.view().optionalBoolean("queuedCombatAfterAction", false)
                || !canContinueActionCard(game, action)) {
            return false;
        }
        View actor = action.actingMinion();
        if (actor == null) {
            return false;
        }
        UUID blockerId = action.blockingMinionId().orElse(null);
        boolean actorInCombat = actor.id().equals(actingMinionId) || actor.id().equals(defendingMinionId);
        boolean blockerInCombat = blockerId != null
                && (blockerId.equals(actingMinionId) || blockerId.equals(defendingMinionId));
        if (!actorInCombat || !blockerInCombat) {
            return false;
        }
        View ambulance = actor.attachedViews().stream()
                .filter(att -> CARD_AMBULANCE.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(att -> !att.optionalBoolean(Attributes.LOCKED, false))
                .filter(att -> LibraryCardSupport.isAttachedReadyBearer(game, att, actor))
                .findFirst()
                .orElse(null);
        if (ambulance == null) {
            return false;
        }
        StandardGameActions.openFollowUpPrompt(
                game,
                CARD_AMBULANCE + ":continue_action",
                action.actingPlayerId(),
                action.actingPlayerId(),
                action.id(),
                Map.of(Attributes.TARGET_CARD, ambulance.id().toString()));
        return true;
    }

    /**
     * Burns the {@code Ambulance} ({@code 100045}) that continued {@code action} as if unblocked
     * when that action is blocked again, firing before any other card or effect can be used.
     *
     * @param game   current game instance
     * @param action blocked action view
     */
    public static void burnContinuedAmbulanceOnReblock(Game game, ActionView action) {
        if (game == null || action == null) {
            return;
        }
        UUID ambulanceId = action.optionalId(AMBULANCE_CONTINUED_BY).orElse(null);
        if (ambulanceId == null) {
            return;
        }
        action.set(AMBULANCE_CONTINUED_BY, (UUID) null);
        if (game.hasView(ambulanceId)) {
            View ambulance = game.getView(ambulanceId);
            if (ambulance.isInPlay()) {
                StandardGameActions.burnPermanentToAshHeap(game, ambulance);
            }
        }
    }

    /**
     * Applies {@code Banshee Ironwail}'s ({@code 100133}) mandatory pre-block-resolution burn of
     * 1 blood or life from the acting minion when the bearer successfully blocks an action
     * ({@code [ANK 20210627]}, idempotent per block).
     *
     * @param game    current game instance
     * @param action  blocked action view
     * @param blocker blocking minion view
     */
    public static void applyBansheeIronwailPreBlockBurn(Game game, ActionView action, View blocker) {
        if (game == null || action == null || blocker == null
                || action.optionalBoolean(BANSHEE_IRONWAIL_BURNED, false)
                || blocker.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
            return;
        }
        boolean hasBanshee = blocker.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && CARD_BANSHEE_IRONWAIL.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!hasBanshee) {
            return;
        }
        action.set(BANSHEE_IRONWAIL_BURNED, true);
        View actor = action.actingMinion();
        if (actor != null && actor.isInPlay()) {
            LibraryCardSupport.burnBloodOrLife(game, actor, 1);
        }
    }

    /**
     * Returns {@code true} if the blocking minion of {@code action} has a usable
     * {@code Canopic Jar} ({@code 100291}) targeting the acting minion so the engine opens
     * {@link ActionState#ACTION_BLOCKED} before block resolution.
     *
     * @param game   current game instance
     * @param action blocked action view
     * @return {@code true} when a Canopic Jar burn-to-cancel option is usable
     */
    public static boolean hasCanopicJarBlockedOption(Game game, ActionView action) {
        if (game == null || action == null) {
            return false;
        }
        View blocker = action.blockingMinion().orElse(null);
        if (blocker == null || blocker.isAnyContested()) {
            return false;
        }
        UUID actorId = action.actingMinionId();
        return blocker.attachedViews().stream()
                .anyMatch(att -> CARD_CANOPIC_JAR.equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                        && LibraryCardSupport.isAttachedReadyBearer(game, att, blocker)
                        && att.optionalId(CANOPIC_JAR_TARGET).map(actorId::equals).orElse(false));
    }

    /**
     * Replacement hook for {@code The Book of Going Forth by Night} ({@code 100239}): when an
     * opposing non-Imbued ally in active combat would be burned, steals control of the ally to the
     * vampire bearer's controller, locks it, keeps it in the ready region, and restores it to 1
     * life if at 0 life ({@code [TOM 19960226-1]}, {@code [ANK 20220816]}).
     *
     * @param game       current game instance
     * @param burnedAlly minion view about to be burned
     * @return {@code true} if the burn was replaced and the ally was stolen instead
     */
    public static boolean tryStealBurnedOpposingAllyInCombat(Game game, View burnedAlly) {
        if (game == null || burnedAlly == null || !burnedAlly.isInPlay()) {
            return false;
        }
        if (!CardRequirements.isAlly().test(game, burnedAlly) || isImbued().test(game, burnedAlly)) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(burnedAlly.id())) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(burnedAlly.id());
        if (oppId == null || !game.hasView(oppId)) {
            return false;
        }
        View bearer = game.getView(oppId);
        if (!bearer.isInPlay() || bearer.isAnyContested()
                || !isVampire().test(game, bearer)
                || combat.isEquipmentForbidden(bearer.id())) {
            return false;
        }
        boolean hasBook = bearer.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && CARD_BOOK_OF_GOING_FORTH.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!hasBook) {
            return false;
        }
        UUID oldCtrlId = burnedAlly.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID newCtrlId = bearer.controllerId();
        burnedAlly.set(Attributes.CONTROLLER, newCtrlId);
        burnedAlly.set(Attributes.LOCKED, true);
        if (burnedAlly.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
            burnedAlly.moveTo(Region.READY);
        }
        if (burnedAlly.optionalInteger(Attributes.LIFE, 0) <= 0) {
            burnedAlly.set(Attributes.LIFE, 1);
        }
        game.checkContest(burnedAlly);
        if (oldCtrlId != null && game.hasView(oldCtrlId)) {
            game.view().player(oldCtrlId).reconcile();
        }
        if (newCtrlId != null && game.hasView(newCtrlId)) {
            game.view().player(newCtrlId).reconcile();
        }
        game.reconcile();
        return true;
    }

    /**
     * Tests whether {@code subject} can satisfy a basic Temporis {@code [tem]} requirement via an
     * attached {@code Amulet of Temporal Perception} ({@code 100048}), either pre-paid this turn
     * or ready to burn 1 blood on play (never granting superior {@code [TEM]} per
     * {@code [ANK 20180111]}).
     *
     * @param game          current game instance, may be null
     * @param subject       candidate vampire view, may be null
     * @param disciplineKey full discipline key from {@link Disciplines}
     * @return {@code true} when Amulet of Temporal Perception satisfies basic Temporis
     */
    public static boolean canPlayBasicTemporisViaAmulet(Game game, View subject, String disciplineKey) {
        if (game == null || subject == null || !Disciplines.TEMPORIS.equals(disciplineKey)
                || !subject.isInPlay() || subject.isAnyContested()
                || !isVampire().test(game, subject)
                || subject.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
            return false;
        }
        if (hasPrepaidAmuletThisTurn(game, subject)) {
            return true;
        }
        if (subject.optionalInteger(Attributes.BLOOD, 0) < 1) {
            return false;
        }
        return findUnusedAmulet(game, subject).isPresent();
    }

    /**
     * Consumes an active {@code Amulet of Temporal Perception} ({@code 100048}) usage when
     * {@code actionView}'s subject plays a card requiring Temporis {@code [tem]} without actually
     * possessing Temporis, burning 1 blood unless already pre-paid via {@code 100048:use_temporis}.
     *
     * @param game       current game instance
     * @param actionView played game action view
     */
    public static void consumeAmuletTemporisOnCardPlay(Game game, GameActionView actionView) {
        if (game == null || actionView == null) {
            return;
        }
        View subject = actionView.subject().orElse(null);
        View provider = actionView.provider().orElse(null);
        if (subject == null || provider == null || !subject.isInPlay()
                || !isVampire().test(game, subject)) {
            return;
        }
        Card playedCard = provider.optionalCard().orElse(null);
        if (playedCard == null || playedCard.isCrypt() || playedCard.get(Disciplines.TEMPORIS) == null) {
            return;
        }
        boolean lacksActualTem = CardRequirements.effectiveDisciplineLevel(subject, Disciplines.TEMPORIS)
                == DisciplineLevel.NONE;
        if (!lacksActualTem) {
            return;
        }
        if (hasPrepaidAmuletThisTurn(game, subject)) {
            subject.set(AMULET_TEMPORAL_PREPAID, (String) null);
            return;
        }
        findUnusedAmulet(game, subject).ifPresent(amulet -> {
            if (subject.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(subject, 1);
                amulet.markUsedThisTurn(AMULET_TEMPORAL_USAGE_KEY);
            }
        });
    }

    /**
     * Returns {@code true} if {@code candidate} is a {@code Bundi} ({@code 100267}) dual hand and
     * melee weapon strike, which satisfies hand-strike-only restrictions such as
     * {@code Immortal Grapple} ({@code [LSJ 20080702-1]}).
     *
     * @param game      current game instance
     * @param candidate strike candidate being validated
     * @return {@code true} when {@code candidate} is a Bundi strike
     */
    public static boolean isDualHandAndMeleeWeaponStrike(Game game, StrikeCandidate candidate) {
        if (candidate == null) {
            return false;
        }
        if ((CARD_BUNDI + ":strike").equals(candidate.strikeDefinitionId())) {
            return true;
        }
        return game != null
                && candidate.weaponCardId() != null
                && game.hasView(candidate.weaponCardId())
                && CARD_BUNDI.equals(game.getView(candidate.weaponCardId())
                .optionalString(Attributes.CARD_ID).orElse(null));
    }

    /**
     * Returns {@code true} if {@code action} is the directed bleed action provided by
     * {@code Camera Phone} ({@code 100287}).
     *
     * @param action active action view, may be null
     * @return {@code true} when {@code action} is {@code 100287:bleed}
     */
    public static boolean isCameraPhoneBleedAction(ActionView action) {
        return action != null && CAMERA_PHONE_BLEED_ACTION_ID.equals(action.definition().id());
    }

    /**
     * Computes positive bleed bonuses contributed by in-play equipment other than
     * {@code Camera Phone} ({@code 100287}) so {@link ActionView#bleedAmount()} can exclude them
     * live during a Camera Phone bleed action (covering attached {@link AttributeEffect}s,
     * {@link ActionModifier}s, and equipment-provided attached {@link ActionEffectView}s).
     *
     * @param game   current game instance
     * @param action active action view
     * @param actor  acting minion view
     * @return non-negative bleed amount contributed by other in-play equipment to exclude
     */
    public static int excludedOtherEquipmentBleedBonus(Game game, ActionView action, View actor) {
        if (game == null || action == null || actor == null || !isCameraPhoneBleedAction(action)) {
            return 0;
        }
        int excluded = 0;
        for (View att : actor.attachedViews()) {
            if (!LibraryCardSupport.isInPlayEquipment(att)
                    || att.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, att)
                    || CARD_CAMERA_PHONE.equals(att.optionalString(Attributes.CARD_ID).orElse(null))) {
                continue;
            }
            Card card = att.optionalCard().orElse(null);
            if (card == null) {
                continue;
            }
            for (AttributeEffect eff : card.attributeEffects()) {
                if (Attributes.BLEED_AMOUNT.equals(eff.attribute()) && eff.test(actor)) {
                    Value<String> altered = eff.alter(att, actor, Value.of("0", "probe"));
                    if (altered != null && altered.value() != null) {
                        try {
                            int delta = Integer.parseInt(altered.value().trim());
                            if (delta > 0) {
                                excluded += delta;
                            }
                        } catch (NumberFormatException ignored) {
                            // Ignore non-numeric attribute values
                        }
                    }
                }
            }
        }
        PlayerView target = action.targetPlayer()
                .or(() -> action.effectiveTargetPlayerId()
                        .filter(game::hasView)
                        .map(pid -> game.getView(pid, PlayerView.class)))
                .orElse(null);
        for (View source : game.views().toList()) {
            if (!LibraryCardSupport.isInPlayEquipment(source)
                    || source.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, source)
                    || CARD_CAMERA_PHONE.equals(source.optionalString(Attributes.CARD_ID).orElse(null))) {
                continue;
            }
            Card card = source.optionalCard().orElse(null);
            if (card == null) {
                continue;
            }
            for (ActionModifier mod : card.actionModifiers()) {
                int delta = mod.bleedDelta(game, action, source, actor, target);
                if (delta > 0) {
                    excluded += delta;
                }
            }
        }
        for (ActionEffectView eff : action.attachedEffects()) {
            boolean fromOtherEquip = eff.optionalId(Attributes.SOURCE_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(src -> !CARD_CAMERA_PHONE.equals(src.optionalString(Attributes.CARD_ID).orElse(null)))
                    .map(src -> src.optionalCard()
                            .map(c -> EquipmentCardHelpers.EQUIPMENT_TYPE.equalsIgnoreCase(c.get(Card.TYPE))
                                    && !c.isLocation())
                            .orElse(false))
                    .orElse(false);
            if (!fromOtherEquip) {
                continue;
            }
            for (AttributeEffect ae : eff.definition().attributeEffects()) {
                if (Attributes.BLEED_AMOUNT.equals(ae.attribute())) {
                    Value<String> altered = ae.alter(eff, action, Value.of("0", "probe"));
                    if (altered != null && altered.value() != null) {
                        try {
                            int delta = Integer.parseInt(altered.value().trim());
                            if (delta > 0) {
                                excluded += delta;
                            }
                        } catch (NumberFormatException ignored) {
                            // Ignore non-numeric attribute values
                        }
                    }
                }
            }
        }
        return excluded;
    }

    /**
     * Returns {@code true} if {@code subject} is the acting vampire of an ongoing action on which
     * {@code Concoction of Vitality} ({@code 100394}) was burned, forbidding {@code subject} from
     * playing cards requiring Disciplines (including during combat) until the action completes.
     *
     * @param game    current game instance, may be null
     * @param subject candidate vampire view, may be null
     * @return {@code true} when Discipline card plays are forbidden for {@code subject}
     */
    public static boolean isConcoctionDisciplineForbidden(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentAction()
                .filter(a -> a.optionalBoolean(CONCOCTION_FORBID_DISCIPLINES, false))
                .filter(a -> subject.id().equals(a.actingMinionId()))
                .isPresent();
    }

    // =========================================================================
    // Private Helpers
    // =========================================================================

    private static boolean isAttachedTo(View source, View host) {
        return source != null && host != null
                && source.attachedToId().map(host.id()::equals).orElse(false);
    }

    private static boolean isAttachedUsableEquipment(View source, View host) {
        return isAttachedTo(source, host)
                && !host.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value();
    }

    private static BiPredicate<Game, View> hasAttachedHaven() {
        return (game, subject) -> subject != null && subject.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && att.optionalCard().map(c -> c.hasSubtype(HAVEN_SUBTYPE)).orElse(false));
    }

    private static BiPredicate<Game, View> controlsReadyVampireWithTitle(Title... titles) {
        BiPredicate<Game, View> titled = vampireWithTitle(titles);
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            UUID ctrlId = subject.controllerId();
            return game.views().anyMatch(v ->
                    v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isAnyContested()
                            && ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && titled.test(game, v));
        };
    }

    private static boolean isInPlayOrTorporVampire(Game game, View v) {
        if (game == null || v == null || v.isAnyContested()) {
            return false;
        }
        Region region = v.optionalEnum(Attributes.REGION, Region.class, null);
        return (region == Region.READY || region == Region.TORPOR) && isVampire().test(game, v);
    }

    private static void stampTargetAttribute(ActionView action, String attributeKey) {
        UUID targetId = action.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (targetId == null) {
            return;
        }
        action.sourceCard()
                .filter(View::isInPlay)
                .ifPresent(card -> card.set(attributeKey, targetId));
    }

    private static boolean canContinueActionCard(Game game, ActionView action) {
        Optional<UUID> srcCardId = action.sourceCardId();
        if (srcCardId.isPresent() && game.hasView(srcCardId.get())) {
            View srcCard = game.getView(srcCardId.get());
            if (srcCard instanceof CardView cv) {
                Region reg = cv.region();
                boolean isActionCard = cv.optionalCard()
                        .map(c -> c.get(Card.TYPE))
                        .map(t -> t != null && t.contains("Action"))
                        .orElse(false);
                if (isActionCard
                        && reg != Region.ASH_HEAP
                        && reg != Region.AS_IS_PLAYED
                        && reg != Region.IN_PLAY) {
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
        if (action.definition().requiredSect().map(Sect.ANARCH::equals).orElse(false)) {
            return true;
        }
        Optional<View> sourceCard = action.sourceCard();
        if (sourceCard.isPresent()) {
            if (StandardGameActions.requiresAnarch(sourceCard.get())) {
                return true;
            }
            Card card = sourceCard.get().optionalCard().orElse(null);
            if (card != null && Sect.ANARCH.name().equalsIgnoreCase(card.get(Card.SECT))) {
                return true;
            }
        }
        return false;
    }

    private static boolean actionRequiresAnyDiscipline(Game game, ActionView action, Set<String> codes) {
        if (game == null || action == null || codes.isEmpty()) {
            return false;
        }
        List<String> active = action.effectDisciplines();
        if (active.isEmpty()) {
            GameActionDefinition def = game.gameActionDefinitions()
                    .findById(action.definition().id()).orElse(null);
            if (def != null) {
                active = def.requiredDisciplines();
            }
        }
        if (!active.isEmpty()) {
            for (String d : active) {
                if (d != null && codes.contains(d.trim().toLowerCase(Locale.ROOT))) {
                    return true;
                }
            }
            return false;
        }
        Card sourceCard = action.sourceCard().flatMap(View::optionalCard).orElse(null);
        if (sourceCard == null) {
            return false;
        }
        for (String code : codes) {
            String full = DisciplineHelper.toDiscipline(code);
            if (full != null && sourceCard.get(full) != null) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAnotherBeretta(Game game, View striker, View thisBeretta) {
        return striker.attachedViews().stream()
                .anyMatch(att -> !att.id().equals(thisBeretta.id())
                        && att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && CARD_BERETTA_9MM.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static boolean isOpposingMeleeWeaponStrikePacket(Game game, CombatView combat, DamagePacket packet) {
        if (packet == null || packet.sourceKind() != DamageSourceKind.MINION
                || !Objects.equals(packet.sourceEntityId(), combat.opposingMinionId(packet.targetMinionId()))) {
            return false;
        }
        if (packet.weaponEntityId() != null && game.hasView(packet.weaponEntityId())) {
            return game.getView(packet.weaponEntityId()).optionalCard()
                    .flatMap(Card::weaponDefinition)
                    .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                    .orElse(false);
        }
        return packet.optionalSourceCardId()
                .flatMap(cid -> findCardSafe(game, cid))
                .flatMap(Card::weaponDefinition)
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                .orElse(false);
    }

    private static Optional<Card> findCardSafe(Game game, String cardId) {
        try {
            return Optional.ofNullable(game.cards().byId(cardId));
        } catch (NoSuchElementException ignored) {
            return Optional.empty();
        }
    }

    private static int countActiveBundis(Game game, View target) {
        if (target == null) {
            return 0;
        }
        return (int) target.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && CARD_BUNDI.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static String bundiPacketCountKey(int packetId) {
        return "bundiPreventCount:" + packetId;
    }

    private static boolean hasPrepaidAmuletThisTurn(Game game, View subject) {
        return game != null && subject != null && subject.optionalBoolean(AMULET_TEMPORAL_PREPAID, false);
    }

    private static Optional<View> findUnusedAmulet(Game game, View subject) {
        return subject.attachedViews().stream()
                .filter(att -> CARD_AMULET_TEMPORAL.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(att -> LibraryCardSupport.isAttachedReadyBearer(game, att, subject))
                .filter(att -> !att.isUsedThisTurn(AMULET_TEMPORAL_USAGE_KEY))
                .findFirst();
    }

    private static boolean isEligibleMasterDisciplineFor(Game game, View cardView, View recipient) {
        if (cardView == null || recipient == null) {
            return false;
        }
        Card card = cardView.optionalCard().orElse(null);
        if (card == null || (!card.isDisciplineMaster() && !StandardGameActions.isDisciplineCard(cardView))) {
            return false;
        }
        String granted = card.get(Card.DISCIPLINE_GRANTED);
        return granted == null || granted.isBlank()
                || CardRequirements.canReceiveDisciplineMaster(granted).test(game, recipient);
    }

    private static List<UUID> eligibleMasterDisciplineCardIds(Game game, PlayerView player, View recipient) {
        List<UUID> ids = new ArrayList<>();
        player.ashHeap().stream()
                .filter(c -> isEligibleMasterDisciplineFor(game, c, recipient))
                .map(View::id).forEach(ids::add);
        player.hand().stream()
                .filter(c -> isEligibleMasterDisciplineFor(game, c, recipient))
                .map(View::id).forEach(ids::add);
        player.library().stream()
                .filter(c -> isEligibleMasterDisciplineFor(game, c, recipient))
                .map(View::id).forEach(ids::add);
        return ids;
    }

    private static void openNextCodexFetchPrompt(
            Game game,
            String promptId,
            PlayerView player,
            List<UUID> queue,
            boolean searchedLib) {
        for (int i = 0; i < queue.size(); i++) {
            UUID nextId = queue.get(i);
            if (!game.hasView(nextId)) {
                continue;
            }
            View recipient = game.getView(nextId);
            if (!isReady().test(game, recipient) || recipient.isAnyContested()) {
                continue;
            }
            if (eligibleMasterDisciplineCardIds(game, player, recipient).isEmpty()) {
                continue;
            }
            String restCsv = queue.subList(i + 1, queue.size()).stream()
                    .map(UUID::toString)
                    .collect(Collectors.joining(","));
            Map<String, String> extras = new LinkedHashMap<>();
            if (!restCsv.isEmpty()) {
                extras.put(CODEX_DAMNED_RECIPIENTS, restCsv);
            }
            extras.put(CODEX_DAMNED_SEARCHED_LIBRARY, Boolean.toString(searchedLib));
            StandardGameActions.openFollowUpPrompt(game, promptId, player.id(), recipient.id(), null, extras);
            return;
        }
        if (searchedLib) {
            player.shuffle(player.library());
            player.reconcile();
        }
    }
}
