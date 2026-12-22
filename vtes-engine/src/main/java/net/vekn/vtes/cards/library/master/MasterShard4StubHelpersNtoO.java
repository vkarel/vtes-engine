package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.currentActionType;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasMasterAction;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;

/**
 * Standalone N–O Master card implementations and audit remediations for
 * {@link MasterCardsItoO} ({@code 101267 Necromancy} through
 * {@code 101341 Oxford University, England}).
 * <p>
 * Covers all 18 N–O Master cards (#82–#99 in the Master Shard 4 audit):
 * {@code 101267}, {@code 101277}, {@code 101278}, {@code 101294}, {@code 101295}, {@code 101298},
 * {@code 101300}, {@code 101303}, {@code 101308}, {@code 101310}, {@code 102277}, {@code 101311},
 * {@code 101312}, {@code 101326}, {@code 101331}, {@code 101335}, {@code 101336}, and
 * {@code 101341}.
 */
public final class MasterShard4StubHelpersNtoO {

    /**
     * Follow-up prompt game action identifier used for clockwise simultaneous equipment
     * rearrangement during {@code Nod} ({@code 101295}, {@code [ANK 20190617-1]}).
     */
    public static final String NOD_REARRANGE = "101295:rearrange";

    /**
     * Follow-up prompt game action identifier used during the host's controller's unlock phase
     * for {@code Obsession} ({@code 101311}): burn 1 blood to unlock or burn the vampire.
     */
    public static final String OBSESSION_UNLOCK_CHOICE = "101311:unlock_choice";

    /**
     * Option value chosen in {@link #OBSESSION_UNLOCK_CHOICE} to burn 1 blood and unlock.
     */
    public static final String OPT_OBSESSION_BURN_BLOOD = "BURN_BLOOD";

    /**
     * Option value chosen in {@link #OBSESSION_UNLOCK_CHOICE} to burn the host vampire.
     */
    public static final String OPT_OBSESSION_BURN_VAMPIRE = "BURN_VAMPIRE";

    private static final String CARD_AYE = "100120";
    private static final String CARD_ORUN = "101331";

    private static final String CLAN_BANU_HAQIM = "Banu Haqim";
    private static final String CLAN_BRUJAH = "Brujah";
    private static final String CLAN_BRUJAH_ANTITRIBU = "Brujah antitribu";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_NOSFERATU = "Nosferatu";
    private static final String CLAN_NOSFERATU_ANTITRIBU = "Nosferatu antitribu";
    private static final String CLAN_TOREADOR = "Toreador";
    private static final String CLAN_TOREADOR_ANTITRIBU = "Toreador antitribu";

    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String ERR_OATH_OF_LOYALTY_BLEED = "This Banu Haqim cannot attempt to bleed the Oath of Loyalty holder";
    private static final String SUBTYPE_MORTAL = "Mortal";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String TYPE_EQUIPMENT = "Equipment";
    private static final String TYPE_EVENT = "Event";

    private static final String NOD_REMAINING_PLAYERS_ATTR = "nodRemainingPlayers";
    private static final String NOD_ACTIVE_PLAYER_ATTR = "nodActivePlayer";
    private static final String NOD_EQUIP_QUEUE_ATTR = "nodEquipQueue";
    private static final String NOD_ASSIGNMENTS_ATTR = "nodAssignments";

    private static final String OBSESSION_QUEUE_ATTR = "obsessionUnlockQueue";
    private static final String ORUN_BURNED_FOR_ACTION_ATTR = "orunBurnedForAction";

    private MasterShard4StubHelpersNtoO() {
    }

    /**
     * Builds {@code Necromancy} ({@code 101267}): Discipline master; put on a vampire without
     * superior Necromancy for {@code +1} level of {@code [nec]} and {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder necromancy(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Necromancy")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("nec")
                .gameAction(StandardGameActions.disciplineMaster("nec"));
    }

    /**
     * Builds {@code New Carthage} ({@code 101277}): Brujah unique location, cost 3 pool; titled
     * Brujah get {@code +1} bleed and {@code +1} vote; Ventrue get {@code -1} vote
     * ({@code [LSJ 20050221-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder newCarthage(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("New Carthage")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_BRUJAH)
                .poolCost(3)
                .actionModifier(LibraryActionModifiers.newCarthageBleedBonus())
                .referendumModifier(LibraryActionModifiers.newCarthageVoteModifier())
                .gameAction(StandardGameActions.locationPlay(3, controlsReadyClan(Clan.BRUJAH)));
    }

    /**
     * Builds {@code New in Town} ({@code 101278}): unique master; put on any ready vampire with
     * capacity below 8 who was moved to the ready region in any Methuselah's influence phase since
     * your last turn ({@code [LSJ 20020429]}); attached vampire gets {@code -1} stealth and may
     * burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder newInTown(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("New in Town")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .attributeEffect(NumericAttributeEffect.delta(Attributes.STEALTH, -1, "New in Town (-1 stealth)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(v -> isEligibleNewInTownTarget(game, v, player.id())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire with capacity below 8 moved to ready since your last turn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isEligibleNewInTownTarget(av.game(), v, av.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> isEligibleNewInTownTarget(game, v, av.controllerId()))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            MasterCardHelpers.attachMasterToView(game, av, target, null);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn New in Town")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .filter(src -> src.isInPlay() && !src.isAnyContested())
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Nocturn Theater} ({@code 101294}): unique location, cost 2 pool; during your
     * unlock phase, lock this card and a ready vampire you control to lock a minion controlled by
     * your prey; any titled vampire can burn this card as a directed action
     * ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nocturnTheater(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Nocturn Theater")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_prey_minion")
                        .name("Nocturn Theater: Lock Prey Minion")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isNocturnTheaterLockUsable(game, provider, subject))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose a ready unlocked vampire you control to lock for Nocturn Theater")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyUnlockedControlledVampires(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked minion controlled by your prey to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyUnlockedPreyMinions(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveNocturnTheaterLock(game, av)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Nocturn Theater",
                        allOf(isVampire(), isTitled()),
                        0,
                        true,
                        true,
                        null));
    }

    /**
     * Builds {@code Nod} ({@code 101295}): Master: trifle; beginning with you and going clockwise
     * once around the table, each Methuselah can simultaneously rearrange the equipment on his or
     * her ready minions ({@code [ANK 20190617-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nod(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Nod")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .evaluate((game, av) -> {
                            UUID starterId = av.controllerId();
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            List<UUID> clockwise = clockwiseActivePlayers(game, starterId);
                            GameView gv = game.view();
                            clearNodState(gv);
                            gv.set(NOD_REMAINING_PLAYERS_ATTR, encodeUuidList(clockwise));
                            advanceNodToNextPlayer(game);
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(NOD_REARRANGE)
                        .name("Nod: Rearrange Equipment on Ready Minions")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose which ready minion receives this equipment for Nod")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> nodDestinationCandidates(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveNodEquipmentChoice(game, av)));
    }

    /**
     * Builds {@code Nosferatu Hosting} ({@code 101298}): Nosferatu master, cost 1 pool; put in
     * play; you may use a master phase action to privately look at one vampire in another
     * Methuselah's uncontrolled region; any non-Toreador minion may burn this card as a directed
     * action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nosferatuHosting(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Nosferatu Hosting")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_NOSFERATU)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.NOSFERATU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Nosferatu Hosting: Look at Opponent's Uncontrolled Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                hasMasterAction(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && isNotInCancelOrPayCost(game)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !otherPlayersUncontrolledVampires(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an uncontrolled vampire controlled by another Methuselah to look at")
                                .entityTypes(EntityType.CARD, EntityType.UNCONTROLLED)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> otherPlayersUncontrolledVampires(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveNosferatuHostingPeek(game, av)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn",
                        "Burn Nosferatu Hosting",
                        allOf(isMinion(), not(hasClan(Clan.TOREADOR))),
                        0,
                        false,
                        false,
                        null));
    }

    /**
     * Builds {@code Nosferatu Kingdom} ({@code 101300}): Nosferatu antitribu unique location,
     * cost 2 pool; during your influence phase, lock to move 1 blood from the blood bank to a
     * Nosferatu antitribu in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nosferatuKingdom(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.uncontrolledBloodLocation(
                id,
                "Nosferatu Kingdom",
                CLAN_NOSFERATU_ANTITRIBU,
                2,
                CLAN_NOSFERATU_ANTITRIBU,
                null,
                true);
    }

    /**
     * Builds {@code Not to Be} ({@code 101303}): Master: out-of-turn, cost 1 pool; cancel an Event
     * card as it is played (no cost is paid; {@code [ANK 20190104]}) and put this card in play;
     * during your master phase you get {@code +1} master phase action; during your discard phase
     * you get {@code -1} discard phase action and this card is burned.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder notToBe(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Not to Be")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .cancelWindow()
                        .assignable(isPlayer())
                        .usable(allOf(
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                currentActionType(GameActionType.EVENT),
                                (game, subject) -> isCancelableEventCard(game)))
                        .usable(canPayCardPool(1))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            game.reconcile();
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":extra_master_action")
                        .name("Not to Be: +1 Master Phase Action")
                        .onPhaseBegin(Phase.MASTER)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActiveInPlayPermanent(game, card))
                                .ifPresent(card -> trigger.subject(game)
                                        .map(v -> v.as(PlayerView.class))
                                        .filter(p -> !p.isOusted())
                                        .ifPresent(player -> player.set(
                                                Attributes.MASTER_ACTIONS,
                                                player.masterActions() + 1)))))
                .trigger(TriggerDefinitionBuilder.create(id + ":discard_penalty_and_burn")
                        .name("Not to Be: -1 Discard Phase Action and Burn")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(card -> isActiveInPlayPermanent(game, card))
                                .ifPresent(card -> {
                                    trigger.subject(game)
                                            .map(v -> v.as(PlayerView.class))
                                            .filter(p -> !p.isOusted())
                                            .ifPresent(player -> player.set(
                                                    Attributes.DISCARD_ACTIONS,
                                                    Math.max(0, player.discardActions() - 1)));
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code Oath of Loyalty} ({@code 101308}): put on a ready or torpor Banu Haqim
     * controlled by another Methuselah; that Banu Haqim cannot attempt to bleed you; another Banu
     * Haqim can burn this card as a directed action ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder oathOfLoyalty(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Oath of Loyalty")
                .type(MasterCardHelpers.MASTER_TYPE)
                .actionModifier(new ActionModifier() {
                    @Override
                    public Optional<String> actionDefinitionProhibitionReason(
                            Game game, View source, View actingMinion, String actionDefId) {
                        if (game == null || source == null || actingMinion == null
                                || !Optional.of(actingMinion.id()).equals(source.attachedToId())
                                || !isActiveInPlayPermanent(game, source)) {
                            return Optional.empty();
                        }
                        UUID protectedPlayerId = source.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                        if (protectedPlayerId == null || !StandardGameActions.BLEED.equals(actionDefId)) {
                            return Optional.empty();
                        }
                        PlayerView actorCtrl = game.view().player(actingMinion.controllerId());
                        UUID preyId = actorCtrl != null && actorCtrl.prey() != null ? actorCtrl.prey().id() : null;
                        if (protectedPlayerId.equals(preyId)) {
                            return Optional.of(ERR_OATH_OF_LOYALTY_BLEED);
                        }
                        return Optional.empty();
                    }

                    @Override
                    public Optional<String> validateActionAnnouncement(
                            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
                        if (game == null || action == null || source == null || actingMinion == null
                                || action.actionKind() != ActionKind.BLEED
                                || !Optional.of(actingMinion.id()).equals(source.attachedToId())
                                || !isActiveInPlayPermanent(game, source)) {
                            return Optional.empty();
                        }
                        UUID protectedPlayerId = source.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                        if (protectedPlayerId == null) {
                            return Optional.empty();
                        }
                        UUID targetPlayerId = action.effectiveTargetPlayerId()
                                .or(action::targetPlayerId)
                                .orElseGet(() -> {
                                    PlayerView actorCtrl = actingPlayerId != null && game.hasView(actingPlayerId)
                                            ? game.view().player(actingPlayerId)
                                            : null;
                                    return actorCtrl != null && actorCtrl.prey() != null ? actorCtrl.prey().id() : null;
                                });
                        if (protectedPlayerId.equals(targetPlayerId)) {
                            return Optional.of(ERR_OATH_OF_LOYALTY_BLEED);
                        }
                        return Optional.empty();
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(v -> isOtherPlayersBanuHaqim(game, v, player.id())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Banu Haqim controlled by another Methuselah for Oath of Loyalty")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isOtherPlayersBanuHaqim(av.game(), v, av.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> isOtherPlayersBanuHaqim(game, v, av.controllerId()))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            MasterCardHelpers.attachMasterToView(
                                    game,
                                    av,
                                    target,
                                    card -> card.set(Attributes.TARGET_PLAYER, av.controllerId()));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Oath of Loyalty")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .requiredClans(CLAN_BANU_HAQIM)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .filter(src -> src.isInPlay() && !src.isAnyContested())
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), vampireOfClan(Clan.BANU_HAQIM)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Obfuscate} ({@code 101310}): Discipline master; put on a vampire without
     * superior Obfuscate for {@code +1} level of {@code [obf]} and {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder obfuscate(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Obfuscate")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("obf")
                .gameAction(StandardGameActions.disciplineMaster("obf"));
    }

    /**
     * Builds {@code Oblivion} ({@code 102277}): Discipline master; put on a vampire without
     * superior Oblivion for {@code +1} level of {@code [obl]} and {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder oblivion(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Oblivion")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("obl")
                .gameAction(StandardGameActions.disciplineMaster("obl"));
    }

    /**
     * Builds {@code Obsession} ({@code 101311}): Master, cost 2 pool; put on a ready Toreador
     * antitribu; the vampire does not unlock as normal; during his or her controller's unlock
     * phase, he or she burns 1 blood to unlock or is burned; if the vampire goes into torpor,
     * this card is burned.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder obsession(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> readyToreadorAnti = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && vampireOfClan(Clan.TOREADOR_ANTITRIBU).test(game, v);

        return CardBuilder.create(id)
                .name("Obsession")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(
                        Attributes.SKIP_NORMAL_UNLOCK,
                        "Does not unlock as normal (Obsession)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable(existsViewMatching(readyToreadorAnti))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Toreador antitribu for Obsession")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> readyToreadorAnti.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> readyToreadorAnti.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(OBSESSION_UNLOCK_CHOICE)
                        .name("Obsession: Burn 1 Blood to Unlock or Burn Vampire")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn 1 blood to unlock or burn the vampire for Obsession")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(
                                                OPT_OBSESSION_BURN_BLOOD,
                                                "Burn 1 blood to unlock"),
                                        new ArgumentPromptSpec.OptionItem(
                                                OPT_OBSESSION_BURN_VAMPIRE,
                                                "Burn the vampire")))
                                .build())
                        .evaluate((game, av) -> resolveObsessionUnlockChoice(game, av)))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_trigger")
                        .name("Obsession: Unlock Phase Burn 1 Blood or Burn Vampire")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(obs -> isActiveInPlayPermanent(game, obs))
                                .ifPresent(obs -> {
                                    View host = obs.attachedTo().orElse(null);
                                    if (host == null
                                            || !host.isInPlay()
                                            || host.isAnyContested()
                                            || !isReady().test(game, host)) {
                                        return;
                                    }
                                    UUID activeId = context.subjectId();
                                    if (activeId == null || !activeId.equals(host.controllerId())) {
                                        return;
                                    }
                                    enqueueObsessionUnlock(game, obs.id());
                                    advanceObsessionUnlockQueue(game, null);
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":torpor_burn")
                        .name("Obsession: Burn When Host Enters Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(obs -> isActiveInPlayPermanent(game, obs))
                                .ifPresent(obs -> {
                                    if (obs.attachedToId().map(hid -> hid.equals(context.subjectId())).orElse(false)) {
                                        StandardGameActions.burnPermanentToAshHeap(game, obs);
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":torpor_state_check")
                        .name("Obsession: Burn If Host Is in Torpor")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(obs -> isActiveInPlayPermanent(game, obs))
                                .ifPresent(obs -> obs.attachedTo()
                                        .filter(host -> host.optionalEnum(Attributes.REGION, Region.class, null)
                                                == Region.TORPOR)
                                        .ifPresent(host -> StandardGameActions.burnPermanentToAshHeap(game, obs)))));
    }

    /**
     * Builds {@code Obtenebration} ({@code 101312}): Discipline master; put on a vampire without
     * superior Obtenebration for {@code +1} level of {@code [obt]} and {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder obtenebration(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Obtenebration")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("obt")
                .gameAction(StandardGameActions.disciplineMaster("obt"));
    }

    /**
     * Builds {@code Opium Den} ({@code 101326}): Ministry unique location, cost 1 pool; lock to
     * give a Ministry you control {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder opiumDen(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Opium Den")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_MINISTRY)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.MINISTRY)))
                .providedGameAction(MasterLocationActions.locationStealthUse(
                        id + ":use",
                        "Opium Den",
                        hasClan(Clan.MINISTRY),
                        true));
    }

    /**
     * Builds {@code Orun} ({@code 101331}): Master: trifle; put on a Laibon; effects apply only
     * while host is Laibon ({@code [ANK 20221208]}); grants stacking {@code +2} effective capacity
     * against opponent cards (wired in {@link CardRequirements#effectiveCapacityForCardController}
     * per {@code [LSJ 20051110]}/{@code [LSJ 20051204]}); grants {@code +1} vote per 3 active
     * Oruns ({@code [LSJ 20090623]}); burns 1 Orun if host successfully bleeds for more than 2 or
     * successfully performs an action directed at a non-mortal minion ({@code [LSJ 20090603]},
     * {@code [ANK 20240809]}); burns if host has more {@code Orun} and {@code Aye} than capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder orun(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validLaibon = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && hasSect(Sect.LAIBON).test(game, v);

        return CardBuilder.create(id)
                .name("Orun")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .referendumModifier(new ReferendumModifier() {
                    @Override
                    public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                        if (game == null || source == null || minion == null
                                || !Optional.of(minion.id()).equals(source.attachedToId())
                                || !isVampire().test(game, minion)
                                || !hasSect(Sect.LAIBON).test(game, minion)) {
                            return 0;
                        }
                        List<View> activeOruns = activeOrunsOnHost(game, minion);
                        if (activeOruns.size() < 3 || !activeOruns.getFirst().id().equals(source.id())) {
                            return 0;
                        }
                        return activeOruns.size() / 3;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validLaibon))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Laibon to receive Orun")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validLaibon.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> validLaibon.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            game.reconcile();
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_action")
                        .name("Orun: Burn 1 Orun on Bleed > 2 or Directed Action at Non-Mortal")
                        .onActionResolved()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(orun -> isActiveInPlayPermanent(game, orun))
                                .ifPresent(orun -> resolveOrunActionBurnTrigger(game, orun, context))))
                .trigger(TriggerDefinitionBuilder.create(id + ":capacity_check")
                        .name("Orun: Burn If Host Has More Orun and Aye Than Capacity")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(orun -> isActiveInPlayPermanent(game, orun))
                                .ifPresent(orun -> {
                                    View host = orun.attachedTo().orElse(null);
                                    if (host == null
                                            || !host.isInPlay()
                                            || !isVampire().test(game, host)
                                            || !hasSect(Sect.LAIBON).test(game, host)) {
                                        return;
                                    }
                                    int cap = MasterCardHelpers.capacityOf(host);
                                    long total = host.attachedViews().stream()
                                            .filter(att -> att.isInPlay() && isAyeOrOrun(att))
                                            .count();
                                    if (total > cap) {
                                        StandardGameActions.burnPermanentToAshHeap(game, orun);
                                    }
                                })));
    }

    /**
     * Builds {@code Out of Control} ({@code 101335}): cost 2 pool, max 1 per game
     * ({@code [ANK 20190104]}); burn a Brujah antitribu with capacity 5 or less.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder outOfControl(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Out of Control")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && !wasOncePerGameCardPlayed(game, id)
                                && game.views().anyMatch(v -> isSmallBrujahAntitribu(game, v, player.id())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Brujah antitribu with capacity 5 or less to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isSmallBrujahAntitribu(av.game(), v, av.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            markOncePerGameCardPlayed(game, id);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> isSmallBrujahAntitribu(game, v, av.controllerId()))
                                    .orElse(null);
                            if (target != null) {
                                game.queue().push(Events.changeMinionRegion(
                                        target.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Out of the Frying Pan} ({@code 101336}): Master: trifle; choose a ready
     * Sabbat vampire you control; that vampire becomes Camarilla (suspending sect-inappropriate
     * title benefits non-destructively per {@code [LSJ 20060904]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder outOfTheFryingPan(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Out of the Frying Pan")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> subject instanceof PlayerView player
                                && game.views().anyMatch(v -> isControlledReadySabbatVampire(game, v, player.id())))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Sabbat vampire you control to become Camarilla")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isControlledReadySabbatVampire(av.game(), v, av.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> isControlledReadySabbatVampire(game, v, av.controllerId()))
                                    .orElse(null);
                            if (target != null) {
                                target.set(Attributes.SECT, Sect.CAMARILLA.name());
                                GameEventHandler.enqueueCheckGameState(game);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Oxford University, England} ({@code 101341}): Brujah unique location; lock and
     * burn {@code X} pool during the polling step of a political action to get {@code +2X} votes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder oxfordUniversityEngland(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Oxford University, England")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_BRUJAH)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.BRUJAH)))
                .providedGameAction(StandardGameActions.oxfordUniversityVotes());
    }

    // =========================================================================
    // New in Town (101278) Helpers
    // =========================================================================

    private static boolean isEligibleNewInTownTarget(Game game, View vampire, UUID controllerId) {
        if (game == null || vampire == null || controllerId == null
                || !vampire.isInPlay()
                || vampire.isAnyContested()
                || !isReady().test(game, vampire)
                || !isVampire().test(game, vampire)) {
            return false;
        }
        int effectiveCap = CardRequirements.effectiveCapacityForCardController(game, vampire, controllerId);
        if (effectiveCap >= 8) {
            return false;
        }
        return movedToReadySinceLastTurn(game, vampire, controllerId);
    }

    private static boolean movedToReadySinceLastTurn(Game game, View vampire, UUID controllerId) {
        int readyTurn = vampire.optionalInteger(Attributes.INFLUENCE_READY_TURN, -1);
        if (readyTurn < 0) {
            return false;
        }
        UUID readyPlayer = vampire.optionalId(Attributes.INFLUENCE_READY_PLAYER).orElse(null);
        int currentRound = game.view().optionalInteger(Attributes.ROUND, 1);
        if (readyTurn > currentRound) {
            return false;
        }
        // [LSJ 20020429]: Your last turn does not qualify; your current turn does.
        if (controllerId.equals(readyPlayer) && readyTurn < currentRound) {
            return false;
        }
        int activePlayers = (int) game.view().players().stream()
                .filter(p -> !p.isOusted())
                .count();
        int window = Math.max(1, activePlayers);
        return (currentRound - readyTurn) < window;
    }

    // =========================================================================
    // Nocturn Theater (101294) Helpers
    // =========================================================================

    private static boolean isNocturnTheaterLockUsable(Game game, View provider, View subject) {
        if (!isUnlockedActivePermanentControlledBy(game, provider, subject)
                || !isNotInCancelOrPayCost(game)
                || !(subject instanceof PlayerView ctrl)) {
            return false;
        }
        return !readyUnlockedControlledVampires(game, ctrl.id()).isEmpty()
                && !readyUnlockedPreyMinions(game, ctrl.id()).isEmpty();
    }

    private static List<UUID> readyUnlockedControlledVampires(Game game, UUID controllerId) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && controllerId.equals(v.controllerId())
                        && isReadyAndUnlocked().test(game, v)
                        && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> readyUnlockedPreyMinions(Game game, UUID controllerId) {
        PlayerView ctrl = game.view().player(controllerId);
        PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted() || prey.id().equals(controllerId)) {
            return List.of();
        }
        UUID preyId = prey.id();
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && preyId.equals(v.controllerId())
                        && isReadyAndUnlocked().test(game, v)
                        && isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    private static void resolveNocturnTheaterLock(Game game, GameActionView av) {
        View loc = av.provider().orElse(null);
        PlayerView ctrl = game.view().player(av.controllerId());
        if (!isUnlockedActivePermanentControlledBy(game, loc, ctrl)) {
            return;
        }
        PlayerView prey = ctrl.prey();
        if (prey == null || prey.isOusted() || prey.id().equals(ctrl.id())) {
            return;
        }
        View ownVampire = av.optionalId(Attributes.TARGET_MINION_2)
                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && ctrl.id().equals(v.controllerId())
                        && isReadyAndUnlocked().test(game, v)
                        && isVampire().test(game, v))
                .orElse(null);
        View preyMinion = av.optionalId(Attributes.TARGET_MINION)
                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && prey.id().equals(v.controllerId())
                        && isReadyAndUnlocked().test(game, v)
                        && isMinion().test(game, v))
                .orElse(null);
        if (ownVampire == null || preyMinion == null) {
            return;
        }
        loc.set(Attributes.LOCKED, true);
        ownVampire.set(Attributes.LOCKED, true);
        preyMinion.set(Attributes.LOCKED, true);
        game.reconcile();
    }

    // =========================================================================
    // Nod (101295) Helpers
    // =========================================================================

    private static void advanceNodToNextPlayer(Game game) {
        GameView gv = game.view();
        List<UUID> remaining = new ArrayList<>(MasterCardHelpers.parseUuidList(
                gv.optionalString(NOD_REMAINING_PLAYERS_ATTR).orElse("")));
        while (!remaining.isEmpty()) {
            UUID nextPlayerId = remaining.removeFirst();
            gv.set(NOD_REMAINING_PLAYERS_ATTR, encodeUuidList(remaining));
            if (!game.hasView(nextPlayerId)) {
                continue;
            }
            PlayerView player = game.view().player(nextPlayerId);
            if (player.isOusted()) {
                continue;
            }
            List<View> readyMinions = readyControlledMinions(game, nextPlayerId);
            List<UUID> equipmentIds = readyMinionEquipmentIds(readyMinions);
            if (readyMinions.size() < 2 || equipmentIds.isEmpty()) {
                continue;
            }
            gv.set(NOD_ACTIVE_PLAYER_ATTR, nextPlayerId);
            gv.set(NOD_EQUIP_QUEUE_ATTR, encodeUuidList(equipmentIds));
            gv.set(NOD_ASSIGNMENTS_ATTR, (String) null);
            StandardGameActions.openFollowUpPrompt(game, NOD_REARRANGE, nextPlayerId, nextPlayerId, null);
            return;
        }
        clearNodState(gv);
    }

    private static List<UUID> nodDestinationCandidates(Game game, UUID playerId) {
        GameView gv = game.view();
        List<UUID> queue = MasterCardHelpers.parseUuidList(gv.optionalString(NOD_EQUIP_QUEUE_ATTR).orElse(""));
        if (queue.isEmpty()) {
            return List.of();
        }
        View currentEquip = MasterCardHelpers.findView(game, queue.getFirst()).orElse(null);
        List<View> readyMinions = readyControlledMinions(game, playerId);
        if (currentEquip == null || readyMinions.isEmpty()) {
            return List.of();
        }
        UUID currentHostId = currentEquip.attachedToId().orElse(null);
        Set<UUID> allReadyEquipIds = new HashSet<>(readyMinionEquipmentIds(readyMinions));
        Map<UUID, UUID> committed = parseUuidMap(gv.optionalString(NOD_ASSIGNMENTS_ATTR).orElse(""));
        boolean isVehicle = currentEquip.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE)))
                .orElse(false);

        List<UUID> candidates = new ArrayList<>();
        for (View minion : readyMinions) {
            if (minion.id().equals(currentHostId)) {
                candidates.add(minion.id());
                continue;
            }
            if (!LibraryCardSupport.canReceiveEquipmentOrRetainer(game, currentEquip, minion, allReadyEquipIds)) {
                continue;
            }
            if (isVehicle && hasCommittedVehicleFor(game, committed, minion.id(), currentEquip.id())) {
                continue;
            }
            candidates.add(minion.id());
        }
        return candidates;
    }

    private static void resolveNodEquipmentChoice(Game game, GameActionView av) {
        GameView gv = game.view();
        UUID activePlayerId = gv.optionalId(NOD_ACTIVE_PLAYER_ATTR).orElse(null);
        if (activePlayerId == null || !activePlayerId.equals(av.controllerId())) {
            clearNodState(gv);
            return;
        }
        List<UUID> queue = new ArrayList<>(MasterCardHelpers.parseUuidList(
                gv.optionalString(NOD_EQUIP_QUEUE_ATTR).orElse("")));
        if (queue.isEmpty()) {
            advanceNodToNextPlayer(game);
            return;
        }
        UUID equipId = queue.removeFirst();
        gv.set(NOD_EQUIP_QUEUE_ATTR, encodeUuidList(queue));

        Map<UUID, UUID> assignments = parseUuidMap(gv.optionalString(NOD_ASSIGNMENTS_ATTR).orElse(""));
        av.optionalId(Attributes.TARGET_MINION).ifPresent(destId -> assignments.put(equipId, destId));
        gv.set(NOD_ASSIGNMENTS_ATTR, encodeUuidMap(assignments));

        if (!queue.isEmpty()) {
            StandardGameActions.openFollowUpPrompt(game, NOD_REARRANGE, activePlayerId, activePlayerId, null);
            return;
        }
        applyNodSimultaneousRearrangement(game, activePlayerId, assignments);
        gv.set(NOD_ACTIVE_PLAYER_ATTR, (UUID) null);
        gv.set(NOD_EQUIP_QUEUE_ATTR, (String) null);
        gv.set(NOD_ASSIGNMENTS_ATTR, (String) null);
        advanceNodToNextPlayer(game);
    }

    private static void applyNodSimultaneousRearrangement(
            Game game, UUID playerId, Map<UUID, UUID> assignments) {
        if (assignments.isEmpty() || !game.hasView(playerId) || game.view().player(playerId).isOusted()) {
            return;
        }
        Map<View, View> validatedMoves = new LinkedHashMap<>();
        Set<UUID> movingIds = new HashSet<>();
        for (Map.Entry<UUID, UUID> entry : assignments.entrySet()) {
            View equip = MasterCardHelpers.findView(game, entry.getKey()).orElse(null);
            View dest = MasterCardHelpers.findView(game, entry.getValue()).orElse(null);
            if (equip == null || dest == null
                    || !equip.isInPlay() || equip.isAnyContested()
                    || !isEquipmentCard(equip)
                    || !dest.isInPlay() || dest.isAnyContested()
                    || !playerId.equals(dest.controllerId())
                    || !isReady().test(game, dest)) {
                continue;
            }
            View oldHost = equip.attachedTo().orElse(null);
            if (oldHost == null
                    || oldHost.id().equals(dest.id())
                    || !playerId.equals(oldHost.controllerId())
                    || !isReady().test(game, oldHost)) {
                continue;
            }
            validatedMoves.put(equip, dest);
            movingIds.add(equip.id());
        }
        if (validatedMoves.isEmpty()) {
            return;
        }
        // Validate simultaneous legality against all simultaneously departing items ([ANK 20190617-1]).
        List<Map.Entry<View, View>> legalMoves = new ArrayList<>();
        Set<UUID> vehicleAssignedHosts = new HashSet<>();
        for (Map.Entry<View, View> move : validatedMoves.entrySet()) {
            View equip = move.getKey();
            View dest = move.getValue();
            if (!LibraryCardSupport.canReceiveEquipmentOrRetainer(game, equip, dest, movingIds)) {
                continue;
            }
            boolean isVehicle = equip.optionalCard()
                    .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE)))
                    .orElse(false);
            if (isVehicle && !vehicleAssignedHosts.add(dest.id())) {
                continue;
            }
            legalMoves.add(move);
        }
        // Detach all moving equipment first so simultaneous swaps (e.g. Vehicle-for-Vehicle) succeed cleanly.
        for (Map.Entry<View, View> move : legalMoves) {
            View equip = move.getKey();
            equip.attachedTo().ifPresent(oldHost -> oldHost.detachView(equip));
        }
        for (Map.Entry<View, View> move : legalMoves) {
            LibraryCardSupport.transferEquipmentOrRetainer(game, move.getKey(), move.getValue());
        }
        game.reconcile();
    }

    private static List<View> readyControlledMinions(Game game, UUID playerId) {
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && playerId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && isMinion().test(game, v))
                .sorted(Comparator.comparing(View::id))
                .toList();
    }

    private static List<UUID> readyMinionEquipmentIds(List<View> readyMinions) {
        List<UUID> ids = new ArrayList<>();
        for (View minion : readyMinions) {
            minion.attachedViews().stream()
                    .filter(att -> att.isInPlay() && !att.isAnyContested() && isEquipmentCard(att))
                    .sorted(Comparator.comparing(View::id))
                    .map(View::id)
                    .forEach(ids::add);
        }
        return ids;
    }

    private static boolean hasCommittedVehicleFor(
            Game game, Map<UUID, UUID> committed, UUID destMinionId, UUID excludeEquipId) {
        for (Map.Entry<UUID, UUID> entry : committed.entrySet()) {
            if (!destMinionId.equals(entry.getValue()) || entry.getKey().equals(excludeEquipId)) {
                continue;
            }
            boolean otherVehicle = MasterCardHelpers.findView(game, entry.getKey())
                    .flatMap(View::optionalCard)
                    .map(c -> Boolean.parseBoolean(c.get(Card.VEHICLE)))
                    .orElse(false);
            if (otherVehicle) {
                return true;
            }
        }
        return false;
    }

    private static boolean isEquipmentCard(View view) {
        return view != null
                && view.optionalCard()
                .map(c -> TYPE_EQUIPMENT.equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    private static void clearNodState(GameView gv) {
        gv.set(NOD_REMAINING_PLAYERS_ATTR, (String) null);
        gv.set(NOD_ACTIVE_PLAYER_ATTR, (UUID) null);
        gv.set(NOD_EQUIP_QUEUE_ATTR, (String) null);
        gv.set(NOD_ASSIGNMENTS_ATTR, (String) null);
    }

    // =========================================================================
    // Nosferatu Hosting (101298) Helpers
    // =========================================================================

    private static List<UUID> otherPlayersUncontrolledVampires(Game game, UUID viewerId) {
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && v.optionalId(Attributes.CONTROLLER)
                        .filter(cid -> !viewerId.equals(cid))
                        .filter(cid -> game.hasView(cid) && !game.view().player(cid).isOusted())
                        .isPresent())
                .map(View::id)
                .toList();
    }

    private static void resolveNosferatuHostingPeek(Game game, GameActionView av) {
        View provider = av.provider().orElse(null);
        PlayerView ctrl = game.view().player(av.controllerId());
        if (!isActiveInPlayPermanent(game, provider)
                || ctrl == null
                || ctrl.isOusted()
                || !ctrl.id().equals(provider.controllerId())
                || ctrl.masterActions() < 1) {
            return;
        }
        View target = av.optionalId(Attributes.TARGET_CARD)
                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && v.optionalId(Attributes.CONTROLLER)
                        .filter(cid -> !ctrl.id().equals(cid))
                        .filter(cid -> game.hasView(cid) && !game.view().player(cid).isOusted())
                        .isPresent())
                .orElse(null);
        if (target == null) {
            return;
        }
        ctrl.set(Attributes.MASTER_ACTIONS, Math.max(0, ctrl.masterActions() - 1));
        target.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
        game.view().appendActionLogDetail(
                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                "Privately looked at an opponent's uncontrolled vampire (Nosferatu Hosting)");
        game.reconcile();
    }

    // =========================================================================
    // Not to Be (101303) Helpers
    // =========================================================================

    private static boolean isCancelableEventCard(Game game) {
        if (game == null) {
            return false;
        }
        return game.view().currentGameAction()
                .filter(ga -> ga.state() != GameActionState.CANCELLED)
                .filter(ga -> ga.actionType() == GameActionType.EVENT)
                .map(ga -> ga.provider()
                        .or(ga::subject)
                        .flatMap(View::optionalCard)
                        .map(c -> TYPE_EVENT.equalsIgnoreCase(c.get(Card.TYPE)))
                        .orElse(true))
                .orElse(false);
    }

    // =========================================================================
    // Oath of Loyalty (101308) Helpers
    // =========================================================================

    private static boolean isOtherPlayersBanuHaqim(Game game, View v, UUID controllerId) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && !controllerId.equals(v.controllerId())
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && vampireOfClan(Clan.BANU_HAQIM).test(game, v);
    }

    // =========================================================================
    // Obsession (101311) Helpers
    // =========================================================================

    private static void enqueueObsessionUnlock(Game game, UUID obsessionId) {
        GameView gv = game.view();
        List<UUID> queue = new ArrayList<>(MasterCardHelpers.parseUuidList(
                gv.optionalString(OBSESSION_QUEUE_ATTR).orElse("")));
        if (!queue.contains(obsessionId)) {
            queue.add(obsessionId);
            gv.set(OBSESSION_QUEUE_ATTR, encodeUuidList(queue));
        }
    }

    private static void advanceObsessionUnlockQueue(Game game, UUID finishingActionId) {
        GameView gv = game.view();
        if (gv.phase() != Phase.UNLOCK) {
            gv.set(OBSESSION_QUEUE_ATTR, (String) null);
            return;
        }
        Optional<GameActionView> currentGa = gv.currentGameAction();
        if (currentGa.isPresent()
                && (finishingActionId == null || !finishingActionId.equals(currentGa.get().id()))) {
            return;
        }
        List<UUID> queue = new ArrayList<>(MasterCardHelpers.parseUuidList(
                gv.optionalString(OBSESSION_QUEUE_ATTR).orElse("")));
        UUID activePlayerId = gv.activePlayerId();
        while (!queue.isEmpty()) {
            UUID obsId = queue.removeFirst();
            gv.set(OBSESSION_QUEUE_ATTR, queue.isEmpty() ? null : encodeUuidList(queue));
            View obs = MasterCardHelpers.findView(game, obsId).orElse(null);
            if (!isActiveInPlayPermanent(game, obs)) {
                continue;
            }
            View host = obs.attachedTo().orElse(null);
            if (host == null
                    || !host.isInPlay()
                    || host.isAnyContested()
                    || !isReady().test(game, host)
                    || !Objects.equals(activePlayerId, host.controllerId())) {
                continue;
            }
            if (host.optionalInteger(Attributes.BLOOD, 0) < 1) {
                game.queue().push(Events.changeMinionRegion(
                        host.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                continue;
            }
            Map<String, String> extras = new HashMap<>();
            extras.put(Attributes.PROVIDER, obs.id().toString());
            extras.put(Attributes.TARGET_MINION, host.id().toString());
            StandardGameActions.openFollowUpPrompt(
                    game,
                    OBSESSION_UNLOCK_CHOICE,
                    host.controllerId(),
                    host.controllerId(),
                    null,
                    extras);
            return;
        }
        gv.set(OBSESSION_QUEUE_ATTR, (String) null);
    }

    private static void resolveObsessionUnlockChoice(Game game, GameActionView av) {
        View obs = av.provider().orElse(null);
        View host = av.optionalId(Attributes.TARGET_MINION)
                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                .orElseGet(() -> obs != null ? obs.attachedTo().orElse(null) : null);
        if (isActiveInPlayPermanent(game, obs)
                && host != null
                && host.isInPlay()
                && !host.isAnyContested()
                && isReady().test(game, host)
                && Objects.equals(obs.attachedToId().orElse(null), host.id())) {
            String choice = av.optionalString(Attributes.OPTION).orElse(OPT_OBSESSION_BURN_VAMPIRE);
            if (OPT_OBSESSION_BURN_BLOOD.equalsIgnoreCase(choice)
                    && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                StandardGameActions.payBlood(host, 1);
                host.set(Attributes.LOCKED, false);
            } else {
                game.queue().push(Events.changeMinionRegion(
                        host.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
            }
            game.reconcile();
        }
        advanceObsessionUnlockQueue(game, av.id());
    }

    // =========================================================================
    // Orun (101331) Helpers
    // =========================================================================

    private static List<View> activeOrunsOnHost(Game game, View host) {
        return host.attachedViews().stream()
                .filter(att -> isActiveInPlayPermanent(game, att)
                        && CARD_ORUN.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .sorted(Comparator.comparing(View::id))
                .toList();
    }

    private static void resolveOrunActionBurnTrigger(Game game, View orun, TriggerContext context) {
        if (!ActionOutcome.SUCCESSFUL.name().equals(context.metadata().get(TriggerContext.META_ACTION_OUTCOME))) {
            return;
        }
        ActionView action = resolveActionFromContext(game, context);
        if (action == null || action.optionalBoolean(ORUN_BURNED_FOR_ACTION_ATTR, false)) {
            return;
        }
        View host = orun.attachedTo().orElse(null);
        if (host == null
                || !host.isInPlay()
                || host.isAnyContested()
                || !isVampire().test(game, host)
                || !hasSect(Sect.LAIBON).test(game, host)
                || !host.id().equals(action.actingMinionId())) {
            return;
        }
        boolean bigBleed = action.actionKind() == ActionKind.BLEED
                && action.optionalInteger(Attributes.RESOLVED_BLEED_AMOUNT, 0) > 2;
        boolean directedAtNonMortal = action.optionalBoolean(Attributes.DIRECTED, false)
                && action.targetMinion()
                .filter(target -> isNonMortalMinion(game, target))
                .isPresent();
        if (!bigBleed && !directedAtNonMortal) {
            return;
        }
        // [LSJ 20090603]: Burn exactly one Orun per qualifying successful action.
        action.set(ORUN_BURNED_FOR_ACTION_ATTR, true);
        StandardGameActions.burnPermanentToAshHeap(game, orun);
    }

    private static ActionView resolveActionFromContext(Game game, TriggerContext context) {
        String rawId = context.metadata().get(TriggerContext.META_ACTION_VIEW_ID);
        if (rawId == null || rawId.isBlank()) {
            return null;
        }
        try {
            UUID actionId = UUID.fromString(rawId.trim());
            if (!game.hasView(actionId)) {
                return null;
            }
            View view = game.getView(actionId);
            return view instanceof ActionView av ? av : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static boolean isNonMortalMinion(Game game, View view) {
        if (game == null || view == null || !isMinion().test(game, view)) {
            return false;
        }
        if (view.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false)) {
            return false;
        }
        if (isVampire().test(game, view)) {
            return true;
        }
        if (isImbued().test(game, view)) {
            return false;
        }
        return !CryptCardHelpers.isSubtype(view, SUBTYPE_MORTAL);
    }

    private static boolean isAyeOrOrun(View view) {
        String cardId = view.optionalString(Attributes.CARD_ID).orElse(null);
        return CARD_AYE.equals(cardId) || CARD_ORUN.equals(cardId);
    }

    // =========================================================================
    // Out of Control (101335) & Out of the Frying Pan (101336) Helpers
    // =========================================================================

    private static boolean isSmallBrujahAntitribu(Game game, View v, UUID controllerId) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && vampireOfClan(Clan.BRUJAH_ANTITRIBU).test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && CardRequirements.effectiveCapacityForCardController(game, v, controllerId) <= 5;
    }

    private static boolean isControlledReadySabbatVampire(Game game, View v, UUID controllerId) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && isVampire().test(game, v)
                && isReady().test(game, v)
                && hasSect(Sect.SABBAT).test(game, v);
    }

    private static boolean wasOncePerGameCardPlayed(Game game, String cardId) {
        if (MasterCardHelpers.wasPlayedOncePerGame(game, cardId)) {
            return true;
        }
        String raw = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        return MasterCardHelpers.containsToken(raw, cardId);
    }

    private static void markOncePerGameCardPlayed(Game game, String cardId) {
        MasterCardHelpers.markPlayedOncePerGame(game, cardId);
        String existing = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        if (!MasterCardHelpers.containsToken(existing, cardId)) {
            game.view().set(
                    Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                    existing.isBlank() ? cardId : existing + "," + cardId);
        }
    }

    // =========================================================================
    // Shared Guard & Serialization Helpers
    // =========================================================================

    private static boolean isActiveInPlayPermanent(Game game, View view) {
        return game != null
                && view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }

    private static boolean isUnlockedActivePermanentControlledBy(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && !player.isOusted()
                && player.id().equals(provider.controllerId());
    }

    private static boolean isNotInCancelOrPayCost(Game game) {
        if (game == null) {
            return false;
        }
        GameWindow w = game.view().currentWindow();
        return w != GameWindow.CANCEL_WINDOW && w != GameWindow.PAY_COST;
    }

    private static List<UUID> clockwiseActivePlayers(Game game, UUID startPlayerId) {
        List<UUID> order = new ArrayList<>();
        Set<UUID> visited = new LinkedHashSet<>();
        PlayerView current = startPlayerId != null && game.hasView(startPlayerId)
                ? game.view().player(startPlayerId)
                : game.view().activePlayer();
        while (current != null && visited.add(current.id())) {
            if (!current.isOusted()) {
                order.add(current.id());
            }
            current = current.prey();
        }
        return order;
    }

    private static String encodeUuidList(List<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        return ids.stream().map(UUID::toString).collect(Collectors.joining(","));
    }

    private static String encodeUuidMap(Map<UUID, UUID> map) {
        if (map == null || map.isEmpty()) {
            return "";
        }
        return map.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(","));
    }

    private static Map<UUID, UUID> parseUuidMap(String raw) {
        Map<UUID, UUID> map = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return map;
        }
        for (String entry : raw.split(",")) {
            int sep = entry.indexOf('=');
            if (sep <= 0 || sep >= entry.length() - 1) {
                continue;
            }
            try {
                UUID key = UUID.fromString(entry.substring(0, sep).trim());
                UUID val = UUID.fromString(entry.substring(sep + 1).trim());
                map.put(key, val);
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed serialized entry
            }
        }
        return map;
    }
}
