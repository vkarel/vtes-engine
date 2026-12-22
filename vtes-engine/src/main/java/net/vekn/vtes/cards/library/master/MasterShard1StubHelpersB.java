package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryMasterHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.ReferendumDefinition;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.currentActionByOtherPlayer;
import static net.vekn.vtes.cards.CardRequirements.currentActionType;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;

/**
 * Standalone Slice 3 Master card implementations and remediations for {@link MasterCardsAtoB}
 * ({@code 100165 Black Forest Base} through {@code 102311 Burial Site Hunting Ground}).
 * <p>
 * Covers all 7 Slice 3 stub implementations ({@code 100178}, {@code 100184}, {@code 100216},
 * {@code 100242}, {@code 102236}, {@code 100258}, {@code 100261}) and all 15 Slice 3 audit
 * remediations ({@code 100165}, {@code 102351}, {@code 100172}, {@code 100181}, {@code 100186},
 * {@code 100188}, {@code 100199}, {@code 100207}, {@code 100221}, {@code 100245}, {@code 100247},
 * {@code 100260}, {@code 100268}, {@code 100269}, {@code 102311}).
 */
public final class MasterShard1StubHelpersB {

    /**
     * Serialized boolean flag on a {@link Region#REMOVED} card stored face-down on
     * {@code Blessing of the Beast} ({@code 100184}), allowing its host Ahrimane to play it as if
     * from hand without replacement.
     */
    public static final String BLESSING_OF_THE_BEAST_STORED_FLAG = "blessingOfTheBeastStored";

    /**
     * Action-scoped boolean flag marking that the acting minion equipped a non-electronic,
     * non-vehicle, non-weapon equipment card from its controller's hand during this action
     * ({@code The British Museum, London} {@code 102236}, {@code [ANK 20220824]}).
     */
    public static final String BRITISH_MUSEUM_EQUIP_FROM_HAND = "britishMuseumEquipFromHand";

    private static final String BLESSING_OF_THE_BEAST_LOADED = "blessingOfTheBeastLoaded";
    private static final String BLOOD_TURNIP_LAST_COMBAT = "bloodTurnipLastCombatId";
    private static final String CARD_BLESSING_OF_THE_BEAST = "100184";
    private static final String CLAN_AHRIMANE = "Ahrimane";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_SALUBRI_ANTITRIBU = "Salubri antitribu";
    private static final String EQUIPMENT_TYPE = "Equipment";
    private static final String PATH_DEATH_AND_THE_SOUL = "Death and the Soul";
    private static final String SUBTYPE_CHANGELING = "Changeling";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String SUBTYPE_WRAITH = "Wraith";
    private static final String SUBTYPE_ZOMBIE = "Zombie";

    private MasterShard1StubHelpersB() {
    }

    /**
     * Builds {@code Black Forest Base} ({@code 100165}): unique Sabbat location; once each turn
     * a Sabbat vampire may call a {@code +1} stealth referendum to gain 2 pool
     * ({@code [LSJ 20091224]}, {@code [ANK 20180719-4]}, {@code [LSJ 20080604]}); Changeling allies
     * can burn this location as a {@code +1} stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blackForestBase(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String polId = id + ":pol";
        BiPredicate<Game, View> changelingAlly = allOf(
                isAlly(),
                (game, subject) -> subject != null
                        && subject.optionalCard()
                        .map(c -> c.hasSubtype(SUBTYPE_CHANGELING))
                        .orElse(false));
        return CardBuilder.create(id)
                .name("Black Forest Base")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .sect(Sect.SABBAT)
                .gameAction(StandardGameActions.locationPlay(
                        0,
                        controlsMinionMatching(allOf(isReady(), isVampire(), hasSect(Sect.SABBAT)))))
                .providedGameAction(GameActionDefinitionBuilder.create(polId)
                        .name("Black Forest Base: Call Referendum (+2 Pool)")
                        .action(ActionDefinition.builder()
                                .political()
                                .baseStealth(1)
                                .directed(false)
                                .requiredSect(Sect.SABBAT))
                        .political(ReferendumDefinition.builder(polId)
                                .resolvePassed((game, ref) -> {
                                    PlayerView p = ref.callingPlayer();
                                    if (p != null && !p.isOusted()) {
                                        p.set(Attributes.POOL, p.pool() + 2);
                                    }
                                })
                                .build())
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(polId))
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(bfb -> bfb.markUsedThisTurn(polId))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Black Forest Base: Burn Location (Changeling)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .burnsLocation()
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(bfb -> StandardGameActions.burnPermanentToAshHeap(game, bfb))))
                        .assignable(changelingAlly)
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && changelingAlly.test(game, subject)));
    }

    /**
     * Builds {@code Black Market Cache} ({@code 102351}): unique Ravnos location; after resolving,
     * searches library (shuffle afterward) for up to 3 non-unique equipment cards via a resolution
     * follow-up prompt (preventing cancel-window library leaks) and attaches them before unique
     * contest resolution; replaces library draws via {@code 102351:draw} and burns when empty.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blackMarketCache(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String loadId = id + ":load";
        return CardBuilder.create(id)
                .name("Black Market Cache")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_RAVNOS)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsReadyClan(CLAN_RAVNOS))
                        .evaluate((game, av) -> av.provider().ifPresent(cache -> {
                            PlayerView player = av.controller().as(PlayerView.class);
                            cache.set(Attributes.CONTROLLER, player.id());
                            cache.moveTo(Region.IN_PLAY);
                            player.attachView(cache);
                            if (nonUniqueLibraryEquipmentIds(game, player.id()).isEmpty()) {
                                player.shuffle(player.library());
                                StandardGameActions.burnPermanentToAshHeap(game, cache);
                                game.reconcile();
                                return;
                            }
                            StandardGameActions.openFollowUpPrompt(
                                    game,
                                    loadId,
                                    player.id(),
                                    player.id(),
                                    null,
                                    Map.of(Attributes.TARGET_CARD_2, cache.id().toString()));
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(loadId)
                        .name("Black Market Cache: Search Library for Non-Unique Equipment")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose up to 3 non-unique equipment cards from your library for Black Market Cache")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 3)
                                .candidates(av -> nonUniqueLibraryEquipmentIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveBlackMarketCacheLoad(game, av)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw")
                        .name("Black Market Cache: Draw Cached Equipment (or Library)")
                        .use()
                        .optionalLibraryDrawSource()
                        .drawReplacementSelfDeclinable(true)
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> subject instanceof PlayerView player
                                && isActiveInPlayPermanent(game, provider)
                                && player.id().equals(provider.controllerId())
                                && !provider.attachedViews().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a cached equipment card to draw from Black Market Cache")
                                .entityTypes(EntityType.CARD)
                                .selections(0, 1)
                                .candidates(av -> av.provider()
                                        .map(cache -> cache.attachedViews().stream()
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> resolveBlackMarketCacheDraw(game, av)));
    }

    /**
     * Builds {@code The Black Throne} ({@code 100172}): unique Banu Haqim location, cost 1 pool;
     * lock during polling for {@code +2} votes (outside nested actions and when uncontested/unsuppressed),
     * or lock after a minion with a contract naming a controlled Banu Haqim leaves the ready region
     * to gain 1 pool ({@code [PIB 20150512]}, {@code [ANK 20180129-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theBlackThrone(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("The Black Throne")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(MasterCardHelpers.CLAN_BANU_HAQIM)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(MasterCardHelpers.CLAN_BANU_HAQIM)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("The Black Throne: Lock for +2 Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject))
                        .evaluate((game, av) -> av.provider()
                                .filter(t -> isActiveInPlayPermanent(game, t)
                                        && !t.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(throne -> {
                                    throne.set(Attributes.LOCKED, true);
                                    game.view().mandatoryCurrentReferendum().addPlayerBonusVotes(
                                            av.controllerId(), 2);
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":contract_pool")
                        .name("The Black Throne: Lock for 1 Pool (Contract Completed)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), noActiveGameAction()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject)
                                && provider.optionalBoolean(Attributes.BLACK_THRONE_CONTRACT_TRIGGERED, false))
                        .evaluate((game, av) -> av.provider()
                                .filter(t -> isActiveInPlayPermanent(game, t)
                                        && !t.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(throne -> {
                                    throne.set(Attributes.LOCKED, true);
                                    throne.set(Attributes.BLACK_THRONE_CONTRACT_TRIGGERED, (String) null);
                                    if (av.controller() instanceof PlayerView player && !player.isOusted()) {
                                        player.set(Attributes.POOL, player.pool() + 1);
                                    }
                                })))
                .trigger(TriggerDefinitionBuilder.create(id + ":contract_leave_ready")
                        .name("The Black Throne: Contract Target Left Ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            UUID leavingId = context.subjectId();
                            if (leavingId == null || !game.hasView(leavingId)) {
                                return;
                            }
                            game.getView(leavingId).attachedViews()
                                    .forEach(att -> LibraryMasterHelpers.armBlackThroneForContract(game, att));
                        }));
    }

    /**
     * Builds {@code Bleeding the Vine} ({@code 100178}): unique master, cost 1 pool; put in play;
     * during controller's unlock phase, mandatory upkeep to lock it or burn 1 pool; lock during
     * {@link GameWindow#CANCEL_WINDOW} to cancel a non-out-of-turn master card played by another
     * Methuselah and refund that Methuselah 1 master phase action ({@code [LSJ 20061207]},
     * {@code [LSJ 20060106]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bleedingTheVine(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String upkeepId = id + ":upkeep";
        return CardBuilder.create(id)
                .name("Bleeding the Vine")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .gameAction(MasterCardHelpers.putInPlayMasterAction(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(upkeepId)
                        .name("Bleeding the Vine: Lock or Burn 1 Pool")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(upkeepId)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && player.id().equals(provider.controllerId()))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to lock Bleeding the Vine or burn 1 pool")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    boolean locked = av.provider()
                                            .map(p -> p.optionalBoolean(Attributes.LOCKED, false))
                                            .orElse(true);
                                    if (!locked) {
                                        items.add(new ArgumentPromptSpec.OptionItem("LOCK", "Lock Bleeding the Vine"));
                                    }
                                    items.add(new ArgumentPromptSpec.OptionItem("BURN_POOL", "Burn 1 pool"));
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(vine -> {
                            vine.markUsedThisTurn(upkeepId);
                            String opt = av.mandatoryString(Attributes.OPTION).toUpperCase(Locale.ROOT);
                            if ("LOCK".equals(opt) && !vine.optionalBoolean(Attributes.LOCKED, false)) {
                                vine.set(Attributes.LOCKED, true);
                            } else {
                                PlayerView ctrl = game.view().player(av.controllerId());
                                if (!ctrl.isOusted()) {
                                    MasterCardHelpers.burnPool(game, ctrl, 1);
                                }
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel")
                        .name("Bleeding the Vine: Lock to Cancel Master Card")
                        .use()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                currentActionType(GameActionType.MASTER),
                                currentActionByOtherPlayer(),
                                (game, subject) -> isCancelableNonOutOfTurnMaster(game)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBy(game, provider, subject))
                        .evaluate((game, av) -> av.provider()
                                .filter(v -> isActiveInPlayPermanent(game, v)
                                        && !v.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(vine -> {
                                    vine.set(Attributes.LOCKED, true);
                                    Optional<GameActionView> parentOpt = av.parent() != null
                                            ? Optional.of(av.parent())
                                            : game.view().currentGameAction().filter(ga -> !ga.id().equals(av.id()));
                                    av.cancelParent();
                                    parentOpt.ifPresent(parent -> refundMasterPhaseAction(game, parent));
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code Blessed Resilience} ({@code 100181}): move a vampire in your ash heap with
     * superior Fortitude {@code [FOR]} and superior Necromancy {@code [NEC]} who was burned from
     * play ({@code [ANK 20210813]}) to your ready region with 0 blood and check contesting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessedResilience(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> ashHeapForNecVamp = (game, v) -> isVampire().test(game, v)
                && inRegion(Region.ASH_HEAP).test(game, v)
                && v.optionalBoolean(Attributes.BURNED_FROM_PLAY, false)
                && vampireWithAllSuperior("for", "nec").test(game, v);
        return CardBuilder.create(id)
                .name("Blessed Resilience")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId()) && ashHeapForNecVamp.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a burned-from-play vampire with [FOR] and [NEC] in your ash heap")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && ashHeapForNecVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> av.controllerId().equals(v.controllerId())
                                            && ashHeapForNecVamp.test(game, v))
                                    .ifPresent(vamp -> {
                                        vamp.set(Attributes.BLOOD, 0);
                                        vamp.set(Attributes.LOCKED, false);
                                        vamp.moveTo(Region.READY);
                                        game.checkContest(vamp);
                                        game.reconcile();
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Blessing of the Beast} ({@code 100184}): Ahrimane master with burn option;
     * attach to an Ahrimane you control (max 1 per vampire) with any Spiritus {@code [spi]} cards
     * from hand before replacement ({@code [PIB 20150428]}, {@code [LSJ 20100206-2]}), face down
     * and out of play; the host Ahrimane can play those cards as if from hand without replacement
     * ({@code [LSJ 20081126]}, {@code [LSJ 20050118]}, {@code [LSJ 20060106]}); burns when empty.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessingOfTheBeast(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && vampireOfClan(CLAN_AHRIMANE).test(game, v)
                && MasterLocationActions.countAttachedCards(v, id) < 1;
        return CardBuilder.create(id)
                .name("Blessing of the Beast")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_AHRIMANE)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(CLAN_AHRIMANE),
                                (game, s) -> s instanceof PlayerView p && game.views()
                                        .anyMatch(v -> p.id().equals(v.controllerId()) && validHost.test(game, v))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose an Ahrimane you control for Blessing of the Beast")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose Spiritus cards from your hand to put on Blessing of the Beast")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 1)
                                .minSelections(av -> 0)
                                .maxSelections(av -> spiritusHandCardIds(av.game(), av.controllerId()).size())
                                .candidates(av -> spiritusHandCardIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveBlessingOfTheBeastPlay(game, av, validHost)))
                .trigger(TriggerDefinitionBuilder.create(id + ":play_stored")
                        .name("Blessing of the Beast: Release Played Spiritus Card")
                        .onGameActionAsPlayed()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(blessing -> {
                            View played = context.gameActionId().filter(game::hasView)
                                    .map(gid -> game.getView(gid, GameActionView.class))
                                    .flatMap(GameActionView::provider)
                                    .orElse(null);
                            if (played != null
                                    && played.optionalBoolean(BLESSING_OF_THE_BEAST_STORED_FLAG, false)
                                    && blessing.id().equals(played.attachedToId().orElse(null))) {
                                played.set(BLESSING_OF_THE_BEAST_STORED_FLAG, (String) null);
                                played.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
                                played.set(Attributes.ATTACHED_TO, (UUID) null);
                            }
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_empty")
                        .name("Blessing of the Beast: Burn When Empty")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(b -> b.isInPlay()
                                        && b.optionalBoolean(BLESSING_OF_THE_BEAST_LOADED, false)
                                        && countStoredBlessingCards(game, b) == 0)
                                .ifPresent(b -> StandardGameActions.burnPermanentToAshHeap(game, b))))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Blessing of the Beast: Burn Stored Cards on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(b -> burnStoredBlessingCards(game, b))));
    }

    /**
     * Hook for {@code StandardCardFollowUpActions.handProviderUsable()}: returns {@code true} when
     * {@code provider} is a Spiritus card stored face-down on an active {@code Blessing of the Beast}
     * ({@code 100184}) attached to {@code subject} (an Ahrimane).
     *
     * @param game     current game instance
     * @param provider candidate stored card view
     * @param subject  candidate playing minion view
     * @return {@code true} when {@code subject} may play {@code provider} as if from hand
     */
    public static boolean isPlayableFromBlessingOfTheBeast(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.optionalBoolean(BLESSING_OF_THE_BEAST_STORED_FLAG, false)
                || provider.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
            return false;
        }
        View blessing = provider.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(b -> CARD_BLESSING_OF_THE_BEAST.equals(b.optionalString(Attributes.CARD_ID).orElse(null)))
                .orElse(null);
        if (!isActiveInPlayPermanent(game, blessing)) {
            return false;
        }
        return blessing.attachedToId().map(subject.id()::equals).orElse(false)
                && subject.isInPlay()
                && !subject.isAnyContested()
                && hasClan(CLAN_AHRIMANE).test(game, subject);
    }

    /**
     * Builds {@code Blessings of the Loa} ({@code 100186}): unique Samedi master (burn option);
     * Samedi you control with capacity 4+ get {@code +1} bleed against your prey for each
     * uncontested vampire in torpor your prey controls.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessingsOfTheLoa(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Blessings of the Loa")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(MasterCardHelpers.CLAN_SAMEDI)
                .burnOption()
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || !(host instanceof ActionView action)
                                || action.actionKind() != ActionKind.BLEED) {
                            return false;
                        }
                        Game game = provider.game();
                        if (!isActiveInPlayPermanent(game, provider)) {
                            return false;
                        }
                        View actor = action.actingMinion();
                        if (actor == null || !Objects.equals(provider.controllerId(), actor.controllerId())) {
                            return false;
                        }
                        if (!vampireOfClan(MasterCardHelpers.CLAN_SAMEDI).test(game, actor)
                                || !hasMinCapacity(4).test(game, actor)) {
                            return false;
                        }
                        PlayerView prey = MasterCardHelpers.preyOf(game, provider.controllerId()).orElse(null);
                        return prey != null && !prey.isOusted()
                                && Objects.equals(prey.id(), action.targetPlayerId().orElse(null));
                    }

                    @Override
                    public Value<String> alter(View provider, View host, Value<String> current) {
                        Game game = provider.game();
                        PlayerView prey = MasterCardHelpers.preyOf(game, provider.controllerId()).orElse(null);
                        if (prey == null || prey.isOusted()) {
                            return current;
                        }
                        int torporCount = (int) game.views()
                                .filter(v -> !v.isAnyContested()
                                        && prey.id().equals(v.controllerId())
                                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                        && isVampire().test(game, v))
                                .count();
                        if (torporCount <= 0) {
                            return current;
                        }
                        int base = Conversions.toInteger(current.value());
                        return current.alter(
                                String.valueOf(base + torporCount),
                                "+" + torporCount + " bleed from Blessings of the Loa");
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }
                })
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, controlsReadyClan(MasterCardHelpers.CLAN_SAMEDI)));
    }

    /**
     * Builds {@code Blind Spot} ({@code 100188}): choose a vampire you control (ready or torpor)
     * and an ally or younger vampire controlled by your prey; while the first vampire is acting
     * this turn, the chosen prey minion cannot block or play reaction cards (tracked via turn-scoped
     * {@link Attributes#BLIND_SPOT_VAMPIRES}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blindSpot(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return MasterCardHelpers.masterCard(id, "Blind Spot", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> !eligibleBlindSpotFirstVampires(game, MasterCardHelpers.playerIdOf(s)).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control for Blind Spot")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleBlindSpotFirstVampires(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose an ally or younger vampire controlled by your prey for Blind Spot")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .filter(av.game()::hasView)
                                        .map(av.game()::getView)
                                        .map(firstVamp -> eligibleBlindSpotPreyTargets(
                                                av.game(), av.controllerId(), firstVamp))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> {
                            UUID firstId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            UUID secondId = av.optionalId(Attributes.TARGET_MINION_2).orElse(null);
                            if (firstId != null && secondId != null && game.hasView(firstId) && game.hasView(secondId)) {
                                View target = game.getView(secondId);
                                appendCsvToken(target, Attributes.BLIND_SPOT_VAMPIRES, firstId.toString());
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Blood Doll} ({@code 100199}): place on a vampire you control (ready or torpor);
     * during that vampire's controller's master phase, move 1 blood to pool or 1 pool to blood
     * (uncapped, once per turn via {@code isUsedThisTurn} without locking, following the vampire's
     * current controller per {@code [PIB 20150522]} and {@code [ANK 20210309-3]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodDoll(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> controlledInPlayVamp = allOf(isVampire(), anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Blood Doll")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsMinionMatching(controlledInPlayVamp))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control for Blood Doll")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && controlledInPlayVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, actionView) -> StandardGameActions.putPlayedMasterInPlay(
                                game,
                                actionView,
                                game.getView(actionView.mandatoryId(Attributes.TARGET_MINION)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood_to_pool")
                        .name("Blood Doll: Move 1 Blood to Pool")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isBloodDollUsableOnHost(game, provider, subject)
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)
                        .evaluate((game, actionView) -> actionView.provider()
                                .filter(p -> isActiveInPlayPermanent(game, p) && !p.isUsedThisTurn())
                                .ifPresent(provider -> actionView.subject()
                                        .filter(host -> host.optionalInteger(Attributes.BLOOD, 0) >= 1)
                                        .ifPresent(host -> {
                                            provider.markUsedThisTurn();
                                            StandardGameActions.payBlood(host, 1);
                                            PlayerView ctrl = game.view().player(host.controllerId());
                                            if (ctrl != null && !ctrl.isOusted()) {
                                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                            }
                                            game.reconcile();
                                        }))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pool_to_blood")
                        .name("Blood Doll: Move 1 Pool to Blood")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isBloodDollUsableOnHost(game, provider, subject)
                                && game.view().player(subject.controllerId()) != null
                                && game.view().player(subject.controllerId()).pool() >= 1)
                        .evaluate((game, actionView) -> actionView.provider()
                                .filter(p -> isActiveInPlayPermanent(game, p) && !p.isUsedThisTurn())
                                .ifPresent(provider -> actionView.subject().ifPresent(host -> {
                                    PlayerView ctrl = game.view().player(host.controllerId());
                                    if (ctrl != null && !ctrl.isOusted() && ctrl.pool() >= 1) {
                                        provider.markUsedThisTurn();
                                        StandardGameActions.payPool(game, ctrl, 1);
                                        StandardGameActions.gainBlood(host, 1);
                                        game.reconcile();
                                    }
                                }))));
    }

    /**
     * Builds {@code Blood Puppy} ({@code 100207}): unique master, cost 2 pool; enters play with
     * 3 blood; during controller's unlock phase (once per turn without locking) move 1 blood to
     * pool (only when blood &gt; 0), add 1 blood from blood bank, or burn for all blood as pool;
     * any minion can burn it and all blood on it as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodPuppy(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Blood Puppy")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayPool(2))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            av.provider().ifPresent(card -> {
                                StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                                card.set(Attributes.BLOOD, 3);
                            });
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_use")
                        .name("Blood Puppy: Unlock Phase Blood Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId()))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose an unlock-phase action for Blood Puppy")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    int blood = av.provider()
                                            .map(p -> p.optionalInteger(Attributes.BLOOD, 0))
                                            .orElse(0);
                                    if (blood > 0) {
                                        items.add(new ArgumentPromptSpec.OptionItem(
                                                "TO_POOL", "Move 1 blood to your pool"));
                                    }
                                    items.add(new ArgumentPromptSpec.OptionItem(
                                            "FROM_BANK", "Add 1 blood from blood bank"));
                                    items.add(new ArgumentPromptSpec.OptionItem(
                                            "BURN_ALL", "Burn Blood Puppy for all blood as pool"));
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider()
                                .filter(c -> isActiveInPlayPermanent(game, c) && !c.isUsedThisTurn())
                                .ifPresent(card -> {
                                    PlayerView ctrl = game.view().player(av.controllerId());
                                    String opt = av.mandatoryString(Attributes.OPTION).toUpperCase(Locale.ROOT);
                                    int blood = card.optionalInteger(Attributes.BLOOD, 0);
                                    card.markUsedThisTurn();
                                    if ("FROM_BANK".equals(opt)) {
                                        card.set(Attributes.BLOOD, blood + 1);
                                    } else if ("BURN_ALL".equals(opt)) {
                                        MasterCardHelpers.gainPool(ctrl, blood);
                                        card.set(Attributes.BLOOD, 0);
                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                    } else if ("TO_POOL".equals(opt) && blood > 0) {
                                        MasterCardHelpers.gainPool(ctrl, 1);
                                        card.set(Attributes.BLOOD, blood - 1);
                                    }
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Blood Puppy")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> {
                                            card.set(Attributes.BLOOD, 0);
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                        })))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null));
    }

    /**
     * Builds {@code Blood Turnip} ({@code 100216}): unique master, requires ready Anarch; put on
     * any minion; when that minion enters combat, move Blood Turnip and 1 blood/life (converted to
     * recipient's blood or life per {@code [LSJ 20080704]}) to the opposing minion; if the opposing
     * minion is an Anarch, that Anarch receives the blood/life and chooses any other minion to
     * receive Blood Turnip ({@code [LSJ 20080704]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodTurnip(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String rehomeId = id + ":rehome";
        BiPredicate<Game, View> anyInPlayMinion = allOf(isMinion(), anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Blood Turnip")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyVampireOfSect(Sect.ANARCH),
                                existsViewMatching(anyInPlayMinion)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion for Blood Turnip")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && anyInPlayMinion.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.isInPlay() && !v.isAnyContested() && anyInPlayMinion.test(game, v))
                                .ifPresent(target -> StandardGameActions.putPlayedMasterInPlay(game, av, target))))
                .trigger(TriggerDefinitionBuilder.create(id + ":enter_combat")
                        .name("Blood Turnip: Transfer on Enter Combat")
                        .onCombatStart()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(turnip -> handleBloodTurnipCombatStart(game, turnip, rehomeId))))
                .providedGameAction(GameActionDefinitionBuilder.create(rehomeId)
                        .name("Blood Turnip: Anarch Move Blood Turnip")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion to receive Blood Turnip")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    UUID excludedHostId = av.optionalId(Attributes.TARGET_MINION_2).orElse(null);
                                    return eligibleBloodTurnipTargets(av.game(), excludedHostId);
                                })
                                .build())
                        .evaluate((game, av) -> {
                            View turnip = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView)
                                    .or(av::provider)
                                    .orElse(null);
                            UUID excludedHostId = av.optionalId(Attributes.TARGET_MINION_2).orElse(null);
                            UUID destId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (turnip == null || !turnip.isInPlay() || destId == null
                                    || destId.equals(excludedHostId) || !game.hasView(destId)) {
                                return;
                            }
                            View dest = game.getView(destId);
                            if (dest.isInPlay() && !dest.isAnyContested() && isMinion().test(game, dest)) {
                                turnip.attachedTo().ifPresent(prev -> prev.detachView(turnip));
                                dest.attachView(turnip);
                                game.reconcile();
                            }
                        }));
    }

    /**
     * Builds {@code Blooding by the Code} ({@code 100221}): Salubri antitribu, cost 1 pool; attach
     * to a Salubri antitribu you control (ready or torpor, max 1 per vampire) when clan requirement
     * is met by a ready Salubri antitribu: {@code +1 [val]}, {@code +1} strength, {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodingByTheCode(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> targetFilter = allOf(
                anyOf(isReady(), isInTorpor()),
                vampireOfClan(CLAN_SALUBRI_ANTITRIBU));
        return CardBuilder.create(id)
                .name("Blooding by the Code")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_SALUBRI_ANTITRIBU)
                .poolCost(1)
                .disciplineEffect(Disciplines.VALEREN)
                .attributeEffect(Attributes.STRENGTH, 1)
                .attributeEffect(Attributes.CAPACITY, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                canPayPool(1),
                                controlsReadyClan(CLAN_SALUBRI_ANTITRIBU),
                                (game, s) -> s instanceof PlayerView p && game.views().anyMatch(v ->
                                        v.isInPlay() && !v.isAnyContested()
                                                && p.id().equals(v.controllerId())
                                                && targetFilter.test(game, v)
                                                && MasterLocationActions.countAttachedCards(v, id) < 1)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Salubri antitribu you control for Blooding by the Code")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && av.controllerId().equals(v.controllerId())
                                                && targetFilter.test(av.game(), v)
                                                && MasterLocationActions.countAttachedCards(v, id) < 1)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(host -> host.isInPlay() && !host.isAnyContested()
                                        && av.controllerId().equals(host.controllerId())
                                        && targetFilter.test(game, host)
                                        && MasterLocationActions.countAttachedCards(host, id) < 1)
                                .ifPresent(host -> StandardGameActions.putPlayedMasterInPlay(game, av, host))));
    }

    /**
     * Builds {@code Bounty} ({@code 100242}): cost {@code X} pool ({@code X >= 0} per
     * {@code [LSJ 20030502]}); attach to any ready vampire with {@code X + 1} counters in
     * {@link Attributes#BOUNTY_COUNTERS}; when sent to torpor in combat, opposing minion's
     * controller moves up to 2 counters to pool; when burned in combat or by diablerie, opposing
     * minion's or diablerist's controller takes all counters; burns at 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bounty(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> readyVamp = allOf(isVampire(), isReady());
        return CardBuilder.create(id)
                .name("Bounty")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(readyVamp))
                        .variablePoolCost((game, av) -> Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire for Bounty")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && readyVamp.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose X pool to pay for Bounty")
                                .min(av -> 0)
                                .max(av -> av.controller() instanceof PlayerView p ? Math.max(0, p.pool()) : 0)
                                .unit("pool")
                                .build())
                        .evaluate((game, av) -> {
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> v.isInPlay() && !v.isAnyContested() && readyVamp.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            int x = Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0));
                            StandardGameActions.putPlayedMasterInPlay(game, av, target);
                            av.provider().ifPresent(bounty -> {
                                bounty.set(Attributes.BOUNTY_COUNTERS, x + 1);
                                bounty.set(Attributes.TARGET_MINION, target.id());
                            });
                            game.reconcile();
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":combat_torpor")
                        .name("Bounty: Pay Up to 2 Counters on Combat Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(bounty -> handleBountyCombatTorpor(game, bounty, context.subjectId()))))
                .trigger(TriggerDefinitionBuilder.create(id + ":diablerie")
                        .name("Bounty: Pay All Counters on Diablerie")
                        .onDiablerieCompleted()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(bounty -> handleBountyBurnOrDiablerie(
                                        game,
                                        bounty,
                                        context.victimId().orElse(null),
                                        context.diableristId().orElse(null)))))
                .trigger(TriggerDefinitionBuilder.create(id + ":combat_burn")
                        .name("Bounty: Pay All Counters on Combat Burn")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(bounty -> handleBountyBurnOrDiablerie(
                                        game,
                                        bounty,
                                        context.subjectId(),
                                        context.combatOpponentId().orElse(null)))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_empty")
                        .name("Bounty: Burn When Counters Reach 0")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(b -> b.isInPlay() && b.optionalInteger(Attributes.BOUNTY_COUNTERS, 0) <= 0)
                                .ifPresent(b -> StandardGameActions.burnPermanentToAshHeap(game, b))));
    }

    /**
     * Builds {@code Brainwash} ({@code 100245}): attach to an uncontrolled minion in prey's
     * uncontrolled region (null-safe prey check; sets
     * {@link Attributes#REMAINS_IN_PLAY_WHEN_HOST_UNCONTROLLED} per {@code [LSJ 20010211]});
     * blocks transfers to/from that minion; any minion may burn this card as a {@code +1} stealth
     * directed action (broadcast via {@code GLOBAL_ATTACHED_PROVIDED_ACTIONS}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brainwash(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return MasterCardHelpers.masterCard(id, "Brainwash", null, 0, false, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable((game, s) -> MasterCardHelpers.preyOf(game, MasterCardHelpers.playerIdOf(s))
                                .filter(prey -> !prey.isOusted() && !prey.uncontrolled().isEmpty())
                                .isPresent())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an uncontrolled minion in your prey's uncontrolled region for Brainwash")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> MasterCardHelpers.preyOf(av.game(), av.controllerId())
                                        .filter(prey -> !prey.isOusted())
                                        .map(prey -> prey.uncontrolled().stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                .ifPresent(unc -> MasterCardHelpers.attachMasterToView(
                                        game,
                                        av,
                                        unc,
                                        card -> card.set(Attributes.REMAINS_IN_PLAY_WHEN_HOST_UNCONTROLLED, true)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Brainwash")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .filter(View::isInPlay)
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)));
    }

    /**
     * Builds {@code Bravo} ({@code 100247}): archetype master delegating to the remediated
     * {@link StandardGameActions#archetypeMaster()}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bravo(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Bravo")
                .type(MasterCardHelpers.MASTER_TYPE)
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster());
    }

    /**
     * Builds {@code The British Museum, London} ({@code 102236}): unique location, cost 2 pool;
     * {@code +1} hand size; non-electronic, non-vehicle, non-weapon equipment cards cost minions
     * you control {@code -1} blood or pool to equip ({@code [ANK 20220824]}, {@code [ANK 20221026]});
     * minions you control can unlock after a successful action to equip such an equipment card from
     * your hand (once per minion per turn via {@link Attributes#BRITISH_MUSEUM_USED_THIS_TURN}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theBritishMuseumLondon(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("The British Museum, London")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext ctx) {
                        if (ctx == null || ctx.game() == null || ctx.card() == null
                                || ctx.actionType() != GameActionType.ACTION
                                || !isActiveInPlayPermanent(ctx.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        UUID payerCtrlId = ctx.payingMinion() != null
                                ? ctx.payingMinion().controllerId()
                                : (ctx.payingPlayer() != null ? ctx.payingPlayer().id() : null);
                        if (!Objects.equals(source.controllerId(), payerCtrlId)
                                || !isBritishMuseumEligibleEquipment(ctx.card())) {
                            return CostDelta.ZERO;
                        }
                        if (ctx.basePoolCost() + ctx.variablePoolCost() > 0) {
                            return CostDelta.pool(-1);
                        }
                        if (ctx.baseBloodCost() + ctx.variableBloodCost() > 0) {
                            return CostDelta.blood(-1);
                        }
                        return CostDelta.ZERO;
                    }
                })
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("The British Museum, London: Unlock Minion After Equip")
                        .use()
                        .postActionUse()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inWindow(GameWindow.POST_ACTION),
                                noActiveGameAction(),
                                inActionState(ActionState.POST_ACTION),
                                hasImpulse(),
                                MasterShard1StubHelpersB::isBritishMuseumPostActionEligible))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> game.view().currentAction().ifPresent(action -> {
                            View actor = action.actingMinion();
                            if (actor != null
                                    && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !actor.isAnyContested()
                                    && actor.optionalBoolean(Attributes.LOCKED, false)
                                    && !actor.optionalBoolean(Attributes.BRITISH_MUSEUM_USED_THIS_TURN, false)
                                    && av.controllerId().equals(actor.controllerId())) {
                                actor.set(Attributes.LOCKED, false);
                                actor.set(Attributes.BRITISH_MUSEUM_USED_THIS_TURN, true);
                                game.reconcile();
                            }
                        })));
    }

    /**
     * Returns {@code true} if {@code card} is a non-electronic, non-vehicle, non-weapon equipment
     * card eligible for {@code The British Museum, London} ({@code 102236}, {@code [ANK 20220824]}).
     *
     * @param card candidate card definition, may be {@code null}
     * @return {@code true} when {@code card} is an eligible equipment card
     */
    public static boolean isBritishMuseumEligibleEquipment(Card card) {
        if (card == null || !MasterCardHelpers.hasCardType(card, EQUIPMENT_TYPE)) {
            return false;
        }
        return card.weaponDefinition().isEmpty()
                && !card.hasSubtype("Weapon")
                && !card.isVehicle()
                && !card.isElectronic();
    }

    /**
     * Builds {@code Brothers Grimm} ({@code 100258}): unique master; during controller's unlock
     * phase add 1 counter in {@link Attributes#BROTHERS_GRIMM_COUNTERS}; at 5 counters burn and
     * gain 5 pool; any Methuselah can spend 1 master phase action and discard a Master card to
     * take control, which the current controller may cancel by discarding a Master card from hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brothersGrimm(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String counterId = id + ":unlock_counter";
        String cancelStealId = id + ":cancel_steal";
        return CardBuilder.create(id)
                .name("Brothers Grimm")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(counterId)
                        .name("Brothers Grimm: Add 1 Counter")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(counterId)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(grimm -> {
                            grimm.markUsedThisTurn(counterId);
                            int next = grimm.optionalInteger(Attributes.BROTHERS_GRIMM_COUNTERS, 0) + 1;
                            grimm.set(Attributes.BROTHERS_GRIMM_COUNTERS, next);
                            if (next >= 5) {
                                burnBrothersGrimmForPool(game, grimm);
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Brothers Grimm: Take Control (1 MPA + Discard Master)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && !player.id().equals(provider.controllerId())
                                && player.masterActions() >= 1
                                && !masterHandCardIds(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Master card from your hand to discard to take control of Brothers Grimm")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> masterHandCardIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveBrothersGrimmSteal(game, av, cancelStealId)))
                .providedGameAction(GameActionDefinitionBuilder.create(cancelStealId)
                        .name("Brothers Grimm: Discard Master Card to Cancel Steal")
                        .use()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose a Master card from your hand to discard to cancel taking control of Brothers Grimm")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 1)
                                .candidates(av -> masterHandCardIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveBrothersGrimmCancelSteal(game, av)))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_at_5")
                        .name("Brothers Grimm: Burn at 5 Counters")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(g -> isActiveInPlayPermanent(game, g)
                                        && g.optionalInteger(Attributes.BROTHERS_GRIMM_COUNTERS, 0) >= 5)
                                .ifPresent(g -> burnBrothersGrimmForPool(game, g))));
    }

    /**
     * Builds {@code Brujah Debate} ({@code 100260}): Brujah, cost 1 pool; during each Methuselah's
     * master phase, locks one of the oldest Brujah they control (ready or torpor per
     * {@code [LSJ 20010508]}, {@code [LSJ 19980224]}); Brujah get {@code +1} strength and 1
     * optional maneuver each combat; non-Ventrue minions (including Allies and Imbued) can burn as
     * a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brujahDebate(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String lockKey = id + ":lock";
        return CardBuilder.create(id)
                .name("Brujah Debate")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(MasterCardHelpers.CLAN_BRUJAH)
                .poolCost(1)
                .combatModifier(LibraryActionModifiers.brujahDebateStrength())
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(canPayPool(1), controlsReadyClan(MasterCardHelpers.CLAN_BRUJAH)))
                        .evaluate((game, actionView) -> actionView.provider()
                                .ifPresent(card -> {
                                    card.moveTo(Region.IN_PLAY);
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_brujah")
                        .name("Brujah Debate: Lock Oldest Brujah")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                (game, subject) -> game != null && subject != null
                                        && !LibraryMasterHelpers.oldestReadyBrujahIds(game, subject.id()).isEmpty()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(lockKey))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose one of your oldest Brujah to lock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> LibraryMasterHelpers.oldestReadyBrujahIds(
                                        av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> p.markUsedThisTurn(lockKey));
                            UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                            if (game.hasView(targetId)) {
                                game.getView(targetId).set(Attributes.LOCKED, true);
                            }
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Brujah Debate: Burn")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(allOf(isMinion(), not(hasClan(MasterCardHelpers.CLAN_VENTRUE))))
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)));
    }

    /**
     * Builds {@code Brujah Frenzy} ({@code 100261}): out-of-turn Frenzy master; usable when a
     * ready opponent Brujah's action remains unblocked ({@link ActionState#BLOCKS_DECLINED}) and a
     * ready unlocked minion controlled by another Methuselah exists ({@code [RTR 19980928]},
     * {@code [RTR 19951110]}, {@code [RTR 19980623]}); fails the action immediately and starts a
     * non-blocking combat between the Brujah and that minion, locking the minion
     * ({@code [TOM 19950829]}, {@code [RTR 19950906]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brujahFrenzy(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Brujah Frenzy")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .frenzy()
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> isBrujahFrenzyUsable(game, subject))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked minion for the Brujah to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().view().currentAction()
                                        .map(ActionView::actingMinion)
                                        .map(actor -> brujahFrenzyTargetIds(av.game(), actor.controllerId()))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> {
                            ActionView action = game.view().currentAction().orElse(null);
                            View brujah = action != null ? action.actingMinion() : null;
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .orElse(null);
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            if (action == null || brujah == null || target == null) {
                                return;
                            }
                            if (brujah.booleanValue(Attributes.FRENZY_IMMUNE, false).value()) {
                                return;
                            }
                            if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                                    || target.isAnyContested()
                                    || target.optionalBoolean(Attributes.LOCKED, false)
                                    || !isMinion().test(game, target)
                                    || Objects.equals(brujah.controllerId(), target.controllerId())) {
                                return;
                            }
                            target.set(Attributes.LOCKED, true);
                            game.view().set(Attributes.QUEUED_COMBAT_ACTING, brujah.id());
                            game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, target.id());
                            game.view().set(Attributes.QUEUED_COMBAT_NOT_FROM_BLOCK, true);
                            action.endImmediatelyUnsuccessfully();
                        }));
    }

    /**
     * Builds {@code Burden the Mind} ({@code 100268}): cost 1 pool; attach to any minion (ready or
     * torpor); while it is not this minion's turn, effects unlocking this minion or allowing it to
     * block as if unlocked cost {@code +1} pool; this minion may burn this card and unlock as a
     * directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder burdenTheMind(String id) {
        Objects.requireNonNull(id, "Card id is null");
        BiPredicate<Game, View> anyInPlayMinion = allOf(isMinion(), anyOf(isReady(), isInTorpor()));
        return MasterCardHelpers.masterCard(id, "Burden the Mind", null, 1, false, false, false, false)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext ctx) {
                        if (ctx == null || ctx.game() == null || !isActiveInPlayPermanent(ctx.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        View host = source.attachedTo().orElse(null);
                        if (host == null || !host.isInPlay() || host.isAnyContested()) {
                            return CostDelta.ZERO;
                        }
                        if (Objects.equals(ctx.game().view().activePlayerId(), host.controllerId())) {
                            return CostDelta.ZERO;
                        }
                        return isBurdenTheMindUnlockOrWakeEffect(ctx.game(), host, ctx)
                                ? CostDelta.pool(1)
                                : CostDelta.ZERO;
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(canPayPool(1), existsViewMatching(anyInPlayMinion)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion for Burden the Mind")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isAnyContested()
                                                && anyInPlayMinion.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView)
                                .map(game::getView)
                                .filter(v -> v.isInPlay() && !v.isAnyContested() && anyInPlayMinion.test(game, v))
                                .ifPresent(target -> StandardGameActions.putPlayedMasterInPlay(game, av, target))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Burden the Mind: Burn Card and Unlock")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    MasterCardHelpers.findActionSource(game, action)
                                            .filter(View::isInPlay)
                                            .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src));
                                    action.actingMinion().set(Attributes.LOCKED, false);
                                }))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Bureaucratic Overload} ({@code 100269}): unique master; political actions
     * (card-backed and non-card via {@link CostModifier.CostContext#isPoliticalAction()}) cost
     * {@code +1} blood; any vampire can call a {@code +1} stealth referendum to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bureaucraticOverload(String id) {
        Objects.requireNonNull(id, "Card id is null");
        String burnActionId = id + ":burn";
        return MasterCardHelpers.masterCard(id, "Bureaucratic Overload", null, 0, true, false, false, false)
                .costModifier(new CostModifier() {
                    @Override
                    public CostDelta delta(CostContext context) {
                        return context != null && context.isPoliticalAction()
                                ? CostDelta.blood(1)
                                : CostDelta.ZERO;
                    }

                    @Override
                    public CostDelta delta(View source, CostContext context) {
                        if (context == null || context.game() == null
                                || !isActiveInPlayPermanent(context.game(), source)) {
                            return CostDelta.ZERO;
                        }
                        return delta(context);
                    }
                })
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(burnActionId + ":ref", 0))
                .gameAction(MasterCardHelpers.putInPlayMasterAction_Wave21(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(burnActionId)
                        .name("Bureaucratic Overload: Call Referendum to Burn")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.POLITICAL)
                                .baseStealth(1)
                                .directed(false)
                                .referendumDefinitionId(burnActionId + ":ref"))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null));
    }

    /**
     * Builds {@code Burial Site Hunting Ground} ({@code 102311}): unique hunting ground location,
     * cost 2 pool, requires ready Path of Death and the Soul vampire; during controller's unlock
     * phase, a ready controlled Path of Death and the Soul vampire gains 1 blood (capped at
     * capacity) OR a ready controlled Wraith or Zombie ally gains 1 life (capped at starting life),
     * enforcing 1 hunting ground per minion per turn and {@code !isAnyContested()}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder burialSiteHuntingGround(String id) {
        Objects.requireNonNull(id, "Card id is null");
        return CardBuilder.create(id)
                .name("Burial Site Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .path(PATH_DEATH_AND_THE_SOUL)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.huntingGroundPlay(
                        2,
                        controlsMinionMatching(allOf(isReady(), isVampire(), hasPath(PATH_DEATH_AND_THE_SOUL)))))
                .providedGameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .description("Ready Path of Death and the Soul vampire gains 1 blood or Wraith/Zombie ally gains 1 life")
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                                && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !eligibleBurialSiteTargets(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Path of Death and the Soul vampire or Wraith/Zombie ally")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleBurialSiteTargets(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> resolveBurialSiteUnlock(game, av)));
    }

    private static boolean isActiveInPlayPermanent(Game game, View provider) {
        return game != null
                && provider != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider);
    }

    private static boolean isUnlockedActivePermanentControlledBy(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

    private static List<UUID> nonUniqueLibraryEquipmentIds(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return List.of();
        }
        return game.view().player(playerId).library().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> MasterCardHelpers.hasCardType(card, EQUIPMENT_TYPE) && !card.isUnique())
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static void resolveBlackMarketCacheLoad(Game game, GameActionView av) {
        PlayerView player = av.controller().as(PlayerView.class);
        View cache = av.optionalId(Attributes.TARGET_CARD_2)
                .filter(game::hasView)
                .map(game::getView)
                .or(av::provider)
                .orElse(null);
        if (cache == null || !cache.isInPlay()) {
            player.shuffle(player.library());
            return;
        }
        Set<UUID> seen = new LinkedHashSet<>();
        int cachedCount = 0;
        for (UUID cid : MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse(""))) {
            if (cachedCount >= 3 || !seen.add(cid) || !game.hasView(cid)) {
                continue;
            }
            View equip = game.getView(cid);
            boolean valid = equip.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                    && player.id().equals(equip.ownerId())
                    && equip.optionalCard()
                    .map(c -> MasterCardHelpers.hasCardType(c, EQUIPMENT_TYPE) && !c.isUnique())
                    .orElse(false);
            if (valid) {
                equip.moveTo(Region.REMOVED);
                cache.attachView(equip);
                cachedCount++;
            }
        }
        player.reconcile();
        player.shuffle(player.library());
        cache.reconcile();
        game.checkContest(cache);
        if (cachedCount == 0 || cache.attachedViews().isEmpty()) {
            StandardGameActions.burnPermanentToAshHeap(game, cache);
        }
        game.reconcile();
    }

    private static void resolveBlackMarketCacheDraw(Game game, GameActionView av) {
        PlayerView player = av.controller().as(PlayerView.class);
        View cache = av.provider().orElse(null);
        Optional<UUID> chosenOpt = av.optionalId(Attributes.TARGET_CARD);
        if (cache != null
                && isActiveInPlayPermanent(game, cache)
                && chosenOpt.isPresent()
                && game.hasView(chosenOpt.get())) {
            View equip = game.getView(chosenOpt.get());
            boolean stillAttached = cache.id().equals(equip.attachedToId().orElse(null))
                    && equip.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED;
            if (stillAttached) {
                cache.detachView(equip);
                equip.set(Attributes.ATTACHED_TO, (String) null);
                equip.set(Attributes.INDEX, player.hand().size());
                equip.moveTo(Region.HAND);
                cache.reconcile();
                if (cache.attachedViews().isEmpty()) {
                    StandardGameActions.burnPermanentToAshHeap(game, cache);
                }
                player.reconcile();
                return;
            }
        }
        StandardGameActions.declineCurrentDrawReplacement(player, av);
    }

    private static boolean isCancelableNonOutOfTurnMaster(Game game) {
        if (game == null) {
            return false;
        }
        GameActionView current = game.view().currentGameAction().orElse(null);
        if (current == null
                || current.state() == GameActionState.CANCELLED
                || current.actionType() != GameActionType.MASTER
                || current.definition().isOutOfTurn()) {
            return false;
        }
        boolean hasOutOfTurnSubtype = current.provider()
                .flatMap(View::optionalCard)
                .map(c -> c.hasSubtype(SUBTYPE_OUT_OF_TURN))
                .orElse(false);
        if (hasOutOfTurnSubtype) {
            return false;
        }
        return current.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent()
                || current.provider().map(p -> p.type() == EntityType.CARD && !p.isInPlay()).orElse(false);
    }

    private static void refundMasterPhaseAction(Game game, GameActionView canceledMaster) {
        if (!(canceledMaster.controller() instanceof PlayerView targetPlayer) || targetPlayer.isOusted()) {
            return;
        }
        boolean inTheirMasterPhase = game.view().phase() == Phase.MASTER
                && targetPlayer.id().equals(game.view().activePlayerId());
        if (inTheirMasterPhase) {
            targetPlayer.set(Attributes.MASTER_ACTIONS, targetPlayer.masterActions() + 1);
        } else {
            int existing = targetPlayer.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0);
            targetPlayer.set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, existing + 1);
        }
    }

    private static List<UUID> spiritusHandCardIds(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return List.of();
        }
        return game.view().player(playerId).hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> card.get(Disciplines.SPIRITUS) != null)
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static void resolveBlessingOfTheBeastPlay(
            Game game, GameActionView av, BiPredicate<Game, View> validHost) {
        PlayerView ctrl = game.view().player(av.controllerId());
        View host = av.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> ctrl.id().equals(v.controllerId()) && validHost.test(game, v))
                .orElse(null);
        if (host == null) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        StandardGameActions.putPlayedMasterInPlay(game, av, host);
        View blessing = av.provider().orElse(null);
        if (blessing == null || !blessing.isInPlay()) {
            return;
        }
        int placed = 0;
        Set<UUID> seen = new LinkedHashSet<>();
        for (UUID cid : MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
            if (!seen.add(cid) || !game.hasView(cid)) {
                continue;
            }
            View card = game.getView(cid);
            boolean validCard = card.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                    && ctrl.id().equals(card.controllerId())
                    && card.optionalCard()
                    .map(c -> c.get(Disciplines.SPIRITUS) != null)
                    .orElse(false);
            if (validCard) {
                card.moveTo(Region.REMOVED);
                card.set(Attributes.ATTACHED_TO, blessing.id());
                card.set(BLESSING_OF_THE_BEAST_STORED_FLAG, true);
                card.set(Attributes.PRIVATE_PEEK_VIEWER, ctrl.id());
                placed++;
            }
        }
        blessing.set(BLESSING_OF_THE_BEAST_LOADED, true);
        if (placed == 0) {
            StandardGameActions.burnPermanentToAshHeap(game, blessing);
        }
        ctrl.reconcile();
        game.reconcile();
    }

    private static int countStoredBlessingCards(Game game, View blessing) {
        return (int) game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                        && v.optionalBoolean(BLESSING_OF_THE_BEAST_STORED_FLAG, false)
                        && blessing.id().equals(v.attachedToId().orElse(null)))
                .count();
    }

    private static void burnStoredBlessingCards(Game game, View blessing) {
        List<View> stored = game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                        && v.optionalBoolean(BLESSING_OF_THE_BEAST_STORED_FLAG, false)
                        && blessing.id().equals(v.attachedToId().orElse(null)))
                .toList();
        for (View card : stored) {
            card.set(BLESSING_OF_THE_BEAST_STORED_FLAG, (String) null);
            card.set(Attributes.PRIVATE_PEEK_VIEWER, (UUID) null);
            card.set(Attributes.ATTACHED_TO, (UUID) null);
            card.moveTo(Region.ASH_HEAP);
        }
        if (!stored.isEmpty()) {
            game.reconcile();
        }
    }

    private static List<UUID> eligibleBlindSpotFirstVampires(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        if (MasterCardHelpers.preyOf(game, controllerId).filter(p -> !p.isOusted()).isEmpty()) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && controllerId.equals(v.controllerId())
                        && isVampire().test(game, v)
                        && anyOf(isReady(), isInTorpor()).test(game, v))
                .filter(vamp -> !eligibleBlindSpotPreyTargets(game, controllerId, vamp).isEmpty())
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleBlindSpotPreyTargets(Game game, UUID controllerId, View firstVamp) {
        if (game == null || controllerId == null || firstVamp == null) {
            return List.of();
        }
        PlayerView prey = MasterCardHelpers.preyOf(game, controllerId)
                .filter(p -> !p.isOusted())
                .orElse(null);
        if (prey == null) {
            return List.of();
        }
        int firstCapacity = MasterCardHelpers.capacityOf(firstVamp);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && prey.id().equals(v.controllerId())
                        && anyOf(isReady(), isInTorpor()).test(game, v))
                .filter(v -> isAlly().test(game, v)
                        || (isVampire().test(game, v) && MasterCardHelpers.capacityOf(v) < firstCapacity))
                .map(View::id)
                .toList();
    }

    private static void appendCsvToken(View target, String attribute, String token) {
        String existing = target.optionalString(attribute).orElse("");
        if (MasterCardHelpers.containsToken(existing, token)) {
            return;
        }
        target.set(attribute, existing.isBlank() ? token : existing + "," + token);
    }

    private static boolean isBloodDollUsableOnHost(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.isUsedThisTurn()
                && subject != null
                && subject.isInPlay()
                && !subject.isAnyContested()
                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                && Objects.equals(game.view().activePlayerId(), subject.controllerId());
    }

    private static void handleBloodTurnipCombatStart(Game game, View turnip, String rehomeId) {
        if (!isActiveInPlayPermanent(game, turnip)) {
            return;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        UUID hostId = turnip.attachedToId().orElse(null);
        if (combat == null || hostId == null || !combat.isCombatant(hostId)) {
            return;
        }
        String combatKey = combat.id().toString();
        if (combatKey.equals(turnip.optionalString(BLOOD_TURNIP_LAST_COMBAT).orElse(""))) {
            return;
        }
        UUID opposingId = combat.opposingMinionId(hostId);
        if (opposingId == null || !game.hasView(hostId) || !game.hasView(opposingId)) {
            return;
        }
        View host = game.getView(hostId);
        View opposing = game.getView(opposingId);
        turnip.set(BLOOD_TURNIP_LAST_COMBAT, combatKey);

        // Detach and move Blood Turnip to opposing minion first so burning a 1-life ally host cannot burn it.
        host.detachView(turnip);
        opposing.attachView(turnip);

        int hostAvailable = CardRequirements.paysBloodWithLife(host)
                ? host.optionalInteger(Attributes.LIFE, 0)
                : host.optionalInteger(Attributes.BLOOD, 0);
        if (hostAvailable > 0) {
            StandardGameActions.payBlood(host, 1);
            if (CardRequirements.paysBloodWithLife(opposing)) {
                opposing.set(Attributes.LIFE, opposing.optionalInteger(Attributes.LIFE, 0) + 1);
            } else {
                StandardGameActions.gainBloodCapped(opposing, 1);
            }
        }
        game.reconcile();

        if (hasSect(Sect.ANARCH).test(game, opposing)) {
            List<UUID> targets = eligibleBloodTurnipTargets(game, hostId);
            if (targets.size() > 1) {
                StandardGameActions.openFollowUpPrompt(
                        game,
                        rehomeId,
                        opposing.controllerId(),
                        opposing.controllerId(),
                        null,
                        Map.of(
                                Attributes.TARGET_CARD, turnip.id().toString(),
                                Attributes.TARGET_MINION_2, hostId.toString()));
            }
        }
    }

    private static List<UUID> eligibleBloodTurnipTargets(Game game, UUID excludedHostId) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && isMinion().test(game, v)
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && !v.id().equals(excludedHostId))
                .map(View::id)
                .toList();
    }

    private static void handleBountyCombatTorpor(Game game, View bounty, UUID torporedId) {
        if (!isActiveInPlayPermanent(game, bounty) || torporedId == null) {
            return;
        }
        UUID hostId = bounty.attachedToId().or(() -> bounty.optionalId(Attributes.TARGET_MINION)).orElse(null);
        if (!torporedId.equals(hostId)) {
            return;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(hostId)) {
            return;
        }
        int counters = bounty.optionalInteger(Attributes.BOUNTY_COUNTERS, 0);
        if (counters <= 0) {
            return;
        }
        UUID oppId = combat.opposingMinionId(hostId);
        int take = Math.min(2, counters);
        if (oppId != null && game.hasView(oppId)) {
            PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
            if (oppCtrl != null && !oppCtrl.isOusted()) {
                MasterCardHelpers.gainPool(oppCtrl, take);
            }
        }
        int remaining = counters - take;
        bounty.set(Attributes.BOUNTY_COUNTERS, remaining);
        if (remaining <= 0) {
            StandardGameActions.burnPermanentToAshHeap(game, bounty);
        }
        game.reconcile();
    }

    private static void handleBountyBurnOrDiablerie(Game game, View bounty, UUID victimId, UUID beneficiaryMinionId) {
        if (!isActiveInPlayPermanent(game, bounty) || victimId == null || beneficiaryMinionId == null) {
            return;
        }
        UUID hostId = bounty.attachedToId().or(() -> bounty.optionalId(Attributes.TARGET_MINION)).orElse(null);
        if (!victimId.equals(hostId)) {
            return;
        }
        int counters = bounty.optionalInteger(Attributes.BOUNTY_COUNTERS, 0);
        if (counters <= 0 || !game.hasView(beneficiaryMinionId)) {
            return;
        }
        PlayerView beneficiaryCtrl = game.view().player(game.getView(beneficiaryMinionId).controllerId());
        if (beneficiaryCtrl != null && !beneficiaryCtrl.isOusted()) {
            MasterCardHelpers.gainPool(beneficiaryCtrl, counters);
        }
        bounty.set(Attributes.BOUNTY_COUNTERS, 0);
        StandardGameActions.burnPermanentToAshHeap(game, bounty);
        game.reconcile();
    }

    private static boolean isBritishMuseumPostActionEligible(Game game, View subject) {
        if (game == null || !(subject instanceof PlayerView player)) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.outcome().orElse(null) != ActionOutcome.SUCCESSFUL
                || action.actionKind() != ActionKind.EQUIP
                || !action.optionalBoolean(BRITISH_MUSEUM_EQUIP_FROM_HAND, false)) {
            return false;
        }
        View actor = action.actingMinion();
        return actor != null
                && actor.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !actor.isAnyContested()
                && actor.optionalBoolean(Attributes.LOCKED, false)
                && !actor.optionalBoolean(Attributes.BRITISH_MUSEUM_USED_THIS_TURN, false)
                && player.id().equals(actor.controllerId());
    }

    private static List<UUID> masterHandCardIds(Game game, UUID playerId) {
        if (game == null || playerId == null || !game.hasView(playerId)) {
            return List.of();
        }
        return game.view().player(playerId).hand().stream()
                .filter(c -> c.optionalCard()
                        .map(card -> MasterCardHelpers.MASTER_TYPE.equalsIgnoreCase(card.get(Card.TYPE)))
                        .orElse(false))
                .map(View::id)
                .toList();
    }

    private static void burnBrothersGrimmForPool(Game game, View grimm) {
        PlayerView ctrl = game.view().player(grimm.controllerId());
        grimm.set(Attributes.BROTHERS_GRIMM_COUNTERS, 0);
        StandardGameActions.burnPermanentToAshHeap(game, grimm);
        if (ctrl != null && !ctrl.isOusted()) {
            MasterCardHelpers.gainPool(ctrl, 5);
        }
    }

    private static void resolveBrothersGrimmSteal(Game game, GameActionView av, String cancelStealId) {
        View grimm = av.provider().orElse(null);
        if (!isActiveInPlayPermanent(game, grimm)) {
            return;
        }
        PlayerView stealer = game.view().player(av.controllerId());
        UUID discardId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (stealer == null || stealer.isOusted() || stealer.masterActions() < 1
                || discardId == null || !game.hasView(discardId)) {
            return;
        }
        CardView discardCard = MasterCardHelpers.findCardView(game, discardId).orElse(null);
        if (discardCard == null
                || discardCard.optionalEnum(Attributes.REGION, Region.class, null) != Region.HAND
                || !stealer.id().equals(discardCard.controllerId())
                || !discardCard.optionalCard()
                .map(c -> MasterCardHelpers.MASTER_TYPE.equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false)) {
            return;
        }
        stealer.set(Attributes.MASTER_ACTIONS, stealer.masterActions() - 1);
        stealer.discardCard(discardCard);

        PlayerView currentCtrl = game.view().player(grimm.controllerId());
        if (currentCtrl != null && !currentCtrl.isOusted()
                && !masterHandCardIds(game, currentCtrl.id()).isEmpty()) {
            StandardGameActions.openFollowUpPrompt(
                    game,
                    cancelStealId,
                    currentCtrl.id(),
                    currentCtrl.id(),
                    null,
                    Map.of(
                            Attributes.TARGET_CARD, grimm.id().toString(),
                            Attributes.TARGET_PLAYER, stealer.id().toString()));
        } else {
            StandardGameActions.transferPermanentControl(game, grimm, stealer);
        }
        game.reconcile();
    }

    private static void resolveBrothersGrimmCancelSteal(Game game, GameActionView av) {
        PlayerView currentCtrl = game.view().player(av.controllerId());
        View grimm = av.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .or(av::provider)
                .orElse(null);
        UUID stealerId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
        Optional<UUID> discardId = av.optionalId(Attributes.TARGET_CARD_2);
        if (discardId.isPresent() && game.hasView(discardId.get())) {
            CardView discardCard = MasterCardHelpers.findCardView(game, discardId.get()).orElse(null);
            if (discardCard != null
                    && discardCard.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                    && currentCtrl.id().equals(discardCard.controllerId())
                    && discardCard.optionalCard()
                    .map(c -> MasterCardHelpers.MASTER_TYPE.equalsIgnoreCase(c.get(Card.TYPE)))
                    .orElse(false)) {
                currentCtrl.discardCard(discardCard);
                game.reconcile();
                return;
            }
        }
        if (grimm != null && grimm.isInPlay() && stealerId != null && game.hasView(stealerId)) {
            PlayerView stealer = game.view().player(stealerId);
            if (stealer != null && !stealer.isOusted()) {
                StandardGameActions.transferPermanentControl(game, grimm, stealer);
            }
        }
        game.reconcile();
    }

    private static boolean isBrujahFrenzyUsable(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null || action.state() != ActionState.BLOCKS_DECLINED) {
            return false;
        }
        View actor = action.actingMinion();
        if (actor == null
                || !actor.isInPlay()
                || actor.isAnyContested()
                || actor.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || !isVampire().test(game, actor)
                || !hasClan(MasterCardHelpers.CLAN_BRUJAH).test(game, actor)
                || actor.booleanValue(Attributes.FRENZY_IMMUNE, false).value()) {
            return false;
        }
        if (subject.id().equals(actor.controllerId())) {
            return false;
        }
        return !brujahFrenzyTargetIds(game, actor.controllerId()).isEmpty();
    }

    private static List<UUID> brujahFrenzyTargetIds(Game game, UUID brujahControllerId) {
        if (game == null || brujahControllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && isMinion().test(game, v)
                        && !brujahControllerId.equals(v.controllerId()))
                .map(View::id)
                .toList();
    }

    private static boolean isBurdenTheMindUnlockOrWakeEffect(
            Game game, View host, CostModifier.CostContext ctx) {
        boolean targetsHost = (ctx.payingMinion() != null && host.id().equals(ctx.payingMinion().id()))
                || game.view().currentGameAction()
                .filter(ga -> host.id().equals(ga.optionalId(Attributes.TARGET_MINION).orElse(null))
                        || host.id().equals(ga.optionalId(Attributes.SUBJECT).orElse(null)))
                .isPresent();
        if (!targetsHost) {
            return false;
        }
        GameActionDefinition def = ctx.gameActionDefinition();
        if (def == null) {
            return false;
        }
        Optional<ActionEffectDefinition> effOpt = game.actionEffectDefinitions().findById(def.id());
        if (effOpt.isPresent()) {
            ActionEffectDefinition eff = effOpt.get();
            if (eff.wakesSubject()) {
                return true;
            }
            if (eff.requiresBlockDeclaration() && host.optionalBoolean(Attributes.LOCKED, false)) {
                return true;
            }
        }
        String nameLower = def.name() != null ? def.name().toLowerCase(Locale.ROOT) : "";
        String idLower = def.id() != null ? def.id().toLowerCase(Locale.ROOT) : "";
        return host.optionalBoolean(Attributes.LOCKED, false)
                && (nameLower.contains("unlock") || nameLower.contains("wake")
                || idLower.contains("unlock") || idLower.contains("wake"));
    }

    private static List<UUID> eligibleBurialSiteTargets(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) == 0)
                .filter(v -> isBurialSiteVampire(game, v) || isBurialSiteWraithOrZombieAlly(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isBurialSiteVampire(Game game, View v) {
        return isVampire().test(game, v) && hasPath(PATH_DEATH_AND_THE_SOUL).test(game, v);
    }

    private static boolean isBurialSiteWraithOrZombieAlly(Game game, View v) {
        return isAlly().test(game, v)
                && v.optionalCard()
                .map(c -> c.hasSubtype(SUBTYPE_WRAITH) || c.hasSubtype(SUBTYPE_ZOMBIE))
                .orElse(false);
    }

    private static void resolveBurialSiteUnlock(Game game, GameActionView av) {
        View provider = av.provider().orElse(null);
        if (!isActiveInPlayPermanent(game, provider)
                || provider.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)
                || !av.controllerId().equals(provider.controllerId())
                || provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
            return;
        }
        UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
        if (!game.hasView(targetId)) {
            return;
        }
        View target = game.getView(targetId);
        if (target.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                || target.isAnyContested()
                || !av.controllerId().equals(target.controllerId())
                || target.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
            return;
        }
        if (isBurialSiteVampire(game, target)) {
            provider.set(Attributes.HUNTING_GROUND_USED, 1);
            target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
            StandardGameActions.gainBloodCapped(target, 1);
        } else if (isBurialSiteWraithOrZombieAlly(game, target)) {
            provider.set(Attributes.HUNTING_GROUND_USED, 1);
            target.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, 1);
            int curLife = target.optionalInteger(Attributes.LIFE, 0);
            int startLife = target.optionalInteger(Attributes.STARTING_LIFE)
                    .orElseGet(() -> LibraryCardSupport.startingLifeOf(target));
            int nextLife = startLife > 0 ? Math.min(startLife, curLife + 1) : curLife + 1;
            target.set(Attributes.LIFE, Math.max(curLife, nextLife));
        }
        game.reconcile();
    }
}
