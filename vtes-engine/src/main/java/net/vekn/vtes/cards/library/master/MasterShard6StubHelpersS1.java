package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.DisciplineHelper;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canReceiveContract;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyVampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveCombat;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasAnyTitle;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inRegion;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isInTorpor;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isMinionImmuneToOtherPlayerAction;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.not;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.smilingJackPaidThisTurn;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standalone Slice 1 Master card implementations and audit remediations for
 * {@link MasterCardsStoU} ({@code 102257 Saulot's Avenging Fist} through
 * {@code 101849 Spirit Summoning Chamber}, covering all 32 cards #1–#32 of the
 * Master Shard 6 audit).
 */
public final class MasterShard6StubHelpersS1 {

    private static final String ATTR_SERMON_VISITED = "sermonVisited";
    private static final String ATTR_SPECIAL_REPORT_CARD_ID = "specialReportCardId";

    private static final String CLAN_HARBINGER = "Harbinger of Skulls";
    private static final String CLAN_NOSFERATU = "Nosferatu";
    private static final String CLAN_NOSFERATU_ANTITRIBU = "Nosferatu antitribu";
    private static final String CLAN_SALUBRI = "Salubri";
    private static final String CLAN_TOREADOR = "Toreador";
    private static final String CLAN_TREMERE = MasterCardHelpers.CLAN_TREMERE;
    private static final String CLAN_TREMERE_ANTITRIBU = MasterCardHelpers.CLAN_TREMERE_ANTITRIBU;
    private static final String CLAN_VENTRUE = MasterCardHelpers.CLAN_VENTRUE;

    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String OPT_BURN_BLOOD = "BURN_BLOOD";
    private static final String OPT_BURN_VAMPIRE = "BURN_VAMPIRE";
    private static final String OPT_DECLINE = "DECLINE";
    private static final String OPT_DONE = "DONE";
    private static final String OPT_DRAW = "DRAW";
    private static final String OPT_MOVE = "MOVE";

    private MasterShard6StubHelpersS1() {
    }

    /**
     * Registers all 32 Master cards in Slice 1 of {@link MasterCardsStoU}
     * ({@code 102257 Saulot's Avenging Fist} through {@code 101849 Spirit Summoning Chamber}).
     *
     * @param cards destination card registry keyed by KRCG card ID
     */
    public static void register(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards is null");
        add(cards, saulotsAvengingFist("102257"));
        add(cards, saulotsGuidingWisdom("102258"));
        add(cards, saulotsHealingTouch("102259"));
        add(cards, seattleCommittee("101704"));
        add(cards, secretHorde("101707"));
        add(cards, theSecretLibraryOfAlexandria("101708"));
        add(cards, secretPassage("101710"));
        add(cards, secureHaven("101711"));
        add(cards, senseVibrations("101719"));
        add(cards, sermonOfCaine("101726"));
        add(cards, serpentis("101728"));
        add(cards, servitorOfIrad("101729"));
        add(cards, shakar("101748"));
        add(cards, shakarTheHunt("101749"));
        add(cards, shantyTownHuntingGround("101753"));
        add(cards, theShardLondon("102244"));
        add(cards, shockTroops("101768"));
        add(cards, shortTermInvestment("101769"));
        add(cards, sightBeyondSight("101780"));
        add(cards, theSlaughterhouse("101800"));
        add(cards, slaveAuction("101802"));
        add(cards, slumHuntingGround("101808"));
        add(cards, smearCampaign("101810"));
        add(cards, smilingJackTheAnarch("101811"));
        add(cards, socialLadder("101820"));
        add(cards, societyHuntingGround("101821"));
        add(cards, societyOfLeopold("101822"));
        add(cards, sociopath("101823"));
        add(cards, theSpawningPool("101839"));
        add(cards, specialReport("101841"));
        add(cards, specialization("101842"));
        add(cards, spiritSummoningChamber("101849"));
    }

    /**
     * Builds {@code Saulot's Avenging Fist} ({@code 102257}): unique Salubri archetype, cost 2 pool;
     * +1 strength; attached Salubri can enter combat with a non-Salubri vampire as a directed action
     * (+1 stealth against Tremere).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder saulotsAvengingFist(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Saulot's Avenging Fist")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_SALUBRI)
                .poolCost(2)
                .unique()
                .archetype()
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(StandardGameActions.salubriArchetypeMaster(2, false))
                .providedGameAction(StandardGameActions.saulotsAvengingFistRush());
    }

    /**
     * Builds {@code Saulot's Guiding Wisdom} ({@code 102258}): unique Salubri archetype and Title,
     * cost 1 pool; Independent Salubri gets unique Independent title worth 2 votes, may lock during a
     * referendum to force a vampire to abstain, and once each turn may lock before range to end a
     * combat involving another minion you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder saulotsGuidingWisdom(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Saulot's Guiding Wisdom")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_SALUBRI)
                .poolCost(1)
                .unique()
                .archetype()
                .subtype("Title")
                .attributeEffect(Attributes.TITLE, Title.VOTES_2)
                .gameAction(StandardGameActions.salubriArchetypeMaster(1, true))
                .providedGameAction(StandardGameActions.saulotsGuidingWisdomAbstain())
                .providedGameAction(StandardGameActions.saulotsGuidingWisdomEndCombat());
    }

    /**
     * Builds {@code Saulot's Healing Touch} ({@code 102259}): unique Salubri archetype; rescuing a
     * non-Tremere vampire from torpor costs -2 blood and grants +1 blood on success; attached Salubri
     * can add 1 blood or life (capped at starting life) to another ready minion as a +1 stealth action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder saulotsHealingTouch(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Saulot's Healing Touch")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_SALUBRI)
                .unique()
                .archetype()
                .gameAction(StandardGameActions.salubriArchetypeMaster(0, false))
                .providedGameAction(StandardGameActions.saulotsHealingTouchHeal())
                .rescueCostModifier((game, source, actor, target) ->
                        actor != null && target != null
                                && source != null
                                && isActiveInPlayPermanent(game, source)
                                && source.optionalId(Attributes.ATTACHED_TO)
                                .filter(actor.id()::equals).isPresent()
                                && !hasClan(Clan.TREMERE).test(game, target)
                                ? -2
                                : 0);
    }

    /**
     * Builds {@code Seattle Committee} ({@code 101704}): unique master; put in play; lock during your
     * master phase to make a ready non-titled, non-Anarch vampire you control Anarch.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder seattleCommittee(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> nonTitledNonAnarch = allOf(
                isReady(), isVampire(), not(isTitled()), not(hasSect(Sect.ANARCH)));
        return CardBuilder.create(id)
                .name("Seattle Committee")
                .type(MasterCardHelpers.MASTER_TYPE)
                .makesAnarch()
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":make_anarch")
                        .name("Seattle Committee: Make Vampire Anarch")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledBy(game, provider, subject)
                                && game.views().anyMatch(v -> isEligibleUncontestedControlled(
                                        game, subject.id(), v, nonTitledNonAnarch)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready non-titled, non-Anarch vampire you control")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isEligibleUncontestedControlled(
                                                av.game(), av.controllerId(), v, nonTitledNonAnarch))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveUnlockedControlledBy(game, card, ctrl)) {
                                return;
                            }
                            View vamp = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> isEligibleUncontestedControlled(
                                            game, av.controllerId(), v, nonTitledNonAnarch))
                                    .orElse(null);
                            if (vamp == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            vamp.set(Attributes.SECT, Sect.ANARCH.name());
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Secret Horde} ({@code 101707}): investment master, cost X pool ({@code X >= 0}
     * per {@code [LSJ 20030502]}); enters play with {@code 2X} blood (if {@code X == 0}, enters play
     * then immediately burns per {@code [LSJ 20070308]}); master action moves 1 blood to pool; burns
     * when it has no counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder secretHorde(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Secret Horde")
                .type(MasterCardHelpers.MASTER_TYPE)
                .investment()
                .usesCounters(Attributes.BLOOD)
                .burnsAtZeroBlood()
                .poolCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose X (pool to spend on Secret Horde)")
                                .min(0)
                                .max(MasterShard6StubHelpersS1::maxAffordableSecretHordeX)
                                .unit("pool")
                                .build())
                        .variablePoolCost((game, av) -> Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0)))
                        .evaluate((game, av) -> {
                            PlayerView player = game.view().player(av.controllerId());
                            int x = Math.max(0, av.optionalInteger(Attributes.AMOUNT, 0));
                            StandardGameActions.putPlayedMasterInPlay(game, av, player);
                            av.provider().ifPresent(card -> {
                                if (x <= 0) {
                                    card.set(Attributes.BLOOD, 0);
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "Secret Horde (X=0) enters play and burns immediately");
                                } else {
                                    card.set(Attributes.BLOOD, 2 * x);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "Secret Horde enters with " + (2 * x) + " blood");
                                }
                            });
                            game.reconcile();
                        }))
                .providedGameAction(MasterCardHelpers.withdrawInvestmentBloodToPool(id, "Secret Horde"));
    }

    /**
     * Builds {@code The Secret Library of Alexandria} ({@code 101708}): Nosferatu unique location,
     * cost 1 pool; each time you successfully bleed your prey, you may draw a card and discard down
     * to hand size afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSecretLibraryOfAlexandria(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String drawChoiceId = id + ":draw_choice";
        GameActionDefinition drawPrompt = GameActionDefinitionBuilder.create(drawChoiceId)
                .name("The Secret Library of Alexandria: Draw a Card")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to draw a card with The Secret Library of Alexandria")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OPT_DRAW, "Draw 1 card (discard down afterward)"),
                                new ArgumentPromptSpec.OptionItem(OPT_DECLINE, "Decline")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION)
                            .orElse(OPT_DECLINE)
                            .toUpperCase(Locale.ROOT);
                    if (!OPT_DRAW.equals(choice)) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl == null || ctrl.isOusted()) {
                        return;
                    }
                    if (!ctrl.library().isEmpty()) {
                        GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), 1);
                    }
                    ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                })
                .build();

        return CardBuilder.create(id)
                .name("The Secret Library of Alexandria")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_NOSFERATU)
                .poolCost(1)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.NOSFERATU)))
                .providedGameAction(drawPrompt)
                .trigger(TriggerDefinitionBuilder.create(id + ":on_bleed_prey")
                        .name("The Secret Library of Alexandria: Optional Draw on Successful Bleed of Prey")
                        .onBleedResolved()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(loc -> isActiveInPlayPermanent(game, loc))
                                .ifPresent(loc -> {
                                    if (context.bleedPoolLost() <= 0) {
                                        return;
                                    }
                                    UUID actionId = context.actionViewId().orElse(null);
                                    if (actionId == null || !game.hasView(actionId)) {
                                        return;
                                    }
                                    ActionView action = game.getView(actionId, ActionView.class);
                                    UUID ctrlId = loc.controllerId();
                                    if (ctrlId == null || !ctrlId.equals(action.actingPlayerId())) {
                                        return;
                                    }
                                    PlayerView ctrl = game.view().player(ctrlId);
                                    PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                    if (ctrl == null || ctrl.isOusted() || prey == null) {
                                        return;
                                    }
                                    UUID bledTargetId = action.targetPlayerId()
                                            .orElse(prey.id());
                                    if (!prey.id().equals(bledTargetId)) {
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game,
                                            drawChoiceId,
                                            ctrlId,
                                            ctrlId,
                                            action.id(),
                                            Map.of(
                                                    Attributes.PROVIDER, loc.id().toString(),
                                                    Attributes.SOURCE_CARD, loc.id().toString()));
                                })));
    }

    /**
     * Builds {@code Secret Passage} ({@code 101710}): attach to a ready minion you control (max 1);
     * if this minion is the target of a directed action while ready (even if locked), you may burn
     * this card during {@link ActionState#SELECT_BLOCKERS} or {@link ActionState#BLOCKS_DECLINED}
     * with no active blocker ({@code [ANK 20260316]}) to make the action fail.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder secretPassage(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Secret Passage")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id, 0, null, allOf(isMinion(), isReady()), 1))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_action")
                        .name("Secret Passage: Burn to Make Directed Action Fail")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable(MasterShard6StubHelpersS1::isEligibleSecretPassageCancel)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isEligibleSecretPassageCancel(game, card, ctrl)) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            action.failFromEffect();
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Secure Haven} ({@code 101711}): unique location, Haven, cost 1 pool; put on a
     * minion you control (ready or torpor, max 1 Haven); host is immune to other Methuselahs' actions;
     * Master cards targeting host cost +1 pool; burns after host goes to torpor (unless contested per
     * {@code [RTR 19960124]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder secureHaven(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, minion) -> minion != null
                && minion.isInPlay()
                && !minion.isAnyContested()
                && isMinion().test(game, minion)
                && anyOf(isReady(), inRegion(Region.TORPOR)).test(game, minion)
                && minion.attachedViews().stream().noneMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && att.optionalCard()
                        .map(c -> "Haven".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                        .orElse(false));
        return CardBuilder.create(id)
                .name("Secure Haven")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .subtype("Haven")
                .poolCost(1)
                .hostImmuneToOtherPlayerActions(false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(controlsMinionMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion you control to receive Secure Haven")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> {
                                    UUID ctrlId = av.controllerId();
                                    return av.game().views()
                                            .filter(v -> ctrlId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                            .filter(v -> validHost.test(av.game(), v))
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(target -> av.controllerId().equals(target.controllerId())
                                        && validHost.test(game, target))
                                .ifPresentOrElse(
                                        target -> StandardGameActions.putPlayedMasterInPlay(game, av, target),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_torpor")
                        .name("Secure Haven: Burn When Host Goes to Torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(haven -> isActiveInPlayPermanent(game, haven))
                                .ifPresent(haven -> {
                                    UUID torporedId = context.subjectId();
                                    if (torporedId != null
                                            && haven.attachedToId().map(torporedId::equals).orElse(false)) {
                                        StandardGameActions.burnPermanentToAshHeap(game, haven);
                                        game.reconcile();
                                    }
                                })));
    }

    /**
     * Builds {@code Sense Vibrations} ({@code 101719}): Trifle; put on any Laibon with Auspex
     * {@code [aus]} (max 1 per vampire, transferring controller); lock during a non-auto-passing
     * referendum ({@code [PIB 20150105]}) for +1 vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder senseVibrations(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && hasSect(Sect.LAIBON).test(game, v)
                && hasDiscipline("aus").test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && MasterLocationActions.countAttachedCards(v, id) < 1;
        return CardBuilder.create(id)
                .name("Sense Vibrations")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Laibon with Auspex to receive Sense Vibrations")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(target -> validHost.test(game, target))
                                .ifPresentOrElse(
                                        target -> MasterCardHelpers.attachMasterTransferringController(
                                                game, av, target),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":vote")
                        .name("Sense Vibrations: Lock for +1 Vote")
                        .use()
                        .allowOutOfTurn()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON), hasDiscipline("aus")))
                        .usable(allOf(
                                isReady(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isEligibleSenseVibrationsVote(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject().ifPresent(laibon -> {
                            if (!isEligibleSenseVibrationsVote(game, card, laibon)) {
                                return;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            ref.addMinionBonusVotes(laibon.id(), 1);
                            game.reconcile();
                        }))));
    }

    /**
     * Builds {@code Sermon of Caine} ({@code 101726}): master; move any amount of blood from one of
     * your ready vampires to any combination of your other ready vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sermonOfCaine(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String continueId = id + ":continue_move";
        String moveMoreId = id + ":move_more";

        GameActionDefinition moveMorePrompt = GameActionDefinitionBuilder.create(moveMoreId)
                .name("Sermon of Caine: Move Additional Blood")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> false)
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                        .description("Choose another ready vampire you control to receive blood")
                        .entityTypes(EntityType.MINION, EntityType.CARD)
                        .regions(Region.READY)
                        .candidates(av -> eligibleSermonRecipients(
                                av.game(),
                                av.controllerId(),
                                av.optionalId(Attributes.TARGET_MINION).orElse(null),
                                MasterCardHelpers.parseUuidList(av.optionalString(ATTR_SERMON_VISITED).orElse(""))))
                        .build())
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .description("Choose amount of blood to move")
                        .min(av -> 1)
                        .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(sid -> MasterCardHelpers.findView(av.game(), sid))
                                .map(v -> Math.max(1, v.optionalInteger(Attributes.BLOOD, 0)))
                                .orElse(1))
                        .unit("blood")
                        .build())
                .evaluate((game, av) -> {
                    UUID ctrlId = av.controllerId();
                    View src = av.optionalId(Attributes.TARGET_MINION)
                            .flatMap(sid -> MasterCardHelpers.findView(game, sid))
                            .filter(v -> isReadyUncontestedControlledVampire(game, ctrlId, v))
                            .orElse(null);
                    View dst = av.optionalId(Attributes.TARGET_MINION_2)
                            .flatMap(did -> MasterCardHelpers.findView(game, did))
                            .filter(v -> isReadyUncontestedControlledVampire(game, ctrlId, v))
                            .orElse(null);
                    if (src == null || dst == null || src.id().equals(dst.id())) {
                        return;
                    }
                    int avail = src.optionalInteger(Attributes.BLOOD, 0);
                    int move = Math.min(avail, Math.max(0, av.optionalInteger(Attributes.AMOUNT, 1)));
                    if (move > 0) {
                        StandardGameActions.payBlood(src, move);
                        StandardGameActions.gainBloodCapped(dst, move);
                    }
                    Set<UUID> visited = new LinkedHashSet<>(
                            MasterCardHelpers.parseUuidList(av.optionalString(ATTR_SERMON_VISITED).orElse("")));
                    visited.add(dst.id());
                    maybeOpenSermonContinuePrompt(game, continueId, ctrlId, src, visited);
                })
                .build();

        GameActionDefinition continuePrompt = GameActionDefinitionBuilder.create(continueId)
                .name("Sermon of Caine: Continue Moving Blood")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to move more blood to another ready vampire with Sermon of Caine")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OPT_MOVE, "Move more blood to another ready vampire"),
                                new ArgumentPromptSpec.OptionItem(OPT_DONE, "Done moving blood")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION)
                            .orElse(OPT_DONE)
                            .toUpperCase(Locale.ROOT);
                    if (!OPT_MOVE.equals(choice)) {
                        return;
                    }
                    UUID ctrlId = av.controllerId();
                    View src = av.optionalId(Attributes.TARGET_MINION)
                            .flatMap(sid -> MasterCardHelpers.findView(game, sid))
                            .filter(v -> isReadyUncontestedControlledVampire(game, ctrlId, v)
                                    && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                            .orElse(null);
                    if (src == null) {
                        return;
                    }
                    String visitedRaw = av.optionalString(ATTR_SERMON_VISITED).orElse("");
                    List<UUID> remaining = eligibleSermonRecipients(
                            game, ctrlId, src.id(), MasterCardHelpers.parseUuidList(visitedRaw));
                    if (remaining.isEmpty()) {
                        return;
                    }
                    StandardGameActions.openFollowUpPrompt(
                            game,
                            moveMoreId,
                            ctrlId,
                            ctrlId,
                            null,
                            Map.of(
                                    Attributes.TARGET_MINION, src.id().toString(),
                                    ATTR_SERMON_VISITED, visitedRaw));
                })
                .build();

        return CardBuilder.create(id)
                .name("Sermon of Caine")
                .type(MasterCardHelpers.MASTER_TYPE)
                .providedGameAction(continuePrompt)
                .providedGameAction(moveMorePrompt)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, subject) -> {
                            if (!(subject instanceof PlayerView player)) {
                                return false;
                            }
                            List<View> readyVamps = game.views()
                                    .filter(v -> isReadyUncontestedControlledVampire(game, player.id(), v))
                                    .toList();
                            return readyVamps.size() >= 2
                                    && readyVamps.stream().anyMatch(v -> v.optionalInteger(Attributes.BLOOD, 0) > 0);
                        })
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to move blood from")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isReadyUncontestedControlledVampire(
                                                av.game(), av.controllerId(), v)
                                                && v.optionalInteger(Attributes.BLOOD, 0) > 0)
                                        .map(View::id)
                                        .toList())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                .description("Choose another ready vampire you control to receive blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleSermonRecipients(
                                        av.game(),
                                        av.controllerId(),
                                        av.optionalId(Attributes.TARGET_MINION).orElse(null),
                                        List.of()))
                                .build())
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose amount of blood to move")
                                .min(av -> 1)
                                .max(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(sid -> MasterCardHelpers.findView(av.game(), sid))
                                        .map(v -> Math.max(1, v.optionalInteger(Attributes.BLOOD, 0)))
                                        .orElse(1))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            View src = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(sid -> MasterCardHelpers.findView(game, sid))
                                    .filter(v -> isReadyUncontestedControlledVampire(game, ctrlId, v))
                                    .orElse(null);
                            View dst = av.optionalId(Attributes.TARGET_MINION_2)
                                    .flatMap(did -> MasterCardHelpers.findView(game, did))
                                    .filter(v -> isReadyUncontestedControlledVampire(game, ctrlId, v))
                                    .orElse(null);
                            if (src != null && dst != null && !src.id().equals(dst.id())) {
                                int avail = src.optionalInteger(Attributes.BLOOD, 0);
                                int move = Math.min(avail, Math.max(0, av.optionalInteger(Attributes.AMOUNT, 1)));
                                if (move > 0) {
                                    StandardGameActions.payBlood(src, move);
                                    StandardGameActions.gainBloodCapped(dst, move);
                                }
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                Set<UUID> visited = new LinkedHashSet<>();
                                visited.add(dst.id());
                                maybeOpenSermonContinuePrompt(game, continueId, ctrlId, src, visited);
                                return;
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Serpentis} ({@code 101728}): Discipline master granting +1 level of Serpentis
     * and +1 capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder serpentis(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Serpentis")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("ser")
                .gameAction(StandardGameActions.disciplineMaster("ser"));
    }

    /**
     * Builds {@code Servitor of Irad} ({@code 101729}): master; put on a ready vampire you control
     * (max 1); after any Methuselah plays a Gehenna card, you may draw up to 2 additional cards if
     * this vampire is ready ({@code [LSJ 20060620]}), discarding down to hand size afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder servitorOfIrad(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String drawChoiceId = id + ":draw_choice";
        GameActionDefinition drawPrompt = GameActionDefinitionBuilder.create(drawChoiceId)
                .name("Servitor of Irad: Draw 2 Cards")
                .use()
                .allowOutOfTurn()
                .assignable(isPlayer())
                .usable((game, provider, subject) -> false)
                .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                        .description("Choose whether to draw up to 2 cards with Servitor of Irad")
                        .options(List.of(
                                new ArgumentPromptSpec.OptionItem(OPT_DRAW, "Draw up to 2 cards (discard down afterward)"),
                                new ArgumentPromptSpec.OptionItem(OPT_DECLINE, "Decline")))
                        .build())
                .evaluate((game, av) -> {
                    String choice = av.optionalString(Attributes.OPTION)
                            .orElse(OPT_DECLINE)
                            .toUpperCase(Locale.ROOT);
                    if (!OPT_DRAW.equals(choice)) {
                        return;
                    }
                    PlayerView ctrl = game.view().player(av.controllerId());
                    if (ctrl == null || ctrl.isOusted()) {
                        return;
                    }
                    int drawCount = Math.min(2, ctrl.library().size());
                    if (drawCount > 0) {
                        GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), drawCount);
                    }
                    ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                })
                .build();

        return CardBuilder.create(id)
                .name("Servitor of Irad")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id, 0, null, allOf(isReady(), isVampire()), 1))
                .providedGameAction(drawPrompt)
                .trigger(TriggerDefinitionBuilder.create(id + ":on_gehenna_played")
                        .name("Servitor of Irad: Optional Draw 2 After Gehenna Card Played")
                        .onCardPlayed()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(servitor -> isActiveInPlayPermanent(game, servitor))
                                .ifPresent(servitor -> {
                                    Card played = CryptCardHelpers.resolvePlayedCard(game, context);
                                    if (played == null || !played.isGehenna()) {
                                        return;
                                    }
                                    View host = servitor.attachedToId()
                                            .flatMap(hid -> MasterCardHelpers.findView(game, hid))
                                            .filter(h -> h.isInPlay()
                                                    && !h.isAnyContested()
                                                    && isReady().test(game, h))
                                            .orElse(null);
                                    if (host == null) {
                                        return;
                                    }
                                    UUID ctrlId = host.controllerId();
                                    PlayerView ctrl = ctrlId != null ? game.view().player(ctrlId) : null;
                                    if (ctrl == null || ctrl.isOusted()) {
                                        return;
                                    }
                                    StandardGameActions.openFollowUpPrompt(
                                            game,
                                            drawChoiceId,
                                            ctrlId,
                                            ctrlId,
                                            context.actionViewId().orElse(null),
                                            Map.of(
                                                    Attributes.PROVIDER, servitor.id().toString(),
                                                    Attributes.SOURCE_CARD, servitor.id().toString()));
                                })));
    }

    /**
     * Builds {@code Shakar} ({@code 101748}): cost 1 pool; put on any ready or torpor Black Hand
     * vampire (max 1, transferring controller); attached Black Hand vampire can enter combat with any
     * younger non-Black Hand ready vampire as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shakar(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && isBlackHand().test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && MasterLocationActions.countAttachedCards(v, id) < 1;
        return CardBuilder.create(id)
                .name("Shakar")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Black Hand vampire to receive Shakar")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(target -> validHost.test(game, target))
                                .ifPresentOrElse(
                                        target -> MasterCardHelpers.attachMasterTransferringController(
                                                game, av, target),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Shakar: Enter Combat with Younger Non-Black Hand Vampire")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a younger non-Black Hand ready vampire to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(actor -> eligibleShakarTargets(av.game(), actor))
                                        .orElse(List.of()))
                                .build())
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && !eligibleShakarTargets(game, subject).isEmpty()));
    }

    /**
     * Builds {@code Shakar: the Hunt} ({@code 101749}): unique contract, trifle, requires a ready
     * Black Hand vampire; put on a ready minion; any Black Hand vampire can enter combat with this
     * minion as a +1 stealth directed action; burns if host leaves ready.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shakarTheHunt(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isMinion().test(game, v)
                && isReady().test(game, v)
                && canReceiveContract().test(game, v);
        return CardBuilder.create(id)
                .name("Shakar: the Hunt")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype("Contract")
                .unique()
                .trifle()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsMinionMatching(
                                allOf(isReady(), isVampire(), isBlackHand(), (g, v) -> !v.isAnyContested())))
                        .usable(existsViewMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion to receive Shakar: the Hunt")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(host -> validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .trigger(TriggerDefinitionBuilder.create(id + ":host_leaves_ready")
                        .name("Shakar: the Hunt — Burn When Host Leaves Ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    UUID hostId = src.attachedToId().orElse(null);
                                    if (hostId != null && hostId.equals(context.subjectId())) {
                                        StandardGameActions.burnPermanentToAshHeap(game, src);
                                        game.reconcile();
                                    }
                                })))
                .providedGameAction(MasterCardHelpers.contractEnterCombatAction(
                        id + ":enter_combat",
                        "Shakar: the Hunt — Enter Combat",
                        allOf(isVampire(), isBlackHand()),
                        false,
                        false));
    }

    /**
     * Builds {@code Shanty Town Hunting Ground} ({@code 101753}): Nosferatu antitribu unique
     * hunting ground location, cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shantyTownHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Shanty Town Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_NOSFERATU_ANTITRIBU)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_NOSFERATU_ANTITRIBU, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code The Shard, London} ({@code 102244}): unique location, cost 2 pool; if you have
     * the Edge, lock to reduce the cost of a card you play by 2 pool or blood; stealable by vampires
     * (+1 stealth for Ventrue).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theShardLondon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Shard, London")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .alternateCostSource(StandardGameActions.theShardAlternateCostSource())
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(StandardGameActions.theShardPayPool())
                .providedGameAction(StandardGameActions.theShardPayBlood())
                .providedGameAction(StandardGameActions.stealLocationAction(
                        StandardGameActions.THE_SHARD_STEAL,
                        "Steal The Shard, London",
                        isVampire(),
                        (g, a) -> hasClan(Clan.VENTRUE).test(g, a.actingMinion()) ? 1 : 0));
    }

    /**
     * Builds {@code Shock Troops} ({@code 101768}): master, cost X pool ({@code X >= 0} per
     * {@code [LSJ 20030502]}), requires a ready Archbishop, Cardinal, or Regent; puts X Master:
     * Discipline cards from your hand into play as non-unique 1-cap clanless Sabbat vampires with
     * their printed Discipline (none for {@code Agent of Power} per {@code [LSJ 20071001-1]}),
     * -1 stealth, must hunt this turn, and cannot bleed or take political actions.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shockTroops(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Shock Troops")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsMinionMatching(allOf(
                                isReady(),
                                isVampire(),
                                (g, v) -> !v.isAnyContested(),
                                hasAnyTitle(Title.ARCHBISHOP, Title.CARDINAL, Title.REGENT))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose 0 or more Master: Discipline cards from your hand for Shock Troops")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 20)
                                .candidates(av -> {
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    if (ctrl == null) {
                                        return List.of();
                                    }
                                    return ctrl.hand().stream()
                                            .filter(StandardGameActions::isDisciplineCard)
                                            .map(View::id)
                                            .toList();
                                })
                                .build())
                        .variablePoolCost((game, av) -> new LinkedHashSet<>(
                                MasterCardHelpers.parseUuidList(av.optionalString(Attributes.TARGET_CARD).orElse("")))
                                .size())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl != null) {
                                int currentTurn = game.view().turnNumber();
                                Set<UUID> selected = new LinkedHashSet<>(
                                        MasterCardHelpers.parseUuidList(
                                                av.optionalString(Attributes.TARGET_CARD).orElse("")));
                                for (UUID cid : selected) {
                                    CardView card = MasterCardHelpers.findCardView(game, cid)
                                            .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null)
                                                    == Region.HAND
                                                    && ctrl.id().equals(c.controllerId())
                                                    && StandardGameActions.isDisciplineCard(c))
                                            .orElse(null);
                                    if (card == null) {
                                        continue;
                                    }
                                    animateShockTroopsVampire(game, ctrl, card, currentTurn);
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            if (ctrl != null) {
                                ctrl.reconcile();
                            }
                        }));
    }

    /**
     * Builds {@code Short-Term Investment} ({@code 101769}): investment master, cost 1 pool,
     * enters play with 3 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shortTermInvestment(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.investmentMaster(id, "Short-Term Investment", 1, null, (game, av) -> 3);
    }

    /**
     * Builds {@code Sight Beyond Sight} ({@code 101780}): unique Salubri master with burn option;
     * attach to a Salubri you control (ready or torpor) for +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sightBeyondSight(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && hasClan(Clan.SALUBRI).test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v);
        return CardBuilder.create(id)
                .name("Sight Beyond Sight")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_SALUBRI)
                .burnOption()
                .unique()
                .attributeEffect(Attributes.INTERCEPT, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(controlsReadyClan(Clan.SALUBRI))
                        .usable(controlsMinionMatching(validHost))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Salubri you control to receive Sight Beyond Sight")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(host -> av.controllerId().equals(host.controllerId())
                                        && validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))));
    }

    /**
     * Builds {@code The Slaughterhouse} ({@code 101800}): Harbinger of Skulls location with burn
     * option, cost 1 pool; lock to burn two cards from the top of your prey's library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSlaughterhouse(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Slaughterhouse")
                .type(MasterCardHelpers.MASTER_TYPE)
                .location()
                .clan(CLAN_HARBINGER)
                .poolCost(1)
                .burnOption()
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.HARBINGER_OF_SKULLS)))
                .providedGameAction(StandardGameActions.slaughterhouseBurnLibrary());
    }

    /**
     * Builds {@code Slave Auction} ({@code 101802}): unique master, cost 1 pool; enters play with X
     * blood equal to the number of non-ousted Methuselahs in the game; use a master phase action to
     * move 1 blood from this card to your pool; burns when it has no counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder slaveAuction(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Slave Auction")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .usesCounters(Attributes.BLOOD)
                .burnsAtZeroBlood()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int playersInGame = (int) game.view().players().stream()
                                    .filter(p -> !p.isOusted())
                                    .count();
                            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
                            av.provider().ifPresent(card -> {
                                if (playersInGame <= 0) {
                                    card.set(Attributes.BLOOD, 0);
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                } else {
                                    card.set(Attributes.BLOOD, playersInGame);
                                }
                            });
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":take_blood")
                        .name("Slave Auction: Move 1 Blood to Pool")
                        .master()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!isActiveInPlayPermanent(game, card)
                                    || card.optionalInteger(Attributes.BLOOD, 0) <= 0
                                    || !av.controllerId().equals(card.controllerId())) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int remaining = card.optionalInteger(Attributes.BLOOD, 0) - 1;
                            MasterCardHelpers.gainPool(ctrl, 1);
                            if (remaining <= 0) {
                                card.set(Attributes.BLOOD, 0);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.BLOOD, remaining);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Slum Hunting Ground} ({@code 101808}): Nosferatu unique hunting ground location,
     * cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder slumHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Slum Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_NOSFERATU)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_NOSFERATU, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code Smear Campaign} ({@code 101810}): unique master, cost 1 pool, requires a ready
     * Anarch; during your unlock phase, lock and choose a locked non-Anarch minion controlled by
     * your predator or prey to burn a non-equipment, non-retainer card on that minion, then transfer
     * control of Smear Campaign to that minion's controller.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder smearCampaign(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Smear Campaign")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .sect(Sect.ANARCH)
                .poolCost(1)
                .gameAction(MasterCardHelpers.putInPlayMasterAction(1, controlsReadyVampireOfSect(Sect.ANARCH)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_card")
                        .name("Smear Campaign: Burn Non-Equipment/Non-Retainer Card on Locked Minion")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledBy(game, provider, subject)
                                && !eligibleSmearCampaignMinions(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a locked non-Anarch minion controlled by your predator or prey")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleSmearCampaignMinions(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-equipment, non-retainer card on that minion to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> MasterCardHelpers.findView(av.game(), tid))
                                        .map(m -> smearCampaignBurnableAttachments(av.game(), m))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveUnlockedControlledBy(game, card, ctrl)) {
                                return;
                            }
                            View minion = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(m -> isEligibleSmearCampaignMinion(game, ctrl, m))
                                    .orElse(null);
                            if (minion == null) {
                                return;
                            }
                            View targetCard = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                    .filter(att -> isSmearCampaignBurnableAttachment(att, minion.id()))
                                    .orElse(null);
                            if (targetCard == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            StandardGameActions.burnPermanentToAshHeap(game, targetCard);
                            UUID newCtrlId = minion.controllerId();
                            PlayerView newCtrl = newCtrlId != null ? game.view().player(newCtrlId) : null;
                            if (newCtrl != null && !newCtrl.isOusted()) {
                                StandardGameActions.transferPermanentControl(game, card, newCtrl);
                            }
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Smiling Jack, The Anarch} ({@code 101811}): unique master; during controller's
     * unlock phase move 1 pool to a counter; during each other Methuselah's unlock phase burn 1 pool
     * or 1 blood from a controlled vampire (ready or torpor) per counter ({@code [LSJ 19971212]},
     * {@code [ANK 20181006]}); vampires can burn this card as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder smilingJackTheAnarch(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> vampWithBlood = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && v.optionalInteger(Attributes.BLOOD, 0) > 0;
        return CardBuilder.create(id)
                .name("Smiling Jack, The Anarch")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .survivesZeroCounters()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_counter")
                        .name("Smiling Jack, The Anarch: Move 1 Pool to Counter")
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
                                && !provider.isUsedThisTurn()
                                && subject instanceof PlayerView activePlayer
                                && !activePlayer.isOusted()
                                && activePlayer.id().equals(provider.controllerId())
                                && activePlayer.pool() >= 1)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView activePlayer = game.view().player(av.controllerId());
                            if (!isActiveInPlayPermanent(game, card)
                                    || card.isUsedThisTurn()
                                    || activePlayer == null
                                    || activePlayer.isOusted()
                                    || !activePlayer.id().equals(card.controllerId())
                                    || activePlayer.pool() < 1) {
                                return;
                            }
                            card.markUsedThisTurn();
                            StandardGameActions.payPool(game, activePlayer, 1);
                            card.set(Attributes.COUNTERS, card.optionalInteger(Attributes.COUNTERS, 0) + 1);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pay_pool")
                        .name("Smiling Jack: Burn 1 Pool")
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
                                && subject instanceof PlayerView activePlayer
                                && !activePlayer.isOusted()
                                && !activePlayer.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > smilingJackPaidThisTurn(provider))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView activePlayer = game.view().player(av.controllerId());
                            if (!isActiveInPlayPermanent(game, card)
                                    || activePlayer == null
                                    || activePlayer.isOusted()
                                    || activePlayer.id().equals(card.controllerId())) {
                                return;
                            }
                            int counters = card.optionalInteger(Attributes.COUNTERS, 0);
                            int paid = smilingJackPaidThisTurn(card);
                            if (paid < counters) {
                                card.markUsedThisTurn("paid_" + (paid + 1));
                                StandardGameActions.payPool(game, activePlayer, 1);
                                game.reconcile();
                            }
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":pay_blood")
                        .name("Smiling Jack: Burn 1 Blood from Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView activePlayer
                                && !activePlayer.isOusted()
                                && !activePlayer.id().equals(provider.controllerId())
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > smilingJackPaidThisTurn(provider)
                                && game.views().anyMatch(v -> activePlayer.id().equals(v.controllerId())
                                        && vampWithBlood.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire you control with blood to burn 1 blood for Smiling Jack")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && vampWithBlood.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView activePlayer = game.view().player(av.controllerId());
                            if (!isActiveInPlayPermanent(game, card)
                                    || activePlayer == null
                                    || activePlayer.isOusted()
                                    || activePlayer.id().equals(card.controllerId())) {
                                return;
                            }
                            int counters = card.optionalInteger(Attributes.COUNTERS, 0);
                            int paid = smilingJackPaidThisTurn(card);
                            if (paid >= counters) {
                                return;
                            }
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> activePlayer.id().equals(v.controllerId())
                                            && vampWithBlood.test(game, v))
                                    .ifPresent(v -> {
                                        StandardGameActions.payBlood(v, 1);
                                        card.markUsedThisTurn("paid_" + (paid + 1));
                                        game.reconcile();
                                    });
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Smiling Jack, The Anarch: Burn")
                        .action(ActionDefinition.builder(id + ":burn")
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .filter(card -> card.isInPlay() && !card.isAnyContested())
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()));
    }

    /**
     * Builds {@code Social Ladder} ({@code 101820}): master; put on a ready vampire you control;
     * during your influence phase, remove this vampire from the game and move all of its blood to
     * an older vampire in your uncontrolled region (blood is lost if none exists per
     * {@code [LSJ 20041015]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder socialLadder(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Social Ladder")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(MasterCardHelpers.attachMasterToControlledMinion(
                        id, 0, null, allOf(isReady(), isVampire()), 0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":remove_vampire")
                        .name("Social Ladder: Remove Host Vampire & Move Blood to Older Uncontrolled Vampire")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isEligibleSocialLadderTrigger(game, provider, subject))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an older vampire in your uncontrolled region to receive the blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD, EntityType.UNCONTROLLED)
                                .regions(Region.UNCONTROLLED)
                                .selections(0, 1)
                                .candidates(av -> av.provider()
                                        .flatMap(View::attachedToId)
                                        .flatMap(hid -> MasterCardHelpers.findView(av.game(), hid))
                                        .map(host -> eligibleOlderUncontrolledVampires(
                                                av.game(), av.controllerId(), host))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isEligibleSocialLadderTrigger(game, card, ctrl)) {
                                return;
                            }
                            View host = card.attachedToId()
                                    .flatMap(hid -> MasterCardHelpers.findView(game, hid))
                                    .orElse(null);
                            if (host == null) {
                                return;
                            }
                            int blood = host.optionalInteger(Attributes.BLOOD, 0);
                            List<UUID> olderIds = eligibleOlderUncontrolledVampires(game, ctrl.id(), host);
                            View dest = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(olderIds::contains)
                                    .flatMap(cid -> MasterCardHelpers.findView(game, cid))
                                    .orElseGet(() -> olderIds.isEmpty()
                                            ? null
                                            : MasterCardHelpers.findView(game, olderIds.getFirst()).orElse(null));
                            host.set(Attributes.BLOOD, 0);
                            if (dest != null && blood > 0) {
                                StandardGameActions.gainBlood(dest, blood);
                            }
                            game.queue().pushFirst(Events.changeMinionRegion(
                                    host.id(), Region.REMOVED, RegionChangeCause.CARD_EFFECT));
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Society Hunting Ground} ({@code 101821}): Toreador unique hunting ground
     * location, cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder societyHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Society Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_TOREADOR)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_TOREADOR, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code Society of Leopold} ({@code 101822}): unique master; put on any in-play
     * vampire (transferring controller); during host controller's unlock phase, host either burns 1
     * blood or is burned; host can move this card to any other vampire as a +1 stealth directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder societyOfLeopold(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String unlockChoiceId = id + ":unlock_choice";
        BiPredicate<Game, View> anyInPlayVampire = (game, v) -> v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isVampire().test(game, v)
                && anyOf(isReady(), isInTorpor()).test(game, v);
        return CardBuilder.create(id)
                .name("Society of Leopold")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(anyInPlayVampire))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire to receive Society of Leopold")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> anyInPlayVampire.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                .filter(target -> anyInPlayVampire.test(game, target))
                                .ifPresentOrElse(
                                        target -> MasterCardHelpers.attachMasterTransferringController(
                                                game, av, target),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(unlockChoiceId)
                        .name("Society of Leopold: Burn 1 Blood or Burn Vampire")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isEligibleSocietyUnlockChoice(
                                game, provider, subject, unlockChoiceId))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether the vampire burns 1 blood or is burned by Society of Leopold")
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    View host = av.provider()
                                            .flatMap(View::attachedToId)
                                            .flatMap(hid -> MasterCardHelpers.findView(av.game(), hid))
                                            .orElse(null);
                                    if (host != null && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        items.add(new ArgumentPromptSpec.OptionItem(
                                                OPT_BURN_BLOOD, "Burn 1 blood from the vampire"));
                                    }
                                    items.add(new ArgumentPromptSpec.OptionItem(
                                            OPT_BURN_VAMPIRE, "Burn the vampire"));
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isEligibleSocietyUnlockChoice(game, card, ctrl, unlockChoiceId)) {
                                return;
                            }
                            View host = card.attachedToId()
                                    .flatMap(hid -> MasterCardHelpers.findView(game, hid))
                                    .orElse(null);
                            if (host == null) {
                                return;
                            }
                            card.markUsedThisTurn(unlockChoiceId);
                            String choice = av.optionalString(Attributes.OPTION)
                                    .orElse(OPT_BURN_VAMPIRE)
                                    .toUpperCase(Locale.ROOT);
                            if (OPT_BURN_BLOOD.equals(choice) && host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                StandardGameActions.payBlood(host, 1);
                            } else {
                                game.queue().pushFirst(Events.changeMinionRegion(
                                        host.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move")
                        .name("Society of Leopold: Move to Another Vampire")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View society = MasterCardHelpers.findActionSource(game, action)
                                            .filter(c -> isActiveInPlayPermanent(game, c))
                                            .orElse(null);
                                    View target = action.targetMinion()
                                            .filter(v -> anyInPlayVampire.test(game, v))
                                            .orElse(null);
                                    if (society == null || target == null
                                            || society.attachedToId().map(target.id()::equals).orElse(false)) {
                                        return;
                                    }
                                    UUID prevCtrlId = society.optionalId(Attributes.CONTROLLER).orElse(null);
                                    UUID nextCtrlId = target.controllerId();
                                    society.attachedTo().ifPresent(prev -> prev.detachView(society));
                                    if (nextCtrlId != null && !nextCtrlId.equals(prevCtrlId)) {
                                        society.set(Attributes.CONTROLLER, nextCtrlId);
                                    }
                                    target.attachView(society);
                                    society.syncProvidedGameActions();
                                    if (prevCtrlId != null && game.hasView(prevCtrlId)) {
                                        game.view().player(prevCtrlId).reconcile();
                                    }
                                    if (nextCtrlId != null && !nextCtrlId.equals(prevCtrlId)
                                            && game.hasView(nextCtrlId)) {
                                        game.view().player(nextCtrlId).reconcile();
                                    }
                                    game.reconcile();
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another vampire to move Society of Leopold to")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject()
                                        .map(actor -> eligibleSocietyMoveTargets(av.game(), actor))
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> providerAttachedToSubject().test(game, provider, subject)
                                && isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && !eligibleSocietyMoveTargets(game, subject).isEmpty()));
    }

    /**
     * Builds {@code Sociopath} ({@code 101823}): Sabbat archetype; once per turn when attached
     * vampire remains ready and burns a minion or sends a vampire to torpor in combat, gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sociopath(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Sociopath")
                .type(MasterCardHelpers.MASTER_TYPE)
                .archetype()
                .gameAction(StandardGameActions.archetypeMaster(false, false, true));
    }

    /**
     * Builds {@code The Spawning Pool} ({@code 101839}): Nosferatu unique location; during your
     * unlock phase move 1 blood from a ready Nosferatu you control to this card; if a minion you
     * control blocks a bleed against you, lock during round 2 of the resulting combat to inflict
     * unpreventable damage to the acting minion equal to the blood on this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSpawningPool(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String storeBloodId = id + ":store_blood";
        return CardBuilder.create(id)
                .name("The Spawning Pool")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_NOSFERATU)
                .usesCounters(Attributes.BLOOD)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.NOSFERATU)))
                .providedGameAction(GameActionDefinitionBuilder.create(storeBloodId)
                        .name("The Spawning Pool: Move 1 Blood from Ready Nosferatu")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.isUsedThisTurn(storeBloodId)
                                && subject instanceof PlayerView player
                                && player.id().equals(provider.controllerId())
                                && !eligibleSpawningPoolNosferatu(game, player.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Nosferatu you control to move 1 blood to The Spawning Pool")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleSpawningPoolNosferatu(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(pool -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveInPlayPermanent(game, pool)
                                    || pool.isUsedThisTurn(storeBloodId)
                                    || ctrl == null
                                    || !ctrl.id().equals(pool.controllerId())) {
                                return;
                            }
                            View nos = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> isEligibleSpawningPoolNosferatu(game, ctrl.id(), v))
                                    .orElse(null);
                            if (nos == null) {
                                return;
                            }
                            pool.markUsedThisTurn(storeBloodId);
                            StandardGameActions.payBlood(nos, 1);
                            pool.set(Attributes.BLOOD, pool.optionalInteger(Attributes.BLOOD, 0) + 1);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":inflict_damage")
                        .name("The Spawning Pool: Lock in Round 2 for Unpreventable Damage")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveCombat(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable(MasterShard6StubHelpersS1::isEligibleSpawningPoolDamage)
                        .evaluate((game, av) -> av.provider().ifPresent(pool -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isEligibleSpawningPoolDamage(game, pool, ctrl)) {
                                return;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            if (combat == null) {
                                return;
                            }
                            int damage = pool.optionalInteger(Attributes.BLOOD, 0);
                            View actor = combat.actingMinion();
                            if (damage <= 0 || actor == null || !actor.isInPlay()) {
                                return;
                            }
                            pool.set(Attributes.LOCKED, true);
                            MasterCardHelpers.applyUnpreventableDamage(game, actor, damage);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Special Report} ({@code 101841}): out-of-turn master; choose a ready vampire
     * you control (locked or unlocked, including already blocking per {@code [ANK 20181122-2]}) to
     * unlock and attempt to block (obeying normal block restrictions per {@code [ANK 20180623]} and
     * {@code [LSJ 20010714-2]}); once this action you may burn 1 pool to give that vampire +1 intercept.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder specialReport(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Special Report")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype("Out-of-turn")
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject instanceof PlayerView player
                                        && !eligibleSpecialReportVampires(game, player.id()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire you control to unlock and attempt to block")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleSpecialReportVampires(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            ActionView action = game.view().currentAction().orElse(null);
                            UUID chosenId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (ctrl != null && action != null && chosenId != null
                                    && eligibleSpecialReportVampires(game, ctrl.id()).contains(chosenId)) {
                                View vamp = MasterCardHelpers.findView(game, chosenId).orElse(null);
                                if (vamp != null) {
                                    vamp.set(Attributes.LOCKED, false);
                                    action.set(Attributes.SPECIAL_REPORT_MINION, vamp.id());
                                    action.set(Attributes.SPECIAL_REPORT_INTERCEPT_USED, false);
                                    av.provider().ifPresent(card ->
                                            action.set(ATTR_SPECIAL_REPORT_CARD_ID, card.id()));
                                    if (action.state() == ActionState.SELECT_BLOCKERS
                                            && action.blockingMinionId().isEmpty()) {
                                        action.declareBlockFromReaction(vamp);
                                    }
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            av.provider().ifPresent(View::syncProvidedGameActions);
                            game.reconcile();
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Special Report: Burn 1 Pool for +1 Intercept")
                        .use()
                        .allowOutOfTurn()
                        .allowOutOfPlayProvider()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable(MasterShard6StubHelpersS1::isEligibleSpecialReportIntercept)
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View provider = av.provider().orElse(null);
                            if (!isEligibleSpecialReportIntercept(game, provider, ctrl)) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            action.set(Attributes.SPECIAL_REPORT_INTERCEPT_USED, true);
                            StandardGameActions.payPool(game, ctrl, 1);
                            action.set(Attributes.INTERCEPT, action.optionalInteger(Attributes.INTERCEPT, 0) + 1);
                            action.resetBlockAttemptPasses();
                            GameEventHandler.enqueueCheckGameState(game);
                        }));
    }

    /**
     * Builds {@code Specialization} ({@code 101842}): unique master; during your unlock phase, lock
     * and discard two copies of the same card from your hand to gain 1 pool and draw back to hand
     * size.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder specialization(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Specialization")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard_pair")
                        .name("Specialization: Lock & Discard Pair for +1 Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledBy(game, provider, subject)
                                && subject instanceof PlayerView p
                                && !duplicateHandCardIds(p).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a card from your hand to discard two copies of with Specialization")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> duplicateHandCardIds(av.game().view().player(av.controllerId())))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveUnlockedControlledBy(game, card, ctrl)) {
                                return;
                            }
                            CardView first = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                            && ctrl.id().equals(c.controllerId()))
                                    .orElse(null);
                            if (first == null) {
                                return;
                            }
                            String targetCardId = first.optionalString(Attributes.CARD_ID).orElse("");
                            if (targetCardId.isBlank()) {
                                return;
                            }
                            CardView second = ctrl.hand().stream()
                                    .filter(c -> !c.id().equals(first.id())
                                            && targetCardId.equals(c.optionalString(Attributes.CARD_ID).orElse("")))
                                    .findFirst()
                                    .orElse(null);
                            if (second == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            ctrl.discardCard(first);
                            ctrl.discardCard(second);
                            MasterCardHelpers.gainPool(ctrl, 1);
                            GameEventHandler.enqueueDrawToHandSize(game, ctrl.id());
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Spirit Summoning Chamber} ({@code 101849}): Tremere antitribu unique location,
     * cost 2 pool; lock and burn 1 blood from a ready Tremere antitribu you control to search your
     * library for a minion card requiring Blood Sorcery {@code [tha]} (may fail to find), reveal it,
     * put it in your hand, discard down to hand size, and shuffle afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spiritSummoningChamber(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        Predicate<Card> thaMinionCard = c -> MasterCardHelpers.isMinionLibraryCard(c)
                && MasterCardHelpers.requiresDiscipline(c, Disciplines.BLOOD_SORCERY);
        return CardBuilder.create(id)
                .name("Spirit Summoning Chamber")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_TREMERE_ANTITRIBU)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.TREMERE_ANTITRIBU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":search")
                        .name("Spirit Summoning Chamber: Search Library for [tha] Minion Card")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledBy(game, provider, subject)
                                && !eligibleTremereAntitribuWithBlood(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Tremere antitribu you control to burn 1 blood")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleTremereAntitribuWithBlood(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a minion card requiring Blood Sorcery from your library (or none)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> MasterCardHelpers.libraryMatching(
                                        av.game(), av.controllerId(), thaMinionCard))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveUnlockedControlledBy(game, loc, ctrl)) {
                                return;
                            }
                            View vamp = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> MasterCardHelpers.findView(game, tid))
                                    .filter(v -> isEligibleTremereAntitribuWithBlood(game, ctrl.id(), v))
                                    .orElse(null);
                            if (vamp == null) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            StandardGameActions.payBlood(vamp, 1);
                            av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> MasterCardHelpers.findCardView(game, cid))
                                    .filter(found -> found.optionalEnum(Attributes.REGION, Region.class, null)
                                            == Region.LIBRARY
                                            && ctrl.id().equals(found.controllerId())
                                            && found.optionalCard().map(thaMinionCard::test).orElse(false))
                                    .ifPresent(found -> {
                                        found.moveTo(Region.HAND);
                                        String revealedName = found.optionalCard().map(Card::name).orElse("card");
                                        game.view().appendActionLogDetail(
                                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                "Revealed " + revealedName + " to all players");
                                        ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                    });
                            ctrl.shuffle(ctrl.library());
                            ctrl.reconcile();
                        })));
    }

    // =========================================================================
    // Private Helper Methods
    // =========================================================================

    private static boolean isActiveInPlayPermanent(Game game, View view) {
        return game != null
                && view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, view);
    }

    private static boolean isActiveUnlockedControlledBy(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && !player.isOusted()
                && player.id().equals(provider.controllerId());
    }

    private static boolean isEligibleUncontestedControlled(
            Game game, UUID ctrlId, View v, BiPredicate<Game, View> filter) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ctrlId != null
                && ctrlId.equals(v.controllerId())
                && filter.test(game, v);
    }

    private static boolean isReadyUncontestedControlledVampire(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ctrlId != null
                && ctrlId.equals(v.controllerId())
                && isReady().test(game, v)
                && isVampire().test(game, v);
    }

    private static int maxAffordableSecretHordeX(GameActionView av) {
        Game game = av.game();
        PlayerView player = game.view().player(av.controllerId());
        if (player == null) {
            return 0;
        }
        View sourceView = av.provider().orElse(null);
        Card card = sourceView != null ? sourceView.optionalCard().orElse(null) : null;
        int maxProbe = Math.max(0, player.pool()) + 12;
        int best = 0;
        for (int x = 1; x <= maxProbe; x++) {
            CostModifier.CostContext ctx = new CostModifier.CostContext(
                    game, card, sourceView, GameActionType.MASTER, null, player, null,
                    0, 0, 0, x, 0, 0, av.definition());
            if (CardCostCalculator.canPayEffectiveCost(ctx)) {
                best = x;
            } else if (x > player.pool()) {
                break;
            }
        }
        return best;
    }

    private static boolean isEligibleSecretPassageCancel(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || !(subject instanceof PlayerView player)
                || player.isOusted()) {
            return false;
        }
        View host = provider.attachedToId()
                .flatMap(hid -> MasterCardHelpers.findView(game, hid))
                .orElse(null);
        if (host == null
                || !host.isInPlay()
                || host.isAnyContested()
                || !isReady().test(game, host)
                || !player.id().equals(host.controllerId())) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || !action.isDirected()
                || action.blockingMinionId().isPresent()
                || !host.id().equals(action.optionalId(Attributes.TARGET_MINION).orElse(null))) {
            return false;
        }
        ActionState st = action.state();
        return st == ActionState.SELECT_BLOCKERS || st == ActionState.BLOCKS_DECLINED;
    }

    private static boolean isEligibleSenseVibrationsVote(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || provider.optionalBoolean(Attributes.LOCKED, false)
                || subject == null
                || !subject.isInPlay()
                || subject.isAnyContested()
                || !isReady().test(game, subject)
                || !isVampire().test(game, subject)
                || !hasSect(Sect.LAIBON).test(game, subject)
                || !hasDiscipline("aus").test(game, subject)
                || !provider.attachedToId().map(subject.id()::equals).orElse(false)) {
            return false;
        }
        ReferendumView ref = game.view().currentReferendum().orElse(null);
        if (ref == null || ref.optionalBoolean(Attributes.AUTO_PASSED, false)) {
            return false;
        }
        ReferendumState state = ref.state();
        return state == ReferendumState.PRE_POLLING || state == ReferendumState.POLLING;
    }

    private static List<UUID> eligibleSermonRecipients(
            Game game, UUID ctrlId, UUID srcId, List<UUID> visitedIds) {
        if (ctrlId == null || srcId == null) {
            return List.of();
        }
        Set<UUID> excluded = new HashSet<>(visitedIds);
        excluded.add(srcId);
        return game.views()
                .filter(v -> isReadyUncontestedControlledVampire(game, ctrlId, v)
                        && !excluded.contains(v.id()))
                .map(View::id)
                .toList();
    }

    private static void maybeOpenSermonContinuePrompt(
            Game game, String continueId, UUID ctrlId, View src, Set<UUID> visited) {
        if (src == null || src.optionalInteger(Attributes.BLOOD, 0) <= 0) {
            return;
        }
        List<UUID> visitedList = new ArrayList<>(visited);
        if (eligibleSermonRecipients(game, ctrlId, src.id(), visitedList).isEmpty()) {
            return;
        }
        String visitedCsv = visitedList.stream()
                .map(UUID::toString)
                .reduce((a, b) -> a + "," + b)
                .orElse("");
        StandardGameActions.openFollowUpPrompt(
                game,
                continueId,
                ctrlId,
                ctrlId,
                null,
                Map.of(
                        Attributes.TARGET_MINION, src.id().toString(),
                        ATTR_SERMON_VISITED, visitedCsv));
    }

    private static List<UUID> eligibleShakarTargets(Game game, View actor) {
        if (actor == null) {
            return List.of();
        }
        int actorCap = actor.integerValue(Attributes.CAPACITY, 0).value();
        UUID actorCtrlId = actor.controllerId();
        return game.views()
                .filter(v -> !v.id().equals(actor.id())
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && !isBlackHand().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() < actorCap
                        && !isMinionImmuneToOtherPlayerAction(actorCtrlId, v))
                .map(View::id)
                .toList();
    }

    private static void animateShockTroopsVampire(Game game, PlayerView ctrl, CardView card, int turnNumber) {
        card.set(Attributes.BECAME_VAMPIRE, true);
        card.set(Attributes.SHOCK_TROOPS_VAMPIRE, true);
        card.set(Attributes.SHOCK_TROOPS_MUST_HUNT_TURN, turnNumber);
        card.set(Attributes.CAPACITY, 1);
        card.set(Attributes.BLOOD, 0);
        card.set(Attributes.SECT, Sect.SABBAT);
        card.set(Card.CLAN, "");
        card.set(Attributes.LOCKED, false);
        card.set(Attributes.CONTROLLER, ctrl.id());
        // [LSJ 20071001-1]: Grant only printed DISCIPLINE_GRANTED at inferior (none for Agent of Power).
        String grantedRaw = card.optionalCard().map(c -> c.get(Card.DISCIPLINE_GRANTED)).orElse(null);
        if (grantedRaw != null && !grantedRaw.isBlank()) {
            String canonical = DisciplineHelper.toDiscipline(grantedRaw);
            if (canonical != null && !canonical.isBlank()) {
                card.set(canonical, DisciplineLevel.INFERIOR.name());
            }
        }
        // Non-unique: move directly to READY without calling checkContest.
        card.moveTo(Region.READY);
        card.reconcile();
        // Suppress original card triggers (e.g., Agent of Power discard burn / enter-play prompt).
        game.view().removeTriggersBySource(card.id());
    }

    private static List<UUID> eligibleSmearCampaignMinions(Game game, UUID ctrlId) {
        PlayerView ctrl = ctrlId != null ? game.view().player(ctrlId) : null;
        if (ctrl == null || ctrl.isOusted()) {
            return List.of();
        }
        return game.views()
                .filter(m -> isEligibleSmearCampaignMinion(game, ctrl, m))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleSmearCampaignMinion(Game game, PlayerView ctrl, View minion) {
        if (ctrl == null || minion == null || !minion.isInPlay() || minion.isAnyContested()
                || !isMinion().test(game, minion)
                || !minion.optionalBoolean(Attributes.LOCKED, false)
                || hasSect(Sect.ANARCH).test(game, minion)) {
            return false;
        }
        UUID mCtrl = minion.controllerId();
        if (mCtrl == null || mCtrl.equals(ctrl.id())) {
            return false;
        }
        PlayerView pred = ctrl.predator();
        PlayerView prey = ctrl.prey();
        boolean isPredOrPrey = (pred != null && !pred.isOusted() && mCtrl.equals(pred.id()))
                || (prey != null && !prey.isOusted() && mCtrl.equals(prey.id()));
        return isPredOrPrey && !smearCampaignBurnableAttachments(game, minion).isEmpty();
    }

    private static List<UUID> smearCampaignBurnableAttachments(Game game, View minion) {
        if (minion == null) {
            return List.of();
        }
        return minion.attachedViews().stream()
                .filter(att -> isSmearCampaignBurnableAttachment(att, minion.id()))
                .map(View::id)
                .toList();
    }

    private static boolean isSmearCampaignBurnableAttachment(View att, UUID hostId) {
        return att != null
                && att.isInPlay()
                && !att.isAnyContested()
                && att.attachedToId().map(hostId::equals).orElse(false)
                && att.optionalCard()
                .map(c -> !MasterCardHelpers.hasCardType(c, "Equipment")
                        && !MasterCardHelpers.hasCardType(c, "Retainer"))
                .orElse(false);
    }

    private static boolean isEligibleSocialLadderTrigger(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || !(subject instanceof PlayerView player)
                || player.isOusted()) {
            return false;
        }
        return provider.attachedToId()
                .flatMap(hid -> MasterCardHelpers.findView(game, hid))
                .filter(host -> host.isInPlay()
                        && !host.isAnyContested()
                        && player.id().equals(host.controllerId()))
                .isPresent();
    }

    private static List<UUID> eligibleOlderUncontrolledVampires(Game game, UUID ctrlId, View host) {
        if (ctrlId == null || host == null) {
            return List.of();
        }
        int hostCap = host.integerValue(Attributes.CAPACITY, 0).value();
        return game.views()
                .filter(v -> ctrlId.equals(v.controllerId())
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && isVampire().test(game, v)
                        && v.integerValue(Attributes.CAPACITY, 0).value() > hostCap)
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleSocietyUnlockChoice(
            Game game, View provider, View subject, String unlockChoiceId) {
        if (!isActiveInPlayPermanent(game, provider)
                || provider.isUsedThisTurn(unlockChoiceId)
                || !(subject instanceof PlayerView player)
                || player.isOusted()) {
            return false;
        }
        return provider.attachedToId()
                .flatMap(hid -> MasterCardHelpers.findView(game, hid))
                .filter(host -> host.isInPlay()
                        && !host.isAnyContested()
                        && player.id().equals(host.controllerId()))
                .isPresent();
    }

    private static List<UUID> eligibleSocietyMoveTargets(Game game, View actor) {
        if (actor == null) {
            return List.of();
        }
        UUID actorCtrlId = actor.controllerId();
        return game.views()
                .filter(v -> !v.id().equals(actor.id())
                        && v.isInPlay()
                        && !v.isAnyContested()
                        && isVampire().test(game, v)
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && !isMinionImmuneToOtherPlayerAction(actorCtrlId, v))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleSpawningPoolNosferatu(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ctrlId != null
                && ctrlId.equals(v.controllerId())
                && isReady().test(game, v)
                && vampireOfClan(Clan.NOSFERATU).test(game, v)
                && canPayBlood(1).test(game, v);
    }

    private static List<UUID> eligibleSpawningPoolNosferatu(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> isEligibleSpawningPoolNosferatu(game, ctrlId, v))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleSpawningPoolDamage(Game game, View provider, View subject) {
        if (!isActiveUnlockedControlledBy(game, provider, subject)
                || provider.optionalInteger(Attributes.BLOOD, 0) <= 0) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null
                || combat.round() != 2
                || !subject.id().equals(combat.defendingPlayerId())) {
            return false;
        }
        ActionView parent = combat.parentAction().orElse(null);
        if (parent == null || parent.definition().actionKind() != ActionKind.BLEED) {
            return false;
        }
        UUID bledTargetId = parent.targetPlayerId()
                .or(() -> Optional.ofNullable(parent.actingPlayer().prey()).map(PlayerView::id))
                .orElse(null);
        if (!subject.id().equals(bledTargetId)) {
            return false;
        }
        View actor = combat.actingMinion();
        return actor != null && actor.isInPlay();
    }

    private static List<UUID> eligibleSpecialReportVampires(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || playerId.equals(action.actingPlayerId())
                || action.hasDeclinedBlocks(playerId)) {
            return List.of();
        }
        ActionState state = action.state();
        if (state == ActionState.BLOCK_ATTEMPT) {
            // [ANK 20181122-2]: Can be used by a ready vampire already attempting to block.
            return action.blockingMinionId()
                    .flatMap(bid -> MasterCardHelpers.findView(game, bid))
                    .filter(blocker -> blocker.isInPlay()
                            && !blocker.isAnyContested()
                            && playerId.equals(blocker.controllerId())
                            && isReady().test(game, blocker)
                            && isVampire().test(game, blocker)
                            && !action.isBlockingForbidden(blocker))
                    .map(v -> List.of(v.id()))
                    .orElse(List.of());
        }
        if (state != ActionState.SELECT_BLOCKERS || action.blockingMinionId().isPresent()) {
            return List.of();
        }
        // [ANK 20180623]: Obeys normal prey/predator/target blocking restrictions.
        boolean normalTurn = Optional.of(playerId).equals(action.currentBlockingPlayerId());
        boolean crossTable = action.isCrossTableBlockWindowOpen();
        if (!normalTurn && !crossTable) {
            return List.of();
        }
        boolean isPropaganda = StandardGameActions.CARD_PROPAGANDA.equals(action.optionalCardId().orElse(null));
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && playerId.equals(v.controllerId())
                        && isReady().test(game, v)
                        && isVampire().test(game, v)
                        && !action.hasAttemptedBlock(v.id())
                        && !action.isBlockingForbidden(v)
                        && !(isPropaganda && isTitled().test(game, v))
                        && action.canMinionPayBlockAttemptCosts(v)
                        && (normalTurn || action.allowsPassiveCrossTableBlock(v)))
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleSpecialReportIntercept(Game game, View provider, View subject) {
        if (game == null
                || !(subject instanceof PlayerView player)
                || player.isOusted()
                || player.pool() < 1) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.BLOCK_ATTEMPT
                || action.optionalBoolean(Attributes.SPECIAL_REPORT_INTERCEPT_USED, false)) {
            return false;
        }
        if (provider != null) {
            UUID boundCardId = action.optionalId(ATTR_SPECIAL_REPORT_CARD_ID).orElse(null);
            if (boundCardId != null && !boundCardId.equals(provider.id())) {
                return false;
            }
            if (boundCardId == null && !player.id().equals(provider.ownerId())) {
                return false;
            }
        }
        UUID srMinionId = action.optionalId(Attributes.SPECIAL_REPORT_MINION).orElse(null);
        if (srMinionId == null || !action.blockingMinionId().map(srMinionId::equals).orElse(false)) {
            return false;
        }
        View blocker = MasterCardHelpers.findView(game, srMinionId).orElse(null);
        if (blocker == null
                || !blocker.isInPlay()
                || blocker.isAnyContested()
                || !player.id().equals(blocker.controllerId())) {
            return false;
        }
        return action.impulsePlayerId().map(player.id()::equals).orElse(true);
    }

    private static List<UUID> duplicateHandCardIds(PlayerView player) {
        if (player == null) {
            return List.of();
        }
        Map<String, Long> counts = new HashMap<>();
        for (CardView c : player.hand()) {
            String cid = c.optionalString(Attributes.CARD_ID).orElse("");
            if (!cid.isBlank()) {
                counts.merge(cid, 1L, Long::sum);
            }
        }
        return player.hand().stream()
                .filter(c -> counts.getOrDefault(c.optionalString(Attributes.CARD_ID).orElse(""), 0L) >= 2)
                .map(View::id)
                .toList();
    }

    private static boolean isEligibleTremereAntitribuWithBlood(Game game, UUID ctrlId, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && ctrlId != null
                && ctrlId.equals(v.controllerId())
                && isReady().test(game, v)
                && vampireOfClan(Clan.TREMERE_ANTITRIBU).test(game, v)
                && canPayBlood(1).test(game, v);
    }

    private static List<UUID> eligibleTremereAntitribuWithBlood(Game game, UUID ctrlId) {
        return game.views()
                .filter(v -> isEligibleTremereAntitribuWithBlood(game, ctrlId, v))
                .map(View::id)
                .toList();
    }
}
