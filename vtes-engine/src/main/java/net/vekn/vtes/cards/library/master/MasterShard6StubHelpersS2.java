package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.library.LibraryActionModifiers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.*;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Full implementations and audit remediations for Masters Shard 6, Slice 2
 * ({@code 101855 Spontaneous Power} through {@code 102005 Traditionalist}, 32 cards total).
 * <p>
 * Covers all 32 Slice 2 cards: {@code 101855}, {@code 102390}, {@code 101862}, {@code 101868},
 * {@code 101877}, {@code 101878}, {@code 101879}, {@code 101881}, {@code 101884}, {@code 101890},
 * {@code 101893}, {@code 101896}, {@code 101904}, {@code 101912}, {@code 101917}, {@code 101924},
 * {@code 101927}, {@code 101933}, {@code 101953}, {@code 101955}, {@code 101956}, {@code 101958},
 * {@code 102343}, {@code 101965}, {@code 101968}, {@code 101969}, {@code 101980}, {@code 101987},
 * {@code 101989}, {@code 102001}, {@code 102002}, and {@code 102005}.
 */
public final class MasterShard6StubHelpersS2 {

    /**
     * Follow-up prompt game action ID for {@code Succubus Club} ({@code 101893}) trade response.
     */
    public static final String SUCCUBUS_CLUB_RESPOND = "101893:respond";

    /**
     * Follow-up prompt game action ID for {@code Temptation of Greater Power} ({@code 101955})
     * sequential clockwise bidding.
     */
    public static final String TEMPTATION_BID = "101955:bid";

    /**
     * Follow-up prompt game action ID for {@code Tomb of Rameses III} ({@code 101987}) target
     * selection when control changes.
     */
    public static final String TOMB_CHOOSE_TARGET = "101987:choose_target";

    /**
     * Follow-up prompt game action ID for {@code Tomb of Rameses III} ({@code 101987}) optional
     * end-of-influence move to ready region.
     */
    public static final String TOMB_READY_CHOICE = "101987:ready_choice";

    /**
     * Follow-up prompt game action ID for {@code Tower of London} ({@code 102001}) optional lock
     * for {@code +1} pool after any Methuselah's successful {@code [nec]} action.
     */
    public static final String TOWER_OF_LONDON_LOCK_POOL = "102001:lock_pool";

    private static final String CARD_AYE = "100120";
    private static final String CARD_ORUN = "101331";
    private static final String CARD_SUNSET_STRIP = "101904";
    private static final String CARD_TERRIFYING_VISAGE = "102343";
    private static final String CARD_TOY_CHEST_IMMUNE_VAMPIRE = "201385";

    private static final String CLAN_BAALI = "Baali";
    private static final String CLAN_BANU_HAQIM = "Banu Haqim";
    private static final String CLAN_BLOOD_BROTHER = "Blood Brother";
    private static final String CLAN_GANGREL_ANTITRIBU = "Gangrel antitribu";
    private static final String CLAN_GIOVANNI = "Giovanni";
    private static final String CLAN_LASOMBRA = "Lasombra";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_NOSFERATU = "Nosferatu";
    private static final String CLAN_NOSFERATU_ANTITRIBU = "Nosferatu antitribu";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_TOREADOR = "Toreador";
    private static final String CLAN_TRUE_BRUJAH = "True Brujah";

    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String OPTION_ACCEPT = "ACCEPT";
    private static final String OPTION_BLOOD = "BLOOD";
    private static final String OPTION_DECLINE = "DECLINE";
    private static final String OPTION_KEEP_TOP = "KEEP_TOP";
    private static final String OPTION_LOCK = "LOCK";
    private static final String OPTION_MOVE_BOTTOM = "MOVE_BOTTOM";
    private static final String OPTION_MOVE_TO_READY = "MOVE_TO_READY";
    private static final String PATH_CATHARI = "Cathari";
    private static final String SUBTYPE_MORTAL = "Mortal";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String TYPE_RETAINER = "Retainer";
    private static final int TEMPTATION_MAX_CREDIT = 5;

    private MasterShard6StubHelpersS2() {
    }

    /**
     * Registers all 32 Master cards of Shard 6, Slice 2 ({@code 101855 Spontaneous Power} through
     * {@code 102005 Traditionalist}) into {@code cards}.
     *
     * @param cards destination map keyed by KRCG card identifier
     */
    static void register(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards is null");
        add(cards, spontaneousPower("101855"));
        add(cards, stPatricksCathedralNewYork("102390"));
        add(cards, staticVirtue("101862"));
        add(cards, steamTunnels("101868"));
        add(cards, storageAnnex("101877"));
        add(cards, stormSewers("101878"));
        add(cards, strainedVitaeSupply("101879"));
        add(cards, theStrangerAmongUs("101881"));
        add(cards, striga("101884"));
        add(cards, subduedByTheBlood("101890"));
        add(cards, succubusClub("101893"));
        add(cards, suddenReversal("101896"));
        add(cards, sunsetStripHollywood("101904"));
        add(cards, svadharma("101912"));
        add(cards, swissCut("101917"));
        add(cards, tabrizAssembly("101924"));
        add(cards, tajdid("101927"));
        add(cards, talonsOfTheDead("101933"));
        add(cards, templeHuntingGround("101953"));
        add(cards, temptationOfGreaterPower("101955"));
        add(cards, tendTheFlock("101956"));
        add(cards, tensionInTheRanks("101958"));
        add(cards, terrifyingVisage("102343"));
        add(cards, thaumaturgy("101965"));
        add(cards, therboldRealty("101968"));
        add(cards, thickerThanBlood("101969"));
        add(cards, threestarCabCompany("101980"));
        add(cards, tombOfRamesesIii("101987"));
        add(cards, toreadorGrandBall("101989"));
        add(cards, towerOfLondon("102001"));
        add(cards, toyChestTest("102002"));
        add(cards, traditionalist("102005"));
    }

    /**
     * Builds {@code Spontaneous Power} ({@code 101855}): unique master, cost 2 pool; put on any
     * uncontested ready or torpor vampire (transferring controller if needed) and choose a
     * Discipline to grant {@code +1} level; counts as a Master: Discipline card only while in play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spontaneousPower(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = activeReadyOrTorporVampire();
        return CardBuilder.create(id)
                .name("Spontaneous Power")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .inPlayDisciplineCard()
                .poolCost(2)
                .attributeEffect(MasterCardHelpers.dynamicChosenDisciplineEffect("Spontaneous Power"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire to receive Spontaneous Power")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> matchingViewIds(av.game(), validHost))
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.DISCIPLINE)
                                .description("Choose a Discipline to grant with Spontaneous Power")
                                .options(MasterCardHelpers.VAMPIRE_DISCIPLINE_OPTIONS)
                                .build())
                        .evaluate((game, av) -> {
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            String discipline = av.optionalString(Attributes.OPTION).orElse("");
                            if (targetId == null || !game.hasView(targetId) || discipline.isBlank()) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            View target = game.getView(targetId);
                            if (!validHost.test(game, target)) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            View attached = MasterCardHelpers.attachMasterTransferringController(game, av, target);
                            if (attached != null) {
                                attached.set(Attributes.OPTION, discipline);
                            }
                            target.reconcile();
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code St. Patrick's Cathedral, New York} ({@code 102390}): Lasombra unique location,
     * cost 1 pool; during your unlock phase, lock to look at and reorder the top 3 cards of your
     * library, then optionally move them to the bottom in that order.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stPatricksCathedralNewYork(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("St. Patrick's Cathedral, New York")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_LASOMBRA)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.LASOMBRA)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":scry")
                        .name("St. Patrick's Cathedral: Look at & Reorder Top 3 Library Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(), noActiveGameAction()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer()
                                .test(game, provider, subject)
                                && subject instanceof PlayerView p && !p.library().isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose the order for the top 3 cards of your library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 3)
                                .candidates(av -> av.game().view().player(av.controllerId()).library().stream()
                                        .limit(3).map(View::id).toList())
                                .build())
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to keep the reordered cards on top or move them to the bottom of your library")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPTION_KEEP_TOP, "Keep on top of library"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_MOVE_BOTTOM, "Move reordered cards to bottom of library")))
                                .selections(0, 1)
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, loc, ctrl)
                                    || ctrl.library().isEmpty()) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            List<CardView> top = ctrl.library().stream().limit(3).toList();
                            List<CardView> ordered = MasterCardHelpers.reorderSubset(top,
                                    MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD_2).orElse("")));
                            boolean toBottom = OPTION_MOVE_BOTTOM.equalsIgnoreCase(
                                    av.optionalString(Attributes.OPTION).orElse(OPTION_KEEP_TOP));
                            if (toBottom) {
                                for (CardView c : ordered) {
                                    MasterCardHelpers.moveToBottomOfLibrary(ctrl, c);
                                }
                            } else {
                                MasterCardHelpers.applyTopLibraryOrder(ctrl, ordered);
                            }
                            ctrl.reconcile();
                        })));
    }

    /**
     * Builds {@code Static Virtue} ({@code 101862}): requires a ready Laibon; choose a Laibon you
     * control; if moved to ready during your last influence phase, move up to
     * {@code floor((capacity - 4) / 2)} equal pairs of {@code Aye} and {@code Orun}
     * ({@code [LSJ 20051127]}) from your hand or library to that Laibon, otherwise move up to one
     * {@code Aye} or {@code Orun}; shuffle library and draw replacements for any taken from hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder staticVirtue(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> controlledLaibon = allOf(activeReadyOrTorporVampire(), hasSect(Sect.LAIBON));
        return CardBuilder.create(id)
                .name("Static Virtue")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyVampireOfSect(Sect.LAIBON))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Laibon you control to receive Aye and Orun cards")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> controlledMatchingIds(av.game(), av.controllerId(), controlledLaibon))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose Aye cards (or one Aye or Orun if not moved last influence phase) from your hand or library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND, Region.LIBRARY)
                                .selections(0, 10)
                                .candidates(MasterShard6StubHelpersS2::staticVirtueFirstCandidates)
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .description("Choose an equal number of Orun cards from your hand or library")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND, Region.LIBRARY)
                                .selections(0, 10)
                                .candidates(MasterShard6StubHelpersS2::staticVirtueSecondCandidates)
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View host = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .filter(v -> ctrl.id().equals(v.controllerId()) && controlledLaibon.test(game, v))
                                    .orElse(null);
                            if (host == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            List<CardView> toAttach = resolveStaticVirtueCards(game, av, ctrl, host);
                            int takenFromHand = 0;
                            for (CardView card : toAttach) {
                                if (card.region() == Region.HAND) {
                                    takenFromHand++;
                                }
                                card.moveTo(Region.IN_PLAY);
                                host.attachView(card);
                                game.checkContest(card);
                                card.syncProvidedGameActions();
                            }
                            if (takenFromHand > 0) {
                                reindexHand(ctrl);
                            }
                            ctrl.shuffle(ctrl.library());
                            if (takenFromHand > 0) {
                                GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), takenFromHand);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            host.reconcile();
                            ctrl.reconcile();
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Steam Tunnels} ({@code 101868}): Nosferatu antitribu unique location; lock
     * during your master phase to look at the top three cards in your prey's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder steamTunnels(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Steam Tunnels")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_NOSFERATU_ANTITRIBU)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.NOSFERATU_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":peek")
                        .name("Steam Tunnels: Look at Top 3 Cards of Prey's Library")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(), noActiveGameAction()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer()
                                .test(game, provider, subject)
                                && MasterCardHelpers.preyOf(game, subject.id()).map(p -> !p.library().isEmpty()).orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, loc, ctrl)) {
                                return;
                            }
                            MasterCardHelpers.preyOf(game, ctrl.id()).filter(p -> !p.library().isEmpty()).ifPresent(prey -> {
                                loc.set(Attributes.LOCKED, true);
                                List<CardView> topThree = prey.library().stream().limit(3).toList();
                                loc.set(Attributes.OPTION, topThree.stream()
                                        .map(c -> c.id().toString()).collect(Collectors.joining(",")));
                                String names = topThree.stream()
                                        .map(c -> c.optionalCard().map(Card::name).orElse("Unknown"))
                                        .collect(Collectors.joining(", "));
                                game.view().appendCurrentActionLogDetail("Steam Tunnels peeked: " + names);
                            });
                        })));
    }

    /**
     * Builds {@code Storage Annex} ({@code 101877}): location; stores a face-down card from hand
     * out of play on play and allows exchanging a card from hand during controller's master phase
     * ({@code [LSJ 20001031]}, {@code [PIB 20121220]}, {@code [LSJ 20100527]}, {@code [LSJ 20021128]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder storageAnnex(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Storage Annex")
                .type(MasterCardHelpers.MASTER_TYPE)
                .location()
                .gameAction(StandardGameActions.storageAnnexPlay())
                .providedGameAction(StandardGameActions.storageAnnexExchange());
    }

    /**
     * Builds {@code Storm Sewers} ({@code 101878}): Nosferatu unique location; lock as a minion
     * you control announces an action so that if blocked, each round of the resulting combat is
     * automatically close range (skipping Determine Range per {@code [PIB 20120214]},
     * {@code [RTR 19970630]}, {@code [ANK 20180720]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stormSewers(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Storm Sewers")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_NOSFERATU)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.NOSFERATU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":close_range")
                        .name("Storm Sewers: Lock for Close Range Combat")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer()
                                .test(game, provider, subject)
                                && game.view().currentAction()
                                .filter(a -> subject.id().equals(a.actingPlayerId())
                                        && a.state() == ActionState.SELECT_BLOCKERS
                                        && !a.optionalBoolean(Attributes.STORM_SEWERS_CLOSE, false))
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, loc, ctrl)) {
                                return;
                            }
                            game.view().currentAction()
                                    .filter(a -> ctrl.id().equals(a.actingPlayerId())
                                            && a.state() == ActionState.SELECT_BLOCKERS
                                            && !a.optionalBoolean(Attributes.STORM_SEWERS_CLOSE, false))
                                    .ifPresent(a -> {
                                        loc.set(Attributes.LOCKED, true);
                                        a.set(Attributes.STORM_SEWERS_CLOSE, true);
                                    });
                        })));
    }

    /**
     * Builds {@code Strained Vitae Supply} ({@code 101879}): enters play; vampires do not get the
     * normal {@code +1} stealth on default rulebook hunt actions ({@code [PIB 20120204]}); any
     * Methuselah may use a master phase action to burn 1 pool and add 1 blood counter to this
     * card; burns when blood counters equal or exceed the number of active Methuselahs.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder strainedVitaeSupply(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Strained Vitae Supply")
                .type(MasterCardHelpers.MASTER_TYPE)
                .usesCounters(Attributes.BLOOD)
                .survivesZeroCounters()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Strained Vitae Supply: Put 1 Blood Counter from Pool")
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.MASTER), isActivePlayer(),
                                hasMasterAction(), canPayPool(1), noActiveGameAction()))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.isAnyContested() && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject instanceof PlayerView p && !p.isOusted())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!card.isInPlay() || card.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, card)
                                    || ctrl == null || ctrl.isOusted() || ctrl.pool() < 1) {
                                return;
                            }
                            StandardGameActions.payPool(game, ctrl, 1);
                            int nextBlood = card.optionalInteger(Attributes.BLOOD, 0) + 1;
                            card.set(Attributes.BLOOD, nextBlood);
                            long activePlayers = game.view().players().stream().filter(p -> !p.isOusted()).count();
                            if (nextBlood >= activePlayers) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code The Stranger Among Us} ({@code 101881}): cost 1 pool; search your crypt for a
     * scarce vampire, reveal it, place it face-down in your uncontrolled region, and shuffle.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theStrangerAmongUs(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.searchCryptToUncontrolledMaster(
                id, "The Stranger Among Us", 1, c -> c.isVampire() && c.isScarce(), 0);
    }

    /**
     * Builds {@code Striga} ({@code 101884}): trifle non-Discipline skill master; attach to an
     * infernal vampire without superior Striga {@code [STR]}; burns automatically on state check
     * if the host ceases to be infernal (matching {@code Maleficia} {@code 101149}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder striga(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Striga")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .nonDisciplineSkillMasterEffects("str")
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_if_not_infernal")
                        .name("Striga: Burn if Host Is Not Infernal")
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
                        "str", (game, v) -> v != null && v.booleanValue(Card.INFERNAL, false).value()));
    }

    /**
     * Builds {@code Subdued by the Blood} ({@code 101890}): Master: out-of-turn, trifle; playable
     * on your own turn when a vampire diablerizes a vampire of more than twice their capacity
     * (before the blood hunt referendum, if any); moves the victim from ash heap to owner's ready
     * region, transfers all blood from diablerist to victim, removes diablerist from the game,
     * and cancels any active blood hunt referendum for that diablerist.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder subduedByTheBlood(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Subdued by the Blood")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> parseSubduedPending(game).isPresent())
                        .evaluate((game, av) -> {
                            Optional<SubduedPending> pendingOpt = parseSubduedPending(game);
                            if (pendingOpt.isEmpty()) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            View diablerist = pendingOpt.get().diablerist();
                            View victim = pendingOpt.get().victim();
                            UUID victimOwnerId = victim.optionalId(Attributes.OWNER).orElse(victim.controllerId());
                            int diableristBlood = Math.max(0, diablerist.optionalInteger(Attributes.BLOOD, 0));
                            diablerist.set(Attributes.BLOOD, 0);

                            victim.set(Attributes.CONTROLLER, victimOwnerId);
                            victim.moveTo(Region.READY);
                            victim.set(Attributes.LOCKED, false);
                            int victimCap = victim.integerValue(Attributes.CAPACITY, 0).value();
                            int nextBlood = victim.optionalInteger(Attributes.BLOOD, 0) + diableristBlood;
                            victim.set(Attributes.BLOOD, victimCap > 0 ? Math.min(victimCap, nextBlood) : nextBlood);

                            for (View attached : List.copyOf(diablerist.attachedViews())) {
                                StandardGameActions.burnPermanentToAshHeap(game, attached);
                            }
                            diablerist.moveTo(Region.REMOVED);
                            game.view().set(Attributes.SUBDUED_BY_BLOOD_PENDING, (String) null);

                            cancelBloodHuntForDiablerist(game, diablerist.id());
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.checkContest(victim);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Succubus Club} ({@code 101893}, banned): unique location; during your unlock
     * phase, lock to propose and execute a consensual trade of pool, hand cards, and controlled
     * cards with another Methuselah, enforcing that neither ends below effective hand size.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder succubusClub(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Succubus Club")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .banned()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":trade")
                        .name("Succubus Club: Lock to Trade with Another Methuselah")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(), noActiveGameAction()))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer()
                                .test(game, provider, subject)
                                && subject instanceof PlayerView p && !otherActivePlayers(game, p.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                                .description("Choose another Methuselah to trade with")
                                .entityTypes(EntityType.PLAYER)
                                .candidates(av -> otherActivePlayers(av.game(), av.controllerId()))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose pool amount to offer in trade (0 for none)")
                                .min(0)
                                .max(av -> playerPoolOf(av.game(), av.controllerId()))
                                .unit("pool")
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose cards from your hand or cards you control to offer in trade")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.HAND, Region.IN_PLAY, Region.READY, Region.TORPOR)
                                .selections(0, 10)
                                .candidates(av -> tradeableCardIds(av.game(), av.controllerId(), av.providerId().orElse(null)))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView proposer = game.view().player(av.controllerId());
                            if (!MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, loc, proposer)) {
                                return;
                            }
                            UUID partnerId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
                            if (partnerId == null || !otherActivePlayers(game, proposer.id()).contains(partnerId)) {
                                return;
                            }
                            int poolOffer = Math.clamp(av.optionalInteger(Attributes.AMOUNT, 0), 0, Math.max(0, proposer.pool()));
                            Set<UUID> validTradeables = new LinkedHashSet<>(tradeableCardIds(game, proposer.id(), loc.id()));
                            List<UUID> offeredCards = MasterCardHelpers.parseUuidList(
                                            av.optionalString(Attributes.TARGET_CARD).orElse("")).stream()
                                    .filter(validTradeables::contains).distinct().toList();
                            loc.set(Attributes.LOCKED, true);
                            game.view().set(Attributes.TEMPTATION_BID_STATE,
                                    "TRADE|" + proposer.id() + "|" + partnerId + "|" + poolOffer + "|" + encodeUuidList(offeredCards));
                            StandardGameActions.openFollowUpPrompt(game, SUCCUBUS_CLUB_RESPOND, partnerId, loc.id(), null);
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(SUCCUBUS_CLUB_RESPOND)
                        .name("Succubus Club: Respond to Trade Offer")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to accept or decline the Succubus Club trade")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPTION_ACCEPT, "Accept trade"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_DECLINE, "Decline trade")))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose pool amount to trade back (0 for none)")
                                .min(0)
                                .max(av -> playerPoolOf(av.game(), av.controllerId()))
                                .unit("pool")
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose cards from your hand or cards you control to trade back")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.HAND, Region.IN_PLAY, Region.READY, Region.TORPOR)
                                .selections(0, 10)
                                .candidates(av -> tradeableCardIds(av.game(), av.controllerId(), null))
                                .build())
                        .evaluate(MasterShard6StubHelpersS2::resolveSuccubusClubTrade));
    }

    /**
     * Builds {@code Sudden Reversal} ({@code 101896}): out-of-turn master canceling a master card
     * played from hand by another Methuselah so its cost is not paid ({@code [RTR 20001020]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder suddenReversal(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Sudden Reversal")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(StandardGameActions.suddenReversal());
    }

    /**
     * Builds {@code Sunset Strip, Hollywood} ({@code 101904}): unique location, cost 1 pool; lock
     * to grant all vampires {@code +1} stealth on hunt actions until your next unlock phase, or
     * lock to reduce the cost to recruit a mortal ally or employ a mortal retainer by {@code 1}
     * blood or pool ({@code [ANK 20230620]}, {@code [ANK 20230824]}, {@code [LSJ 20090705]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sunsetStripHollywood(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Sunset Strip, Hollywood")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .alternateCostSource(sunsetStripAlternateCostSource())
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hunt_stealth")
                        .name("Sunset Strip, Hollywood: Lock for +1 Hunt Stealth")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable(MasterCardHelpers.unlockedLocationControlledByPlayer())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, loc, ctrl)) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            game.view().set(Attributes.SUNSET_STRIP_HUNT_STEALTH,
                                    game.view().optionalInteger(Attributes.SUNSET_STRIP_HUNT_STEALTH, 0) + 1);
                            game.view().set(Attributes.SUNSET_STRIP_HUNT_OWNER, ctrl.id());
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pay_mortal")
                        .name("Sunset Strip, Hollywood: Lock to Reduce Mortal Ally/Retainer Cost by 1")
                        .use()
                        .usableInPayCost()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inWindow(GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> MasterCardHelpers.unlockedLocationControlledByPlayer()
                                .test(game, provider, subject)
                                && activeMortalPayCost(game, subject.id()).isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, loc, ctrl)) {
                                return;
                            }
                            activeMortalPayCost(game, ctrl.id()).ifPresent(pay -> {
                                int bloodRem = pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0);
                                int poolRem = pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
                                String pref = av.optionalString(Attributes.OPTION).orElse("");
                                boolean reduceBlood = (OPTION_BLOOD.equalsIgnoreCase(pref) && bloodRem > 0)
                                        || (poolRem <= 0 && bloodRem > 0);
                                loc.set(Attributes.LOCKED, true);
                                CardCostCalculator.reduceRemainingCost(game, reduceBlood ? 1 : 0, reduceBlood ? 0 : 1);
                            });
                        })));
    }

    /**
     * Builds {@code Svadharma} ({@code 101912}): Ravnos; add 2 blood to a ready uncontested Ravnos.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder svadharma(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> readyRavnos = (game, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isReady().test(game, v) && vampireOfClan(Clan.RAVNOS).test(game, v);
        return CardBuilder.create(id)
                .name("Svadharma")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_RAVNOS)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(controlsReadyClan(Clan.RAVNOS), existsViewMatching(readyRavnos)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Ravnos to gain 2 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> matchingViewIds(av.game(), readyRavnos))
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .filter(v -> readyRavnos.test(game, v))
                                    .ifPresent(r -> StandardGameActions.gainBloodCapped(r, 2));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Swiss Cut} ({@code 101917}): unique investment, Giovanni; enters with 2 blood;
     * master phase action moves 1 blood to controller's pool or to a ready Giovanni they control;
     * gains 1 blood after any Methuselah plays an investment card; burns when it has no blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swissCut(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> readyGiovanni = (game, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isReady().test(game, v) && vampireOfClan(Clan.GIOVANNI).test(game, v);
        return CardBuilder.create(id)
                .name("Swiss Cut")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .investment()
                .clan(CLAN_GIOVANNI)
                .usesCounters(Attributes.BLOOD)
                .burnsAtZeroBlood()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(controlsReadyClan(Clan.GIOVANNI))
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, player);
                            av.provider().ifPresent(card -> card.set(Attributes.BLOOD, 2));
                            game.reconcile();
                        }))
                .providedGameAction(MasterCardHelpers.withdrawInvestmentBloodToPool(id, "Swiss Cut"))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":withdraw_giovanni")
                        .name("Swiss Cut: Move 1 Blood to Ready Giovanni")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && !controlledMatchingIds(game, subject.id(), readyGiovanni).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Giovanni you control to receive 1 blood from Swiss Cut")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> controlledMatchingIds(av.game(), av.controllerId(), readyGiovanni))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActivePermanentControlledBy(game, card, ctrl)
                                    || card.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .filter(v -> ctrl.id().equals(v.controllerId()) && readyGiovanni.test(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            int remaining = card.optionalInteger(Attributes.BLOOD, 0) - 1;
                            StandardGameActions.gainBloodCapped(target, 1);
                            if (remaining <= 0) {
                                card.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.BLOOD, remaining);
                            }
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":investment_played")
                        .name("Swiss Cut: +1 Blood When Investment Played")
                        .onCardPlayed()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(v -> v.isInPlay() && !v.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, v))
                                .ifPresent(swissCut -> {
                                    UUID playedEntityId = context.subjectId();
                                    String actionId = context.actionId().orElse(null);
                                    Card playedCard = context.sourceCardDefId().map(game.cards()::byId).orElse(null);
                                    if (playedEntityId != null && !playedEntityId.equals(swissCut.id())
                                            && playedCard != null && playedCard.isInvestment()
                                            && actionId != null && playedCard.gameActionIds().contains(actionId)) {
                                        swissCut.set(Attributes.BLOOD,
                                                swissCut.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    }
                                })));
    }

    /**
     * Builds {@code Tabriz Assembly} ({@code 101924}): unique, True Brujah, burn option; grants
     * {@code +1} hand size; once per unlock phase (without locking) a ready or torpor True Brujah
     * you control can gain 1 blood; vampires can call a {@code +1} stealth referendum to burn it
     * (controller gets {@code +1} vote).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tabrizAssembly(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validTrueBrujah = allOf(activeReadyOrTorporVampire(), vampireOfClan(Clan.TRUE_BRUJAH));
        return CardBuilder.create(id)
                .name("Tabriz Assembly")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_TRUE_BRUJAH)
                .burnOption()
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.TRUE_BRUJAH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":gain_blood")
                        .name("Tabriz Assembly: True Brujah Gains 1 Blood")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(isPlayer(), inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(), noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledBy(game, provider, subject)
                                && !provider.isUsedThisTurn()
                                && !controlledMatchingIds(game, subject.id(), validTrueBrujah).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a True Brujah you control to gain 1 blood from Tabriz Assembly")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> controlledMatchingIds(av.game(), av.controllerId(), validTrueBrujah))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActivePermanentControlledBy(game, card, ctrl) || card.isUsedThisTurn()) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .filter(tb -> ctrl.id().equals(tb.controllerId()) && validTrueBrujah.test(game, tb))
                                    .ifPresent(tb -> {
                                        card.markUsedThisTurn();
                                        StandardGameActions.gainBloodCapped(tb, 1);
                                    });
                        })))
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(id + ":burn_ref:ref", 1))
                .providedGameAction(MasterCardHelpers.referendumBurnMasterAction(
                        id + ":burn_ref", "Call Referendum to Burn Tabriz Assembly", isVampire()));
    }

    /**
     * Builds {@code Tajdid} ({@code 101927}): Banu Haqim, once per game; sets
     * {@link Attributes#TAJDID_ACTIVE} so the Blood Curse no longer prevents Banu Haqim from
     * committing diablerie for the remainder of the game ({@code [ANK 20190104]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tajdid(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Tajdid")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_BANU_HAQIM)
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(controlsReadyClan(Clan.BANU_HAQIM),
                                (game, s) -> !game.view().optionalBoolean(Attributes.TAJDID_ACTIVE, false)))
                        .evaluate((game, av) -> {
                            game.view().set(Attributes.TAJDID_ACTIVE, true);
                            game.views()
                                    .filter(v -> v.isInPlay() && hasClan(Clan.BANU_HAQIM).test(game, v))
                                    .forEach(v -> {
                                        v.set(Card.BLOOD_CURSED, false);
                                        v.syncProvidedGameActions();
                                    });
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Talons of the Dead} ({@code 101933}): unique, Gangrel antitribu, cost 2 pool;
     * put on a Gangrel antitribu you control (ready or torpor); hand strikes deal aggravated
     * damage; all directed actions (card and cardless) cost {@code +1} blood; host's controller
     * may use a master phase action to burn this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder talonsOfTheDead(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = allOf(activeReadyOrTorporVampire(), vampireOfClan(Clan.GANGREL_ANTITRIBU));
        return CardBuilder.create(id)
                .name("Talons of the Dead")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_GANGREL_ANTITRIBU)
                .poolCost(2)
                .attributeEffect(CryptCardHelpers.aggravatedHandDamage())
                .costModifier(talonsDirectedActionCostModifier(id))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable(allOf(controlsReadyClan(Clan.GANGREL_ANTITRIBU),
                                controlsMinionMatching(validHost)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Gangrel antitribu you control to receive Talons of the Dead")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> controlledMatchingIds(av.game(), av.controllerId(), validHost))
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .filter(game::hasView).map(game::getView)
                                .filter(host -> av.controllerId().equals(host.controllerId()) && validHost.test(game, host))
                                .ifPresentOrElse(host -> {
                                    StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                    host.reconcile();
                                    game.reconcile();
                                }, () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_master")
                        .name("Talons of the Dead: Burn (Master Action)")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.isAnyContested() && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject instanceof PlayerView player
                                && provider.attachedTo()
                                .filter(host -> host.isInPlay() && player.id().equals(host.controllerId()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!card.isInPlay() || card.isAnyContested()
                                    || CombatModifier.isPermanentSuppressed(game, card)
                                    || card.attachedTo()
                                    .filter(host -> host.isInPlay() && ctrl.id().equals(host.controllerId()))
                                    .isEmpty()) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Temple Hunting Ground} ({@code 101953}): Ministry unique hunting ground
     * location, cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder templeHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Temple Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_MINISTRY)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_MINISTRY, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code Temptation of Greater Power} ({@code 101955}, banned): cost 3 pool, once per
     * game, requires a ready Justicar; choose a vampire and open sequential clockwise pool
     * bidding (up to {@code pool + 5} credit); winner pays pool, records remaining debt up to 5
     * in {@link Attributes#TEMPTATION_DEBT} repaid during discard phases, and takes control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder temptationOfGreaterPower(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validVampire = activeReadyOrTorporVampire();
        return CardBuilder.create(id)
                .name("Temptation of Greater Power")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(3)
                .banned()
                .oncePerGame()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(3))
                        .usable(allOf(
                                controlsMinionMatching(allOf(isReady(), isVampire(), hasTitle(Title.JUSTICAR))),
                                existsViewMatching(validVampire)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire for Methuselahs to bid pool for control of")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> matchingViewIds(av.game(), validVampire))
                                .build())
                        .evaluate((game, av) -> {
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            boolean valid = targetId != null && game.hasView(targetId)
                                    && validVampire.test(game, game.getView(targetId));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            if (!valid) {
                                game.reconcile();
                                return;
                            }
                            game.view().set(Attributes.TEMPTATION_BID_STATE, "BID|" + targetId + "|0||");
                            advanceTemptationAuction(game, av.controllerId(), true);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(TEMPTATION_BID)
                        .name("Temptation of Greater Power: Bid Pool")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose your pool bid for control of the vampire (0 to pass, up to pool + 5 credit)")
                                .min(0)
                                .max(av -> playerPoolOf(av.game(), av.controllerId()) + TEMPTATION_MAX_CREDIT)
                                .unit("pool")
                                .build())
                        .evaluate(MasterShard6StubHelpersS2::resolveTemptationBid));
    }

    /**
     * Builds {@code Tend the Flock} ({@code 101956}): Baali master; choose a ready unlocked
     * infernal Baali you control and add 3 blood from the blood bank ({@code [ANK 20190311]}) to
     * a younger infernal vampire in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tendTheFlock(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> infernalBaali = (game, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isReadyAndUnlocked().test(game, v) && vampireOfClan(Clan.BAALI).test(game, v)
                && isInfernal().test(game, v);
        return CardBuilder.create(id)
                .name("Tend the Flock")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_BAALI)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> {
                            UUID pid = MasterCardHelpers.playerIdOf(subject);
                            return pid != null && !tendTheFlockEligibleBaali(game, pid, infernalBaali).isEmpty();
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked infernal Baali you control")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> tendTheFlockEligibleBaali(av.game(), av.controllerId(), infernalBaali))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a younger infernal vampire in your uncontrolled region to gain 3 blood")
                                .entityTypes(EntityType.MINION, EntityType.UNCONTROLLED, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> {
                                    int cap = av.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> MasterCardHelpers.findView(av.game(), tid))
                                            .map(v -> v.integerValue(Attributes.CAPACITY, 0).value()).orElse(0);
                                    return youngerUncontrolledInfernalVampires(av.game(), av.controllerId(), cap);
                                })
                                .build())
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            View actor = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> ctrlId.equals(v.controllerId()) && infernalBaali.test(game, v))
                                    .orElse(null);
                            if (actor != null) {
                                int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
                                av.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                        .filter(unc -> unc.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                                && ctrlId.equals(unc.controllerId())
                                                && isVampire().test(game, unc) && isInfernal().test(game, unc)
                                                && unc.integerValue(Attributes.CAPACITY, 0).value() < actorCap)
                                        .ifPresent(unc -> unc.set(Attributes.BLOOD, unc.optionalInteger(Attributes.BLOOD, 0) + 3));
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Tension in the Ranks} ({@code 101958}): unique; after a ready minion is burned
     * or sent to torpor (not imbued incapacitation per {@code [LSJ 20060409-2]}), their controller
     * burns 1 pool; Methuselahs can use a master action and discard 2 master cards to burn it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tensionInTheRanks(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Tension in the Ranks")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(StandardGameActions.tensionInTheRanksBurn())
                .trigger(TriggerDefinitionBuilder.create(id + ":minion_leave_ready")
                        .name("Tension in the Ranks: Burn 1 Pool on Ready Minion Burned or Torporized")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isAnyContested()
                                        && !CombatModifier.isPermanentSuppressed(game, src))
                                .ifPresent(src -> {
                                    Region toRegion = context.toRegion().orElse(null);
                                    if (toRegion != Region.TORPOR && toRegion != Region.ASH_HEAP) {
                                        return;
                                    }
                                    context.previousControllerId()
                                            .filter(game::hasView)
                                            .map(pid -> game.getView(pid, PlayerView.class))
                                            .filter(ctrl -> !ctrl.isOusted())
                                            .ifPresent(ctrl -> StandardGameActions.payPool(game, ctrl, 1));
                                })));
    }

    /**
     * Builds {@code Terrifying Visage} ({@code 102343}): Path of Cathari, cost 1 pool; put on a
     * ready uncontested Cathari vampire (max 1 per vampire); if blocked, blocking minion's
     * controller burns 1 pool before block resolution ({@code [ANK 20220116]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder terrifyingVisage(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validTarget = (game, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isReady().test(game, v) && isVampire().test(game, v) && hasPath(PATH_CATHARI).test(game, v)
                && v.attachedViews().stream().noneMatch(att -> att.isInPlay() && !att.isAnyContested()
                && CARD_TERRIFYING_VISAGE.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        return CardBuilder.create(id)
                .name("Terrifying Visage")
                .type(MasterCardHelpers.MASTER_TYPE)
                .path(PATH_CATHARI)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(existsViewMatching(validTarget))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire following the Path of Cathari to receive Terrifying Visage")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> matchingViewIds(av.game(), validTarget))
                                .build())
                        .evaluate((game, av) -> {
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (targetId == null || !game.hasView(targetId)
                                    || !validTarget.test(game, game.getView(targetId))) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            View target = game.getView(targetId);
                            MasterCardHelpers.attachMasterTransferringController(game, av, target);
                            target.reconcile();
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Thaumaturgy} ({@code 101965}): standard Blood Sorcery {@code [tha]} Discipline
     * master.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thaumaturgy(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Thaumaturgy")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("tha")
                .gameAction(StandardGameActions.disciplineMaster("tha"));
    }

    /**
     * Builds {@code Therbold Realty} ({@code 101968}): unique location; locations (including
     * equipment locations per {@code [LSJ 20080107]}) cost you 1 less blood or pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder therboldRealty(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Therbold Realty")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .costModifier(StandardGameActions.therboldRealtyCostModifier())
                .gameAction(StandardGameActions.locationPlay(0, null));
    }

    /**
     * Builds {@code Thicker than Blood} ({@code 101969}): Blood Brother, cost 2 pool; choose a
     * ready Blood Brother you control and move a unique Blood Brother of the same circle
     * ({@code [LSJ 20020609]}) from your uncontrolled region to your ready region, keeping cards
     * and blood ({@code [LSJ 20100206-2]}); not usable if they would contest a card in play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thickerThanBlood(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Thicker than Blood")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_BLOOD_BROTHER)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable(allOf(controlsReadyClan(Clan.BLOOD_BROTHER), (game, s) -> {
                            UUID pid = MasterCardHelpers.playerIdOf(s);
                            return pid != null && !readyBloodBrothersWithUncontrolledMatch(game, pid).isEmpty();
                        }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Blood Brother you control")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyBloodBrothersWithUncontrolledMatch(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a unique Blood Brother of the same circle from your uncontrolled region to move to ready")
                                .entityTypes(EntityType.CARD, EntityType.MINION, EntityType.UNCONTROLLED)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> MasterCardHelpers.findView(av.game(), tid))
                                        .map(bb -> eligibleUncontrolledSameCircleBbs(av.game(), av.controllerId(), bb))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            View readyBb = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> isReadyControlledBloodBrother(game, ctrlId, v))
                                    .orElse(null);
                            if (readyBb != null) {
                                av.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                        .filter(unc -> isEligibleUncontrolledSameCircleBb(game, ctrlId, readyBb, unc))
                                        .ifPresent(unc -> {
                                            unc.moveTo(Region.READY);
                                            int cap = unc.integerValue(Attributes.CAPACITY, 0).value();
                                            if (cap > 0 && unc.optionalInteger(Attributes.BLOOD, 0) > cap) {
                                                unc.set(Attributes.BLOOD, cap);
                                            }
                                            game.view().fireTriggers(TriggerContext.of(TriggerType.CARD_ENTER_PLAY, unc.id()));
                                            unc.syncProvidedGameActions();
                                        });
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Threestar Cab Company} ({@code 101980}): unique hunting ground location, cost
     * 3 pool; uses blood counters (survives at 0); lock during master phase to add 1 blood; lock
     * during unlock phase to move 1 blood to pool or to a ready vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder threestarCabCompany(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Threestar Cab Company")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .huntingGround()
                .poolCost(3)
                .usesCounters(Attributes.BLOOD)
                .survivesZeroCounters()
                .gameAction(StandardGameActions.locationPlay(3, null))
                .providedGameAction(StandardGameActions.threestarAddBlood())
                .providedGameAction(StandardGameActions.threestarToPool())
                .providedGameAction(StandardGameActions.threestarToVampire());
    }

    /**
     * Builds {@code Tomb of Rameses III} ({@code 101987}): unique location, cost 3 pool; chooses
     * an uncontrolled vampire on play or control change ({@code 101987:choose_target}); mirrors
     * influence-phase blood transfers onto Tomb counters; offers end-of-influence move to ready
     * ({@code 101987:ready_choice}) when combined blood and counters reach capacity, burning Tomb
     * when the tracked vampire leaves uncontrolled.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tombOfRamesesIii(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Tomb of Rameses III")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(3)
                .usesCounters(Attributes.COUNTERS)
                .survivesZeroCounters()
                .trigger(TriggerDefinitionBuilder.create(id + ":target_left_uncontrolled")
                        .name("Tomb of Rameses III: Burn When Tracked Vampire Leaves Uncontrolled")
                        .onStateCheck()
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(tomb -> tomb.isInPlay() && !tomb.isAnyContested())
                                .ifPresent(tomb -> tomb.optionalId(Attributes.TOMB_RAMESES_TARGET).ifPresent(tid -> {
                                    boolean stillUnc = game.hasView(tid)
                                            && game.getView(tid).optionalEnum(Attributes.REGION, Region.class, null)
                                            == Region.UNCONTROLLED;
                                    if (!stillUnc) {
                                        tomb.set(Attributes.COUNTERS, 0);
                                        StandardGameActions.burnPermanentToAshHeap(game, tomb);
                                    }
                                }))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(3))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire in your uncontrolled region for Tomb of Rameses III")
                                .entityTypes(EntityType.MINION, EntityType.UNCONTROLLED, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .selections(0, 1)
                                .candidates(av -> uncontrolledVampireIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            av.provider().ifPresent(tomb -> {
                                tomb.set(Attributes.COUNTERS, 0);
                                av.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView).map(game::getView)
                                        .filter(v -> isControlledUncontrolledVampire(game, ctrl.id(), v))
                                        .ifPresent(v -> tomb.set(Attributes.TOMB_RAMESES_TARGET, v.id()));
                            });
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(TOMB_CHOOSE_TARGET)
                        .name("Tomb of Rameses III: Choose Uncontrolled Vampire")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire in your uncontrolled region for Tomb of Rameses III")
                                .entityTypes(EntityType.MINION, EntityType.UNCONTROLLED, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .selections(1, 1)
                                .candidates(av -> uncontrolledVampireIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            View tomb = av.provider().or(av::subject).orElse(null);
                            if (tomb == null || !tomb.isInPlay() || tomb.isAnyContested()) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView).map(game::getView)
                                    .filter(v -> isControlledUncontrolledVampire(game, av.controllerId(), v))
                                    .ifPresent(v -> tomb.set(Attributes.TOMB_RAMESES_TARGET, v.id()));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(TOMB_READY_CHOICE)
                        .name("Tomb of Rameses III: Move Vampire to Ready Region")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to move the chosen vampire to your ready region")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPTION_MOVE_TO_READY, "Move vampire to ready region and burn Tomb"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_DECLINE, "Leave vampire in uncontrolled region")))
                                .build())
                        .evaluate(MasterShard6StubHelpersS2::resolveTombReadyChoice));
    }

    /**
     * Builds {@code Toreador Grand Ball} ({@code 101989}): Toreador, cost 1 pool; choose two ready
     * Toreador you control, lock the first (does not unlock as normal), and the second's non-bleed
     * actions cannot be blocked ({@code [TOM 19960528]}, {@code [LSJ 19970814]},
     * {@code [LSJ 20050114]}); minions can burn it as a {@code (D)} action ({@code -1} stealth for
     * Nosferatu).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder toreadorGrandBall(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> readyToreador = (game, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && isReady().test(game, v) && isVampire().test(game, v) && hasClan(Clan.TOREADOR).test(game, v);
        return CardBuilder.create(id)
                .name("Toreador Grand Ball")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_TOREADOR)
                .poolCost(1)
                .actionModifier(LibraryActionModifiers.grandBallUnblockable())
                .attributeEffect(grandBallDoesNotUnlockEffect())
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable((game, subject) -> {
                            UUID pid = MasterCardHelpers.playerIdOf(subject);
                            return pid != null && controlledMatchingIds(game, pid, readyToreador).size() >= 2;
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose the ready Toreador you control to lock for Toreador Grand Ball")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> controlledMatchingIds(av.game(), av.controllerId(), readyToreador))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose the second ready Toreador you control whose non-bleed actions cannot be blocked")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> {
                                    UUID firstId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                                    return controlledMatchingIds(av.game(), av.controllerId(), readyToreador).stream()
                                            .filter(vid -> !vid.equals(firstId)).toList();
                                })
                                .build())
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            View locked = av.optionalId(Attributes.TARGET_MINION).filter(game::hasView).map(game::getView)
                                    .filter(v -> ctrlId.equals(v.controllerId()) && readyToreador.test(game, v)).orElse(null);
                            View unblockable = av.optionalId(Attributes.TARGET_MINION_2).filter(game::hasView).map(game::getView)
                                    .filter(v -> locked != null && !v.id().equals(locked.id())
                                            && ctrlId.equals(v.controllerId()) && readyToreador.test(game, v))
                                    .orElse(null);
                            if (locked == null || unblockable == null) {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                return;
                            }
                            locked.set(Attributes.LOCKED, true);
                            StandardGameActions.putPlayedMasterInPlay(game, av, game.view().player(ctrlId));
                            av.provider().ifPresent(card -> {
                                card.set(Attributes.GRAND_BALL_LOCKED_VAMPIRE, locked.id());
                                card.set(Attributes.GRAND_BALL_UNBLOCKABLE_VAMPIRE, unblockable.id());
                            });
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Toreador Grand Ball: Burn")
                        .action(ActionDefinition.builder(id + ":burn")
                                .baseStealth((game, action) -> hasClan(Clan.NOSFERATU).test(game, action.actingMinion()) ? -1 : 0)
                                .directed(true)
                                .resolveAction((game, action) -> action.sourceCard()
                                        .filter(src -> src.isInPlay() && !src.isAnyContested())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.isAnyContested() && !CombatModifier.isPermanentSuppressed(game, provider)
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && inPhase(Phase.MINION).test(game, subject)));
    }

    /**
     * Builds {@code Tower of London} ({@code 102001}): Giovanni unique location, cost 2 pool;
     * provides optional follow-up prompt {@code 102001:lock_pool} invoked by
     * {@link GameEventHandler} after any Methuselah's successful {@code [nec]} action to lock
     * Tower of London and gain 1 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder towerOfLondon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Tower of London")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_GIOVANNI)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.GIOVANNI)))
                .providedGameAction(GameActionDefinitionBuilder.create(TOWER_OF_LONDON_LOCK_POOL)
                        .name("Tower of London: Lock for +1 Pool")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to lock Tower of London to gain 1 pool")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPTION_LOCK, "Lock Tower of London to gain 1 pool"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_DECLINE, "Leave Tower of London unlocked")))
                                .build())
                        .evaluate((game, av) -> {
                            if (!OPTION_LOCK.equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(OPTION_DECLINE))) {
                                return;
                            }
                            View tower = av.provider().or(av::subject).orElse(null);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!MasterCardHelpers.unlockedLocationControlledByPlayer().test(game, tower, ctrl)
                                    || ctrl.isOusted()) {
                                return;
                            }
                            tower.set(Attributes.LOCKED, true);
                            ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Toy Chest Test} ({@code 102002}): cost 1 pool, requires a ready Sabbat vampire
     * with capacity above 4; burns a Sabbat vampire with capacity below 4 that has been put into
     * play since your last turn ({@code [LSJ 20020429]}) and has never been contested.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder toyChestTest(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Toy Chest Test")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsMinionMatching(allOf(isReady(), isVampire(), hasSect(Sect.SABBAT), hasMinCapacity(5))),
                                (game, subject) -> {
                                    UUID ctrlId = MasterCardHelpers.playerIdOf(subject);
                                    return ctrlId != null && game.views().anyMatch(v -> isEligibleToyChestTarget(game, ctrlId, v));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Sabbat vampire with capacity below 4 put into play since your last turn to burn")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isEligibleToyChestTarget(av.game(), av.controllerId(), v))
                                        .map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView).map(game::getView)
                                    .filter(v -> isEligibleToyChestTarget(game, av.controllerId(), v))
                                    .ifPresent(v -> v.burn(Region.ASH_HEAP));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Traditionalist} ({@code 102005}): trifle archetype; once per turn, when host
     * casts votes/ballots against a referendum that fails, host gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder traditionalist(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Traditionalist")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, true, false));
    }

    private static BiPredicate<Game, View> activeReadyOrTorporVampire() {
        return (game, v) -> v != null && v.isInPlay() && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v) && isVampire().test(game, v);
    }

    private static List<UUID> matchingViewIds(Game game, BiPredicate<Game, View> pred) {
        return game.views().filter(v -> pred.test(game, v)).map(View::id).toList();
    }

    private static List<UUID> controlledMatchingIds(Game game, UUID ctrlId, BiPredicate<Game, View> pred) {
        return game.views().filter(v -> ctrlId.equals(v.controllerId()) && pred.test(game, v)).map(View::id).toList();
    }

    private static int playerPoolOf(Game game, UUID playerId) {
        PlayerView p = game.view().player(playerId);
        return p != null ? Math.max(0, p.pool()) : 0;
    }

    private static boolean isActivePermanentControlledBy(Game game, View provider, View subject) {
        return provider != null && provider.isInPlay() && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider)
                && subject instanceof PlayerView player && player.id().equals(provider.controllerId());
    }

    private static boolean isAyeCard(View card) {
        return card != null && (CARD_AYE.equals(card.optionalString(Attributes.CARD_ID).orElse(null))
                || card.optionalCard().map(c -> "Aye".equalsIgnoreCase(c.name())).orElse(false));
    }

    private static boolean isOrunCard(View card) {
        return card != null && (CARD_ORUN.equals(card.optionalString(Attributes.CARD_ID).orElse(null))
                || card.optionalCard().map(c -> "Orun".equalsIgnoreCase(c.name())).orElse(false));
    }

    private static boolean wasMovedToReadyInLastInfluence(Game game, PlayerView ctrl, View vamp) {
        if (game == null || ctrl == null || vamp == null) {
            return false;
        }
        if (vamp.id().equals(game.view().optionalId(Attributes.LAST_INFLUENCE_READY_VAMP).orElse(null))) {
            return true;
        }
        int lastInfTurn = ctrl.optionalInteger(Attributes.LAST_INFLUENCE_TURN, -1);
        int vampInfTurn = vamp.optionalInteger(Attributes.MOVED_TO_READY_INFLUENCE_TURN, -2);
        return lastInfTurn > 0 && vampInfTurn == lastInfTurn;
    }

    private static int staticVirtueMaxPairs(View host) {
        return Math.max(0, (host.integerValue(Attributes.CAPACITY, 0).value() - 4) / 2);
    }

    private static List<UUID> staticVirtueFirstCandidates(GameActionView av) {
        Game game = av.game();
        PlayerView ctrl = game.view().player(av.controllerId());
        View host = av.optionalId(Attributes.TARGET_MINION).filter(game::hasView).map(game::getView).orElse(null);
        if (ctrl == null || host == null) {
            return List.of();
        }
        if (wasMovedToReadyInLastInfluence(game, ctrl, host)) {
            if (staticVirtueMaxPairs(host) <= 0 || handOrLibraryMatching(ctrl, false, true).isEmpty()) {
                return List.of();
            }
            return handOrLibraryMatching(ctrl, true, false);
        }
        return handOrLibraryMatching(ctrl, true, true);
    }

    private static List<UUID> staticVirtueSecondCandidates(GameActionView av) {
        Game game = av.game();
        PlayerView ctrl = game.view().player(av.controllerId());
        View host = av.optionalId(Attributes.TARGET_MINION).filter(game::hasView).map(game::getView).orElse(null);
        if (ctrl == null || host == null || !wasMovedToReadyInLastInfluence(game, ctrl, host)
                || staticVirtueMaxPairs(host) <= 0) {
            return List.of();
        }
        if (filterValidHandOrLibraryCards(game, ctrl, av.optionalString(Attributes.TARGET_CARD).orElse(""), true, false).isEmpty()) {
            return List.of();
        }
        return handOrLibraryMatching(ctrl, false, true);
    }

    private static List<CardView> resolveStaticVirtueCards(Game game, GameActionView av, PlayerView ctrl, View host) {
        List<CardView> toAttach = new ArrayList<>();
        if (wasMovedToReadyInLastInfluence(game, ctrl, host)) {
            int maxPairs = staticVirtueMaxPairs(host);
            List<CardView> ayes = filterValidHandOrLibraryCards(
                    game, ctrl, av.optionalString(Attributes.TARGET_CARD).orElse(""), true, false);
            List<CardView> oruns = filterValidHandOrLibraryCards(
                    game, ctrl, av.optionalString(Attributes.TARGET_CARD_2).orElse(""), false, true);
            int pairs = Math.min(maxPairs, Math.min(ayes.size(), oruns.size()));
            for (int i = 0; i < pairs; i++) {
                toAttach.add(ayes.get(i));
                toAttach.add(oruns.get(i));
            }
        } else {
            List<CardView> chosen = filterValidHandOrLibraryCards(
                    game, ctrl, av.optionalString(Attributes.TARGET_CARD).orElse(""), true, true);
            if (chosen.isEmpty()) {
                chosen = filterValidHandOrLibraryCards(
                        game, ctrl, av.optionalString(Attributes.TARGET_CARD_2).orElse(""), true, true);
            }
            if (!chosen.isEmpty()) {
                toAttach.add(chosen.getFirst());
            }
        }
        return toAttach;
    }

    private static List<UUID> handOrLibraryMatching(PlayerView ctrl, boolean includeAye, boolean includeOrun) {
        List<UUID> out = new ArrayList<>();
        for (CardView c : ctrl.hand()) {
            if ((includeAye && isAyeCard(c)) || (includeOrun && isOrunCard(c))) {
                out.add(c.id());
            }
        }
        for (CardView c : ctrl.library()) {
            if ((includeAye && isAyeCard(c)) || (includeOrun && isOrunCard(c))) {
                out.add(c.id());
            }
        }
        return out;
    }

    private static List<CardView> filterValidHandOrLibraryCards(
            Game game, PlayerView ctrl, String rawIds, boolean includeAye, boolean includeOrun) {
        List<CardView> out = new ArrayList<>();
        Set<UUID> seen = new LinkedHashSet<>();
        for (UUID cid : MasterCardHelpers.parseUuidList(rawIds)) {
            if (!seen.add(cid) || !game.hasView(cid)) {
                continue;
            }
            if (game.getView(cid) instanceof CardView cv && ctrl.id().equals(cv.controllerId())
                    && (cv.region() == Region.HAND || cv.region() == Region.LIBRARY)
                    && ((includeAye && isAyeCard(cv)) || (includeOrun && isOrunCard(cv)))) {
                out.add(cv);
            }
        }
        return out;
    }

    private static void reindexHand(PlayerView player) {
        List<CardView> hand = player.hand();
        for (int i = 0; i < hand.size(); i++) {
            hand.get(i).set(Attributes.INDEX, i);
        }
    }

    private record SubduedPending(View diablerist, View victim) {
    }

    private static Optional<SubduedPending> parseSubduedPending(Game game) {
        if (game == null) {
            return Optional.empty();
        }
        String raw = game.view().optionalString(Attributes.SUBDUED_BY_BLOOD_PENDING).orElse("");
        int sep = raw.indexOf(':');
        if (sep <= 0 || sep >= raw.length() - 1) {
            return Optional.empty();
        }
        UUID diableristId;
        UUID victimId;
        try {
            diableristId = UUID.fromString(raw.substring(0, sep));
            victimId = UUID.fromString(raw.substring(sep + 1));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
        if (!game.hasView(diableristId) || !game.hasView(victimId)) {
            return Optional.empty();
        }
        View diablerist = game.getView(diableristId);
        View victim = game.getView(victimId);
        if (!diablerist.isInPlay()
                || victim.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP
                || victim.integerValue(Attributes.CAPACITY, 0).value()
                <= 2 * diablerist.integerValue(Attributes.CAPACITY, 0).value()) {
            return Optional.empty();
        }
        return Optional.of(new SubduedPending(diablerist, victim));
    }

    private static void cancelBloodHuntForDiablerist(Game game, UUID diableristId) {
        game.view().currentReferendum().ifPresent(ref -> {
            if (ref.optionalBoolean(Attributes.BLOOD_HUNT, false)
                    && ref.targetMinion().map(m -> diableristId.equals(m.id())).orElse(false)) {
                ref.cancelBloodHuntStart();
                ref.endUnsuccessfullyAndCleanup();
            }
        });
        game.view().currentGameAction().ifPresent(ga -> {
            if (ga.optionalId("deferredBloodHuntVictimId").isPresent()) {
                ga.set("deferredBloodHuntVictimId", (UUID) null);
            }
        });
    }

    private static List<UUID> otherActivePlayers(Game game, UUID excludePlayerId) {
        return clockwiseActivePlayers(game, excludePlayerId).stream()
                .filter(pid -> !pid.equals(excludePlayerId)).toList();
    }

    private static List<UUID> clockwiseActivePlayers(Game game, UUID startPlayerId) {
        List<UUID> result = new ArrayList<>();
        if (game == null || startPlayerId == null || !game.hasView(startPlayerId)) {
            return result;
        }
        Set<UUID> visited = new LinkedHashSet<>();
        UUID current = startPlayerId;
        int limit = Math.max(1, game.view().players().size() + 1);
        for (int i = 0; i < limit && current != null && visited.add(current) && game.hasView(current); i++) {
            PlayerView pv = game.view().player(current);
            if (!pv.isOusted()) {
                result.add(current);
            }
            current = pv.preyId();
        }
        return result;
    }

    private static List<UUID> tradeableCardIds(Game game, UUID playerId, UUID excludeCardId) {
        List<UUID> ids = new ArrayList<>();
        PlayerView pv = game.view().player(playerId);
        if (pv == null) {
            return ids;
        }
        for (CardView handCard : pv.hand()) {
            if (!handCard.id().equals(excludeCardId)) {
                ids.add(handCard.id());
            }
        }
        game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested() && !v.id().equals(excludeCardId)
                        && (v.type() == EntityType.CARD || v.type() == EntityType.MINION)
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .map(View::id).forEach(ids::add);
        return ids;
    }

    private static void resolveSuccubusClubTrade(Game game, GameActionView av) {
        GameView gv = game.view();
        String raw = gv.optionalString(Attributes.TEMPTATION_BID_STATE).orElse("");
        gv.set(Attributes.TEMPTATION_BID_STATE, (String) null);
        String[] parts = raw.split("\\|", -1);
        if (parts.length < 5 || !"TRADE".equals(parts[0])
                || !OPTION_ACCEPT.equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(OPTION_DECLINE))) {
            return;
        }
        UUID proposerId = UUID.fromString(parts[1]);
        UUID partnerId = UUID.fromString(parts[2]);
        if (!partnerId.equals(av.controllerId()) || !game.hasView(proposerId) || !game.hasView(partnerId)) {
            return;
        }
        PlayerView proposer = gv.player(proposerId);
        PlayerView partner = gv.player(partnerId);
        if (proposer.isOusted() || partner.isOusted()) {
            return;
        }
        int proposerPool = Math.clamp(Integer.parseInt(parts[3]), 0, Math.max(0, proposer.pool()));
        int partnerPool = Math.clamp(av.optionalInteger(Attributes.AMOUNT, 0), 0, Math.max(0, partner.pool()));
        List<View> proposerCards = resolveOwnedTradeCards(game, proposerId, MasterCardHelpers.parseUuidList(parts[4]));
        List<View> partnerCards = resolveOwnedTradeCards(
                game, partnerId, MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse("")));

        long pHandGiven = proposerCards.stream()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND).count();
        long qHandGiven = partnerCards.stream()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND).count();
        if (proposer.hand().size() - pHandGiven + qHandGiven < proposer.effectiveHandSize()
                || partner.hand().size() - qHandGiven + pHandGiven < partner.effectiveHandSize()) {
            return;
        }
        if (proposerPool > 0) {
            StandardGameActions.payPool(game, proposer, proposerPool);
            partner.set(Attributes.POOL, partner.pool() + proposerPool);
        }
        if (partnerPool > 0) {
            StandardGameActions.payPool(game, partner, partnerPool);
            proposer.set(Attributes.POOL, proposer.pool() + partnerPool);
        }
        transferTradedCards(game, proposerCards, partner);
        transferTradedCards(game, partnerCards, proposer);
        reindexHand(proposer);
        reindexHand(partner);
        proposer.reconcile();
        partner.reconcile();
        game.reconcile();
    }

    private static List<View> resolveOwnedTradeCards(Game game, UUID playerId, List<UUID> ids) {
        List<View> resolved = new ArrayList<>();
        Set<UUID> seen = new LinkedHashSet<>();
        for (UUID id : ids) {
            if (!seen.add(id) || !game.hasView(id)) {
                continue;
            }
            View v = game.getView(id);
            boolean validRegion = v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND || v.isInPlay();
            if (validRegion && !v.isAnyContested() && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))) {
                resolved.add(v);
            }
        }
        return resolved;
    }

    private static void transferTradedCards(Game game, List<View> cards, PlayerView recipient) {
        for (View v : cards) {
            if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND) {
                v.set(Attributes.CONTROLLER, recipient.id());
                v.set(Attributes.INDEX, recipient.hand().size());
            } else if (v.isInPlay()) {
                StandardGameActions.transferPermanentControl(game, v, recipient);
            }
        }
    }

    private static boolean isMortalAllyOrRetainer(Card card) {
        return card != null && (card.isAlly() || TYPE_RETAINER.equalsIgnoreCase(card.get(Card.TYPE)))
                && card.hasSubtype(SUBTYPE_MORTAL);
    }

    private static Optional<GameActionView> activeMortalPayCost(Game game, UUID playerId) {
        return CardCostCalculator.findActivePayCostView(game)
                .filter(pay -> playerId.equals(pay.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null)))
                .filter(pay -> pay.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) > 0
                        || pay.optionalInteger(Attributes.POOL_COST_REMAINING, 0) > 0)
                .filter(pay -> pay.optionalId(Attributes.COST_SOURCE_CARD)
                        .filter(game::hasView).map(game::getView)
                        .filter(src -> !src.isInPlay()
                                && src.optionalCard().map(MasterShard6StubHelpersS2::isMortalAllyOrRetainer).orElse(false))
                        .isPresent());
    }

    private static CostModifier.AlternateCostSource sunsetStripAlternateCostSource() {
        return new CostModifier.AlternateCostSource() {
            @Override
            public int availableBloodContribution(CostModifier.CostContext context, int effectivePoolCost) {
                return 0;
            }

            @Override
            public int availablePoolContribution(CostModifier.CostContext context, int effectiveBloodCost) {
                return 0;
            }

            @Override
            public int sharedBloodAndPoolContribution(CostModifier.CostContext context) {
                if (context == null || context.game() == null || context.payingPlayer() == null
                        || !isMortalAllyOrRetainer(context.card())
                        || (context.sourceCardView() != null && context.sourceCardView().isInPlay())) {
                    return 0;
                }
                UUID playerId = context.payingPlayer().id();
                boolean hasUnlocked = context.game().views().anyMatch(v -> v.isInPlay() && !v.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(context.game(), v)
                        && !v.optionalBoolean(Attributes.LOCKED, false)
                        && playerId.equals(v.controllerId())
                        && CARD_SUNSET_STRIP.equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                return hasUnlocked ? 1 : 0;
            }
        };
    }

    private static CostModifier talonsDirectedActionCostModifier(String talonsCardId) {
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext ctx) {
                return delta(null, ctx);
            }

            @Override
            public CostDelta delta(View source, CostContext ctx) {
                if (ctx == null || ctx.game() == null || ctx.payingMinion() == null
                        || ctx.actionType() != GameActionType.ACTION) {
                    return CostDelta.ZERO;
                }
                View minion = ctx.payingMinion();
                boolean hasTalons = source != null
                        ? (source.isInPlay() && !source.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(ctx.game(), source)
                        && minion.id().equals(source.attachedToId().orElse(null)))
                        : minion.attachedViews().stream().anyMatch(att -> att.isInPlay() && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(ctx.game(), att)
                        && talonsCardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                if (!hasTalons) {
                    return CostDelta.ZERO;
                }
                return isDirectedActionCostContext(ctx) ? CostDelta.blood(1) : CostDelta.ZERO;
            }
        };
    }

    private static boolean isDirectedActionCostContext(CostModifier.CostContext ctx) {
        Optional<ActionView> currentAction = ctx.game().view().currentAction()
                .filter(a -> ctx.payingMinion().id().equals(a.actingMinionId()));
        if (currentAction.isPresent()) {
            return currentAction.get().isDirected();
        }
        if (ctx.gameActionDefinition() != null) {
            return ctx.game().actionDefinitions().findById(ctx.gameActionDefinition().id())
                    .map(def -> def.isDirected(ctx.game(), null)).orElse(false);
        }
        return false;
    }

    private static void resolveTemptationBid(Game game, GameActionView av) {
        GameView gv = game.view();
        String[] parts = gv.optionalString(Attributes.TEMPTATION_BID_STATE).orElse("").split("\\|", -1);
        if (parts.length < 5 || !"BID".equals(parts[0])) {
            gv.set(Attributes.TEMPTATION_BID_STATE, (String) null);
            return;
        }
        UUID targetId = UUID.fromString(parts[1]);
        int highBid = Integer.parseInt(parts[2]);
        UUID highBidderId = parts[3].isEmpty() ? null : UUID.fromString(parts[3]);
        Set<UUID> passers = new LinkedHashSet<>(MasterCardHelpers.parseUuidList(parts[4]));

        UUID bidderId = av.controllerId();
        int maxBid = playerPoolOf(game, bidderId) + TEMPTATION_MAX_CREDIT;
        int submitted = Math.clamp(av.optionalInteger(Attributes.AMOUNT, 0), 0, maxBid);
        if (submitted > highBid) {
            highBid = submitted;
            highBidderId = bidderId;
            passers.clear();
        } else {
            passers.add(bidderId);
        }
        gv.set(Attributes.TEMPTATION_BID_STATE, "BID|" + targetId + "|" + highBid + "|"
                + (highBidderId != null ? highBidderId : "") + "|" + encodeUuidList(new ArrayList<>(passers)));
        advanceTemptationAuction(game, bidderId, false);
    }

    private static void advanceTemptationAuction(Game game, UUID fromPlayerId, boolean includeFrom) {
        GameView gv = game.view();
        String[] parts = gv.optionalString(Attributes.TEMPTATION_BID_STATE).orElse("").split("\\|", -1);
        if (parts.length < 5 || !"BID".equals(parts[0])) {
            gv.set(Attributes.TEMPTATION_BID_STATE, (String) null);
            return;
        }
        UUID targetId = UUID.fromString(parts[1]);
        int highBid = Integer.parseInt(parts[2]);
        UUID highBidderId = parts[3].isEmpty() ? null : UUID.fromString(parts[3]);
        Set<UUID> passers = new LinkedHashSet<>(MasterCardHelpers.parseUuidList(parts[4]));
        if (!game.hasView(targetId) || !game.getView(targetId).isInPlay()) {
            gv.set(Attributes.TEMPTATION_BID_STATE, (String) null);
            return;
        }
        List<UUID> order = clockwiseActivePlayers(game, fromPlayerId);
        for (int i = includeFrom ? 0 : 1; i < order.size(); i++) {
            UUID cand = order.get(i);
            if (cand.equals(highBidderId) || passers.contains(cand)) {
                continue;
            }
            PlayerView candPlayer = gv.player(cand);
            if (candPlayer != null && !candPlayer.isOusted() && candPlayer.pool() + TEMPTATION_MAX_CREDIT > highBid) {
                StandardGameActions.openFollowUpPrompt(game, TEMPTATION_BID, cand, cand, null);
                return;
            }
            passers.add(cand);
        }
        finalizeTemptationAuction(game, targetId, highBid, highBidderId);
    }

    private static void finalizeTemptationAuction(Game game, UUID targetId, int highBid, UUID highBidderId) {
        GameView gv = game.view();
        gv.set(Attributes.TEMPTATION_BID_STATE, (String) null);
        if (highBidderId == null || highBid <= 0 || !game.hasView(targetId) || !game.hasView(highBidderId)) {
            game.reconcile();
            return;
        }
        PlayerView winner = gv.player(highBidderId);
        View target = game.getView(targetId);
        if (winner.isOusted() || !target.isInPlay() || target.isAnyContested()) {
            game.reconcile();
            return;
        }
        // Credit up to 5 pool on the bid so a winner with pool >= 1 who can cover the bid with
        // <= 5 credit retains at least 1 pool and is not immediately ousted.
        int availablePool = Math.max(0, winner.pool());
        int minPayToStay = Math.max(0, highBid - TEMPTATION_MAX_CREDIT);
        int payNow = (availablePool > 0 && highBid >= availablePool && highBid - (availablePool - 1) <= TEMPTATION_MAX_CREDIT)
                ? availablePool - 1
                : Math.min(availablePool, Math.max(minPayToStay, highBid));
        int debt = Math.min(TEMPTATION_MAX_CREDIT, Math.max(0, highBid - payNow));
        if (payNow > 0) {
            StandardGameActions.payPool(game, winner, payNow);
        }
        if (debt > 0) {
            winner.set(Attributes.TEMPTATION_DEBT, winner.optionalInteger(Attributes.TEMPTATION_DEBT, 0) + debt);
        }
        if (!winner.id().equals(target.controllerId())) {
            StandardGameActions.transferPermanentControl(game, target, winner);
        }
        game.reconcile();
    }

    private static List<UUID> tendTheFlockEligibleBaali(
            Game game, UUID ctrlId, BiPredicate<Game, View> infernalBaali) {
        return game.views()
                .filter(v -> ctrlId.equals(v.controllerId()) && infernalBaali.test(game, v))
                .filter(v -> !youngerUncontrolledInfernalVampires(
                        game, ctrlId, v.integerValue(Attributes.CAPACITY, 0).value()).isEmpty())
                .map(View::id).toList();
    }

    private static List<UUID> youngerUncontrolledInfernalVampires(Game game, UUID ctrlId, int actorCap) {
        return MasterCardHelpers.uncontrolledMatching(game, ctrlId,
                v -> isVampire().test(game, v) && isInfernal().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap);
    }

    private static boolean isReadyControlledBloodBrother(Game game, UUID ctrlId, View v) {
        return v != null && v.isInPlay() && !v.isAnyContested() && ctrlId.equals(v.controllerId())
                && isReady().test(game, v) && isVampire().test(game, v) && hasClan(Clan.BLOOD_BROTHER).test(game, v);
    }

    private static boolean isEligibleUncontrolledSameCircleBb(Game game, UUID ctrlId, View readyBb, View unc) {
        return unc != null && unc.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && ctrlId.equals(unc.controllerId()) && isVampire().test(game, unc)
                && hasClan(Clan.BLOOD_BROTHER).test(game, unc)
                && unc.optionalCard().map(Card::isUnique).orElse(false)
                && ActionModifier.sameBloodBrotherCircleForSanguinus(readyBb, unc)
                && !wouldContestInPlay(game, unc);
    }

    private static boolean wouldContestInPlay(Game game, View unc) {
        String cardId = unc.optionalString(Attributes.CARD_ID).orElse(null);
        String baseName = normalizeCardName(unc.optionalCard().map(Card::name).orElse(null));
        if (cardId == null && baseName == null) {
            return false;
        }
        return game.views()
                .filter(v -> !v.id().equals(unc.id()) && !v.optionalBoolean(Attributes.NON_CONTESTING, false)
                        && (v.isInPlay() || v.isAnyContested()))
                .anyMatch(v -> (cardId != null && cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                        || (baseName != null && baseName.equals(normalizeCardName(v.optionalCard().map(Card::name).orElse(null)))));
    }

    private static String normalizeCardName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String trimmed = name.trim();
        return trimmed.endsWith(" (ADV)") ? trimmed.substring(0, trimmed.length() - 6).trim() : trimmed;
    }

    private static List<UUID> readyBloodBrothersWithUncontrolledMatch(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> isReadyControlledBloodBrother(game, ctrlId, v))
                .filter(bb -> !eligibleUncontrolledSameCircleBbs(game, ctrlId, bb).isEmpty())
                .map(View::id).toList();
    }

    private static List<UUID> eligibleUncontrolledSameCircleBbs(Game game, UUID ctrlId, View readyBb) {
        PlayerView ctrl = game.view().player(ctrlId);
        return ctrl == null ? List.of() : ctrl.uncontrolled().stream()
                .filter(unc -> isEligibleUncontrolledSameCircleBb(game, ctrlId, readyBb, unc))
                .map(View::id).toList();
    }

    private static boolean isControlledUncontrolledVampire(Game game, UUID ctrlId, View v) {
        return v != null && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && ctrlId.equals(v.controllerId()) && isVampire().test(game, v);
    }

    private static List<UUID> uncontrolledVampireIds(Game game, UUID ctrlId) {
        PlayerView ctrl = game.view().player(ctrlId);
        return ctrl == null ? List.of() : ctrl.uncontrolled().stream()
                .filter(v -> isVampire().test(game, v)).map(View::id).toList();
    }

    private static void resolveTombReadyChoice(Game game, GameActionView av) {
        if (!OPTION_MOVE_TO_READY.equalsIgnoreCase(av.optionalString(Attributes.OPTION).orElse(OPTION_DECLINE))) {
            return;
        }
        View tomb = av.provider().or(av::subject).orElse(null);
        PlayerView ctrl = game.view().player(av.controllerId());
        if (!isActivePermanentControlledBy(game, tomb, ctrl)) {
            return;
        }
        View vamp = tomb.optionalId(Attributes.TOMB_RAMESES_TARGET).filter(game::hasView).map(game::getView)
                .filter(v -> isControlledUncontrolledVampire(game, ctrl.id(), v)).orElse(null);
        if (vamp == null) {
            return;
        }
        int cap = vamp.integerValue(Attributes.CAPACITY, 0).value();
        int total = vamp.optionalInteger(Attributes.BLOOD, 0) + tomb.optionalInteger(Attributes.COUNTERS, 0);
        if (cap <= 0 || total < cap) {
            return;
        }
        vamp.set(Attributes.BLOOD, Math.min(cap, total));
        vamp.moveTo(Region.READY);
        vamp.set(Attributes.INFLUENCE_READY_TURN, game.view().optionalInteger(Attributes.ROUND, 1));
        vamp.set(Attributes.MOVED_TO_READY_INFLUENCE_TURN, game.view().turnNumber());
        vamp.set(Attributes.INFLUENCE_READY_PLAYER, ctrl.id());
        game.view().set(Attributes.LAST_INFLUENCE_READY_VAMP, vamp.id());
        tomb.set(Attributes.COUNTERS, 0);
        StandardGameActions.burnPermanentToAshHeap(game, tomb);
        game.checkContest(vamp);
        ctrl.reconcile();
        game.reconcile();
    }

    private static AttributeEffect grandBallDoesNotUnlockEffect() {
        return new AttributeEffect() {
            @Override
            public boolean isGlobal() {
                return true;
            }

            @Override
            public String attribute() {
                return Attributes.DOES_NOT_UNLOCK;
            }

            @Override
            public boolean test(View provider, View host) {
                return provider != null && host != null && provider.isInPlay() && !provider.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(host.game(), provider)
                        && host.id().equals(provider.optionalId(Attributes.GRAND_BALL_LOCKED_VAMPIRE).orElse(null))
                        && CardRequirements.evaluateWithoutPlayAsAliases(
                        () -> hasClan(Clan.TOREADOR).test(host.game(), host));
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int next = Conversions.optionalInteger(current.value()).orElse(0) + 1;
                return current.alter(String.valueOf(next), "Toreador Grand Ball");
            }
        };
    }

    private static boolean isEligibleToyChestTarget(Game game, UUID ctrlId, View v) {
        if (v == null || !v.isInPlay() || v.isAnyContested() || !isVampire().test(game, v)
                || !hasSect(Sect.SABBAT).test(game, v) || v.integerValue(Attributes.CAPACITY, 0).value() >= 4
                || v.optionalBoolean(Attributes.EVER_CONTESTED, false)) {
            return false;
        }
        if (CARD_TOY_CHEST_IMMUNE_VAMPIRE.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                && !CombatModifier.isPermanentSuppressed(game, v)) {
            return false;
        }
        PlayerView ctrl = game.view().player(ctrlId);
        int lastTurn = ctrl != null ? ctrl.optionalInteger(Attributes.LAST_TURN_NUMBER, 0) : 0;
        return v.optionalInteger(Attributes.ENTERED_PLAY_TURN, 0) > lastTurn;
    }

    private static String encodeUuidList(List<UUID> uuids) {
        return uuids.stream().map(UUID::toString).collect(Collectors.joining(","));
    }
}
