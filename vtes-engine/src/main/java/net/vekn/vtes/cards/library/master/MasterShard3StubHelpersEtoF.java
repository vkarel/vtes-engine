package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.EnumAttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.triggers.TriggerType;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Factory and helper definitions for all 37 {@code E–F} Master cards in Master Shard 3
 * ({@link MasterCardsEtoH}), covering {@code 100606 Ebony Fox Hunt} through
 * {@code 100794 Frontal Assault}.
 */
public final class MasterShard3StubHelpersEtoF {

    private static final String ERR_CARD_ID_NULL = "Card id is null";
    private static final String SUBTYPE_OUT_OF_TURN = "Out-of-turn";
    private static final String SUBTYPE_NOD_FRAGMENT = "Nod fragment";

    private static final String CLAN_GANGREL = "Gangrel";
    private static final String CLAN_GANGREL_ANTITRIBU = "Gangrel antitribu";
    private static final String CLAN_HECATA = "Hecata";
    private static final String CLAN_LASOMBRA = "Lasombra";
    private static final String CLAN_MALKAVIAN = "Malkavian";
    private static final String CLAN_MINISTRY = "Ministry";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_TOREADOR_ANTITRIBU = "Toreador antitribu";
    private static final String CLAN_TZIMISCE = "Tzimisce";
    private static final String CLAN_VENTRUE = "Ventrue";
    private static final String CLAN_VENTRUE_ANTITRIBU = "Ventrue antitribu";
    private static final String PATH_CATHARI = "Cathari";

    private static final String TYPE_EQUIPMENT = "Equipment";
    private static final String TYPE_EVENT = "Event";
    private static final String TYPE_RETAINER = "Retainer";

    private MasterShard3StubHelpersEtoF() {
    }

    // =========================================================================
    // Card Builders (37 E–F Cards — Alphabetical Order)
    // =========================================================================

    /**
     * Builds {@code Ebony Fox Hunt} ({@code 100606}): out-of-turn master playable on your own turn,
     * cost 1 pool; cancels an active blood hunt called on a Black Hand vampire you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ebonyFoxHunt(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return MasterCardHelpers.masterCard(id, "Ebony Fox Hunt", null, 1, false, false, false, false)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject instanceof PlayerView player
                                        && isCancellableBloodHuntOnControlledBlackHand(game, player.id())))
                        .evaluate((game, av) -> {
                            UUID ctrlId = av.controllerId();
                            if (isCancellableBloodHuntOnControlledBlackHand(game, ctrlId)) {
                                game.view().currentReferendum()
                                        .ifPresent(ReferendumView::endUnsuccessfullyAndCleanup);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Ecoterrorists} ({@code 100609}): Gangrel unique location, cost 2 pool; lock
     * during your influence phase to add 1 blood to a Gangrel in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ecoterrorists(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Ecoterrorists")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_GANGREL)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(CLAN_GANGREL)))
                .providedGameAction(StandardGameActions.ecoterroristsAddBlood());
    }

    /**
     * Builds {@code Effective Management} ({@code 100616}): master; move the top card of your crypt
     * to your uncontrolled region ({@code [RTR 20000501]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder effectiveManagement(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Effective Management")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(hasCardsInCrypt())
                        .evaluate((game, av) -> {
                            PlayerView player = av.controller().as(PlayerView.class);
                            if (!player.crypt().isEmpty()) {
                                player.drawCryptCard();
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    /**
     * Builds {@code Elder Library} ({@code 100620}): unique location, cost 1 pool; {@code +1} hand
     * size while uncontested ({@code [ANK 20221028]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elderLibrary(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Elder Library")
                .type(MasterCardHelpers.MASTER_TYPE)
                .location()
                .poolCost(1)
                .unique()
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(StandardGameActions.locationPlay(1, null));
    }

    /**
     * Builds {@code Elysian Fields} ({@code 100629}): Lasombra unique location, cost 2 pool; lock
     * to give a Lasombra you control {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elysianFields(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Elysian Fields")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_LASOMBRA)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(CLAN_LASOMBRA)))
                .providedGameAction(StandardGameActions.locationStealthUse(
                        StandardGameActions.ELYSIAN_FIELDS_STEALTH,
                        "Elysian Fields",
                        hasClan(CLAN_LASOMBRA),
                        true));
    }

    /**
     * Builds {@code Elysium: Sforzesco Castle} ({@code 100630}): unique location, cost 1 pool; when
     * an unlocked vampire you control blocks a Camarilla vampire, you may lock this card instead of
     * locking the blocking vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elysiumSforzescoCastle(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Elysium: Sforzesco Castle")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":keep_unlocked")
                        .name("Elysium: Sforzesco Castle: Lock Instead of Locking Blocking Vampire")
                        .reaction(ActionEffectDefinition.reaction(id + ":keep_unlocked")
                                .onlyWhenBlocked()
                                .skipsBlockerLock((game, action, eff) ->
                                        eff.subjectId().equals(action.blockingMinionId())))
                        .inPlayProvidedAbility()
                        .assignable(isVampire())
                        .usable(allOf(
                                isReadyToReact(),
                                isBlockingMinion(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && !subject.isAnyContested()
                                && !subject.optionalBoolean(Attributes.LOCKED, false)
                                && provider.controllerId().equals(subject.controllerId())
                                && game.view().currentAction()
                                .filter(act -> act.state() == ActionState.ACTION_BLOCKED
                                        && act.blockingMinionId().map(subject.id()::equals).orElse(false)
                                        && act.impulsePlayerId().map(subject.controllerId()::equals).orElse(false)
                                        && act.actingMinion() != null
                                        && isVampire().test(game, act.actingMinion())
                                        && hasSect(Sect.CAMARILLA).test(game, act.actingMinion()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .filter(loc -> isActiveInPlayPermanent(game, loc)
                                        && !loc.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(loc -> {
                                    loc.set(Attributes.LOCKED, true);
                                    game.reconcile();
                                })));
    }

    /**
     * Builds {@code Elysium: The Arboretum} ({@code 100631}): unique location; lock before range is
     * determined when a Camarilla vampire you control is in combat with another Camarilla vampire
     * to end combat ({@code [RTR 20001020]}); any Camarilla vampire may call a referendum to burn
     * this card as a {@code +1} stealth political action ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elysiumTheArboretum(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String burnId = id + ":burn";
        return CardBuilder.create(id)
                .name("Elysium: The Arboretum")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(burnId + ":ref", 0))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":end_combat")
                        .name("Elysium: The Arboretum: Lock Before Range to End Combat")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveCombat(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledLocation(game, provider, subject)
                                && isArboretumCombatEligible(game, subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveInPlayPermanent(game, loc)
                                    || loc.optionalBoolean(Attributes.LOCKED, false)
                                    || !ctrlId.equals(loc.controllerId())
                                    || !isArboretumCombatEligible(game, ctrlId)) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            game.view().currentCombat().ifPresent(CombatView::endCombatViaEndOfRound);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(burnId)
                        .name("Elysium: The Arboretum: Call Referendum to Burn (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.POLITICAL)
                                .baseStealth(1)
                                .directed(false)
                                .requiredSect(Sect.CAMARILLA)
                                .referendumDefinitionId(burnId + ":ref"))
                        .assignable(vampireOfSect(Sect.CAMARILLA))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()));
    }

    /**
     * Builds {@code Elysium: The Palace of Versailles} ({@code 100632}): unique location, cost 2
     * pool; lock during the polling step of a political action to give each titled Camarilla
     * vampire you control {@code +1} vote.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elysiumThePalaceOfVersailles(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Elysium: The Palace of Versailles")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Elysium: The Palace of Versailles (+1 Vote per Titled Camarilla)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledLocation(game, provider, subject)
                                && hasPoliticalPollingImpulse(game, subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveInPlayPermanent(game, card)
                                    || card.optionalBoolean(Attributes.LOCKED, false)
                                    || !ctrlId.equals(card.controllerId())
                                    || !hasPoliticalPollingImpulse(game, ctrlId)) {
                                return;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            if (ref == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            String existing = ref.optionalString(Attributes.VERSAILLES_BONUS_PLAYERS).orElse("");
                            String ctrlStr = ctrlId.toString();
                            ref.set(Attributes.VERSAILLES_BONUS_PLAYERS,
                                    existing.isBlank() ? ctrlStr : existing + "," + ctrlStr);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Emergency Preparations} ({@code 100636}): out-of-turn master; either burn 1
     * pool to cancel a Gehenna card as it is played, or (when at least two Gehenna cards are in
     * play) play during your minion phase to unlock a vampire with capacity above 7.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder emergencyPreparations(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Emergency Preparations")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Emergency Preparations: Burn 1 Pool to Cancel Gehenna Card")
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                canPayPool(1),
                                (game, subject) -> isCurrentGameActionGehennaCard(game)))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl != null && !ctrl.isOusted() && ctrl.pool() >= 1) {
                                StandardGameActions.payPool(game, ctrl, 1);
                                if (isCurrentGameActionGehennaCard(game)) {
                                    av.cancelParent();
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            GameEventHandler.enqueueCheckGameState(game);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Emergency Preparations: Unlock Vampire (Cap > 7)")
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MINION),
                                isActivePlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> countGehennaCardsInPlay(game) >= 2
                                        && !eligibleEmergencyPrepVampires(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a locked vampire with capacity above 7 to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleEmergencyPrepVampires(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            if (countGehennaCardsInPlay(game) >= 2) {
                                av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findViewSafe(game, tid))
                                        .filter(v -> isLockedBigVampire(game, v))
                                        .ifPresent(v -> v.set(Attributes.LOCKED, false));
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Ennoia's Theater} ({@code 100646}): Gangrel or Gangrel antitribu
     * ({@code [ANK 20190203]}) unique location; lock for {@code +1} hand size this turn, or lock
     * during your influence phase for {@code +1} transfer ({@code [RTR 20180303]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ennoiasTheater(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Ennoia's Theater")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan("Gangrel / Gangrel antitribu")
                .gameAction(StandardGameActions.locationPlay(
                        0,
                        controlsMinionMatching(allOf(
                                isReady(),
                                isVampire(),
                                (g, v) -> !v.isAnyContested(),
                                hasAnyClan(CLAN_GANGREL, CLAN_GANGREL_ANTITRIBU)))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":hand_size")
                        .name("Ennoia's Theater: +1 Hand Size This Turn")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledLocation(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveUnlockedControlledLocation(game, loc, ctrl)) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            ctrl.set(Attributes.TEMP_HAND_SIZE_EOT,
                                    ctrl.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0) + 1);
                            game.queue().push(Events.drawToHandsize(ctrl.id()));
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":transfer")
                        .name("Ennoia's Theater: +1 Transfer")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledLocation(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveUnlockedControlledLocation(game, loc, ctrl)) {
                                return;
                            }
                            loc.set(Attributes.LOCKED, true);
                            ctrl.set(Attributes.TRANSFERS, ctrl.transfers() + 1);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Ephor} ({@code 100654}): Ventrue unique master, cost 1 pool; put on a Ventrue
     * with capacity 8 or more ({@code +1} intercept, {@code +1} vote); attached Ventrue can force
     * any vampire to yield a contested title as a {@code +1} stealth {@code (D)} action requiring
     * Ventrue ({@code [LSJ 20080604]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ephor(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = allOf(
                isVampire(),
                hasClan(CLAN_VENTRUE),
                hasMinCapacity(8),
                anyOf(isReady(), isInTorpor()),
                (g, v) -> !v.isAnyContested());
        return CardBuilder.create(id)
                .name("Ephor")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_VENTRUE)
                .poolCost(1)
                .attributeEffect(NumericAttributeEffect.delta(Attributes.INTERCEPT, 1, "Ephor (+1 intercept)"))
                .attributeEffect(NumericAttributeEffect.delta(Attributes.VOTES, 1, "Ephor (+1 vote)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable(allOf(
                                controlsReadyClan(CLAN_VENTRUE),
                                existsViewMatching(validHost)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Ventrue with capacity 8 or more for Ephor")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> validHost.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(host -> validHost.test(game, host))
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":yield_title")
                        .name("Ephor: Force Vampire to Yield Contested Title (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .requiredClan(CLAN_VENTRUE)
                                .resolveAction((game, action) -> action.targetMinionId()
                                        .flatMap(tid -> findViewSafe(game, tid))
                                        .filter(v -> isContestedTitleVampire(game, v))
                                        .ifPresent(v -> {
                                            stripVampireTitle(game, v);
                                            game.reconcile();
                                        })))
                        .assignable(vampireOfClan(CLAN_VENTRUE))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && !contestedTitleVampireIds(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with a contested title to force to yield")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> contestedTitleVampireIds(av.game()))
                                .build()));
    }

    /**
     * Builds {@code The Erciyes Fragments} ({@code 100656}): unique master; lock to move a library
     * card from your prey's ash heap onto this card face down (max 1 card; visible selection per
     * {@code [ANK 20200523]}); controller may play the stored card as if from hand (removed from
     * game when burned); any vampire with capacity above 4 may steal it and its stored card as a
     * {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theErciyesFragments(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("The Erciyes Fragments")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("The Erciyes Fragments: Burn Stored Card on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(fragments -> {
                            for (View att : List.copyOf(fragments.attachedViews())) {
                                if (att.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                        && att.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)) {
                                    fragments.detachView(att);
                                    att.set(Attributes.ERCIYES_STORED_CARD, (String) null);
                                    // [LSJ 20021128]: burned on leave play (REMOVE_FROM_GAME_WHEN_BURNED removes it)
                                    att.moveTo(Region.ASH_HEAP);
                                }
                            }
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":store")
                        .name("The Erciyes Fragments: Lock to Store Library Card from Prey's Ash Heap")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> hasOpportunityForPlayerUse(game, subject)))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledLocation(game, provider, subject)
                                && !hasErciyesStoredCard(provider)
                                && !preyAshHeapLibraryCards(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a library card from your prey's ash heap to store on The Erciyes Fragments")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> preyAshHeapLibraryCards(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(fragments -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveUnlockedControlledLocation(game, fragments, ctrl)
                                    || hasErciyesStoredCard(fragments)) {
                                return;
                            }
                            PlayerView prey = ctrl.prey();
                            if (prey == null || prey.isOusted()) {
                                return;
                            }
                            CardView stored = av.optionalId(Attributes.TARGET_CARD)
                                    .flatMap(cid -> findCardViewSafe(game, cid))
                                    .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                            && prey.id().equals(c.ownerId())
                                            && c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                                    .orElse(null);
                            if (stored == null) {
                                return;
                            }
                            clearStaleErciyesAttachments(fragments);
                            fragments.set(Attributes.LOCKED, true);
                            stored.moveTo(Region.REMOVED);
                            stored.set(Attributes.CONTROLLER, ctrl.id());
                            stored.set(Attributes.ERCIYES_STORED_CARD, true);
                            stored.set(Attributes.REMOVE_FROM_GAME_WHEN_BURNED, true);
                            fragments.attachView(stored);
                            String cardName = stored.optionalCard().map(Card::name).orElse("library card");
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "Moved " + cardName + " from prey's ash heap onto The Erciyes Fragments");
                            prey.reconcile();
                            ctrl.reconcile();
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Steal The Erciyes Fragments")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> MasterCardHelpers.findActionSource(game, action)
                                        .filter(src -> isActiveInPlayPermanent(game, src))
                                        .ifPresent(fragments -> {
                                            PlayerView newCtrl = action.actingPlayer();
                                            if (newCtrl == null || newCtrl.isOusted()
                                                    || newCtrl.id().equals(fragments.controllerId())) {
                                                return;
                                            }
                                            StandardGameActions.transferPermanentControl(game, fragments, newCtrl);
                                            for (View att : List.copyOf(fragments.attachedViews())) {
                                                if (att.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)) {
                                                    att.set(Attributes.CONTROLLER, newCtrl.id());
                                                }
                                            }
                                            fragments.syncProvidedGameActions();
                                            game.reconcile();
                                        })))
                        .assignable(allOf(isVampire(), hasMinCapacity(5)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && !Objects.equals(provider.controllerId(), subject.controllerId())));
    }

    /**
     * Builds {@code Esgrima} ({@code 100662}): unique trifle; lock during the referendum of a
     * political action to give 3 additional votes to a vampire with capacity above 6; during your
     * discard phase, your predator takes control of Esgrima.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder esgrima(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Esgrima")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .trifle()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":votes")
                        .name("Esgrima: +3 Votes to Vampire (Cap > 6)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledLocation(game, provider, subject)
                                && hasPoliticalReferendumImpulse(game, subject.id())
                                && !eligibleEsgrimaVampires(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready vampire with capacity above 6 to receive +3 votes")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleEsgrimaVampires(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActiveInPlayPermanent(game, card)
                                    || card.optionalBoolean(Attributes.LOCKED, false)
                                    || !ctrlId.equals(card.controllerId())
                                    || !hasPoliticalReferendumImpulse(game, ctrlId)) {
                                return;
                            }
                            ReferendumView ref = game.view().currentReferendum().orElse(null);
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> isReadyUncontestedVampireWithMinCap(game, v, 7))
                                    .orElse(null);
                            if (ref == null || target == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            ref.addMinionBonusVotes(target.id(), 3);
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":discard_pass")
                        .name("Esgrima: Pass Control to Predator in Discard Phase")
                        .onPhaseBegin(Phase.DISCARD)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    PlayerView ctrl = game.view().player(src.controllerId());
                                    if (ctrl == null || ctrl.isOusted()) {
                                        return;
                                    }
                                    PlayerView pred = ctrl.predator();
                                    if (pred != null && !pred.isOusted() && !pred.id().equals(ctrl.id())) {
                                        StandardGameActions.transferPermanentControl(game, src, pred);
                                    }
                                })));
    }

    /**
     * Builds {@code The Eternals of Sirius} ({@code 100667}): master, cost 4 pool; gain 5 pool if
     * you control a ready Ministry ({@code [LSJ 20020620]}), or add 5 blood to a Ministry with
     * capacity 9 or more in your uncontrolled region ({@code [ANK 20210714-2]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theEternalsOfSirius(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> uncontrolledBigMinistry = (game, v) -> isVampire().test(game, v)
                && hasClan(CLAN_MINISTRY).test(game, v)
                && inRegion(Region.UNCONTROLLED).test(game, v)
                && MasterCardHelpers.capacityOf(v) >= 9;
        return CardBuilder.create(id)
                .name("The Eternals of Sirius")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("The Eternals of Sirius: Gain 5 Pool")
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(4))
                        .usable(controlsReadyClan(CLAN_MINISTRY))
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl != null && !ctrl.isOusted()
                                    && controlsReadyClan(CLAN_MINISTRY).test(game, ctrl)) {
                                MasterCardHelpers.gainPool(ctrl, 5);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            GameEventHandler.enqueueCheckGameState(game);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("The Eternals of Sirius: Add 5 Blood to Uncontrolled Ministry (Cap 9+)")
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(4))
                        .usable((game, s) -> s instanceof PlayerView p && game.views()
                                .anyMatch(v -> p.id().equals(v.controllerId())
                                        && uncontrolledBigMinistry.test(game, v)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Ministry vampire with capacity 9 or more in your uncontrolled region")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> av.controllerId().equals(v.controllerId())
                                                && uncontrolledBigMinistry.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> av.controllerId().equals(v.controllerId())
                                            && uncontrolledBigMinistry.test(game, v))
                                    .ifPresent(v -> StandardGameActions.gainBlood(v, 5));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            GameEventHandler.enqueueCheckGameState(game);
                        }));
    }

    /**
     * Builds {@code Extremis Boon} ({@code 100676}): out-of-turn Boon master; only usable when you
     * are being ousted; other Methuselahs bid pool to keep you in play (minimum starting bid
     * {@code max(1, 1 - pool)} per {@code [ANK 20190827]}, winner's pool transferred to target per
     * {@code [LSJ 20031121-1]}); if a bid wins, put in play providing {@code 100676:steal_pool}
     * (high bidder's MPA to steal up to 2 pool) and {@code 100676:burn} (target gives high bidder
     * 6 pool during target's master phase to burn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder extremisBoon(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String bidId = id + ":bid";
        return CardBuilder.create(id)
                .name("Extremis Boon")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .boon()
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> subject instanceof PlayerView player
                                        && isExtremisBoonPlayableBy(game, player)))
                        .evaluate((game, av) -> resolveExtremisBoonPlay(game, av, bidId)))
                .providedGameAction(GameActionDefinitionBuilder.create(bidId)
                        .name("Extremis Boon: Bid Pool to Keep Methuselah in Play")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose pool to bid to save the ousted Methuselah (0 to pass)")
                                .min(0)
                                .max(MasterShard3StubHelpersEtoF::maxExtremisBidFor)
                                .unit("pool")
                                .build())
                        .evaluate((game, av) -> resolveExtremisBoonBid(game, av, bidId)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal_pool")
                        .name("Extremis Boon: Steal Up to 2 Pool")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isExtremisStealUsable(game, provider, subject))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much pool to steal via Extremis Boon")
                                .min(1)
                                .max(av -> av.provider()
                                        .map(p -> av.game().view().player(p.controllerId()))
                                        .map(t -> Math.min(2, Math.max(1, t.pool())))
                                        .orElse(1))
                                .unit("pool")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(boon -> {
                            PlayerView bidder = game.view().player(av.controllerId());
                            if (!isExtremisStealUsable(game, boon, bidder)) {
                                return;
                            }
                            PlayerView target = game.view().player(boon.controllerId());
                            int steal = Math.min(Math.min(2, target.pool()),
                                    Math.max(1, av.optionalInteger(Attributes.AMOUNT, 2)));
                            bidder.set(Attributes.MASTER_ACTIONS, Math.max(0, bidder.masterActions() - 1));
                            StandardGameActions.payPool(game, target, steal);
                            MasterCardHelpers.gainPool(bidder, steal);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Extremis Boon: Give 6 Pool to Burn")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isExtremisBurnUsable(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(boon -> {
                            PlayerView target = game.view().player(av.controllerId());
                            if (!isExtremisBurnUsable(game, boon, target)) {
                                return;
                            }
                            PlayerView highBidder = extremisHighBidder(game, boon);
                            if (highBidder == null || highBidder.isOusted()) {
                                return;
                            }
                            StandardGameActions.payPool(game, target, 6);
                            MasterCardHelpers.gainPool(highBidder, 6);
                            StandardGameActions.burnPermanentToAshHeap(game, boon);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Failsafe} ({@code 100691}): unique trifle; if you have fewer than 3 pool, use a
     * master phase action to burn this card and gain 4 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder failsafe(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Failsafe")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .trifle()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(StandardGameActions.failsafeBurnForPool());
    }

    /**
     * Builds {@code Fame} ({@code 100698}): unique master; attach to a ready vampire; when that
     * vampire goes to torpor, their controller burns 3 pool; during each Methuselah's unlock phase,
     * if that vampire is in torpor, that Methuselah burns 1 pool ({@code [LSJ 20110121]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fame(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Fame")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(existsViewMatching(allOf(
                                isVampire(),
                                isReady(),
                                (g, v) -> !v.isAnyContested())))
                        .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(v -> isVampire().test(game, v)
                                        && isReady().test(game, v)
                                        && !v.isAnyContested())
                                .ifPresentOrElse(
                                        host -> StandardGameActions.putPlayedMasterInPlay(game, av, host),
                                        () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .trigger(TriggerDefinitionBuilder.create(id + ":torpor_burn")
                        .name("Fame (Enter Torpor)")
                        .type(TriggerType.MINION_ENTER_TORPOR)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .flatMap(src -> trigger.subject(game))
                                .flatMap(host -> host.optionalId(Attributes.CONTROLLER))
                                .map(ctrlId -> game.view().player(ctrlId))
                                .filter(ctrl -> ctrl != null && !ctrl.isOusted())
                                .ifPresent(ctrl -> {
                                    StandardGameActions.payPool(game, ctrl, 3);
                                    GameEventHandler.enqueueCheckGameState(game);
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Fame: Burn 1 Pool (In Torpor)")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isFameUnlockBurnUsable(game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(fame -> {
                            PlayerView affected = av.subject()
                                    .filter(PlayerView.class::isInstance)
                                    .map(PlayerView.class::cast)
                                    .orElseGet(() -> av.controller().as(PlayerView.class));
                            if (!isFameUnlockBurnUsable(game, fame, affected)) {
                                return;
                            }
                            fame.markUsedThisTurn();
                            StandardGameActions.payPool(game, affected, 1);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Family Gathering} ({@code 102289}): Hecata trifle; reveal top card of your
     * crypt, moving Hecata to uncontrolled with 1 blood or non-Hecata to the bottom of your crypt
     * ({@code [RTR 20000501]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder familyGathering(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Family Gathering")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .clan(CLAN_HECATA)
                .gameAction(StandardGameActions.familyGatheringPlay());
    }

    /**
     * Builds {@code Fear of Mekhet} ({@code 100710}): master, cost 2 pool; put on a ready Justicar
     * or Inner Circle member and lock them; during their unlock phase they burn 5 blood (or burn
     * the vampire), otherwise their controller moves this card to another Justicar or Inner Circle
     * member (including torpor per {@code [ANK 20210109]}) or burns this card if none exist.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fearOfMekhet(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String moveId = id + ":move";
        BiPredicate<Game, View> playTarget = allOf(
                isVampire(),
                isReady(),
                (g, v) -> !v.isAnyContested(),
                vampireWithTitle(Title.JUSTICAR, Title.INNER_CIRCLE));
        return CardBuilder.create(id)
                .name("Fear of Mekhet")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(2))
                        .usable(existsViewMatching(playTarget))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready Justicar or Inner Circle member for Fear of Mekhet")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> playTarget.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findViewSafe(game, tid))
                                .filter(host -> playTarget.test(game, host))
                                .ifPresentOrElse(host -> {
                                    StandardGameActions.putPlayedMasterInPlay(game, av, host);
                                    host.set(Attributes.LOCKED, true);
                                    game.reconcile();
                                }, () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Fear of Mekhet: Burn 5 Blood or Burn Vampire")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isFearOfMekhetUnlockUsable(game, provider, subject))
                        .evaluate((game, av) -> resolveFearOfMekhetUnlock(game, av, moveId)))
                .providedGameAction(GameActionDefinitionBuilder.create(moveId)
                        .name("Fear of Mekhet: Move to Another Justicar or Inner Circle Member")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another Justicar or Inner Circle member to receive Fear of Mekhet")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> otherJusticarOrInnerCircleIds(
                                        av.game(), av.optionalId(Attributes.SOURCE_CARD).orElse(null)))
                                .build())
                        .evaluate(MasterShard3StubHelpersEtoF::resolveFearOfMekhetMove));
    }

    /**
     * Builds {@code Feral Spirit} ({@code 100721}): master; put on a Gangrel or Gangrel antitribu
     * you control; becomes Ahrimane and Sabbat, gains one level of Spiritus {@code [spi]}, and
     * becomes sterile.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder feralSpirit(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        BiPredicate<Game, View> validHost = allOf(
                isVampire(),
                anyOf(hasClan(CLAN_GANGREL), hasClan(CLAN_GANGREL_ANTITRIBU)),
                anyOf(isReady(), isInTorpor()));
        return CardBuilder.create(id)
                .name("Feral Spirit")
                .type(MasterCardHelpers.MASTER_TYPE)
                .attributeEffect(stringOverrideEffect(Attributes.CLAN, "Ahrimane", "Clan Ahrimane from Feral Spirit"))
                .attributeEffect(EnumAttributeEffect.set(Attributes.SECT, Sect.SABBAT, "Sabbat from Feral Spirit"))
                .disciplineEffect("spi")
                .attributeEffect(MasterCardHelpers.booleanTrueEffect(Card.STERILE, "Sterile from Feral Spirit"))
                .gameAction(MasterCardHelpers.attachMasterToMinion(validHost, true));
    }

    /**
     * Builds {@code Ferraille} ({@code 100722}): Ministry unique master; once each player's turn
     * ({@code [ANK 20180719-4]}), burn 1 pool during the polling step of any referendum to get
     * {@code +3} votes (unless ousted by the cost per {@code [LSJ 20081105]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ferraille(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String votesId = id + ":votes";
        return CardBuilder.create(id)
                .name("Ferraille")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .clan(CLAN_MINISTRY)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(CLAN_MINISTRY)))
                .providedGameAction(GameActionDefinitionBuilder.create(votesId)
                        .name("Ferraille: Burn 1 Pool for +3 Votes")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                canPayPool(1)))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject instanceof PlayerView player
                                && !player.isOusted()
                                && player.id().equals(provider.controllerId())
                                && !provider.isUsedThisTurn(votesId)
                                && hasAnyReferendumPollingImpulse(game, player.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(ferraille -> {
                            PlayerView player = game.view().player(av.controllerId());
                            if (!isActiveInPlayPermanent(game, ferraille)
                                    || player == null
                                    || player.isOusted()
                                    || !player.id().equals(ferraille.controllerId())
                                    || ferraille.isUsedThisTurn(votesId)
                                    || player.pool() < 1
                                    || !hasAnyReferendumPollingImpulse(game, player.id())) {
                                return;
                            }
                            ferraille.markUsedThisTurn(votesId);
                            StandardGameActions.payPool(game, player, 1);
                            if (player.pool() > 0 && !player.isOusted()) {
                                game.view().currentReferendum()
                                        .ifPresent(ref -> ref.addPlayerBonusVotes(player.id(), 3));
                            }
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Festivo dello Estinto} ({@code 100723}): master, cost 1 pool, once per game
     * (cancel-safe per {@code [ANK 20190104]}); Sabbat vampires get {@code -1} stealth during hunt
     * actions and fill to full capacity from the blood bank on successful hunts
     * ({@code [RTR 20030519]}, {@code [LSJ 20050720-2]}); burns during controller's unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder festivoDelloEstinto(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Festivo dello Estinto")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action != null
                                && action.actionKind() == ActionKind.HUNT
                                && actingMinion != null
                                && isVampire().test(game, actingMinion)
                                && hasSect(Sect.SABBAT).test(game, actingMinion)) {
                            return -1;
                        }
                        return 0;
                    }
                })
                .trigger(TriggerDefinitionBuilder.create(id + ":hunt_fill")
                        .name("Festivo dello Estinto: Fill Sabbat Hunter to Full Capacity")
                        .onHuntBloodGained()
                        .effect((game, trigger, context) -> {
                            if (context.huntBloodGained() <= 0) {
                                return;
                            }
                            View src = trigger.source(game).orElse(null);
                            if (!isActiveInPlayPermanent(game, src)) {
                                return;
                            }
                            findViewSafe(game, context.subjectId())
                                    .filter(actor -> actor.isInPlay()
                                            && !actor.isAnyContested()
                                            && isVampire().test(game, actor)
                                            && hasSect(Sect.SABBAT).test(game, actor))
                                    .ifPresent(actor -> {
                                        int cap = MasterCardHelpers.capacityOf(actor);
                                        int cur = actor.optionalInteger(Attributes.BLOOD, 0);
                                        if (cap > cur) {
                                            StandardGameActions.gainBloodCapped(actor, cap - cur);
                                        }
                                    });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Festivo dello Estinto: Burn During Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable((game, subject) -> !isPlayedOncePerGame(game, id))
                        .evaluate((game, av) -> {
                            markPlayedOncePerGame(game, id);
                            Optional.ofNullable(av.controller())
                                    .ifPresent(p -> StandardGameActions.putPlayedMasterInPlay(game, av, p));
                        }));
    }

    /**
     * Builds {@code Fetish Club Hunting Ground} ({@code 100724}): Toreador antitribu unique
     * location hunting ground, cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fetishClubHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Fetish Club Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_TOREADOR_ANTITRIBU)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_TOREADOR_ANTITRIBU, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    /**
     * Builds {@code Filchware's Pawn Shop} ({@code 100728}): unique location trifle; any minion may
     * equip with any non-location equipment card in any Methuselah's ash heap as an undirected
     * {@code +1} stealth equip action (requirements apply; cannot replay once-per-game cards per
     * {@code [LSJ 20040518]}; costs {@code +1} pool from own ash heap or {@code -1} pool/blood from
     * another Methuselah's ash heap, minimum 0).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder filchwaresPawnShop(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Filchware's Pawn Shop")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .trifle()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":equip")
                        .name("Filchware's Pawn Shop: Equip from Ash Heap (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.EQUIP)
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(MasterShard3StubHelpersEtoF::resolveFilchwareEquip))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && !eligibleFilchwareEquipCards(game, subject).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-location equipment card from any ash heap to equip")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .map(actor -> eligibleFilchwareEquipCards(av.game(), actor))
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Flames of Insurrection} ({@code 100740}): unique master requiring a ready
     * Anarch; when a minion opposing an Anarch in combat leaves the ready region, that Anarch's
     * controller may add 1 counter from the bank to an uncontrolled vampire ({@code [ANK 20180627-2]});
     * any vampire may call a referendum to burn this card as a {@code +1} stealth political action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder flamesOfInsurrection(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String burnId = id + ":burn";
        String addBloodId = id + ":add_blood";
        return CardBuilder.create(id)
                .name("Flames of Insurrection")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .sect(Sect.ANARCH)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyVampireOfSect(Sect.ANARCH)))
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(burnId + ":ref", 0))
                .trigger(TriggerDefinitionBuilder.create(id + ":opposing_leave_ready")
                        .name("Flames of Insurrection: Add Blood on Opposing Minion Leaving Ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            View src = trigger.source(game).orElse(null);
                            if (!isActiveInPlayPermanent(game, src)) {
                                return;
                            }
                            CombatView combat = game.view().currentCombat().orElse(null);
                            UUID leavingId = context.subjectId();
                            if (combat == null || leavingId == null) {
                                return;
                            }
                            UUID opponentId;
                            if (leavingId.equals(combat.actingMinionId())) {
                                opponentId = combat.defendingMinionId();
                            } else if (leavingId.equals(combat.defendingMinionId())) {
                                opponentId = combat.actingMinionId();
                            } else {
                                return;
                            }
                            View opponent = findViewSafe(game, opponentId).orElse(null);
                            if (opponent == null
                                    || !isVampire().test(game, opponent)
                                    || !hasSect(Sect.ANARCH).test(game, opponent)) {
                                return;
                            }
                            PlayerView anarchCtrl = game.view().player(opponent.controllerId());
                            if (anarchCtrl == null || anarchCtrl.isOusted()
                                    || uncontrolledVampiresOf(game, anarchCtrl.id()).isEmpty()) {
                                return;
                            }
                            StandardGameActions.openFollowUpPrompt(
                                    game,
                                    addBloodId,
                                    anarchCtrl.id(),
                                    anarchCtrl.id(),
                                    null,
                                    Map.of(Attributes.TARGET_CARD, src.id().toString()));
                        }))
                .providedGameAction(GameActionDefinitionBuilder.create(addBloodId)
                        .name("Flames of Insurrection: Add 1 Blood to Uncontrolled Vampire")
                        .use()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable((game, subject) -> false)
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire in your uncontrolled region to gain 1 blood (or none to decline)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .selections(0, 1)
                                .candidates(av -> uncontrolledVampiresOf(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findViewSafe(game, cid))
                                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                                        && av.controllerId().equals(v.controllerId())
                                        && isVampire().test(game, v))
                                .ifPresent(v -> {
                                    StandardGameActions.gainBlood(v, 1);
                                    game.reconcile();
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(burnId)
                        .name("Flames of Insurrection: Call Referendum to Burn (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .actionKind(ActionKind.POLITICAL)
                                .baseStealth(1)
                                .directed(false)
                                .referendumDefinitionId(burnId + ":ref"))
                        .assignable(isVampire())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()));
    }

    /**
     * Builds {@code Fleshforge Chamber} ({@code 102354}): Tzimisce unique location; during your
     * master phase, store a Ghoul (ally or retainer) from hand face up on this location so Tzimisce
     * you control can play it as if from hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fleshforgeChamber(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Fleshforge Chamber")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_TZIMISCE)
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(CLAN_TZIMISCE)))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Fleshforge Chamber: Burn Stored Ghouls on Leave Play")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game).ifPresent(chamber -> {
                            for (View att : List.copyOf(chamber.attachedViews())) {
                                if (att.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                                        && att.optionalBoolean(Attributes.FLESHFORGE_STORED_CARD, false)) {
                                    chamber.detachView(att);
                                    att.set(Attributes.FLESHFORGE_STORED_CARD, (String) null);
                                    att.moveTo(Region.ASH_HEAP);
                                }
                            }
                            game.reconcile();
                        })))
                .providedGameAction(StandardGameActions.fleshforgeStore());
    }

    /**
     * Builds {@code Forest of Shadows} ({@code 100766}): Malkavian unique location, cost 1 pool;
     * lock to burn {@code X} blood from an acting Malkavian you control for {@code +X} stealth
     * until end of turn (up to blocking minion's intercept {@code + 1}; repeatable if unlocked per
     * {@code [TOM 19960109]}); any minion can burn this location as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder forestOfShadows(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Forest of Shadows")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_MALKAVIAN)
                .poolCost(1)
                .actionModifier(new ActionModifier() {
                    @Override
                    public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                        if (action == null || actingMinion == null) {
                            return 0;
                        }
                        return actingMinion.optionalInteger(Attributes.FOREST_OF_SHADOWS_TURN_STEALTH, 0);
                    }
                })
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(CLAN_MALKAVIAN)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Forest of Shadows: Burn X Blood for +X Stealth This Turn")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                inActionState(ActionState.BLOCK_ATTEMPT),
                                hasBlockingMinion(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledLocation(game, provider, subject)
                                && maxForestOfShadowsBlood(game, subject.id()) >= 1)
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .description("Choose how much blood your Malkavian burns for stealth until end of turn")
                                .min(1)
                                .max(av -> Math.max(1, maxForestOfShadowsBlood(av.game(), av.controllerId())))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(loc -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            int maxBlood = maxForestOfShadowsBlood(game, av.controllerId());
                            if (!isActiveUnlockedControlledLocation(game, loc, ctrl) || maxBlood < 1) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            View actor = action.actingMinion();
                            int burn = Math.min(maxBlood, Math.max(1, av.optionalInteger(Attributes.AMOUNT, 1)));
                            loc.set(Attributes.LOCKED, true);
                            StandardGameActions.payBlood(actor, burn);
                            actor.set(Attributes.FOREST_OF_SHADOWS_TURN_STEALTH,
                                    actor.optionalInteger(Attributes.FOREST_OF_SHADOWS_TURN_STEALTH, 0) + burn);
                            action.reconcile();
                            game.reconcile();
                        })))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Forest of Shadows", isMinion(), 0));
    }

    /**
     * Builds {@code Fortitude} ({@code 100774}): discipline master; grants 1 level of Fortitude
     * {@code [for]} and {@code +1} capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fortitude(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Fortitude")
                .type(MasterCardHelpers.MASTER_TYPE)
                .disciplineMasterEffects("for")
                .gameAction(StandardGameActions.disciplineMaster("for"));
    }

    /**
     * Builds {@code Fortschritt Library} ({@code 100775}): master, once per game (cancel-safe per
     * {@code [ANK 20190104]}); search your library for a Gehenna event card (fail-to-find allowed),
     * reveal it, add it to hand, shuffle library, and discard down to hand size afterward.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fortschrittLibrary(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Fortschritt Library")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable((game, s) -> !isPlayedOncePerGame(game, id))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a Gehenna event card from your library (or none to fail to find)")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.LIBRARY)
                                .selections(0, 1)
                                .candidates(av -> gehennaEventsInLibrary(av.game().view().player(av.controllerId()))
                                        .stream().map(View::id).toList())
                                .build())
                        .evaluate((game, av) -> {
                            markPlayedOncePerGame(game, id);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl != null && !ctrl.isOusted()) {
                                av.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findCardViewSafe(game, cid))
                                        .filter(cv -> cv.optionalEnum(Attributes.REGION, Region.class, null) == Region.LIBRARY
                                                && ctrl.id().equals(cv.ownerId())
                                                && cv.optionalCard().map(MasterShard3StubHelpersEtoF::isGehennaEventCard)
                                                .orElse(false))
                                        .ifPresent(cv -> {
                                            cv.set(Attributes.INDEX, ctrl.hand().size());
                                            cv.moveTo(Region.HAND);
                                            String name = cv.optionalCard().map(Card::name).orElse("Gehenna event");
                                            game.view().appendActionLogDetail(
                                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                    "Revealed " + name + " to all players and added it to hand");
                                            ctrl.reconcile();
                                        });
                                ctrl.shuffle(ctrl.library());
                                StandardGameActions.discardPlayedMasterCard(game, av);
                                ctrl.reconcile();
                                if (ctrl.hand().size() > ctrl.effectiveHandSize()) {
                                    ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                                }
                            } else {
                                StandardGameActions.discardPlayedMasterCard(game, av);
                            }
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Fortune Teller Shop} ({@code 100777}): Ravnos unique location, cost 2 pool;
     * lock to give any Ravnos (your own via {@code :use}, or any Methuselah's acting Ravnos via
     * {@code :assist}) {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fortuneTellerShop(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Fortune Teller Shop")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_RAVNOS)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(CLAN_RAVNOS)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use")
                        .name("Fortune Teller Shop: +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Fortune Teller Shop"))
                        .inPlayProvidedAbility()
                        .assignable(vampireOfClan(CLAN_RAVNOS))
                        .usable(allOf(isActingMinion(), canGainStealth()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.controllerId().equals(subject.controllerId()))
                        .evaluate((game, av) -> av.provider()
                                .filter(loc -> isActiveInPlayPermanent(game, loc)
                                        && !loc.optionalBoolean(Attributes.LOCKED, false))
                                .ifPresent(loc -> loc.set(Attributes.LOCKED, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":assist")
                        .name("Fortune Teller Shop: Lock for +1 Stealth (Any Ravnos)")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActiveUnlockedControlledLocation(game, provider, subject)
                                && isFortuneTellerAssistEligible(game, subject.id()))
                        .evaluate((game, av) -> av.provider().ifPresent(shop -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (!isActiveUnlockedControlledLocation(game, shop, ctrl)
                                    || !isFortuneTellerAssistEligible(game, ctrl.id())) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            shop.set(Attributes.LOCKED, true);
                            action.set(Attributes.STEALTH, action.optionalInteger(Attributes.STEALTH, 0) + 1);
                            action.reconcile();
                            game.reconcile();
                        })));
    }

    /**
     * Builds {@code Forward Momentum} ({@code 102323}): Path of Cathari unique master using
     * counters; gains/loses counters on Cathari bleeds and burns 2 counters to unlock an acting
     * Cathari vampire after an action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder forwardMomentum(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Forward Momentum")
                .type(MasterCardHelpers.MASTER_TYPE)
                .path(PATH_CATHARI)
                .unique()
                .usesCounters()
                .gameAction(StandardGameActions.locationPlay(
                        0,
                        controlsMinionMatching(allOf(
                                isReady(),
                                isVampire(),
                                (g, v) -> !v.isAnyContested(),
                                hasPath(PATH_CATHARI)))))
                .providedGameAction(StandardGameActions.forwardMomentumUnlock());
    }

    /**
     * Builds {@code Foundation Exhibit} ({@code 100779}): Toreador antitribu unique location; each
     * non-titled Toreador antitribu you control gets {@code +1} vote; any vampire can burn this
     * card as a {@code (D)} action costing 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder foundationExhibit(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Foundation Exhibit")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_TOREADOR_ANTITRIBU)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public boolean isGlobal() {
                        return true;
                    }

                    @Override
                    public String attribute() {
                        return Attributes.VOTES;
                    }

                    @Override
                    public boolean test(View provider, View host) {
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        return isActiveInPlayPermanent(game, provider)
                                && !host.isAnyContested()
                                && Objects.equals(provider.controllerId(), host.controllerId())
                                && isReady().test(game, host)
                                && vampireOfClan(CLAN_TOREADOR_ANTITRIBU).test(game, host)
                                && !isTitled().test(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 vote from Foundation Exhibit");
                    }
                })
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(CLAN_TOREADOR_ANTITRIBU)))
                .providedGameAction(MasterCardHelpers.burnPermanentDirectedAction(
                        id + ":burn", "Burn Foundation Exhibit", isVampire(), 1, null));
    }

    /**
     * Builds {@code Fragment of the Book of Nod} ({@code 100785}): unique Nod fragment; lock to
     * draw 2 cards (even from an empty library per {@code [LSJ 20060620]}, discard down afterward);
     * any vampire may steal this card as a {@code (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fragmentOfTheBookOfNod(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Fragment of the Book of Nod")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_NOD_FRAGMENT)
                .unique()
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(StandardGameActions.fragmentDraw())
                .providedGameAction(StandardGameActions.stealLocationAction(
                        StandardGameActions.FRAGMENT_STEAL,
                        "Steal Fragment of the Book of Nod",
                        isVampire(),
                        null));
    }

    /**
     * Builds {@code Framing an Ancient Grudge} ({@code 100787}): Ventrue antitribu master; choose a
     * Prince or Primogen (free) or burn 3 pool to choose a Justicar; the chosen vampire loses their
     * title (burning attached title cards, clearing {@code CITY}, and rechecking title contests).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder framingAnAncientGrudge(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Framing an Ancient Grudge")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_VENTRUE_ANTITRIBU)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(allOf(
                                controlsReadyClan(CLAN_VENTRUE_ANTITRIBU),
                                (game, subject) -> !eligibleFramingTargets(game, subject.id()).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Prince, Primogen, or (for 3 pool) Justicar to lose their title")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleFramingTargets(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            PlayerView ctrl = game.view().player(av.controllerId());
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findViewSafe(game, tid))
                                    .filter(v -> v.isInPlay()
                                            && !v.isAnyContested()
                                            && isVampire().test(game, v))
                                    .orElse(null);
                            if (target != null && ctrl != null && !ctrl.isOusted()) {
                                Title title = target.enumValue(Attributes.TITLE, Title.class, null).value();
                                if (title == Title.PRINCE || title == Title.PRIMOGEN) {
                                    stripVampireTitle(game, target);
                                } else if (title == Title.JUSTICAR && ctrl.pool() >= 3) {
                                    StandardGameActions.payPool(game, ctrl, 3);
                                    stripVampireTitle(game, target);
                                }
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Frenzy} ({@code 100791}): out-of-turn Frenzy master; usable before range is
     * chosen on a vampire in combat; that vampire cannot use equipment or press to end combat this
     * round, and this round has a press only usable to continue combat ({@code [ANK 20200525-1]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder frenzy(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String effectId = id + ":effect";
        return CardBuilder.create(id)
                .name("Frenzy")
                .type(MasterCardHelpers.MASTER_TYPE)
                .subtype(SUBTYPE_OUT_OF_TURN)
                .frenzy()
                .combatEffect(CombatEffectDefinition.builder(effectId)
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(-1)
                        .equipmentForbidden(true)
                        .pressToEndForbidden(true)
                        .onAttach((game, combat, effect) -> combat.setPressContinues(true))
                        .onPressStep((game, combat, effect) -> combat.setPressContinues(true)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> !eligibleFrenzyTargets(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire in combat for Frenzy")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleFrenzyTargets(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (combat != null
                                    && combat.step() == CombatStep.BEFORE_RANGE
                                    && targetId != null
                                    && eligibleFrenzyTargets(game).contains(targetId)) {
                                CombatEffectDefinition def = game.combatEffectDefinitions().byId(effectId);
                                CombatEffectView attached = CombatEffectView.builder(game)
                                        .combatId(combat.id())
                                        .definitionId(def.id())
                                        .duration(def.duration())
                                        .usesRemaining(def.initialUses())
                                        .index(combat.nextEffectSequence())
                                        .subjectId(targetId)
                                        .sourceCardId(av.providerId().orElse(null))
                                        .cardId(id)
                                        .build();
                                combat.reconcile();
                                def.onAttach(game, combat, attached);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code From a Sinking Ship} ({@code 100793}): master, cost 1 pool, once per game
     * (cancel-safe per {@code [ANK 20190104]}); take control of a minion (ready or torpor, not a
     * vampire of capacity 7+) controlled by a Methuselah with 3 or fewer pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fromASinkingShip(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("From a Sinking Ship")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .assignable(isPlayer())
                        .usable(canPayCardPool(1))
                        .usable((game, s) -> s instanceof PlayerView p
                                && !isPlayedOncePerGame(game, id)
                                && !eligibleSinkingShipTargets(game, p.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion controlled by a Methuselah with 3 or fewer pool to take control of")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> eligibleSinkingShipTargets(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> {
                            markPlayedOncePerGame(game, id);
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl != null && !ctrl.isOusted()) {
                                av.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findViewSafe(game, tid))
                                        .filter(m -> isEligibleSinkingShipTarget(game, ctrl.id(), m))
                                        .ifPresent(minion -> {
                                            StandardGameActions.transferPermanentControl(game, minion, ctrl);
                                            for (View att : List.copyOf(minion.attachedViews())) {
                                                if (att.isInPlay() && att.optionalCard()
                                                        .map(c -> MasterCardHelpers.hasCardType(c, TYPE_EQUIPMENT)
                                                                || MasterCardHelpers.hasCardType(c, TYPE_RETAINER))
                                                        .orElse(false)) {
                                                    att.set(Attributes.CONTROLLER, ctrl.id());
                                                    game.checkContest(att);
                                                    att.syncProvidedGameActions();
                                                }
                                            }
                                            game.checkTitleContest(minion);
                                        });
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                            game.reconcile();
                        }));
    }

    /**
     * Builds {@code Frontal Assault} ({@code 100794}): master; each ready minion you control can
     * enter combat with a prey's minion as a {@code (D)} action; gain 1 pool when a ready minion
     * controlled by your prey is burned or sent to torpor; during your influence phase, burn this
     * card and burn 1 pool per ready minion controlled by your prey ({@code [LSJ 20061018]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder frontalAssault(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Frontal Assault")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(StandardGameActions.locationPlay(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":enter_combat")
                        .name("Frontal Assault: Enter Combat with Prey's Minion")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .assignable(isMinion())
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && subject != null
                                && !subject.isAnyContested()
                                && provider.controllerId().equals(subject.controllerId())
                                && !eligibleFrontalAssaultPreyMinions(game, subject.controllerId()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion controlled by your prey to enter combat with")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> eligibleFrontalAssaultPreyMinions(av.game(), av.controllerId()))
                                .build()))
                .trigger(TriggerDefinitionBuilder.create(id + ":prey_minion_leave_ready")
                        .name("Frontal Assault: Gain Pool on Prey Minion Burned or Torporized")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> {
                            Region toRegion = context.toRegion().orElse(null);
                            UUID removedCtrlId = context.previousControllerId().orElse(null);
                            if (removedCtrlId == null
                                    || (toRegion != Region.TORPOR && toRegion != Region.ASH_HEAP)) {
                                return;
                            }
                            trigger.source(game)
                                    .filter(src -> isActiveInPlayPermanent(game, src))
                                    .ifPresent(src -> {
                                        PlayerView ctrl = game.view().player(src.controllerId());
                                        if (ctrl != null && !ctrl.isOusted()
                                                && ctrl.prey() != null
                                                && removedCtrlId.equals(ctrl.prey().id())) {
                                            MasterCardHelpers.gainPool(ctrl, 1);
                                            ctrl.reconcile();
                                        }
                                    });
                        }))
                .trigger(TriggerDefinitionBuilder.create(id + ":influence_burn")
                        .name("Frontal Assault (Influence Phase)")
                        .onPhaseBegin(Phase.INFLUENCE)
                        .subjectScope(TriggerSubjectScope.CONTROLLER)
                        .matchSubject(true)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> isActiveInPlayPermanent(game, src))
                                .ifPresent(src -> {
                                    PlayerView ctrl = game.view().player(src.controllerId());
                                    if (ctrl == null || ctrl.isOusted()) {
                                        return;
                                    }
                                    int readyPreyMinions = eligibleFrontalAssaultPreyMinions(game, ctrl.id()).size();
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                    if (readyPreyMinions > 0) {
                                        StandardGameActions.payPool(game, ctrl, readyPreyMinions);
                                        GameEventHandler.enqueueCheckGameState(game);
                                    }
                                })));
    }

    // =========================================================================
    // Public Helpers (for cross-card / engine integration)
    // =========================================================================

    /**
     * Checks whether a once-per-game card {@code cardId} has already been played (or canceled as
     * played per {@code [ANK 20190104]}) in {@code game}.
     *
     * @param game   current game instance
     * @param cardId KRCG card ID
     * @return {@code true} if already recorded as played this game
     */
    public static boolean isPlayedOncePerGame(Game game, String cardId) {
        if (game == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        String once = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        return MasterCardHelpers.containsToken(once, cardId)
                || MasterCardHelpers.wasPlayedOncePerGame(game, cardId);
    }

    /**
     * Records a once-per-game card {@code cardId} in {@link Attributes#PLAYED_ONCE_PER_GAME_CARDS}.
     *
     * @param game   current game instance
     * @param cardId KRCG card ID
     */
    public static void markPlayedOncePerGame(Game game, String cardId) {
        if (game == null || cardId == null || cardId.isBlank()) {
            return;
        }
        String existing = game.view().optionalString(Attributes.PLAYED_ONCE_PER_GAME_CARDS).orElse("");
        if (!MasterCardHelpers.containsToken(existing, cardId)) {
            game.view().set(Attributes.PLAYED_ONCE_PER_GAME_CARDS,
                    existing.isBlank() ? cardId : existing + "," + cardId);
        }
    }

    // =========================================================================
    // Private Support Methods
    // =========================================================================

    private static boolean isActiveInPlayPermanent(Game game, View provider) {
        return game != null
                && provider != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider);
    }

    private static boolean isActiveUnlockedControlledLocation(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject instanceof PlayerView player
                && !player.isOusted()
                && player.id().equals(provider.controllerId());
    }

    private static Optional<View> findViewSafe(Game game, UUID id) {
        if (game == null || id == null || !game.hasView(id)) {
            return Optional.empty();
        }
        return Optional.of(game.getView(id));
    }

    private static Optional<CardView> findCardViewSafe(Game game, UUID id) {
        return findViewSafe(game, id).filter(CardView.class::isInstance).map(CardView.class::cast);
    }

    private static boolean hasOpportunityForPlayerUse(Game game, View subject) {
        if (game == null || !(subject instanceof PlayerView player)) {
            return false;
        }
        GameView gv = game.view();
        if (gv.currentCombat().isPresent()) {
            return gv.currentCombat().get().impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentReferendum().isPresent()) {
            return gv.currentReferendum().get().impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        if (gv.currentAction().isPresent()) {
            return gv.currentAction().get().impulsePlayerId().map(player.id()::equals).orElse(true);
        }
        return gv.optionalId(Attributes.ACTIVE_PLAYER).map(player.id()::equals).orElse(true);
    }

    private static boolean isCancellableBloodHuntOnControlledBlackHand(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return false;
        }
        return game.view().currentReferendum()
                .filter(ref -> ref.isBloodHunt()
                        && (ref.state() == ReferendumState.PRE_POLLING || ref.state() == ReferendumState.POLLING))
                .flatMap(ReferendumView::targetMinion)
                .filter(target -> target.isInPlay()
                        && !target.isAnyContested()
                        && playerId.equals(target.controllerId())
                        && isVampire().test(game, target)
                        && isBlackHand().test(game, target))
                .isPresent();
    }

    private static boolean isArboretumCombatEligible(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null
                || combat.step() != CombatStep.BEFORE_RANGE
                || !combat.impulsePlayerId().map(controllerId::equals).orElse(false)) {
            return false;
        }
        View acting = findViewSafe(game, combat.actingMinionId()).orElse(null);
        View defending = findViewSafe(game, combat.defendingMinionId()).orElse(null);
        if (acting == null || defending == null) {
            return false;
        }
        boolean bothCam = isVampire().test(game, acting) && hasSect(Sect.CAMARILLA).test(game, acting)
                && isVampire().test(game, defending) && hasSect(Sect.CAMARILLA).test(game, defending);
        return bothCam && (controllerId.equals(acting.controllerId()) || controllerId.equals(defending.controllerId()));
    }

    private static boolean hasPoliticalPollingImpulse(Game game, UUID playerId) {
        return game != null && playerId != null && game.view().currentReferendum()
                .filter(ref -> !ref.isBloodHunt()
                        && ref.state() == ReferendumState.POLLING
                        && ref.impulsePlayerId().map(playerId::equals).orElse(false))
                .isPresent();
    }

    private static boolean hasPoliticalReferendumImpulse(Game game, UUID playerId) {
        return game != null && playerId != null && game.view().currentReferendum()
                .filter(ref -> !ref.isBloodHunt()
                        && (ref.state() == ReferendumState.PRE_POLLING || ref.state() == ReferendumState.POLLING)
                        && ref.impulsePlayerId().map(playerId::equals).orElse(false))
                .isPresent();
    }

    private static boolean hasAnyReferendumPollingImpulse(Game game, UUID playerId) {
        return game != null && playerId != null && game.view().currentReferendum()
                .filter(ref -> ref.state() == ReferendumState.POLLING
                        && ref.impulsePlayerId().map(playerId::equals).orElse(false))
                .isPresent();
    }

    private static boolean isCurrentGameActionGehennaCard(Game game) {
        if (game == null) {
            return false;
        }
        return game.view().currentGameAction()
                .filter(ga -> ga.state() != GameActionState.CANCELLED)
                .flatMap(ga -> ga.provider()
                        .filter(v -> v.type() == EntityType.CARD)
                        .or(() -> ga.optionalId(Attributes.PLAYED_FROM_HAND_CARD).flatMap(cid -> findViewSafe(game, cid)))
                        .flatMap(View::optionalCard))
                .map(Card::isGehenna)
                .orElse(false);
    }

    private static long countGehennaCardsInPlay(Game game) {
        if (game == null) {
            return 0;
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && v.optionalCard().map(Card::isGehenna).orElse(false))
                .count();
    }

    private static boolean isLockedBigVampire(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && v.optionalBoolean(Attributes.LOCKED, false)
                && isVampire().test(game, v)
                && MasterCardHelpers.capacityOf(v) > 7;
    }

    private static List<UUID> eligibleEmergencyPrepVampires(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isLockedBigVampire(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isContestedTitleVampire(Game game, View v) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && v.optionalBoolean(Attributes.CONTESTED_TITLE, false);
    }

    private static List<UUID> contestedTitleVampireIds(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isContestedTitleVampire(game, v))
                .map(View::id)
                .toList();
    }

    private static void stripVampireTitle(Game game, View vampire) {
        Title oldTitle = vampire.enumValue(Attributes.TITLE, Title.class, null).value();
        String oldCity = vampire.optionalString(Attributes.CITY).orElse(null);
        String oldClan = vampire.value(Attributes.CLAN).value();
        vampire.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && att.providedAttributeEffects(vampire).stream()
                        .anyMatch(ae -> Attributes.TITLE.equals(ae.attribute())))
                .toList()
                .forEach(att -> StandardGameActions.burnPermanentToAshHeap(game, att));
        vampire.set(Attributes.TITLE, "");
        vampire.set(Attributes.CITY, (String) null);
        vampire.set(Attributes.CONTESTED_TITLE, false);
        if (oldTitle != null) {
            game.checkTitleContest(oldTitle, oldCity, oldClan);
        }
    }

    private static boolean hasErciyesStoredCard(View fragments) {
        return fragments.attachedViews().stream()
                .anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.REMOVED
                        && v.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false));
    }

    private static void clearStaleErciyesAttachments(View fragments) {
        for (View att : List.copyOf(fragments.attachedViews())) {
            if (att.optionalBoolean(Attributes.ERCIYES_STORED_CARD, false)
                    && att.optionalEnum(Attributes.REGION, Region.class, null) != Region.REMOVED) {
                att.set(Attributes.ERCIYES_STORED_CARD, (String) null);
                fragments.detachView(att);
            }
        }
    }

    private static List<UUID> preyAshHeapLibraryCards(Game game, UUID controllerId) {
        if (game == null || controllerId == null || !game.hasView(controllerId)) {
            return List.of();
        }
        PlayerView prey = game.view().player(controllerId).prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return prey.ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isCrypt()).orElse(false))
                .map(View::id)
                .toList();
    }

    private static boolean isReadyUncontestedVampireWithMinCap(Game game, View v, int minCap) {
        return v != null
                && v.isInPlay()
                && !v.isAnyContested()
                && isReady().test(game, v)
                && isVampire().test(game, v)
                && hasMinCapacity(minCap).test(game, v);
    }

    private static List<UUID> eligibleEsgrimaVampires(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isReadyUncontestedVampireWithMinCap(game, v, 7))
                .map(View::id)
                .toList();
    }

    // -------------------------------------------------------------------------
    // Extremis Boon (100676) Open-Bidding Helpers
    // -------------------------------------------------------------------------

    private static boolean isExtremisBoonPlayableBy(Game game, PlayerView player) {
        if (game == null || player == null || player.isOusted()) {
            return false;
        }
        boolean beingOusted = player.pool() <= 0
                || player.id().equals(game.view().optionalId(Attributes.EXTREMIS_BOON_TARGET).orElse(null));
        if (!beingOusted) {
            return false;
        }
        int minBid = Math.max(1, 1 - player.pool());
        return !eligibleExtremisBidders(game, player.id(), minBid, Set.of(), null).isEmpty();
    }

    private static List<PlayerView> clockwiseOtherActivePlayers(Game game, UUID startAfterPlayerId, UUID excludeTargetId) {
        List<PlayerView> result = new ArrayList<>();
        Set<UUID> visited = new HashSet<>();
        UUID cursor = startAfterPlayerId;
        if (cursor != null && game.hasView(cursor)) {
            cursor = game.view().player(cursor).optionalId(Attributes.PREY).orElse(null);
        }
        while (cursor != null && visited.add(cursor) && game.hasView(cursor)) {
            PlayerView p = game.view().player(cursor);
            if (!p.isOusted() && !p.id().equals(excludeTargetId)) {
                result.add(p);
            }
            cursor = p.optionalId(Attributes.PREY).orElse(null);
        }
        for (PlayerView p : game.view().players()) {
            if (visited.add(p.id()) && !p.isOusted() && !p.id().equals(excludeTargetId)) {
                result.add(p);
            }
        }
        return result;
    }

    private static List<PlayerView> eligibleExtremisBidders(
            Game game, UUID targetId, int minRequiredBid, Set<UUID> passers, UUID currentHighBidderId) {
        return clockwiseOtherActivePlayers(game, targetId, targetId).stream()
                .filter(p -> !passers.contains(p.id()))
                .filter(p -> !p.id().equals(currentHighBidderId))
                .filter(p -> p.pool() >= minRequiredBid)
                .toList();
    }

    private static void resolveExtremisBoonPlay(Game game, GameActionView av, String bidId) {
        PlayerView target = game.view().player(av.controllerId());
        View boon = av.provider().or(av::subject).orElse(null);
        if (target == null || target.isOusted() || boon == null) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            return;
        }
        int minStartBid = Math.max(1, 1 - target.pool());
        // Support optional single-step pre-supplied winning bid (TARGET_PLAYER + AMOUNT).
        UUID directBidderId = av.optionalId(Attributes.TARGET_PLAYER).orElse(null);
        Integer directAmount = av.optionalInteger(Attributes.AMOUNT).orElse(null);
        if (directBidderId != null && directAmount != null && !directBidderId.equals(target.id())
                && game.hasView(directBidderId)) {
            PlayerView directBidder = game.view().player(directBidderId);
            if (directBidder != null && !directBidder.isOusted()
                    && directAmount >= minStartBid && directAmount <= directBidder.pool()) {
                finalizeExtremisBoonWinner(game, boon, target, directBidder, directAmount);
                return;
            }
        }
        List<PlayerView> bidders = eligibleExtremisBidders(game, target.id(), minStartBid, Set.of(), null);
        if (bidders.isEmpty()) {
            StandardGameActions.discardPlayedMasterCard(game, av);
            GameEventHandler.enqueueCheckGameState(game);
            return;
        }
        boon.moveTo(Region.REMOVED);
        boon.set(Attributes.EXTREMIS_BOON_TARGET, target.id());
        boon.set(Attributes.EXTREMIS_BOON_CURRENT_BID, 0);
        boon.set(Attributes.EXTREMIS_BOON_HIGH_BIDDER, (UUID) null);
        boon.set(Attributes.EXTREMIS_BOON_BID_PASSERS, "");
        game.view().set(Attributes.EXTREMIS_BOON_TARGET, target.id());
        PlayerView firstBidder = bidders.getFirst();
        StandardGameActions.openFollowUpPrompt(
                game,
                bidId,
                firstBidder.id(),
                firstBidder.id(),
                null,
                Map.of(Attributes.TARGET_CARD, boon.id().toString()));
        game.reconcile();
    }

    private static int maxExtremisBidFor(GameActionView av) {
        Game game = av.game();
        View boon = av.optionalId(Attributes.TARGET_CARD).flatMap(cid -> findViewSafe(game, cid)).orElse(null);
        PlayerView bidder = game.view().player(av.controllerId());
        if (boon == null || bidder == null || bidder.isOusted()) {
            return 0;
        }
        UUID targetId = boon.optionalId(Attributes.EXTREMIS_BOON_TARGET).orElse(null);
        PlayerView target = targetId != null && game.hasView(targetId) ? game.view().player(targetId) : null;
        if (target == null) {
            return 0;
        }
        int curBid = boon.optionalInteger(Attributes.EXTREMIS_BOON_CURRENT_BID, 0);
        int minRequired = curBid > 0 ? curBid + 1 : Math.max(1, 1 - target.pool());
        return bidder.pool() >= minRequired ? bidder.pool() : 0;
    }

    private static void resolveExtremisBoonBid(Game game, GameActionView av, String bidId) {
        View boon = av.optionalId(Attributes.TARGET_CARD).flatMap(cid -> findViewSafe(game, cid)).orElse(null);
        if (boon == null) {
            return;
        }
        UUID targetId = boon.optionalId(Attributes.EXTREMIS_BOON_TARGET).orElse(null);
        PlayerView target = targetId != null && game.hasView(targetId) ? game.view().player(targetId) : null;
        if (target == null || target.isOusted()) {
            discardUnwonExtremisBoon(game, boon);
            return;
        }
        PlayerView bidder = game.view().player(av.controllerId());
        int curBid = boon.optionalInteger(Attributes.EXTREMIS_BOON_CURRENT_BID, 0);
        UUID highBidderId = boon.optionalId(Attributes.EXTREMIS_BOON_HIGH_BIDDER).orElse(null);
        Set<UUID> passers = new LinkedHashSet<>(
                MasterCardHelpers.parseUuidList(boon.optionalString(Attributes.EXTREMIS_BOON_BID_PASSERS).orElse("")));

        int minRequired = curBid > 0 ? curBid + 1 : Math.max(1, 1 - target.pool());
        int bidAmount = av.optionalInteger(Attributes.AMOUNT, 0);
        if (bidder != null && !bidder.isOusted() && bidAmount >= minRequired && bidAmount <= bidder.pool()) {
            curBid = bidAmount;
            highBidderId = bidder.id();
            boon.set(Attributes.EXTREMIS_BOON_CURRENT_BID, curBid);
            boon.set(Attributes.EXTREMIS_BOON_HIGH_BIDDER, highBidderId);
        } else if (bidder != null) {
            passers.add(bidder.id());
            String encodedPassers = passers.stream().map(UUID::toString)
                    .collect(java.util.stream.Collectors.joining(","));
            boon.set(Attributes.EXTREMIS_BOON_BID_PASSERS, encodedPassers);
        }

        int nextMinRequired = curBid > 0 ? curBid + 1 : Math.max(1, 1 - target.pool());
        UUID nextBidderId = findNextExtremisBidder(game, bidder != null ? bidder.id() : targetId,
                targetId, nextMinRequired, passers, highBidderId);
        if (nextBidderId != null) {
            StandardGameActions.openFollowUpPrompt(
                    game,
                    bidId,
                    nextBidderId,
                    nextBidderId,
                    null,
                    Map.of(Attributes.TARGET_CARD, boon.id().toString()));
            game.reconcile();
            return;
        }
        if (highBidderId != null && curBid > 0 && game.hasView(highBidderId)) {
            PlayerView winner = game.view().player(highBidderId);
            if (winner != null && !winner.isOusted() && winner.pool() >= curBid) {
                finalizeExtremisBoonWinner(game, boon, target, winner, curBid);
                return;
            }
        }
        discardUnwonExtremisBoon(game, boon);
    }

    private static UUID findNextExtremisBidder(
            Game game,
            UUID afterPlayerId,
            UUID targetId,
            int minRequiredBid,
            Set<UUID> passers,
            UUID currentHighBidderId) {
        for (PlayerView candidate : clockwiseOtherActivePlayers(game, afterPlayerId, targetId)) {
            if (passers.contains(candidate.id()) || candidate.id().equals(currentHighBidderId)) {
                continue;
            }
            if (candidate.pool() >= minRequiredBid) {
                return candidate.id();
            }
        }
        return null;
    }

    private static void finalizeExtremisBoonWinner(
            Game game, View boon, PlayerView target, PlayerView winner, int winningBid) {
        int actual = Math.min(winningBid, winner.pool());
        StandardGameActions.payPool(game, winner, actual);
        MasterCardHelpers.gainPool(target, actual);

        boon.set(Attributes.EXTREMIS_BOON_TARGET, (UUID) null);
        boon.set(Attributes.EXTREMIS_BOON_CURRENT_BID, (String) null);
        boon.set(Attributes.EXTREMIS_BOON_BID_PASSERS, (String) null);
        game.view().set(Attributes.EXTREMIS_BOON_TARGET, (UUID) null);

        boon.moveTo(Region.IN_PLAY);
        boon.set(Attributes.CONTROLLER, target.id());
        target.attachView(boon);
        boon.set(Attributes.EXTREMIS_BOON_HIGH_BIDDER, winner.id());
        boon.set(Attributes.OPTION, winner.id().toString());
        boon.syncProvidedGameActions();
        game.reconcile();
        GameEventHandler.enqueueCheckGameState(game);
    }

    private static void discardUnwonExtremisBoon(Game game, View boon) {
        boon.set(Attributes.EXTREMIS_BOON_TARGET, (UUID) null);
        boon.set(Attributes.EXTREMIS_BOON_CURRENT_BID, (String) null);
        boon.set(Attributes.EXTREMIS_BOON_HIGH_BIDDER, (UUID) null);
        boon.set(Attributes.EXTREMIS_BOON_BID_PASSERS, (String) null);
        game.view().set(Attributes.EXTREMIS_BOON_TARGET, (UUID) null);
        PlayerView owner = game.view().player(boon.ownerId());
        if (owner != null) {
            boon.set(Attributes.INDEX, owner.ashHeap().size());
        }
        boon.moveTo(Region.ASH_HEAP);
        game.reconcile();
        GameEventHandler.enqueueCheckGameState(game);
    }

    private static PlayerView extremisHighBidder(Game game, View boon) {
        UUID bidderId = boon.optionalId(Attributes.EXTREMIS_BOON_HIGH_BIDDER)
                .or(() -> {
                    String raw = boon.optionalString(Attributes.OPTION).orElse("");
                    if (raw.isBlank()) {
                        return Optional.empty();
                    }
                    try {
                        return Optional.of(UUID.fromString(raw.trim()));
                    } catch (IllegalArgumentException ignored) {
                        return Optional.empty();
                    }
                })
                .orElse(null);
        return bidderId != null && game.hasView(bidderId) ? game.view().player(bidderId) : null;
    }

    private static boolean isExtremisStealUsable(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || !(subject instanceof PlayerView bidder)
                || bidder.isOusted()
                || bidder.masterActions() < 1) {
            return false;
        }
        PlayerView highBidder = extremisHighBidder(game, provider);
        if (highBidder == null || !highBidder.id().equals(bidder.id())) {
            return false;
        }
        PlayerView target = game.view().player(provider.controllerId());
        return target != null && !target.isOusted() && target.pool() >= 1;
    }

    private static boolean isExtremisBurnUsable(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || !(subject instanceof PlayerView target)
                || target.isOusted()
                || !target.id().equals(provider.controllerId())
                || target.pool() < 6) {
            return false;
        }
        PlayerView highBidder = extremisHighBidder(game, provider);
        return highBidder != null && !highBidder.isOusted();
    }

    // -------------------------------------------------------------------------
    // Fame, Fear of Mekhet, Filchware's, Forest of Shadows, etc.
    // -------------------------------------------------------------------------

    private static boolean isFameUnlockBurnUsable(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.isUsedThisTurn()
                && subject instanceof PlayerView activePlayer
                && !activePlayer.isOusted()
                && provider.attachedTo()
                .filter(host -> !host.isAnyContested()
                        && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                .isPresent();
    }

    private static boolean isFearOfMekhetUnlockUsable(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || provider.isUsedThisTurn()
                || !(subject instanceof PlayerView activePlayer)
                || activePlayer.isOusted()) {
            return false;
        }
        return provider.attachedTo()
                .filter(host -> host.isInPlay()
                        && !host.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, host)
                        && activePlayer.id().equals(host.controllerId()))
                .isPresent();
    }

    private static void resolveFearOfMekhetUnlock(Game game, GameActionView av, String moveId) {
        View fear = av.provider().orElse(null);
        PlayerView ctrl = game.view().player(av.controllerId());
        if (!isFearOfMekhetUnlockUsable(game, fear, ctrl)) {
            return;
        }
        View host = fear.attachedTo().orElse(null);
        if (host == null) {
            return;
        }
        fear.markUsedThisTurn();
        int blood = host.optionalInteger(Attributes.BLOOD, 0);
        if (blood < 5) {
            StandardGameActions.burnPermanentToAshHeap(game, host);
            game.reconcile();
            return;
        }
        StandardGameActions.payBlood(host, 5);
        List<UUID> others = otherJusticarOrInnerCircleIds(game, host.id());
        if (others.isEmpty()) {
            StandardGameActions.burnPermanentToAshHeap(game, fear);
        } else if (others.size() == 1) {
            findViewSafe(game, others.getFirst()).ifPresent(dest -> moveFearOfMekhetTo(game, fear, host, dest));
        } else {
            StandardGameActions.openFollowUpPrompt(
                    game,
                    moveId,
                    ctrl.id(),
                    ctrl.id(),
                    null,
                    Map.of(
                            Attributes.TARGET_CARD, fear.id().toString(),
                            Attributes.SOURCE_CARD, host.id().toString()));
        }
        game.reconcile();
    }

    private static void resolveFearOfMekhetMove(Game game, GameActionView av) {
        View fear = av.optionalId(Attributes.TARGET_CARD).flatMap(cid -> findViewSafe(game, cid)).orElse(null);
        View oldHost = av.optionalId(Attributes.SOURCE_CARD).flatMap(sid -> findViewSafe(game, sid)).orElse(null);
        if (!isActiveInPlayPermanent(game, fear)) {
            return;
        }
        UUID excludeId = oldHost != null ? oldHost.id() : null;
        View dest = av.optionalId(Attributes.TARGET_MINION)
                .flatMap(tid -> findViewSafe(game, tid))
                .filter(v -> isOtherJusticarOrInnerCircle(game, v, excludeId))
                .orElse(null);
        if (dest == null) {
            StandardGameActions.burnPermanentToAshHeap(game, fear);
        } else {
            moveFearOfMekhetTo(game, fear, oldHost, dest);
        }
        game.reconcile();
    }

    private static void moveFearOfMekhetTo(Game game, View fear, View oldHost, View newHost) {
        if (oldHost != null) {
            oldHost.detachView(fear);
        }
        newHost.attachView(fear);
        fear.syncProvidedGameActions();
        game.reconcile();
    }

    private static boolean isOtherJusticarOrInnerCircle(Game game, View v, UUID excludeHostId) {
        return v != null
                && !v.id().equals(excludeHostId)
                && v.isInPlay()
                && !v.isAnyContested()
                && anyOf(isReady(), isInTorpor()).test(game, v)
                && isVampire().test(game, v)
                && vampireWithTitle(Title.JUSTICAR, Title.INNER_CIRCLE).test(game, v);
    }

    private static List<UUID> otherJusticarOrInnerCircleIds(Game game, UUID excludeHostId) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isOtherJusticarOrInnerCircle(game, v, excludeHostId))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleFilchwareEquipCards(Game game, View actor) {
        if (game == null || actor == null) {
            return List.of();
        }
        PlayerView actorCtrl = game.view().player(actor.controllerId());
        if (actorCtrl == null || actorCtrl.isOusted()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (PlayerView player : game.view().players()) {
            for (CardView cv : player.ashHeap()) {
                if (isEligibleFilchwareEquipment(game, actor, actorCtrl, cv)) {
                    result.add(cv.id());
                }
            }
        }
        return result;
    }

    private static boolean isEligibleFilchwareEquipment(Game game, View actor, PlayerView actorCtrl, CardView cv) {
        if (cv == null || cv.optionalEnum(Attributes.REGION, Region.class, null) != Region.ASH_HEAP) {
            return false;
        }
        Card card = cv.optionalCard().orElse(null);
        if (card == null
                || !MasterCardHelpers.hasCardType(card, TYPE_EQUIPMENT)
                || card.isLocation()
                || isPlayedOncePerGame(game, card.id())
                || !LibraryCardSupport.canReceiveEquipmentOrRetainer(game, cv, actor)) {
            return false;
        }
        boolean meetsReqs = card.gameActions(game)
                .anyMatch(def -> def.type() == GameActionType.ACTION && def.isAssignable(game, actor));
        if (!meetsReqs) {
            return false;
        }
        int[] costs = computeFilchwareCosts(actorCtrl, actor, cv, card);
        return actorCtrl.pool() >= costs[0] && actor.optionalInteger(Attributes.BLOOD, 0) >= costs[1];
    }

    private static int[] computeFilchwareCosts(PlayerView actorCtrl, View actor, CardView equipView, Card card) {
        int basePool = parseStat(card, Card.POOL_COST);
        int baseBlood = parseStat(card, Card.BLOOD_COST);
        boolean ownAshHeap = actorCtrl.id().equals(equipView.ownerId());
        if (ownAshHeap) {
            return new int[] {basePool + 1, baseBlood};
        }
        if (basePool > 0 && baseBlood == 0) {
            return new int[] {Math.max(0, basePool - 1), 0};
        }
        if (baseBlood > 0 && basePool == 0) {
            return new int[] {0, Math.max(0, baseBlood - 1)};
        }
        if (basePool > 0 && baseBlood > 0) {
            if (actorCtrl.pool() < basePool && actor.optionalInteger(Attributes.BLOOD, 0) >= baseBlood) {
                return new int[] {basePool - 1, baseBlood};
            }
            return new int[] {basePool, baseBlood - 1};
        }
        return new int[] {0, 0};
    }

    private static int parseStat(Card card, String attr) {
        String raw = card.get(attr);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static void resolveFilchwareEquip(Game game, ActionView action) {
        View actor = action.actingMinion();
        PlayerView actorCtrl = action.actingPlayer();
        CardView equip = action.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> findCardViewSafe(game, cid))
                .orElse(null);
        if (actor == null || actorCtrl == null || actorCtrl.isOusted() || equip == null
                || !isEligibleFilchwareEquipment(game, actor, actorCtrl, equip)) {
            return;
        }
        Card card = equip.optionalCard().orElse(null);
        if (card == null) {
            return;
        }
        int[] costs = computeFilchwareCosts(actorCtrl, actor, equip, card);
        if (costs[0] > 0) {
            StandardGameActions.payPool(game, actorCtrl, costs[0]);
        }
        if (costs[1] > 0) {
            StandardGameActions.payBlood(actor, costs[1]);
        }
        PlayerView prevOwner = game.view().player(equip.ownerId());
        equip.moveTo(Region.IN_PLAY);
        equip.set(Attributes.CONTROLLER, actorCtrl.id());
        actor.attachView(equip);
        game.checkContest(equip);
        equip.syncProvidedGameActions();
        if (prevOwner != null) {
            prevOwner.reconcile();
        }
        actorCtrl.reconcile();
        game.reconcile();
        GameEventHandler.enqueueCheckGameState(game);
    }

    private static List<UUID> uncontrolledVampiresOf(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> playerId.equals(v.controllerId())
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                        && isVampire().test(game, v))
                .map(View::id)
                .toList();
    }

    private static int maxForestOfShadowsBlood(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return 0;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.state() != ActionState.BLOCK_ATTEMPT
                || action.blockingMinionId().isEmpty()
                || !action.impulsePlayerId().map(controllerId::equals).orElse(false)) {
            return 0;
        }
        View actor = action.actingMinion();
        if (actor == null
                || actor.isAnyContested()
                || !controllerId.equals(actor.controllerId())
                || !vampireOfClan(CLAN_MALKAVIAN).test(game, actor)
                || !canGainStealth().test(game, actor)) {
            return 0;
        }
        int needed = (action.intercept() + 1) - action.stealth();
        if (needed <= 0) {
            return 0;
        }
        return Math.min(actor.optionalInteger(Attributes.BLOOD, 0), needed);
    }

    private static boolean isGehennaEventCard(Card card) {
        return card != null && card.isGehenna() && MasterCardHelpers.hasCardType(card, TYPE_EVENT);
    }

    private static List<CardView> gehennaEventsInLibrary(PlayerView player) {
        if (player == null) {
            return List.of();
        }
        return player.library().stream()
                .filter(c -> c.optionalCard().map(MasterShard3StubHelpersEtoF::isGehennaEventCard).orElse(false))
                .toList();
    }

    private static boolean isFortuneTellerAssistEligible(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        return game.view().currentAction()
                .filter(act -> (act.state() == ActionState.MODIFY_ACTION || act.state() == ActionState.BLOCK_ATTEMPT)
                        && act.impulsePlayerId().map(controllerId::equals).orElse(false)
                        && act.actingMinion() != null
                        && !act.actingMinion().isAnyContested()
                        && vampireOfClan(CLAN_RAVNOS).test(game, act.actingMinion())
                        && canGainStealth().test(game, act.actingMinion()))
                .isPresent();
    }

    private static List<UUID> eligibleFramingTargets(Game game, UUID controllerId) {
        if (game == null || controllerId == null || !game.hasView(controllerId)) {
            return List.of();
        }
        boolean canAffordJusticar = game.view().player(controllerId).pool() >= 3;
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && anyOf(isReady(), isInTorpor()).test(game, v)
                        && isVampire().test(game, v))
                .filter(v -> {
                    Title t = v.enumValue(Attributes.TITLE, Title.class, null).value();
                    return t == Title.PRINCE || t == Title.PRIMOGEN || (canAffordJusticar && t == Title.JUSTICAR);
                })
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleFrenzyTargets(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.view().currentCombat()
                .filter(c -> c.step() == CombatStep.BEFORE_RANGE)
                .map(c -> Stream.of(c.actingMinionId(), c.defendingMinionId())
                        .filter(Objects::nonNull)
                        .filter(id -> !c.isFrenzyBlocked(id)
                                && game.hasView(id)
                                && isVampire().test(game, game.getView(id))
                                && !game.getView(id).isAnyContested())
                        .toList())
                .orElse(List.of());
    }

    private static boolean isEligibleSinkingShipTarget(Game game, UUID controllerId, View v) {
        if (v == null
                || !v.isInPlay()
                || v.isAnyContested()
                || !anyOf(isReady(), isInTorpor()).test(game, v)
                || !isMinion().test(game, v)
                || controllerId.equals(v.controllerId())) {
            return false;
        }
        if (isVampire().test(game, v) && MasterCardHelpers.capacityOf(v) >= 7) {
            return false;
        }
        PlayerView targetCtrl = game.view().player(v.controllerId());
        return targetCtrl != null && !targetCtrl.isOusted() && targetCtrl.pool() <= 3;
    }

    private static List<UUID> eligibleSinkingShipTargets(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isEligibleSinkingShipTarget(game, controllerId, v))
                .map(View::id)
                .toList();
    }

    private static List<UUID> eligibleFrontalAssaultPreyMinions(Game game, UUID controllerId) {
        if (game == null || controllerId == null || !game.hasView(controllerId)) {
            return List.of();
        }
        PlayerView prey = game.view().player(controllerId).prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return game.views()
                .filter(v -> prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && isMinion().test(game, v))
                .map(View::id)
                .toList();
    }

    private static AttributeEffect stringOverrideEffect(String attributeName, String newValue, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null ? current.alter(newValue, description) : Value.of(newValue, description);
            }
        };
    }
}
