package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canDeclareCrossTableBlock;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveCombat;
import static net.vekn.vtes.cards.CardRequirements.hasBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMasterAction;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBleedAction;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isScarce;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;

/**
 * Standalone M-range Master card implementations and audit remediations for
 * {@link MasterCardsItoO} ({@code 101136 Maabara} through {@code 101253 Mundane}).
 * <p>
 * Covers all 35 M-range Master cards (#47–#81 in the Master Shard 4 audit):
 * {@code 101136}, {@code 101139}, {@code 101140}, {@code 101145}, {@code 101149}, {@code 101150},
 * {@code 101151}, {@code 101152}, {@code 101153}, {@code 101155}, {@code 101157}, {@code 101158},
 * {@code 101163}, {@code 101171}, {@code 101172}, {@code 101183}, {@code 101187}, {@code 101189},
 * {@code 102252}, {@code 101198}, {@code 101207}, {@code 101210}, {@code 101217}, {@code 101219},
 * {@code 101225}, {@code 101228}, {@code 102240}, {@code 102241}, {@code 101229}, {@code 102242},
 * {@code 101237}, {@code 101238}, {@code 101242}, {@code 101243}, and {@code 101253}.
 */
public final class MasterShard4StubHelpersM {

    /**
     * Follow-up prompt game action identifier for Rock-Paper-Scissors rounds of
     * {@code Malkavian Game} ({@code 101153}).
     */
    public static final String MALKAVIAN_GAME_RPS = "101153:rps";

    /**
     * Follow-up prompt game action identifier for opponent counter selection in
     * {@code Malkavian Prank} ({@code 101155}).
     */
    public static final String MALKAVIAN_PRANK_HOLD = "101155:hold";

    /**
     * Follow-up prompt game action identifier for active-player guesses in
     * {@code Malkavian Prank} ({@code 101155}).
     */
    public static final String MALKAVIAN_PRANK_GUESS = "101155:guess";

    /**
     * Follow-up prompt game action identifier for clockwise bidding rounds in
     * {@code Malkavian Time Auction} ({@code 101158}).
     */
    public static final String MALKAVIAN_AUCTION_BID = "101158:bid";

    /**
     * Follow-up prompt game action identifier for re-attaching a minion-attached card won via
     * {@code Malkavian Time Auction} ({@code 101158}, {@code [LSJ 20030606]}).
     */
    public static final String MALKAVIAN_AUCTION_REATTACH = "101158:reattach";

    /**
     * Follow-up prompt game action identifier for optional post-combat unlock on
     * {@code Monster} ({@code 101242}, {@code [ANK 20210309-3]}).
     */
    public static final String MONSTER_UNLOCK_PROMPT = "101242:unlock";

    /**
     * Optional serialized coin-flip override attribute ({@code "HEADS"} or {@code "TAILS"})
     * checked by {@code Malkavian Derangement: Alternate Personality} ({@code 101151}) for
     * deterministic replay/testing before falling back to {@link ThreadLocalRandom}.
     */
    public static final String ALTERNATE_PERSONALITY_COIN_OVERRIDE = "alternatePersonalityCoinOverride";

    private static final String CARD_ORUN = "101331";
    private static final String CARD_MUNDANE = "101253";
    private static final String CARD_SECURE_HAVEN = "101711";
    private static final String CARD_VILLEIN = "102121";
    private static final String CLAN_AKUNANSE = "Akunanse";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_HARBINGER = "Harbinger of Skulls";
    private static final String CLAN_MALKAVIAN_ANTI = "Malkavian antitribu";
    private static final String CLAN_SALUBRI = "Salubri";
    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String MITHRAS_NAME = "Mithras";
    private static final String OPTION_DECLINE = "DECLINE";
    private static final String OPTION_PAPER = "PAPER";
    private static final String OPTION_ROCK = "ROCK";
    private static final String OPTION_SCISSORS = "SCISSORS";
    private static final String OPTION_UNLOCK = "UNLOCK";
    private static final String SUBTYPE_MITHRAIC_MYSTERIES = "Mithraic Mysteries";
    private static final String SUBTYPE_OPERATION_ANTIGEN = "Operation Antigen";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String TYPE_ACTION = "Action";
    private static final String TYPE_ALLY = "Ally";
    private static final String TYPE_EQUIPMENT = "Equipment";
    private static final String TYPE_POLITICAL_ACTION = "Political Action";
    private static final String TYPE_RETAINER = "Retainer";

    private static final Set<String> VIRTUE_NAMES = Set.of(
            Disciplines.DEFENSE,
            Disciplines.INNOCENCE,
            Disciplines.JUDGMENT,
            Disciplines.MARTYRDOM,
            Disciplines.REDEMPTION,
            Disciplines.VENGEANCE,
            Disciplines.VISION);

    private MasterShard4StubHelpersM() {
    }

    // =========================================================================
    // #47 — 101136 Maabara
    // =========================================================================

    /**
     * Builds {@code Maabara} ({@code 101136}): unique location, Harbinger of Skulls; lock to move
     * a library card from your ash heap to this location (visible selection per
     * {@code [ANK 20200523]}); master phase action to move a stored card to the top of your
     * library; any vampire may burn this location as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder maabara(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Maabara")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_HARBINGER)
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play_burn_stored")
                        .name("Maabara: Burn Stored Cards When Leaving Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(src -> {
                            for (View stored : List.copyOf(src.attachedViews())) {
                                stored.set(Attributes.ATTACHED_TO, (UUID) null);
                                StandardGameActions.burnPermanentToAshHeap(game, stored);
                            }
                        })))
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(CLAN_HARBINGER)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":store")
                        .name("Maabara: Lock to Store Ash Heap Library Card")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && subject instanceof PlayerView p
                                && !ashHeapLibraryCards(p).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a library card from your ash heap to store on Maabara")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.controller() instanceof PlayerView p
                                        ? ashHeapLibraryCards(p)
                                        : List.of())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isUnlockedActivePermanentControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (cardId == null || !game.hasView(cardId)
                                    || !ashHeapLibraryCards(ctrl).contains(cardId)) {
                                return;
                            }
                            CardView chosen = game.getView(cardId, CardView.class);
                            loc.set(Attributes.LOCKED, true);
                            chosen.moveTo(Region.REMOVED);
                            loc.attachView(chosen);
                            ctrl.reconcile();
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":to_library")
                        .name("Maabara: Master Action to Move Stored Card to Top of Library")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                isActivePlayer(),
                                hasMasterAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !storedCardsOn(provider).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card stored on Maabara to move to the top of your library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.REMOVED)
                                .candidates(av -> av.provider()
                                        .map(MasterShard4StubHelpersM::storedCardsOn)
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isActivePermanentControlledBy(game, loc, ctrl)
                                    || ctrl.masterActions() < 1) {
                                return;
                            }
                            UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (cardId == null || !game.hasView(cardId)
                                    || !storedCardsOn(loc).contains(cardId)) {
                                return;
                            }
                            CardView chosen = game.getView(cardId, CardView.class);
                            ctrl.set(Attributes.MASTER_ACTIONS, ctrl.masterActions() - 1);
                            chosen.set(Attributes.ATTACHED_TO, (UUID) null);
                            moveCardToTopOfLibrary(ctrl, chosen);
                            ctrl.reconcile();
                            game.reconcile();
                        })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Maabara", isVampire(), 0, true, false, null));
    }

    // =========================================================================
    // #48 — 101139 Madness Network
    // =========================================================================

    /**
     * Builds {@code Madness Network} ({@code 101139}): unique, Malkavian; unlocked Malkavians
     * (including in torpor per {@code [RTR 19950509]}) can take actions in any Methuselah's minion
     * phase (0-blood Malkavians must hunt per {@code [LSJ 20060508]}; non-Malkavians cannot assume
     * out-of-turn actions per {@code [LSJ 19981007]}); any minion can burn this card as an action
     * that any unlocked or woken Malkavian may attempt to block ({@code [LSJ 20041022-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder madnessNetwork(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String burnId = id + ":burn";
        return CardBuilder.create(id)
                .name("Madness Network")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_MALKAVIAN)
                .allowsCrossTableBlock((game, action, candidate) -> isMadnessNetworkBurnAction(action, burnId)
                        && candidate != null
                        && !candidate.isAnyContested()
                        && isReady().test(game, candidate)
                        && vampireOfClan(MasterCardHelpers.CLAN_MALKAVIAN).test(game, candidate))
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> validateActionAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        UUID activePlayerId = game.view().optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
                        boolean outOfTurn = activePlayerId != null && !activePlayerId.equals(actingPlayerId);
                        if (!outOfTurn) {
                            return Optional.empty();
                        }
                        if (!vampireOfClan(MasterCardHelpers.CLAN_MALKAVIAN).test(game, actingMinion)) {
                            return Optional.of("Only Malkavians may act out of turn via Madness Network");
                        }
                        if (isReady().test(game, actingMinion)
                                && actingMinion.optionalInteger(Attributes.BLOOD, 0) <= 0
                                && action.actionKind() != ActionKind.HUNT) {
                            return Optional.of("A Malkavian with no blood acting via Madness Network must hunt");
                        }
                        return Optional.empty();
                    }
                })
                .gameAction(putInPlayMasterClean(0, controlsReadyClan(MasterCardHelpers.CLAN_MALKAVIAN)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":act")
                        .name("Madness Network: Declare Out-of-Turn Malkavian Action")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MINION),
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                not(isActivePlayer()),
                                not(hasActiveAction()),
                                not(hasActiveCombat()),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !eligibleOutOfTurnMalkavians(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an unlocked Malkavian you control to take an out-of-turn action")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleOutOfTurnMalkavians(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isActiveInPlayPermanent(game, p))
                                .ifPresent(p -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(tid -> eligibleOutOfTurnMalkavians(game, av.controllerId())
                                                .contains(tid))
                                        .ifPresent(tid -> {
                                            game.view().set(Attributes.ENKIL_COG_ACTION_MINION, tid);
                                            game.view().set(Attributes.MADNESS_NETWORK_ACTING_OUT_OF_TURN, tid);
                                        }))))
                .providedGameAction(GameActionDefinitionBuilder.create(burnId)
                        .name("Burn Madness Network")
                        .action(ActionDefinition.builder(burnId)
                                .directed(false)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .filter(src -> isActiveInPlayPermanent(game, src))
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":malkavian_block")
                        .name("Madness Network: Malkavian Cross-Table Block")
                        .reaction(ActionEffectDefinition.reaction()
                                .requiresBlock()
                                .ignoresBlockingRestrictions())
                        .assignable(vampireOfClan(MasterCardHelpers.CLAN_MALKAVIAN))
                        .usable(allOf(
                                canDeclareCrossTableBlock(),
                                (game, subject) -> game.view().currentAction()
                                        .filter(a -> isMadnessNetworkBurnAction(a, burnId))
                                        .isPresent()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)));
    }

    // =========================================================================
    // #49 — 101140 Madness of the Bard
    // =========================================================================

    /**
     * Builds {@code Madness of the Bard} ({@code 101140}, banned): unique, Malkavian, cost 2 pool;
     * put in play; players failing to speak in rhyme burn 1 pool; any minion may burn this card as
     * a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder madnessOfTheBard(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Madness of the Bard")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_MALKAVIAN)
                .poolCost(2)
                .banned()
                .gameAction(putInPlayMasterClean(2, controlsReadyClan(MasterCardHelpers.CLAN_MALKAVIAN)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rhyme_penalty")
                        .name("Madness of the Bard: Burn 1 Pool for Non-Rhyming Speech")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView p && !p.isOusted())
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isActiveInPlayPermanent(game, p))
                                .ifPresent(p -> {
                                    PlayerView player = game.view().player(av.controllerId());
                                    if (player != null && !player.isOusted()) {
                                        StandardGameActions.payPool(game, player, 1);
                                        GameEventHandler.enqueueCheckGameState(game);
                                    }
                                })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Madness of the Bard", isMinion(), 0));
    }

    // =========================================================================
    // #50 — 101145 Major Boon
    // =========================================================================

    /**
     * Builds {@code Major Boon} ({@code 101145}): out-of-turn Boon; usable at
     * {@link ActionState#BLOCKS_DECLINED} when another Methuselah is being bled for 1 or more by a
     * minion you do not control ({@code [LSJ 20090205]}, {@code [RTR 19970630]}); burns your pool
     * instead (burning this card if 0 pool burned), otherwise enters play tracking debtor/creditor
     * and can be burned later when you are about to be bled to redirect pool loss to that debtor
     * ({@code [LSJ 19990218]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder majorBoon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Major Boon")
                .type(MasterCardHelpers.MASTER_TYPE)
                .boon()
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> isEligibleMajorBoonPlayWindow(game, subject.id())))
                        .evaluate((game, av) -> {
                            UUID payerId = av.controllerId();
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null || !isEligibleMajorBoonPlayWindow(game, payerId)) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            PlayerView payer = game.view().player(payerId);
                            PlayerView debtor = action.targetPlayer().orElse(null);
                            int bleedAmt = action.bleedAmount();
                            if (payer == null || payer.isOusted() || debtor == null || debtor.isOusted()
                                    || bleedAmt < 1) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            int poolBefore = payer.pool();
                            int burned = Math.min(poolBefore, bleedAmt);
                            action.set(Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, true);
                            StandardGameActions.payPool(game, payer, bleedAmt);
                            GameEventHandler.enqueueCheckGameState(game);
                            if (burned >= 1 && !payer.isOusted()) {
                                StandardGameActions.putPlayedMasterInPlay(game, av, payer);
                                av.provider().ifPresent(boon -> {
                                    boon.set(Attributes.BOON_DEBTOR, debtor.id());
                                    boon.set(Attributes.BOON_CREDITOR, payer.id());
                                });
                            } else {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                            }
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":redirect_bleed")
                        .name("Major Boon: Burn to Have Debtor Burn Pool for Bleed")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isEligibleMajorBoonBurnWindow(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(boon -> {
                            PlayerView creditor = game.view().player(av.controllerId());
                            if (!isEligibleMajorBoonBurnWindow(game, boon, creditor)) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            UUID debtorId = boon.optionalId(Attributes.BOON_DEBTOR).orElse(null);
                            PlayerView debtor = debtorId != null ? game.view().player(debtorId) : null;
                            if (action == null || debtor == null || debtor.isOusted()) {
                                return;
                            }
                            int bleedAmt = action.bleedAmount();
                            StandardGameActions.burnPermanentToAshHeap(game, boon);
                            action.set(Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, true);
                            StandardGameActions.payPool(game, debtor, bleedAmt);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // #51 — 101149 Maleficia
    // =========================================================================

    /**
     * Builds {@code Maleficia} ({@code 101149}): trifle non-Discipline skill master; attach to an
     * infernal vampire (does not set {@link Card#DISCIPLINE_MASTER}); burns automatically if host
     * is no longer infernal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder maleficia(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Maleficia")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .nonDisciplineSkillMasterEffects("mal")
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_if_not_infernal")
                        .name("Maleficia: Burn if Host Is Not Infernal")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .ifPresent(src -> {
                                    View host = src.attachedTo().orElse(null);
                                    if (host == null || !host.isInPlay()
                                            || !host.booleanValue(Card.INFERNAL, false).value()) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                    }
                                })))
                .gameAction(MasterCardHelpers.disciplineMaster(
                        "mal", (game, v) -> v != null && v.booleanValue(Card.INFERNAL, false).value()));
    }

    // =========================================================================
    // #52 — 101150 Malkavian Dementia
    // =========================================================================

    /**
     * Builds {@code Malkavian Dementia} ({@code 101150}): take control of a ready Malkavian
     * controlled by another Methuselah until your next unlock phase ({@code [ANK 20200629-2]},
     * {@code [ANK 20181110]}, {@code [LSJ 20010119]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder malkavianDementia(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Malkavian Dementia")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !otherPlayersReadyMalkavians(
                                game, MasterCardHelpers.playerIdOf(subject)).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Malkavian controlled by another Methuselah to steal until your next unlock phase")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> otherPlayersReadyMalkavians(av.game(), av.controllerId())
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> {
                            UUID stealerId = av.controllerId();
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(t -> isOtherPlayersReadyMalkavian(game, stealerId, t))
                                    .ifPresent(target -> {
                                        UUID originalCtrlId = target.controllerId();
                                        PlayerView stealer = game.view().player(stealerId);
                                        StandardGameActions.transferPermanentControl(game, target, stealer);
                                        target.set(Attributes.UNLOCK_RETURN_TO, originalCtrlId);
                                        target.set(Attributes.UNLOCK_RETURN_ON_CONTROLLER, stealerId);
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #53 — 101151 Malkavian Derangement: Alternate Personality
    // =========================================================================

    /**
     * Builds {@code Malkavian Derangement: Alternate Personality} ({@code 101151}): cost 2 pool;
     * attach to a ready Malkavian; each time the Malkavian takes an action, flip a coin — on tails,
     * the action fails immediately ({@code [ANK 20221205]}, {@code [ANK 20211015]},
     * {@code [LSJ 20070219]}), controller burns 1 pool, and the Malkavian locks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder malkavianDerangementAlternatePersonality(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Malkavian Derangement: Alternate Personality")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean failsOnAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        if (source == null || actingMinion == null
                                || !source.attachedToId().map(actingMinion.id()::equals).orElse(false)) {
                            return false;
                        }
                        if (!vampireOfClan(MasterCardHelpers.CLAN_MALKAVIAN).test(game, actingMinion)) {
                            return false;
                        }
                        boolean heads = flipCoinForAlternatePersonality(game, source);
                        if (heads) {
                            return false;
                        }
                        PlayerView ctrl = game.view().player(actingPlayerId);
                        if (ctrl != null && !ctrl.isOusted()) {
                            StandardGameActions.payPool(game, ctrl, 1);
                            GameEventHandler.enqueueCheckGameState(game);
                        }
                        actingMinion.set(Attributes.LOCKED, true);
                        return true;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> !readyUncontestedMalkavians(game).isEmpty())
                        .usable(canPayCardPool(2))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Malkavian to attach Malkavian Derangement: Alternate Personality to")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyUncontestedMalkavians(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && isReady().test(game, v)
                                            && vampireOfClan(MasterCardHelpers.CLAN_MALKAVIAN).test(game, v))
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
    // #54 — 101152 Malkavian Derangement: Paranoia
    // =========================================================================

    /**
     * Builds {@code Malkavian Derangement: Paranoia} ({@code 101152}): attach to a Malkavian
     * antitribu (ready or torpor); ongoing action prohibition via {@link ActionModifier}; vampires
     * may burn this card as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder malkavianDerangementParanoia(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Malkavian Derangement: Paranoia")
                .type(MasterCardHelpers.MASTER_TYPE)
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> actionDefinitionProhibitionReason(
                            Game game, View source, View actingMinion, String actionDefId) {
                        if (source != null && actingMinion != null
                                && source.attachedToId().map(actingMinion.id()::equals).orElse(false)) {
                            return Optional.of("Cannot perform actions (Malkavian Derangement: Paranoia)");
                        }
                        return Optional.empty();
                    }

                    @Override
                    public Optional<String> validateActionAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        return actionDefinitionProhibitionReason(game, source, actingMinion,
                                action != null ? action.definition().id() : null);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> !inPlayMalkavianAntitribu(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Malkavian antitribu to attach Malkavian Derangement: Paranoia to")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlayMalkavianAntitribu(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && anyOf(isReady(), isInTorpor()).test(game, v)
                                            && vampireOfClan(CLAN_MALKAVIAN_ANTI).test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(View::syncProvidedGameActions);
                            game.reconcile();
                        }))
                .providedGameAction(MasterCardHelpers.burnMasterAsAction(
                        id, "Malkavian Derangement: Paranoia", 0, true, isVampire()));
    }

    // =========================================================================
    // #55 — 101153 Malkavian Game
    // =========================================================================

    /**
     * Builds {@code Malkavian Game} ({@code 101153}): Malkavian antitribu; play Rock-Paper-Scissors
     * with another Methuselah for 2 pool (+1 pool per tie) via interactive follow-up prompts.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder malkavianGame(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Malkavian Game")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_MALKAVIAN_ANTI)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(CLAN_MALKAVIAN_ANTI),
                                (game, s) -> !otherActivePlayers(game, MasterCardHelpers.playerIdOf(s)).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose another Methuselah to play Rock-Paper-Scissors with")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> otherActivePlayers(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            UUID actorId = av.controllerId();
                            UUID targetId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            if (targetId == null || targetId.equals(actorId)
                                    || !otherActivePlayers(game, actorId).contains(targetId)) {
                                game.reconcile();
                                return;
                            }
                            game.view().set(Attributes.MALKAVIAN_SUBGAME_STATE,
                                    "RPS|" + actorId + "|" + targetId + "|2|");
                            StandardGameActions.openFollowUpPrompt(
                                    game, MALKAVIAN_GAME_RPS, actorId, actorId, null);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(MALKAVIAN_GAME_RPS)
                        .name("Malkavian Game: Choose Rock, Paper, or Scissors")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose Rock, Paper, or Scissors for Malkavian Game")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPTION_ROCK, "Rock"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_PAPER, "Paper"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_SCISSORS, "Scissors")))
                                .build())
                        .evaluate(MasterShard4StubHelpersM::resolveMalkavianGameRps));
    }

    // =========================================================================
    // #56 — 101155 Malkavian Prank
    // =========================================================================

    /**
     * Builds {@code Malkavian Prank} ({@code 101155}): Malkavian; each other Methuselah secretly
     * chooses 1–4 counters, then you guess each count to steal pool on a hit or grant blood-bank
     * pool on a miss.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder malkavianPrank(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Malkavian Prank")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_MALKAVIAN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(MasterCardHelpers.CLAN_MALKAVIAN),
                                (game, s) -> !otherActivePlayers(game, MasterCardHelpers.playerIdOf(s)).isEmpty()))
                        .evaluate((game, av) -> {
                            UUID actorId = av.controllerId();
                            List<UUID> opponents = otherActivePlayers(game, actorId);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            if (opponents.isEmpty()) {
                                game.reconcile();
                                return;
                            }
                            game.view().set(Attributes.MALKAVIAN_SUBGAME_STATE,
                                    "PRANK|" + actorId + "|0|" + encodeUuidList(opponents) + "|");
                            UUID firstOpp = opponents.getFirst();
                            StandardGameActions.openFollowUpPrompt(
                                    game, MALKAVIAN_PRANK_HOLD, firstOpp, firstOpp, null);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(MALKAVIAN_PRANK_HOLD)
                        .name("Malkavian Prank: Choose 1 to 4 Counters")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose 1 to 4 counters to hold in your hand for Malkavian Prank")
                                .min(1)
                                .max(4)
                                .unit("counters")
                                .build())
                        .evaluate(MasterShard4StubHelpersM::resolveMalkavianPrankHold))
                .providedGameAction(GameActionDefinitionBuilder.create(MALKAVIAN_PRANK_GUESS)
                        .name("Malkavian Prank: Guess Opponent's Counters")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose your guess (1 to 4) for the opponent's counters in Malkavian Prank")
                                .min(1)
                                .max(4)
                                .unit("counters")
                                .build())
                        .evaluate(MasterShard4StubHelpersM::resolveMalkavianPrankGuess));
    }

    // =========================================================================
    // #57 — 101157 The Malkavian Seven Miseries
    // =========================================================================

    /**
     * Builds {@code The Malkavian Seven Miseries} ({@code 101157}): Malkavian, cost 1 pool; put in
     * play; any minion attempting a political action gets {@code -1} stealth; any non-Tremere
     * minion may burn this card as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theMalkavianSevenMiseries(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Malkavian Seven Miseries")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_MALKAVIAN)
                .poolCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.STEALTH;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        return host instanceof ActionView action
                                && action.actionKind() == ActionKind.POLITICAL;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base - 1),
                                "-1 stealth from The Malkavian Seven Miseries");
                    }
                })
                .gameAction(putInPlayMasterClean(1, controlsReadyClan(MasterCardHelpers.CLAN_MALKAVIAN)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn The Malkavian Seven Miseries",
                        allOf(isMinion(), not(hasClan(MasterCardHelpers.CLAN_TREMERE))),
                        0,
                        null));
    }

    // =========================================================================
    // #58 — 101158 Malkavian Time Auction
    // =========================================================================

    /**
     * Builds {@code Malkavian Time Auction} ({@code 101158}): Malkavian; choose a card you control
     * and run a clockwise auction among other Methuselahs ({@code [LSJ 20030604]}); you collect
     * pool from the top two bidders, and the highest bidder takes control ignoring requirements
     * ({@code [TOM 19960226-1]}), re-attaching minion-attached cards ({@code [LSJ 20030606]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder malkavianTimeAuction(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Malkavian Time Auction")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_MALKAVIAN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(MasterCardHelpers.CLAN_MALKAVIAN),
                                (game, s) -> {
                                    UUID pid = MasterCardHelpers.playerIdOf(s);
                                    return !otherActivePlayers(game, pid).isEmpty()
                                            && !controlledInPlayCards(game, pid, null).isEmpty();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card you control to put up for Malkavian Time Auction")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.IN_PLAY, Region.READY, Region.TORPOR)
                                .candidates(av -> controlledInPlayCards(
                                        av.game(), av.controllerId(), av.providerId().orElse(null)))
                                .build())
                        .evaluate((game, av) -> {
                            UUID sellerId = av.controllerId();
                            UUID targetId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            UUID selfCardId = av.providerId().orElse(null);
                            boolean validTarget = targetId != null
                                    && controlledInPlayCards(game, sellerId, selfCardId).contains(targetId);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            if (!validTarget) {
                                game.reconcile();
                                return;
                            }
                            List<UUID> opponents = otherActivePlayers(game, sellerId);
                            if (opponents.isEmpty()) {
                                game.reconcile();
                                return;
                            }
                            game.view().set(Attributes.MALKAVIAN_SUBGAME_STATE,
                                    "AUCTION|" + sellerId + "|" + targetId + "|0|||");
                            advanceMalkavianAuction(game, sellerId, false);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(MALKAVIAN_AUCTION_BID)
                        .name("Malkavian Time Auction: Bid Pool")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose your pool bid for Malkavian Time Auction (0 to pass)")
                                .min(0)
                                .max(av -> {
                                    PlayerView p = av.game().view().player(av.controllerId());
                                    return p != null ? Math.max(0, p.pool()) : 0;
                                })
                                .unit("pool")
                                .build())
                        .evaluate(MasterShard4StubHelpersM::resolveMalkavianAuctionBid))
                .providedGameAction(GameActionDefinitionBuilder.create(MALKAVIAN_AUCTION_REATTACH)
                        .name("Malkavian Time Auction: Choose Minion to Receive Attached Card")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion you control to receive the auctioned card")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyControlledMinions(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            UUID cardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            UUID hostId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (cardId != null && game.hasView(cardId) && hostId != null && game.hasView(hostId)) {
                                View card = game.getView(cardId);
                                View host = game.getView(hostId);
                                if (card.isInPlay() && host.isInPlay()
                                        && av.controllerId().equals(host.controllerId())) {
                                    host.attachView(card);
                                    card.syncProvidedGameActions();
                                    game.reconcile();
                                }
                            }
                        }));
    }

    // =========================================================================
    // #59 — 101163 Mapatano Utando
    // =========================================================================

    /**
     * Builds {@code Mapatano Utando} ({@code 101163}): unique, Akunanse; put in play; lock to
     * reduce a bleed against you by 1; during your influence phase lock and burn the Edge to gain
     * 4 transfers; any vampire may burn this card as a {@code (D)} action costing 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mapatanoUtando(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Mapatano Utando")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_AKUNANSE)
                .gameAction(putInPlayMasterClean(0, controlsReadyClan(CLAN_AKUNANSE)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reduce_bleed")
                        .name("Mapatano Utando: Lock to Reduce Bleed by 1")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Mapatano Utando"))
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), isBleedAction(), isDirectedAtController()))
                        .usable(MasterShard4StubHelpersM::isUnlockedActivePermanentControlledBy)
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isUnlockedActivePermanentControlledBy(game, p, av.controller()))
                                .ifPresent(p -> p.set(Attributes.LOCKED, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":transfers")
                        .name("Mapatano Utando: Lock and Burn Edge for +4 Transfers")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                (game, subject) -> subject != null
                                        && game.view().edgeHolderId().map(subject.id()::equals).orElse(false)))
                        .usable(MasterShard4StubHelpersM::isUnlockedActivePermanentControlledBy)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isUnlockedActivePermanentControlledBy(game, card, ctrl)
                                    || !game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            game.view().clearEdge();
                            ctrl.set(Attributes.TRANSFERS, ctrl.transfers() + 4);
                        })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Mapatano Utando", isVampire(), 1));
    }

    // =========================================================================
    // #60 — 101171 Market Square
    // =========================================================================

    /**
     * Builds {@code Market Square} ({@code 101171}): unique location, Banu Haqim, cost 1 pool;
     * lock to give a Banu Haqim you control {@code +1} intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder marketSquare(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Market Square")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_BANU_HAQIM)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(
                        1, controlsReadyClan(MasterCardHelpers.CLAN_BANU_HAQIM)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Market Square: +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Market Square"))
                        .assignable(vampireOfClan(MasterCardHelpers.CLAN_BANU_HAQIM))
                        .usable(allOf(isBlockingMinion(), canGainIntercept()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(p -> isActiveInPlayPermanent(game, p)
                                        && !p.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    // =========================================================================
    // #61 — 101172 The Marrakesh Codex
    // =========================================================================

    /**
     * Builds {@code The Marrakesh Codex} ({@code 101172}): unique master; lock to look at and
     * reorder the top 4 cards of your library; any vampire may steal this card for their
     * controller as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theMarrakeshCodex(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Marrakesh Codex")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(putInPlayMasterClean(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":reorder")
                        .name("The Marrakesh Codex: Look at & Reorder Top 4 Library Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && subject instanceof PlayerView p && !p.library().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose the new order for the top 4 cards of your library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 4)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .limit(4)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, card, ctrl)
                                    || ctrl.library().isEmpty()) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            List<CardView> top = ctrl.library().stream().limit(4).toList();
                            List<CardView> ordered = MasterCardHelpers.reorderSubset(
                                    top,
                                    MasterCardHelpers.parseUuidList(
                                            av.optionalString(Attributes.TARGET_CARD_2).orElse("")));
                            MasterCardHelpers.applyTopLibraryOrder(ctrl, ordered);
                        })))
                .providedGameAction(StandardGameActions.stealLocationAction(
                        id + ":steal", "Steal The Marrakesh Codex", isVampire(), null));
    }

    // =========================================================================
    // #62 — 101183 Masquerade Endangered
    // =========================================================================

    /**
     * Builds {@code Masquerade Endangered} ({@code 101183}): out-of-turn master; put on a vampire
     * who successfully hunts ({@code [LSJ 20050720-2]}); vampire gains no blood from the hunt,
     * does not unlock as normal, and burns this card during that vampire's next unlock phase
     * ({@code [TOM 19950921]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder masqueradeEndangered(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Masquerade Endangered")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(
                        Attributes.SKIP_NORMAL_UNLOCK, "Does not unlock as normal (Masquerade Endangered)"))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_next_unlock")
                        .name("Masquerade Endangered: Burn During Host's Next Unlock Phase")
                        .onPhaseEnd(Phase.UNLOCK)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .ifPresent(src -> src.attachedTo().ifPresent(host -> {
                                    if (context.subjectId() != null
                                            && context.subjectId().equals(host.controllerId())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                    }
                                }))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> resolveMasqueradeEndangeredHunter(game).isPresent()))
                        .evaluate((game, av) -> {
                            View hunter = resolveMasqueradeEndangeredHunter(game).orElse(null);
                            if (hunter == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            GameView gv = game.view();
                            int pendingAmt = gv.optionalInteger(Attributes.MASQUERADE_ENDANGERED_AMOUNT, 0);
                            ActionView curAction = gv.currentAction().orElse(null);
                            if (curAction != null
                                    && curAction.actionKind() == ActionKind.HUNT
                                    && curAction.actingMinionId().equals(hunter.id())
                                    && curAction.state() == ActionState.BLOCKS_DECLINED) {
                                curAction.set(Attributes.PREVENT_HUNT_BLOOD_GAIN, true);
                            } else if (pendingAmt > 0) {
                                int revert = Math.min(pendingAmt, hunter.optionalInteger(Attributes.BLOOD, 0));
                                if (revert > 0) {
                                    StandardGameActions.payBlood(hunter, revert);
                                }
                            }
                            gv.set(Attributes.MASQUERADE_ENDANGERED_PENDING, (UUID) null);
                            gv.set(Attributes.MASQUERADE_ENDANGERED_AMOUNT, (String) null);
                            StandardGameActions.putPlayedMasterInPlay(game, av, hunter);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #63 — 101187 The Mausoleum, Venice
    // =========================================================================

    /**
     * Builds {@code The Mausoleum, Venice} ({@code 101187}): unique location, Giovanni, cost 1
     * pool; lock during polling of a non-Blood-Hunt political action for {@code +1} vote
     * ({@code +2} if {@code Ventrue Headquarters} is not in play).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theMausoleumVenice(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Mausoleum, Venice")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_GIOVANNI)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(CLAN_GIOVANNI)))
                .providedGameAction(StandardGameActions.mausoleumVeniceVotes());
    }

    // =========================================================================
    // #64 — 101189 Mbare Market, Harare
    // =========================================================================

    /**
     * Builds {@code Mbare Market, Harare} ({@code 101189}): unique location, cost 3 pool; lock to
     * add 1 blood from the blood bank to a Laibon in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mbareMarketHarare(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.uncontrolledBloodLocation(
                id, "Mbare Market, Harare", null, 3, null, Sect.LAIBON, false);
    }

    // =========================================================================
    // #65 — 102252 Meditative Grove
    // =========================================================================

    /**
     * Builds {@code Meditative Grove} ({@code 102252}): unique location, hunting ground, Salubri,
     * cost 2 pool; unlock phase ready Salubri gains 1 blood; lock during cancel window to cancel a
     * frenzy card played on a Salubri you control with cost still paid ({@code [ANK 20260216]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder meditativeGrove(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Meditative Grove")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .huntingGround()
                .clan(CLAN_SALUBRI)
                .poolCost(2)
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_SALUBRI, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood(hasClan(CLAN_SALUBRI)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_frenzy")
                        .name("Meditative Grove: Lock to Cancel Frenzy Card")
                        .use()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                (game, subject) -> subject != null
                                        && StandardGameActions.isFrenzyPlayedOnControlledSalubri(
                                                game, subject.id())))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(grove -> {
                            if (!isUnlockedActivePermanentControlledBy(game, grove, av.controller())) {
                                return;
                            }
                            grove.set(Attributes.LOCKED, true);
                            Optional<GameActionView> parentOpt = av.parent() != null
                                    ? Optional.of(av.parent())
                                    : game.view().currentGameAction().filter(ga -> !ga.id().equals(av.id()));
                            parentOpt.ifPresent(parent -> parent.set(Attributes.COST_STILL_PAID, true));
                            av.cancelParent();
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // #66 — 101198 Memories of Mortality
    // =========================================================================

    /**
     * Builds {@code Memories of Mortality} ({@code 101198}, banned): cost 1 pool; attach to a
     * vampire; cannot attempt to block allies; any damage this vampire inflicts on allies is
     * reduced to 0; during controller's influence phase may burn 1 blood to burn this card and go to
     * torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder memoriesOfMortality(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Memories of Mortality")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .banned()
                .actionModifier(new ActionModifier() {
                    @Override
                    public boolean isBlockingForbidden(
                            Game game, ActionView action, View source, View actor, View candidateBlocker) {
                        return source != null && candidateBlocker != null && actor != null
                                && source.attachedToId().map(candidateBlocker.id()::equals).orElse(false)
                                && isAlly().test(game, actor);
                    }
                })
                .combatModifier(new CombatModifier() {
                    @Override
                    public boolean isImmuneToDamage(
                            Game game, CombatView combat, View source, DamagePacket packet, View target) {
                        return source != null && packet != null && target != null
                                && isAlly().test(game, target)
                                && source.attachedToId().map(hid -> hid.equals(packet.sourceEntityId())).orElse(false);
                    }

                    @Override
                    public boolean isImmuneToSourceDamage(
                            Game game, View source, View target, View damageSource) {
                        return source != null && target != null && damageSource != null
                                && isAlly().test(game, target)
                                && source.attachedToId().map(damageSource.id()::equals).orElse(false);
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> !inPlayVampires(game).isEmpty())
                        .usable(canPayCardPool(1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire to attach Memories of Mortality to")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlayVampires(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && anyOf(isReady(), isInTorpor()).test(game, v)
                                            && isVampire().test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_self")
                        .name("Memories of Mortality: Burn 1 Blood & Go to Torpor to Burn Card")
                        .use()
                        .assignable(isVampire())
                        .usable(providerAttachedToSubject())
                        .usable(allOf(
                                isVampire(),
                                isReady(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                hasBlood(1)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            View vampire = av.subject().orElse(null);
                            if (vampire == null || !isActiveInPlayPermanent(game, card)
                                    || !card.attachedToId().map(vampire.id()::equals).orElse(false)
                                    || !isReady().test(game, vampire)
                                    || vampire.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(vampire, 1);
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            game.queue().push(Events.changeMinionRegion(
                                    vampire.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // #67 — 101207 Metro Underground
    // =========================================================================

    /**
     * Builds {@code Metro Underground} ({@code 101207}): unique location; during your discard
     * phase, lock and burn 1 pool to unlock a vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder metroUnderground(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Metro Underground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Metro Underground: Burn 1 Pool to Unlock Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.DISCARD),
                                inWindow(GameWindow.DISCARD_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && !lockedReadyControlledVampires(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a locked ready vampire you control to unlock with Metro Underground")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> lockedReadyControlledVampires(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, loc, ctrl) || ctrl.pool() < 1) {
                                return;
                            }
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId == null
                                    || !lockedReadyControlledVampires(game, ctrl.id()).contains(targetId)) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            StandardGameActions.payPool(game, ctrl, 1);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.getView(targetId).set(Attributes.LOCKED, false);
                        })));
    }

    // =========================================================================
    // #68 — 101210 Millicent Smith, Puritan Vampire Hunter
    // =========================================================================

    /**
     * Builds {@code Millicent Smith, Puritan Vampire Hunter} ({@code 101210}): unique master;
     * on-block burn of Millicent and your acting vampire is wired in
     * {@link ActionView#applyMillicentSmithIfBlocked}; during your discard phase, your predator
     * takes control of Millicent.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder millicentSmithPuritanVampireHunter(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Millicent Smith, Puritan Vampire Hunter")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_transfer")
                        .name("Millicent Smith: Predator Takes Control During Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    PlayerView ctrl = game.view().player(src.controllerId());
                                    PlayerView pred = ctrl != null ? ctrl.predator() : null;
                                    if (pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id())) {
                                        StandardGameActions.transferPermanentControl(game, src, pred);
                                        game.reconcile();
                                    }
                                })))
                .gameAction(putInPlayMasterClean(0, null));
    }

    // =========================================================================
    // #69 — 101217 Minion Tap
    // =========================================================================

    /**
     * Builds {@code Minion Tap} ({@code 101217}): move any amount of blood from a vampire you
     * control to your pool. Target-attached {@code Villein} / {@code Secure Haven} /
     * {@code Tarautas} surcharges are handled in {@code PAY_COST} by {@link CardCostCalculator}
     * ({@code [LSJ 20020620]}), and partial resolution takes available blood
     * ({@code [LSJ 20100216]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder minionTap(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Minion Tap")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !eligibleMinionTapTargets(game, player, id).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control to move blood from to your pool")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.controller() instanceof PlayerView player
                                        ? eligibleMinionTapTargets(av.game(), player, id)
                                        : List.of())
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood to move from the vampire to your pool")
                                .min(1)
                                .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(av.game()::hasView)
                                        .map(av.game()::getView)
                                        .map(t -> t.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView player = av.controller().as(PlayerView.class);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && player.id().equals(v.controllerId())
                                            && isVampire().test(game, v)
                                            && anyOf(isReady(), isInTorpor()).test(game, v))
                                    .orElse(null);
                            if (target != null) {
                                int requested = av.optionalInteger(Attributes.AMOUNT, 0);
                                int moved = Math.min(Math.max(0, requested),
                                        target.optionalInteger(Attributes.BLOOD, 0));
                                if (moved > 0) {
                                    StandardGameActions.payBlood(target, moved);
                                    MasterCardHelpers.gainPool(player, moved);
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // #70 — 101219 Minor Boon
    // =========================================================================

    /**
     * Builds {@code Minor Boon} ({@code 101219}): out-of-turn Boon; usable when another
     * Methuselah's vampire is going into torpor ({@code [RTR 19950509-2]}); prevents torpor,
     * attaches to that vampire, forbids bleeding or redirecting bleeds to you
     * ({@code [PIB 20130711]}), and burns if that vampire rescues a vampire you control from
     * torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder minorBoon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Minor Boon")
                .type(MasterCardHelpers.MASTER_TYPE)
                .boon()
                .subtype(SUBTYPE_OUT_OF_TURN)
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> validateActionAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        if (source == null || action == null || actingMinion == null
                                || action.actionKind() != ActionKind.BLEED) {
                            return Optional.empty();
                        }
                        UUID creditorId = minorBoonCreditorId(source);
                        if (creditorId != null
                                && source.attachedToId().map(actingMinion.id()::equals).orElse(false)
                                && action.targetPlayerId().map(creditorId::equals).orElse(false)) {
                            return Optional.of("This vampire cannot bleed the Methuselah who played Minor Boon");
                        }
                        return Optional.empty();
                    }

                    @Override
                    public int bleedDelta(
                            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                        if (source != null && actingMinion != null && targetPlayer != null
                                && source.attachedToId().map(actingMinion.id()::equals).orElse(false)) {
                            UUID creditorId = minorBoonCreditorId(source);
                            if (creditorId != null && creditorId.equals(targetPlayer.id())) {
                                action.set(Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, true);
                                return -Math.max(0, action.bleedAmount());
                            }
                        }
                        return 0;
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_rescue")
                        .name("Minor Boon: Burn When Host Rescues Creditor's Vampire from Torpor")
                        .onActionResolved()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    ActionView action = game.view().currentAction().orElse(null);
                                    UUID hostId = src.attachedToId().orElse(null);
                                    UUID creditorId = minorBoonCreditorId(src);
                                    if (action == null || hostId == null || creditorId == null
                                            || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                                            || !hostId.equals(action.actingMinionId())) {
                                        return;
                                    }
                                    String defId = action.definition().id();
                                    if (!StandardGameActions.RESCUE.equals(defId)) {
                                        return;
                                    }
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .filter(rescued -> creditorId.equals(rescued.controllerId()))
                                            .ifPresent(rescued -> StandardGameActions.burnPermanentToAshHeap(game, src));
                                })))
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> resolveMinorBoonTarget(game, subject.id()).isPresent()))
                        .evaluate((game, av) -> {
                            UUID creditorId = av.controllerId();
                            View target = resolveMinorBoonTarget(game, creditorId).orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            game.view().set(Attributes.MINOR_BOON_TORPOR_PENDING, (UUID) null);
                            if (target.region() == Region.TORPOR) {
                                target.moveTo(Region.READY);
                            }
                            game.view().currentCombat().ifPresent(CombatView::endCombatViaEndOfRound);
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(boon -> boon.set(Attributes.BOON_CREDITOR, creditorId));
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #71 — 101225 Misdirection
    // =========================================================================

    /**
     * Builds {@code Misdirection} ({@code 101225}): cost 1 pool; lock a ready unlocked minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder misdirection(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Misdirection")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> !readyUnlockedUncontestedMinions(game).isEmpty())
                        .usable(canPayCardPool(1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked minion to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyUnlockedUncontestedMinions(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && isMinion().test(game, v)
                                            && isReadyAndUnlocked().test(game, v))
                                    .ifPresent(v -> v.set(Attributes.LOCKED, true));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // #72 — 101228 Mistrust
    // =========================================================================

    /**
     * Builds {@code Mistrust} ({@code 101228}): cost 1 pool; burn a scarce vampire in torpor or
     * move a ready scarce vampire (any {@link View} including {@code MinionView}) to its
     * controller's uncontrolled region with all attached cards and counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mistrust(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Mistrust")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> !scarceVampiresInPlay(game).isEmpty())
                        .usable(canPayCardPool(1))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a scarce vampire to burn (if in torpor) or move to uncontrolled (if ready)")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> scarceVampiresInPlay(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && isVampire().test(game, v) && isScarce().test(game, v))
                                    .ifPresent(v -> {
                                        if (isInTorpor().test(game, v)) {
                                            game.queue().push(Events.changeMinionRegion(
                                                    v.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                        } else if (isReady().test(game, v)) {
                                            UUID prevCtrlId = v.controllerId();
                                            v.set(Attributes.LOCKED, false);
                                            v.moveTo(Region.UNCONTROLLED);
                                            game.view().fireTriggersNow(TriggerContext.minionLeaveReady(
                                                    v.id(), Region.UNCONTROLLED, prevCtrlId));
                                            PlayerView prevCtrl = game.view().player(prevCtrlId);
                                            if (prevCtrl != null) {
                                                prevCtrl.reconcile();
                                            }
                                        }
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #73 — 102240 The Mithraeum, London
    // =========================================================================

    /**
     * Builds {@code The Mithraeum, London} ({@code 102240}): unique location, Mithraic Mysteries,
     * cost 1 pool; during your influence phase if you do not control Mithras, search your crypt
     * for 1 copy of Mithras, move it to your uncontrolled region, and shuffle
     * ({@code [ANK 20210304]}); during your unlock phase, add 1 blood to Mithras or a controlled
     * Mithraic Mysteries member.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theMithraeumLondon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String searchId = id + ":search_mithras";
        String unlockId = id + ":unlock_blood";
        return CardBuilder.create(id)
                .name("The Mithraeum, London")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .subtype(SUBTYPE_MITHRAIC_MYSTERIES)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(searchId)
                        .name("The Mithraeum, London: Search Crypt for Mithras")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(searchId)
                                && subject instanceof PlayerView p
                                && !p.crypt().isEmpty()
                                && !controlsMithras(game, p.id()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose 1 copy of Mithras from your crypt to move to your uncontrolled region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.CRYPT)
                                .selections(0, 1)
                                .candidates(av -> cryptMithrasIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!(av.controller() instanceof PlayerView ctrl)
                                    || !isActivePermanentControlledBy(game, loc, ctrl)
                                    || loc.isUsedThisTurn(searchId)
                                    || controlsMithras(game, ctrl.id())) {
                                return;
                            }
                            loc.markUsedThisTurn(searchId);
                            UUID chosenId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (chosenId != null && cryptMithrasIds(game, ctrl.id()).contains(chosenId)
                                    && game.hasView(chosenId)) {
                                CardView mithras = game.getView(chosenId, CardView.class);
                                mithras.moveTo(Region.UNCONTROLLED);
                                mithras.set(Attributes.BLOOD, 0);
                            }
                            ctrl.reconcile();
                            ctrl.shuffle(ctrl.crypt());
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockId)
                        .name("The Mithraeum, London: Add 1 Blood to Mithras or Mithraic Mysteries Member")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn(unlockId)
                                && !controlledMithrasOrMemberIds(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose Mithras or a controlled Mithraic Mysteries member to gain 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> controlledMithrasOrMemberIds(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            if (!isActivePermanentControlledBy(game, loc, av.controller())
                                    || loc.isUsedThisTurn(unlockId)) {
                                return;
                            }
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId == null || !controlledMithrasOrMemberIds(game).contains(targetId)
                                    || !game.hasView(targetId)) {
                                return;
                            }
                            loc.markUsedThisTurn(unlockId);
                            StandardGameActions.gainBloodCapped(game.getView(targetId), 1);
                        })));
    }

    // =========================================================================
    // #74 — 102241 Mithraic Cultist
    // =========================================================================

    /**
     * Builds {@code Mithraic Cultist} ({@code 102241}): trifle; attach to a vampire you control
     * who is not Mithras (max 1 per vampire); vampire becomes a Mithraic Mysteries member, gets
     * {@code +1} vote while you control Mithras, and gets {@code +1} intercept during actions
     * directed at Mithras or a Mithraic Mysteries card or member.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mithraicCultist(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Mithraic Cultist")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .subtype(SUBTYPE_MITHRAIC_MYSTERIES)
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(
                        Attributes.MITHRAIC_MYSTERIES, "Mithraic Mysteries member (Mithraic Cultist)"))
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                        if (source != null && minion != null
                                && source.attachedToId().map(minion.id()::equals).orElse(false)
                                && controlsMithras(game, minion.controllerId())) {
                            return 1;
                        }
                        return 0;
                    }
                })
                .actionModifier(new ActionModifier() {
                    @Override
                    public int blockerInterceptDelta(
                            Game game, ActionView action, View source, View actor, View blocker) {
                        if (source != null && blocker != null && action != null
                                && source.attachedToId().map(blocker.id()::equals).orElse(false)
                                && isActionDirectedAtMithrasOrMithraicMysteries(game, action)) {
                            return 1;
                        }
                        return 0;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !eligibleMithraicCultistHosts(
                                game, MasterCardHelpers.playerIdOf(subject), id).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control (not Mithras) to attach Mithraic Cultist to")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleMithraicCultistHosts(av.game(), av.controllerId(), id))
                                .build())
                        .evaluate((game, av) -> {
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId == null
                                    || !eligibleMithraicCultistHosts(game, av.controllerId(), id).contains(targetId)
                                    || !game.hasView(targetId)) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, game.getView(targetId));
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // #75 — 101229 Mob Connections
    // =========================================================================

    /**
     * Builds {@code Mob Connections} ({@code 101229}): unique master; lock to give a minion you
     * control 1 press only usable to continue combat; minions can burn this card as a {@code (D)}
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mobConnections(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Mob Connections")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(putInPlayMasterClean(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":press")
                        .name("Mob Connections: Lock for 1 Press to Continue")
                        .combat(CombatEffectDefinition.builder(id + ":press_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(isMinion())
                        .usable((game, subject) -> game != null && subject != null
                                && game.view().currentCombat()
                                .filter(c -> c.step() == CombatStep.PRESS && c.isCombatant(subject.id()))
                                .isPresent())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(mc -> isActiveInPlayPermanent(game, mc)
                                        && !mc.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(mc -> mc.set(Attributes.LOCKED, true))))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Mob Connections", isMinion(), 0));
    }

    // =========================================================================
    // #76 — 102242 Mobile HQ, Operation Antigen
    // =========================================================================

    /**
     * Builds {@code Mobile HQ, Operation Antigen} ({@code 102242}): unique location, Operation
     * Antigen, cost 2 pool; Operation Antigen ally locks this location to enter combat with a
     * vampire at {@code +1} stealth ({@code [ANK 20221102]}); lock to heal a controlled Operation
     * Antigen ally to starting life; lock and burn 2 pool in {@link GameWindow#CANCEL_WINDOW} to
     * cancel an action card targeting a controlled Operation Antigen card ({@code [ANK 20200813-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mobileHqOperationAntigen(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String rushId = id + ":enter_combat";
        return CardBuilder.create(id)
                .name("Mobile HQ, Operation Antigen")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .subtype(SUBTYPE_OPERATION_ANTIGEN)
                .trigger(TriggerDefinitionBuilder.create(id + ":lock_on_rush")
                        .name("Mobile HQ: Lock When Operation Antigen Ally Declares Enter Combat")
                        .onActionDeclared()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> game.view().currentAction()
                                        .filter(a -> rushId.equals(a.definition().id())
                                                && a.sourceCardId().map(src.id()::equals).orElse(false))
                                        .ifPresent(a -> src.set(Attributes.LOCKED, true)))))
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(rushId)
                        .name("Mobile HQ: Lock to Enter Combat with Vampire (+1 Stealth)")
                        .action(ActionDefinition.builder(rushId)
                                .directed(true)
                                .baseStealth(1)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire controlled by another Methuselah to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(subj -> eligibleOpponentReadyVampires(av.game(), subj.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isAlly())
                        .usable(allOf(
                                inPhase(Phase.MINION),
                                isReadyAndUnlocked(),
                                (game, subject) -> isOperationAntigen(subject)
                                        && !eligibleOpponentReadyVampires(game, subject.controllerId()).isEmpty()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && provider.controllerId().equals(subject.controllerId())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":heal")
                        .name("Mobile HQ: Lock to Heal Operation Antigen Ally to Starting Life")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(
                                game, provider, subject)
                                && !controlledOperationAntigenAllies(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an Operation Antigen ally you control to heal to starting life")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> controlledOperationAntigenAllies(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            UUID allyId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (allyId == null
                                    || !controlledOperationAntigenAllies(game, ctrl.id()).contains(allyId)
                                    || !game.hasView(allyId)) {
                                return;
                            }
                            View ally = game.getView(allyId);
                            int startLife = startingLifeOf(ally);
                            loc.set(Attributes.LOCKED, true);
                            if (startLife > ally.optionalInteger(Attributes.LIFE, 0)) {
                                ally.set(Attributes.LIFE, startLife);
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel")
                        .name("Mobile HQ: Lock & Burn 2 Pool to Cancel Action Card Targeting Operation Antigen")
                        .use()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                canPayPool(2),
                                (game, subject) -> subject != null
                                        && isActionCardTargetingControlledOperationAntigen(game, subject.id())))
                        .usable(MasterShard4StubHelpersM::isUnlockedActivePermanentControlledBy)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            GameActionView targetAction = av.parent();
                            if (!isUnlockedActivePermanentControlledBy(game, loc, ctrl)
                                    || ctrl.pool() < 2
                                    || !isActionCardTargetingControlledOperationAntigen(
                                            game, targetAction, ctrl.id())) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            StandardGameActions.payPool(game, ctrl, 2);
                            GameEventHandler.enqueueCheckGameState(game);
                            av.cancelParent();
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // #77 — 101237 Momentum's Edge
    // =========================================================================

    /**
     * Builds {@code Momentum's Edge} ({@code 101237}): unique master, requires 1+ victory points;
     * during your unlock phase, lock to gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder momentumsEdge(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Momentum's Edge")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(putInPlayMasterClean(
                        0, (game, subject) -> subject instanceof PlayerView p && p.victoryPoints() >= 1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_pool")
                        .name("Momentum's Edge: Gain 1 Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable(MasterShard4StubHelpersM::isUnlockedActivePermanentControlledBy)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, card, ctrl)) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            MasterCardHelpers.gainPool(ctrl, 1);
                        })));
    }

    // =========================================================================
    // #78 — 101238 Monastery of Shadows
    // =========================================================================

    /**
     * Builds {@code Monastery of Shadows} ({@code 101238}): unique location, cost 3 pool;
     * {@code +1} hand size; lock on your impulse during a block attempt to give any acting vampire
     * with capacity 8 or more {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder monasteryOfShadows(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Monastery of Shadows")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(3)
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(StandardGameActions.locationPlay(3, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Monastery of Shadows: +1 Stealth (Cap 8+ Vampire)")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject != null
                                        && isMonasteryStealthWindow(game, subject.id())))
                        .usable(MasterShard4StubHelpersM::isUnlockedActivePermanentControlledBy)
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isUnlockedActivePermanentControlledBy(game, loc, ctrl)
                                    || !isMonasteryStealthWindow(game, ctrl.id())) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            action.set(Attributes.CONSECUTIVE_PASSES, 0);
                        })));
    }

    // =========================================================================
    // #79 — 101242 Monster
    // =========================================================================

    /**
     * Builds {@code Monster} ({@code 101242}): archetype; attach to a ready vampire you control;
     * provides the optional post-combat follow-up prompt {@link #MONSTER_UNLOCK_PROMPT} invoked by
     * {@code ArchetypeMasterActions.applyMonsterAfterCombat} ({@code [ANK 20210309-3]},
     * {@code [ANK 20230314]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder monster(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Monster")
                .type(MasterCardHelpers.MASTER_TYPE)
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(true, false))
                .providedGameAction(GameActionDefinitionBuilder.create(MONSTER_UNLOCK_PROMPT)
                        .name("Monster: Burn 1 Blood to Unlock")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 1 blood to unlock with Monster")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPTION_UNLOCK, "Burn 1 blood to unlock"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_DECLINE, "Decline")))
                                .build())
                        .evaluate((game, av) -> {
                            String opt = av.optionalString(Attributes.OPTION).orElse(OPTION_DECLINE);
                            if (!OPTION_UNLOCK.equalsIgnoreCase(opt)) {
                                return;
                            }
                            View vampire = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            View arch = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            if (vampire == null || arch == null
                                    || !isActiveInPlayPermanent(game, arch)
                                    || !arch.attachedToId().map(vampire.id()::equals).orElse(false)
                                    || arch.optionalBoolean(Attributes.ARCHETYPE_USED_THIS_TURN, false)
                                    || vampire.isAnyContested()
                                    || !isReady().test(game, vampire)
                                    || !vampire.optionalBoolean(Attributes.LOCKED, false)
                                    || vampire.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                return;
                            }
                            StandardGameActions.payBlood(vampire, 1);
                            vampire.set(Attributes.LOCKED, false);
                            arch.set(Attributes.ARCHETYPE_USED_THIS_TURN, true);
                        }));
    }

    // =========================================================================
    // #80 — 101243 Morgue Hunting Ground
    // =========================================================================

    /**
     * Builds {@code Morgue Hunting Ground} ({@code 101243}): unique location, hunting ground,
     * Giovanni, cost 2 pool; during your unlock phase, a ready vampire you control can gain 1
     * blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder morgueHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Morgue Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_GIOVANNI)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_GIOVANNI, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    // =========================================================================
    // #81 — 101253 Mundane
    // =========================================================================

    /**
     * Builds {@code Mundane} ({@code 101253}): dual-mode Master:
     * <ol>
     *   <li>Regular master: attach to a Laibon with no {@code Orun} and no {@code Mundane};
     *       cards requiring Disciplines cost that vampire {@code +1} blood; burns if that vampire
     *       gets an {@code Orun}.</li>
     *   <li>Out-of-turn cancel master: during {@link GameWindow#CANCEL_WINDOW}, cancel an action
     *       card requiring a Discipline or Virtue played by a minion with no {@code Orun}.</li>
     * </ol>
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mundane(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Mundane")
                .type(MasterCardHelpers.MASTER_TYPE)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (context == null || context.game() == null || context.payingMinion() == null
                                || context.card() == null || !isActiveInPlayPermanent(context.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        if (source.attachedToId().map(context.payingMinion().id()::equals).orElse(false)
                                && cardRequiresVampireDiscipline(context.card())) {
                            return CostDelta.blood(1);
                        }
                        return CostDelta.ZERO;
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_orun")
                        .name("Mundane: Burn if Host Has an Orun")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested())
                                .ifPresent(src -> src.attachedTo()
                                        .filter(host -> hasAttachedCard(game, host, CARD_ORUN))
                                        .ifPresent(host -> StandardGameActions.burnPermanentToAshHeap(game, src)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> !eligibleMundaneHosts(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Laibon with no Orun and no Mundane to attach Mundane to")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleMundaneHosts(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId == null || !eligibleMundaneHosts(game).contains(targetId)
                                    || !game.hasView(targetId)) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, game.getView(targetId));
                            game.reconcile();
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":cancel")
                        .name("Mundane: Cancel Discipline/Virtue Action Card")
                        .masterOutOfTurn()
                        .cancelWindow()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                (game, subject) -> isCancelableDisciplineOrVirtueActionByNonOrun(game)))
                        .evaluate((game, av) -> {
                            if (isCancelableDisciplineOrVirtueActionByNonOrun(game, av.parent())) {
                                av.cancelParent();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    // =========================================================================
    // Shared Private Helpers
    // =========================================================================

    private static GameActionDefinitionBuilder putInPlayMasterClean(
            int poolCost, java.util.function.BiPredicate<Game, View> extraReq) {
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer());
        if (poolCost > 0) {
            builder.usable(canPayCardPool(poolCost));
        }
        if (extraReq != null) {
            builder.usable(extraReq);
        }
        return builder.evaluate((game, av) -> StandardGameActions.putPlayedMasterInPlay(
                game, av, game.view().player(av.controllerId())));
    }

    private static boolean isActiveInPlayPermanent(Game game, View permanent) {
        return game != null
                && permanent != null
                && permanent.isInPlay()
                && !permanent.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, permanent);
    }

    private static boolean isActivePermanentControlledBy(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && subject != null
                && provider.controllerId().equals(subject.id());
    }

    private static boolean isUnlockedActivePermanentControlledBy(Game game, View provider, View subject) {
        return isActivePermanentControlledBy(game, provider, subject)
                && !provider.optionalBoolean(Attributes.LOCKED, false);
    }

    private static List<UUID> ashHeapLibraryCards(PlayerView player) {
        return player.ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> storedCardsOn(View provider) {
        return provider.attachedViews().stream()
                .filter(v -> v.type() == EntityType.CARD)
                .map(View::id)
                .toList();
    }

    private static void moveCardToTopOfLibrary(PlayerView ctrl, CardView card) {
        List<CardView> existing = new ArrayList<>(ctrl.library());
        existing.removeIf(c -> c.id().equals(card.id()));
        card.moveTo(Region.LIBRARY);
        card.set(Attributes.INDEX, 0);
        for (int i = 0; i < existing.size(); i++) {
            existing.get(i).set(Attributes.INDEX, i + 1);
        }
    }

    private static boolean isMadnessNetworkBurnAction(ActionView action, String burnId) {
        return action != null && burnId.equals(action.definition().id());
    }

    private static List<UUID> eligibleOutOfTurnMalkavians(Game game, UUID playerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && playerId.equals(v.controllerId())
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && vampireOfClan(MasterCardHelpers.CLAN_MALKAVIAN).test(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleMajorBoonPlayWindow(Game game, UUID payerId) {
        if (game == null || payerId == null) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.actionKind() != ActionKind.BLEED
                || action.state() != ActionState.BLOCKS_DECLINED
                || action.bleedAmount() < 1
                || action.optionalBoolean(Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false)
                || payerId.equals(action.actingPlayerId())) {
            return false;
        }
        PlayerView target = action.targetPlayer().orElse(null);
        return target != null && !target.isOusted() && !payerId.equals(target.id());
    }

    private static boolean isEligibleMajorBoonBurnWindow(Game game, View boon, View subject) {
        if (!isActivePermanentControlledBy(game, boon, subject)) {
            return false;
        }
        UUID debtorId = boon.optionalId(Attributes.BOON_DEBTOR).orElse(null);
        if (debtorId == null) {
            return false;
        }
        PlayerView debtor = game.view().player(debtorId);
        if (debtor == null || debtor.isOusted()) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        return action != null
                && action.actionKind() == ActionKind.BLEED
                && action.state() == ActionState.BLOCKS_DECLINED
                && action.bleedAmount() >= 1
                && !action.optionalBoolean(Attributes.BLEED_BURNS_NO_POOL_STILL_SUCCESSFUL, false)
                && action.targetPlayerId().map(subject.id()::equals).orElse(false);
    }

    private static boolean isOtherPlayersReadyMalkavian(Game game, UUID stealerId, View v) {
        return v != null && v.isInPlay() && !v.isAnyContested()
                && !stealerId.equals(v.controllerId())
                && isReady().test(game, v)
                && vampireOfClan(MasterCardHelpers.CLAN_MALKAVIAN).test(game, v);
    }

    private static List<View> otherPlayersReadyMalkavians(Game game, UUID stealerId) {
        return game.views()
                .filter(v -> isOtherPlayersReadyMalkavian(game, stealerId, v))
                .toList();
    }

    private static List<UUID> readyUncontestedMalkavians(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isReady().test(game, v)
                        && vampireOfClan(MasterCardHelpers.CLAN_MALKAVIAN).test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> inPlayMalkavianAntitribu(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && vampireOfClan(CLAN_MALKAVIAN_ANTI).test(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean flipCoinForAlternatePersonality(Game game, View source) {
        String override = source.optionalString(ALTERNATE_PERSONALITY_COIN_OVERRIDE)
                .or(() -> game.view().optionalString(ALTERNATE_PERSONALITY_COIN_OVERRIDE))
                .orElse(null);
        if (override != null && !override.isBlank()) {
            return !"TAILS".equalsIgnoreCase(override.trim());
        }
        return ThreadLocalRandom.current().nextBoolean();
    }

    private static List<UUID> otherActivePlayers(Game game, UUID selfId) {
        List<UUID> clockwise = clockwiseActivePlayers(game, selfId);
        return clockwise.stream().filter(id -> !id.equals(selfId)).toList();
    }

    private static List<UUID> clockwiseActivePlayers(Game game, UUID startId) {
        if (game == null || startId == null || !game.hasView(startId)) {
            return List.of();
        }
        List<UUID> ordered = new ArrayList<>();
        Set<UUID> visited = new java.util.HashSet<>();
        PlayerView cur = game.view().player(startId);
        while (cur != null && visited.add(cur.id())) {
            if (!cur.isOusted()) {
                ordered.add(cur.id());
            }
            cur = cur.prey();
        }
        return ordered;
    }

    private static String encodeUuidList(List<UUID> ids) {
        return ids.stream().map(UUID::toString).collect(Collectors.joining(","));
    }

    private static void resolveMalkavianGameRps(Game game, GameActionView av) {
        GameView gv = game.view();
        String raw = gv.optionalString(Attributes.MALKAVIAN_SUBGAME_STATE).orElse("");
        String[] parts = raw.split("\\|", -1);
        if (parts.length < 5 || !"RPS".equals(parts[0])) {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, (String) null);
            return;
        }
        UUID actorId = UUID.fromString(parts[1]);
        UUID oppId = UUID.fromString(parts[2]);
        int stake = Integer.parseInt(parts[3]);
        String actorThrow = parts[4];
        String choice = av.optionalString(Attributes.OPTION).orElse(OPTION_ROCK).toUpperCase(Locale.ROOT);
        if (actorThrow.isEmpty()) {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, "RPS|" + actorId + "|" + oppId + "|" + stake + "|" + choice);
            StandardGameActions.openFollowUpPrompt(game, MALKAVIAN_GAME_RPS, oppId, oppId, null);
            return;
        }
        if (actorThrow.equals(choice)) {
            int nextStake = stake + 1;
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, "RPS|" + actorId + "|" + oppId + "|" + nextStake + "|");
            StandardGameActions.openFollowUpPrompt(game, MALKAVIAN_GAME_RPS, actorId, actorId, null);
            return;
        }
        gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, (String) null);
        boolean actorWins = rpsBeats(actorThrow, choice);
        PlayerView winner = gv.player(actorWins ? actorId : oppId);
        PlayerView loser = gv.player(actorWins ? oppId : actorId);
        if (winner != null && loser != null && !winner.isOusted() && !loser.isOusted()) {
            int stolen = Math.min(loser.pool(), stake);
            if (stolen > 0) {
                StandardGameActions.payPool(game, loser, stolen);
                MasterCardHelpers.gainPool(winner, stolen);
            }
            GameEventHandler.enqueueCheckGameState(game);
        }
        game.reconcile();
    }

    private static boolean rpsBeats(String a, String b) {
        return (OPTION_ROCK.equals(a) && OPTION_SCISSORS.equals(b))
                || (OPTION_PAPER.equals(a) && OPTION_ROCK.equals(b))
                || (OPTION_SCISSORS.equals(a) && OPTION_PAPER.equals(b));
    }

    private static void resolveMalkavianPrankHold(Game game, GameActionView av) {
        GameView gv = game.view();
        String raw = gv.optionalString(Attributes.MALKAVIAN_SUBGAME_STATE).orElse("");
        String[] parts = raw.split("\\|", -1);
        if (parts.length < 5 || !"PRANK".equals(parts[0])) {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, (String) null);
            return;
        }
        UUID actorId = UUID.fromString(parts[1]);
        int idx = Integer.parseInt(parts[2]);
        List<UUID> opponents = MasterCardHelpers.parseUuidList(parts[3]);
        int held = Math.clamp(av.optionalInteger(Attributes.AMOUNT, 1), 1, 4);
        String nums = parts[4].isEmpty() ? String.valueOf(held) : parts[4] + "," + held;
        int nextIdx = idx + 1;
        if (nextIdx < opponents.size()) {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE,
                    "PRANK|" + actorId + "|" + nextIdx + "|" + parts[3] + "|" + nums);
            UUID nextOpp = opponents.get(nextIdx);
            StandardGameActions.openFollowUpPrompt(game, MALKAVIAN_PRANK_HOLD, nextOpp, nextOpp, null);
        } else {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE,
                    "PRANK_GUESS|" + actorId + "|0|" + parts[3] + "|" + nums);
            StandardGameActions.openFollowUpPrompt(game, MALKAVIAN_PRANK_GUESS, actorId, actorId, null);
        }
    }

    private static void resolveMalkavianPrankGuess(Game game, GameActionView av) {
        GameView gv = game.view();
        String raw = gv.optionalString(Attributes.MALKAVIAN_SUBGAME_STATE).orElse("");
        String[] parts = raw.split("\\|", -1);
        if (parts.length < 5 || !"PRANK_GUESS".equals(parts[0])) {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, (String) null);
            return;
        }
        UUID actorId = UUID.fromString(parts[1]);
        int idx = Integer.parseInt(parts[2]);
        List<UUID> opponents = MasterCardHelpers.parseUuidList(parts[3]);
        String[] numTokens = parts[4].split(",");
        int guess = Math.clamp(av.optionalInteger(Attributes.AMOUNT, 1), 1, 4);
        if (idx < opponents.size() && idx < numTokens.length) {
            int secret = Math.clamp(Integer.parseInt(numTokens[idx].trim()), 1, 4);
            PlayerView actor = gv.player(actorId);
            PlayerView opp = gv.player(opponents.get(idx));
            if (actor != null && !actor.isOusted() && opp != null && !opp.isOusted()) {
                if (guess == secret) {
                    int stolen = Math.min(opp.pool(), secret);
                    if (stolen > 0) {
                        StandardGameActions.payPool(game, opp, stolen);
                        MasterCardHelpers.gainPool(actor, stolen);
                    }
                } else {
                    MasterCardHelpers.gainPool(opp, secret);
                }
            }
        }
        int nextIdx = idx + 1;
        if (nextIdx < opponents.size()) {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE,
                    "PRANK_GUESS|" + actorId + "|" + nextIdx + "|" + parts[3] + "|" + parts[4]);
            StandardGameActions.openFollowUpPrompt(game, MALKAVIAN_PRANK_GUESS, actorId, actorId, null);
        } else {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, (String) null);
            GameEventHandler.enqueueCheckGameState(game);
            game.reconcile();
        }
    }

    private static List<UUID> controlledInPlayCards(Game game, UUID controllerId, UUID excludeId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && controllerId.equals(v.controllerId())
                        && (v.type() == EntityType.CARD || v.type() == EntityType.MINION)
                        && (excludeId == null || !excludeId.equals(v.id())))
                .map(View::id)
                .toList();
    }

    private static void resolveMalkavianAuctionBid(Game game, GameActionView av) {
        GameView gv = game.view();
        String raw = gv.optionalString(Attributes.MALKAVIAN_SUBGAME_STATE).orElse("");
        String[] parts = raw.split("\\|", -1);
        if (parts.length < 7 || !"AUCTION".equals(parts[0])) {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, (String) null);
            return;
        }
        UUID sellerId = UUID.fromString(parts[1]);
        UUID targetId = UUID.fromString(parts[2]);
        int highBid = Integer.parseInt(parts[3]);
        UUID highBidderId = parts[4].isEmpty() ? null : UUID.fromString(parts[4]);
        Map<UUID, Integer> bids = parseBidMap(parts[5]);
        Set<UUID> passers = new LinkedHashSet<>(MasterCardHelpers.parseUuidList(parts[6]));

        UUID bidderId = av.controllerId();
        PlayerView bidder = gv.player(bidderId);
        int maxBid = bidder != null ? Math.max(0, bidder.pool()) : 0;
        int submitted = Math.clamp(av.optionalInteger(Attributes.AMOUNT, 0), 0, maxBid);
        if (submitted > highBid) {
            highBid = submitted;
            highBidderId = bidderId;
            bids.put(bidderId, submitted);
            passers.clear();
        } else {
            passers.add(bidderId);
        }
        gv.set(Attributes.MALKAVIAN_SUBGAME_STATE,
                "AUCTION|" + sellerId + "|" + targetId + "|" + highBid + "|"
                        + (highBidderId != null ? highBidderId : "") + "|"
                        + encodeBidMap(bids) + "|"
                        + encodeUuidList(new ArrayList<>(passers)));
        advanceMalkavianAuction(game, bidderId, false);
    }

    private static void advanceMalkavianAuction(Game game, UUID fromPlayerId, boolean includeFrom) {
        GameView gv = game.view();
        String raw = gv.optionalString(Attributes.MALKAVIAN_SUBGAME_STATE).orElse("");
        String[] parts = raw.split("\\|", -1);
        if (parts.length < 7 || !"AUCTION".equals(parts[0])) {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, (String) null);
            return;
        }
        UUID sellerId = UUID.fromString(parts[1]);
        UUID targetId = UUID.fromString(parts[2]);
        int highBid = Integer.parseInt(parts[3]);
        UUID highBidderId = parts[4].isEmpty() ? null : UUID.fromString(parts[4]);
        Map<UUID, Integer> bids = parseBidMap(parts[5]);
        Set<UUID> passers = new LinkedHashSet<>(MasterCardHelpers.parseUuidList(parts[6]));

        if (!game.hasView(targetId) || !game.getView(targetId).isInPlay()) {
            gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, (String) null);
            return;
        }
        List<UUID> order = clockwiseActivePlayers(game, fromPlayerId);
        int start = includeFrom ? 0 : 1;
        for (int i = start; i < order.size(); i++) {
            UUID cand = order.get(i);
            if (cand.equals(sellerId) || cand.equals(highBidderId) || passers.contains(cand)) {
                continue;
            }
            PlayerView candPlayer = gv.player(cand);
            if (candPlayer != null && !candPlayer.isOusted() && candPlayer.pool() > highBid) {
                StandardGameActions.openFollowUpPrompt(game, MALKAVIAN_AUCTION_BID, cand, cand, null);
                return;
            }
            passers.add(cand);
        }
        finalizeMalkavianAuction(game, sellerId, targetId, highBidderId, bids);
    }

    private static void finalizeMalkavianAuction(
            Game game, UUID sellerId, UUID targetId, UUID highBidderId, Map<UUID, Integer> bids) {
        GameView gv = game.view();
        gv.set(Attributes.MALKAVIAN_SUBGAME_STATE, (String) null);
        if (highBidderId == null || bids.isEmpty()) {
            game.reconcile();
            return;
        }
        PlayerView seller = gv.player(sellerId);
        PlayerView winner = gv.player(highBidderId);
        List<Map.Entry<UUID, Integer>> topTwo = bids.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .sorted(Map.Entry.<UUID, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(2)
                .toList();
        for (Map.Entry<UUID, Integer> entry : topTwo) {
            PlayerView payer = gv.player(entry.getKey());
            if (payer != null && !payer.isOusted()) {
                int paid = Math.min(payer.pool(), entry.getValue());
                if (paid > 0) {
                    StandardGameActions.payPool(game, payer, paid);
                    if (seller != null && !seller.isOusted()) {
                        MasterCardHelpers.gainPool(seller, paid);
                    }
                }
            }
        }
        GameEventHandler.enqueueCheckGameState(game);
        if (winner != null && !winner.isOusted() && game.hasView(targetId)) {
            View target = game.getView(targetId);
            boolean wasAttachedToMinion = target.attachedTo()
                    .map(h -> isMinion().test(game, h))
                    .orElse(false);
            StandardGameActions.transferPermanentControl(game, target, winner);
            if (wasAttachedToMinion && isReattachableMinionCard(target)) {
                target.set(Attributes.ATTACHED_TO, (UUID) null);
                List<UUID> hosts = readyControlledMinions(game, winner.id());
                if (!hosts.isEmpty()) {
                    StandardGameActions.openFollowUpPrompt(
                            game, MALKAVIAN_AUCTION_REATTACH, winner.id(), winner.id(), null,
                            Map.of(Attributes.TARGET_CARD, target.id().toString()));
                } else {
                    StandardGameActions.burnPermanentToAshHeap(game, target);
                }
            }
        }
        game.reconcile();
    }

    private static boolean isReattachableMinionCard(View card) {
        return card.optionalCard()
                .map(c -> MasterCardHelpers.hasCardType(c, TYPE_EQUIPMENT)
                        || MasterCardHelpers.hasCardType(c, TYPE_RETAINER)
                        || c.isLocation())
                .orElse(false);
    }

    private static Map<UUID, Integer> parseBidMap(String raw) {
        Map<UUID, Integer> map = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return map;
        }
        for (String entry : raw.split(",")) {
            int eq = entry.indexOf('=');
            if (eq > 0) {
                try {
                    map.put(UUID.fromString(entry.substring(0, eq).trim()),
                            Integer.parseInt(entry.substring(eq + 1).trim()));
                } catch (IllegalArgumentException ignored) {
                    // ignore malformed entry
                }
            }
        }
        return map;
    }

    private static String encodeBidMap(Map<UUID, Integer> map) {
        return map.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(","));
    }

    private static List<UUID> readyControlledMinions(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && controllerId.equals(v.controllerId())
                        && isMinion().test(game, v)
                        && isReady().test(game, v))
                .map(View::id)
                .toList();
    }

    private static Optional<View> resolveMasqueradeEndangeredHunter(Game game) {
        if (game == null) {
            return Optional.empty();
        }
        GameView gv = game.view();
        UUID pendingId = gv.optionalId(Attributes.MASQUERADE_ENDANGERED_PENDING).orElse(null);
        int pendingAmt = gv.optionalInteger(Attributes.MASQUERADE_ENDANGERED_AMOUNT, 0);
        if (pendingId != null && pendingAmt > 0 && game.hasView(pendingId)) {
            View hunter = game.getView(pendingId);
            if (hunter.isInPlay() && !hunter.isAnyContested() && isVampire().test(game, hunter)) {
                return Optional.of(hunter);
            }
        }
        ActionView action = gv.currentAction().orElse(null);
        if (action != null
                && action.actionKind() == ActionKind.HUNT
                && (action.state() == ActionState.BLOCKS_DECLINED || action.state() == ActionState.POST_ACTION)
                && !action.optionalBoolean(Attributes.PREVENT_HUNT_BLOOD_GAIN, false)
                && action.huntAmount() > 0) {
            View actor = action.actingMinion();
            if (actor != null && actor.isInPlay() && !actor.isAnyContested() && isVampire().test(game, actor)) {
                return Optional.of(actor);
            }
        }
        return Optional.empty();
    }

    private static List<UUID> inPlayVampires(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> lockedReadyControlledVampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && controllerId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && v.optionalBoolean(Attributes.LOCKED, false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleMinionTapTargets(Game game, PlayerView player, String cardId) {
        Card card = game.cards().byId(cardId);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && player.id().equals(v.controllerId())
                        && isVampire().test(game, v)
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && hasBlood(1).test(game, v)
                        && canAffordMinionTapTarget(game, player, card, v))
                .map(View::id)
                .toList();
    }

    private static boolean canAffordMinionTapTarget(Game game, PlayerView player, Card card, View target) {
        boolean hasSecureHaven = target.attachedViews().stream().anyMatch(att -> isActiveInPlayPermanent(game, att)
                && CARD_SECURE_HAVEN.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        int villeins = CardCostCalculator.countControlledActiveVilleins(game, player.id());
        int surcharge = (hasSecureHaven ? 1 : 0) + villeins;
        CostModifier.CostContext ctx = new CostModifier.CostContext(
                game, card, null, GameActionType.MASTER, null, player, null,
                0, 0, 0, surcharge, 0, 0);
        return CardCostCalculator.canPayEffectiveCost(ctx);
    }

    private static Optional<View> resolveMinorBoonTarget(Game game, UUID creditorId) {
        if (game == null || creditorId == null) {
            return Optional.empty();
        }
        UUID pendingId = game.view().optionalId(Attributes.MINOR_BOON_TORPOR_PENDING).orElse(null);
        if (pendingId == null || !game.hasView(pendingId)) {
            return Optional.empty();
        }
        View target = game.getView(pendingId);
        if (!target.isInPlay() || target.isAnyContested()
                || !isVampire().test(game, target)
                || creditorId.equals(target.controllerId())) {
            return Optional.empty();
        }
        return Optional.of(target);
    }

    private static UUID minorBoonCreditorId(View source) {
        return source.optionalId(Attributes.BOON_CREDITOR).orElseGet(source::controllerId);
    }

    private static List<UUID> readyUnlockedUncontestedMinions(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && isReadyAndUnlocked().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> scarceVampiresInPlay(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && isVampire().test(game, v)
                        && isScarce().test(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isMithras(View v) {
        return v != null && v.optionalCard()
                .map(c -> "201001".equals(c.id())
                        || "201645".equals(c.id())
                        || MITHRAS_NAME.equalsIgnoreCase(c.name())
                        || (c.name() != null && c.name().regionMatches(true, 0, MITHRAS_NAME + " ", 0,
                                MITHRAS_NAME.length() + 1)))
                .orElse(false);
    }

    private static boolean controlsMithras(Game game, UUID controllerId) {
        return game.views().anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                && controllerId.equals(v.controllerId())
                && isVampire().test(game, v)
                && isMithras(v));
    }

    private static List<UUID> cryptMithrasIds(Game game, UUID playerId) {
        PlayerView p = game.view().player(playerId);
        if (p == null) {
            return List.of();
        }
        return p.crypt().stream()
                .filter(MasterShard4StubHelpersM::isMithras)
                .map(View::id)
                .toList();
    }

    private static boolean isMithraicMysteriesCardOrMember(View v) {
        return v != null && (v.booleanValue(Attributes.MITHRAIC_MYSTERIES, false).value()
                || v.optionalCard()
                .map(c -> c.hasSubtype(SUBTYPE_MITHRAIC_MYSTERIES))
                .orElse(false));
    }

    private static List<UUID> controlledMithrasOrMemberIds(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && isVampire().test(game, v)
                        && (isMithras(v) || isMithraicMysteriesCardOrMember(v)))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleMithraicCultistHosts(Game game, UUID controllerId, String cardId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && controllerId.equals(v.controllerId())
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && isVampire().test(game, v)
                        && !isMithras(v)
                        && StandardGameActions.countAttachedCards(v, cardId) == 0)
                .map(View::id)
                .toList();
    }

    private static boolean isActionDirectedAtMithrasOrMithraicMysteries(Game game, ActionView action) {
        for (String attr : List.of(Attributes.TARGET_MINION, Attributes.TARGET_CARD, Attributes.TARGET)) {
            UUID tid = action.optionalId(attr).orElse(null);
            if (tid != null && game.hasView(tid)) {
                View target = game.getView(tid);
                if (isMithras(target) || isMithraicMysteriesCardOrMember(target)) {
                    return true;
                }
            }
        }
        return action.sourceCard()
                .filter(src -> isMithras(src) || isMithraicMysteriesCardOrMember(src))
                .isPresent();
    }

    private static boolean isOperationAntigen(View v) {
        if (v == null) {
            return false;
        }
        if (v.booleanValue(Attributes.OPERATION_ANTIGEN, false).value()) {
            return true;
        }
        return v.optionalCard()
                .map(c -> c.hasSubtype(SUBTYPE_OPERATION_ANTIGEN)
                        || (c.name() != null && c.name().contains(SUBTYPE_OPERATION_ANTIGEN)))
                .orElse(false);
    }

    private static List<UUID> eligibleOpponentReadyVampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && !controllerId.equals(v.controllerId())
                        && isVampire().test(game, v)
                        && isReady().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> controlledOperationAntigenAllies(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && controllerId.equals(v.controllerId())
                        && isAlly().test(game, v)
                        && isReady().test(game, v)
                        && isOperationAntigen(v))
                .map(View::id)
                .toList();
    }

    private static int startingLifeOf(View ally) {
        return ally.optionalInteger(Attributes.STARTING_LIFE)
                .orElseGet(() -> ally.optionalCard()
                        .map(c -> c.get(Card.LIFE))
                        .filter(s -> s != null && !s.isBlank())
                        .map(s -> {
                            try {
                                return Integer.parseInt(s.trim());
                            } catch (NumberFormatException ignored) {
                                return 1;
                            }
                        })
                        .orElse(1));
    }

    private static boolean isActionCardType(Card card) {
        return card != null && (MasterCardHelpers.hasCardType(card, TYPE_ACTION)
                || MasterCardHelpers.hasCardType(card, TYPE_POLITICAL_ACTION)
                || MasterCardHelpers.hasCardType(card, TYPE_ALLY)
                || MasterCardHelpers.hasCardType(card, TYPE_EQUIPMENT)
                || MasterCardHelpers.hasCardType(card, TYPE_RETAINER));
    }

    private static boolean isActionCardTargetingControlledOperationAntigen(Game game, UUID controllerId) {
        return isActionCardTargetingControlledOperationAntigen(
                game, game.view().currentGameAction().orElse(null), controllerId);
    }

    private static boolean isActionCardTargetingControlledOperationAntigen(
            Game game, GameActionView current, UUID controllerId) {
        if (current == null || current.definition().type() != GameActionType.ACTION) {
            return false;
        }
        Card played = current.provider().flatMap(View::optionalCard).orElse(null);
        if (!isActionCardType(played)) {
            return false;
        }
        for (String attr : List.of(Attributes.TARGET_MINION, Attributes.TARGET_CARD, Attributes.TARGET)) {
            UUID tid = current.optionalId(attr).orElse(null);
            if (tid != null && game.hasView(tid)) {
                View target = game.getView(tid);
                if (target.isInPlay()
                        && controllerId.equals(target.controllerId())
                        && isOperationAntigen(target)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isMonasteryStealthWindow(Game game, UUID controllerId) {
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.BLOCK_ATTEMPT
                || !action.impulsePlayerId().map(controllerId::equals).orElse(false)) {
            return false;
        }
        View actor = action.actingMinion();
        return actor != null
                && !actor.isAnyContested()
                && isVampire().test(game, actor)
                && MasterCardHelpers.capacityOf(actor) >= 8;
    }

    private static boolean hasAttachedCard(Game game, View host, String cardId) {
        return host != null && host.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static List<UUID> eligibleMundaneHosts(Game game) {
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && isVampire().test(game, v)
                        && hasSect(Sect.LAIBON).test(game, v)
                        && !hasAttachedCard(game, v, CARD_ORUN)
                        && !hasAttachedCard(game, v, CARD_MUNDANE))
                .map(View::id)
                .toList();
    }

    private static boolean cardRequiresVampireDiscipline(Card card) {
        for (String disc : Disciplines.VAMPIRE_DISCIPLINES) {
            if (MasterCardHelpers.requiresDiscipline(card, disc)) {
                return true;
            }
        }
        return false;
    }

    private static boolean cardRequiresDisciplineOrVirtue(Card card) {
        if (cardRequiresVampireDiscipline(card)) {
            return true;
        }
        for (String virtue : VIRTUE_NAMES) {
            if (MasterCardHelpers.requiresDiscipline(card, virtue)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCancelableDisciplineOrVirtueActionByNonOrun(Game game) {
        return isCancelableDisciplineOrVirtueActionByNonOrun(game, game.view().currentGameAction().orElse(null));
    }

    private static boolean isCancelableDisciplineOrVirtueActionByNonOrun(Game game, GameActionView current) {
        if (current == null || current.definition().type() != GameActionType.ACTION) {
            return false;
        }
        Card played = current.provider().flatMap(View::optionalCard).orElse(null);
        if (!isActionCardType(played) || !cardRequiresDisciplineOrVirtue(played)) {
            return false;
        }
        View subject = current.subject().orElse(null);
        return subject != null && isMinion().test(game, subject) && !hasAttachedCard(game, subject, CARD_ORUN);
    }
}
