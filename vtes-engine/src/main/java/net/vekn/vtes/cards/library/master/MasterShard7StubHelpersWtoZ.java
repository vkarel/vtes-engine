package net.vekn.vtes.cards.library.master;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.MasterLocationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainIntercept;
import static net.vekn.vtes.cards.CardRequirements.canPayCardPool;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.controlsMinionMatching;
import static net.vekn.vtes.cards.CardRequirements.controlsReadyClan;
import static net.vekn.vtes.cards.CardRequirements.hasActiveAction;
import static net.vekn.vtes.cards.CardRequirements.hasActiveCombat;
import static net.vekn.vtes.cards.CardRequirements.hasActiveReferendum;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasImpulse;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.hasUncontrolledVampireMatching;
import static net.vekn.vtes.cards.CardRequirements.inActionState;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inReferendumState;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isBlockingMinion;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.noActiveGameAction;
import static net.vekn.vtes.cards.CardRequirements.notInWindow;
import static net.vekn.vtes.cards.CardRequirements.providerUnlockedControlledBySubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.isControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.referendumChoosesControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Full implementations for the 21 Master cards in Masters Shard 7 ({@code 102142 Wall Street
 * Night, Financial Newspaper} through {@code 102212 Zoo Hunting Ground}).
 */
public final class MasterShard7StubHelpersWtoZ {

    private static final String ERR_CARD_ID_NULL = "Card id is null";

    private static final String CLAN_BANU_HAQIM = "Banu Haqim";
    private static final String CLAN_BRUJAH = "Brujah";
    private static final String CLAN_BRUJAH_ANTITRIBU = "Brujah antitribu";
    private static final String CLAN_GANGREL = "Gangrel";
    private static final String CLAN_NOSFERATU = "Nosferatu";
    private static final String CLAN_RAVNOS = "Ravnos";
    private static final String CLAN_TREMERE = "Tremere";

    private static final String OPTION_PAY = "PAY";
    private static final String OPTION_BURN = "BURN";

    /**
     * Combat strike definition identifier for {@code Watchtower: The Wolves Feed} ({@code 102158})
     * granting Black Hand vampires an optional {@code 2R} strike.
     */
    public static final String WATCHTOWER_WOLVES_STRIKE_2R = "102158:strike_2r";

    private MasterShard7StubHelpersWtoZ() {
    }

    /**
     * Registers all 21 W–Z Master cards of Masters Shard 7 into {@code cards}.
     *
     * @param cards destination card map keyed by KRCG card ID
     */
    public static void register(Map<String, Card> cards) {
        Objects.requireNonNull(cards, "cards map is null");
        add(cards, wallStreetNight("102142"));
        add(cards, warningSirens("102147"));
        add(cards, warsawStation("102149"));
        add(cards, warzoneHuntingGround("102150"));
        add(cards, wash("102151"));
        add(cards, wasserschlossAnifAustria("102152"));
        add(cards, wasteManagementOperation("102153"));
        add(cards, watchtowerChosenAreCalled("102155"));
        add(cards, watchtowerFourRideForth("102156"));
        add(cards, watchtowerTheWolvesFeed("102158"));
        add(cards, weekOfNightmares("102166"));
        add(cards, weepingStone("102167"));
        add(cards, whispersOfTheNictuku("102176"));
        add(cards, widerView("102180"));
        add(cards, wmrhTalkRadio("102189"));
        add(cards, xtcLacedBlood("102198"));
        add(cards, yawpCourt("102199"));
        add(cards, yorubaShrine("102201"));
        add(cards, zillahsValley("102207"));
        add(cards, zoningBoard("102211"));
        add(cards, zooHuntingGround("102212"));
    }

    // =========================================================================
    // 1. 102142 — Wall Street Night, Financial Newspaper
    // =========================================================================

    /**
     * Builds {@code Wall Street Night, Financial Newspaper} ({@code 102142}): unique location,
     * cost 1 pool; lock during an undirected action to give a minion you control {@code +1}
     * intercept; a minion you control can lock this location to attempt to move 1 blood counter
     * from an investment card to your pool as a {@code +1 stealth (D)} action (burning the
     * investment card if it reaches 0 blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wallStreetNight(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String stealActionId = id + ":steal_investment";
        return CardBuilder.create(id)
                .name("Wall Street Night, Financial Newspaper")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":intercept")
                        .name("Wall Street Night: Lock for +1 Intercept")
                        .reaction(ActionEffectDefinition.reaction()
                                .delta(Attributes.INTERCEPT, 1, "+1 intercept from Wall Street Night"))
                        .inPlayProvidedAbility()
                        .assignable(isMinion())
                        .usable(allOf(
                                isBlockingMinion(),
                                canGainIntercept(),
                                (game, subject) -> game != null
                                        && game.view().currentAction()
                                        .filter(a -> !a.isDirected())
                                        .isPresent()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBySubject(
                                game, provider, subject))
                        .evaluate((game, av) -> av.provider()
                                .filter(loc -> isUnlockedActivePermanentControlledByPlayer(game, loc, av.controller()))
                                .ifPresent(loc -> loc.set(Attributes.LOCKED, true))))
                .providedGameAction(GameActionDefinitionBuilder.create(stealActionId)
                        .name("Wall Street Night: Move 1 Counter from Investment Card to Pool")
                        .action(ActionDefinition.builder(stealActionId)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetCard()
                                        .filter(inv -> isInvestmentWithBlood(inv))
                                        .ifPresent(inv -> {
                                            PlayerView player = action.actingPlayer();
                                            int remaining = inv.optionalInteger(Attributes.BLOOD, 0) - 1;
                                            inv.set(Attributes.BLOOD, remaining);
                                            player.set(Attributes.POOL, player.pool() + 1);
                                            game.view().appendCurrentActionLogDetail(
                                                    "moved 1 counter from investment to pool");
                                            if (remaining <= 0) {
                                                StandardGameActions.burnPermanentToAshHeap(game, inv);
                                            }
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an investment card with blood to move 1 counter from")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> investmentCardsWithBlood(av.game()))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> game != null
                                        && subject != null
                                        && !subject.isAnyContested()
                                        && !investmentCardsWithBlood(game).isEmpty()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledBySubject(
                                game, provider, subject))
                        .evaluate((game, av) -> av.provider()
                                .filter(loc -> isUnlockedActivePermanentControlledByPlayer(game, loc, av.controller()))
                                .ifPresent(loc -> loc.set(Attributes.LOCKED, true))));
    }

    // =========================================================================
    // 2. 102147 — Warning Sirens
    // =========================================================================

    /**
     * Builds {@code Warning Sirens} ({@code 102147}): Master out-of-turn (playable on own turn),
     * 0 cost; either play on a minion targeted by a directed action to give that minion {@code +1}
     * intercept, or play on a minion in combat to grant that minion an optional
     * {@code strike: dodge} this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder warningSirens(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Warning Sirens")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Warning Sirens: Give Targeted Minion +1 Intercept")
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                hasActiveAction(),
                                inActionState(ActionState.SELECT_BLOCKERS, ActionState.BLOCK_ATTEMPT),
                                (game, subject) -> !warningSirensInterceptTargets(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion targeted by the directed action to receive +1 intercept")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> warningSirensInterceptTargets(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            ActionView action = game.view().currentAction()
                                    .filter(ActionView::isDirected)
                                    .orElse(null);
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (action != null && targetId != null
                                    && warningSirensInterceptTargets(game).contains(targetId)) {
                                String existing = action.optionalString(Attributes.WARNING_SIRENS_INTERCEPT)
                                        .orElse("");
                                String updated = existing.isBlank()
                                        ? targetId.toString()
                                        : existing + "," + targetId;
                                action.set(Attributes.WARNING_SIRENS_INTERCEPT, updated);
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat_dodge")
                        .name("Warning Sirens: Grant Optional Strike: Dodge This Round")
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                hasActiveCombat(),
                                inCombatStep(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES),
                                (game, subject) -> !activeCombatantIds(game).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a minion in combat to gain optional strike: dodge this round")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> activeCombatantIds(av.game()))
                                .build())
                        .evaluate((game, av) -> {
                            CombatView combat = game.view().currentCombat().orElse(null);
                            UUID targetId = av.optionalId(Attributes.TARGET_MINION).orElse(null);
                            if (combat != null && targetId != null
                                    && activeCombatantIds(game).contains(targetId)
                                    && game.hasView(targetId)) {
                                View target = game.getView(targetId);
                                target.set(Attributes.WARNING_SIRENS_DODGE_ROUND, combat.round());
                            }
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // 3. 102149 — Warsaw Station
    // =========================================================================

    /**
     * Builds {@code Warsaw Station} ({@code 102149}): unique Nosferatu location, cost 2 pool; lock
     * as a Nosferatu announces an undirected action to unlock that acting Nosferatu after the
     * action resolves successfully; burn (even if locked) to move a Nosferatu in torpor to the
     * ready region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder warsawStation(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Warsaw Station")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_NOSFERATU)
                .poolCost(2)
                .gameAction(StandardGameActions.locationPlay(2, controlsReadyClan(Clan.NOSFERATU)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_nosferatu")
                        .name("Warsaw Station: Unlock Acting Nosferatu After Successful Undirected Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> isWarsawUnlockActionEligible(game)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledByPlayer(
                                game, provider, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!isUnlockedActivePermanentControlledByPlayer(game, card, av.controller())
                                    || !isWarsawUnlockActionEligible(game)) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            action.set(Attributes.WARSAW_STATION_UNLOCK, true);
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rescue_torpor")
                        .name("Warsaw Station: Burn to Move Nosferatu from Torpor to Ready")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST)))
                        .usable((game, provider, subject) -> isActivePermanentControlledByPlayer(
                                game, provider, subject)
                                && !torporNosferatuIds(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Nosferatu in torpor to move to the ready region")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.TORPOR)
                                .candidates(av -> torporNosferatuIds(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!isActivePermanentControlledByPlayer(game, card, av.controller())) {
                                return;
                            }
                            View vamp = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isTorporNosferatu(game, v))
                                    .orElse(null);
                            if (vamp == null) {
                                return;
                            }
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            game.queue().push(Events.changeMinionRegion(
                                    vamp.id(), Region.READY, RegionChangeCause.CARD_EFFECT));
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 4. 102150 — Warzone Hunting Ground
    // =========================================================================

    /**
     * Builds {@code Warzone Hunting Ground} ({@code 102150}): unique Brujah hunting ground
     * location, cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder warzoneHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Warzone Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_BRUJAH)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_BRUJAH, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    // =========================================================================
    // 5. 102151 — Wash
    // =========================================================================

    /**
     * Builds {@code Wash} ({@code 102151}): out-of-turn trifle Master cancelling a predator or
     * prey's Master card as played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wash(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Wash")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .gameAction(StandardGameActions.wash());
    }

    // =========================================================================
    // 6. 102152 — Wasserschloss Anif, Austria
    // =========================================================================

    /**
     * Builds {@code Wasserschloss Anif, Austria} ({@code 102152}): unique Tremere location, 0 cost,
     * counter storage surviving 0 counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wasserschlossAnifAustria(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Wasserschloss Anif, Austria")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_TREMERE)
                .usesCounters()
                .survivesZeroCounters()
                .gameAction(StandardGameActions.locationPlay(0, controlsReadyClan(Clan.TREMERE)))
                .providedGameAction(StandardGameActions.wasserschlossAddBlood())
                .providedGameAction(StandardGameActions.wasserschlossToUncontrolled())
                .providedGameAction(StandardGameActions.wasserschlossBurn());
    }

    // =========================================================================
    // 7. 102153 — Waste Management Operation
    // =========================================================================

    /**
     * Builds {@code Waste Management Operation} ({@code 102153}): unique Brujah antitribu
     * location, cost 1 pool; lock during discard phase to move a library card from ash heap to
     * bottom of library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wasteManagementOperation(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Waste Management Operation")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_BRUJAH_ANTITRIBU)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.BRUJAH_ANTITRIBU)))
                .providedGameAction(StandardGameActions.wasteManagementReturn());
    }

    // =========================================================================
    // 8. 102155 — Watchtower: Chosen are Called
    // =========================================================================

    /**
     * Builds {@code Watchtower: Chosen are Called} ({@code 102155}): watchtower, cost 1 pool,
     * burn option, requires ready Seraph; use a master phase action to draw up to 3 cards (even
     * from an empty library, {@code [LSJ 20060620]}) and discard down to hand size afterward;
     * burns whenever another watchtower enters play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder watchtowerChosenAreCalled(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String name = "Watchtower: Chosen are Called";
        return CardBuilder.create(id)
                .name(name)
                .type(MasterCardHelpers.MASTER_TYPE)
                .watchtower()
                .poolCost(1)
                .burnOption()
                .gameAction(playWatchtower(1, null))
                .trigger(watchtowerBurnOnOtherEnterPlay(id, name))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":draw3")
                        .name("Watchtower: Chosen are Called: Draw 3 Cards")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledByPlayer(
                                game, provider, subject)
                                && subject instanceof PlayerView player
                                && player.masterActions() >= 1)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!isActivePermanentControlledByPlayer(game, card, av.controller())) {
                                return;
                            }
                            PlayerView ctrl = game.view().player(av.controllerId());
                            if (ctrl == null || ctrl.isOusted() || ctrl.masterActions() < 1) {
                                return;
                            }
                            ctrl.set(Attributes.MASTER_ACTIONS, Math.max(0, ctrl.masterActions() - 1));
                            int draws = Math.min(3, ctrl.library().size());
                            if (draws > 0) {
                                GameEventHandler.enqueueLibraryDraw(game, ctrl.id(), draws);
                            }
                            ctrl.set(Attributes.FRAGMENT_DISCARD_PENDING, true);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 9. 102156 — Watchtower: Four Ride Forth
    // =========================================================================

    /**
     * Builds {@code Watchtower: Four Ride Forth} ({@code 102156}): watchtower, cost 1 pool,
     * burn option, requires ready Seraph; lock during controller's discard phase to unlock any
     * ready Black Hand vampire; burns whenever another watchtower enters play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder watchtowerFourRideForth(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String name = "Watchtower: Four Ride Forth";
        return CardBuilder.create(id)
                .name(name)
                .type(MasterCardHelpers.MASTER_TYPE)
                .watchtower()
                .poolCost(1)
                .burnOption()
                .gameAction(playWatchtower(1, null))
                .trigger(watchtowerBurnOnOtherEnterPlay(id, name))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_bh")
                        .name("Watchtower: Four Ride Forth: Unlock Black Hand Vampire")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.DISCARD),
                                inWindow(GameWindow.DISCARD_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledByPlayer(
                                game, provider, subject)
                                && !lockedReadyBlackHandVampireIds(game).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a locked ready Black Hand vampire to unlock")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> lockedReadyBlackHandVampireIds(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!isUnlockedActivePermanentControlledByPlayer(game, card, av.controller())) {
                                return;
                            }
                            View bh = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isLockedReadyBlackHandVampire(game, v))
                                    .orElse(null);
                            if (bh == null) {
                                return;
                            }
                            card.set(Attributes.LOCKED, true);
                            bh.set(Attributes.LOCKED, false);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 10. 102158 — Watchtower: The Wolves Feed
    // =========================================================================

    /**
     * Builds {@code Watchtower: The Wolves Feed} ({@code 102158}): watchtower, cost 1 pool,
     * burn option, requires at least one Gehenna card in play and a ready Seraph; grants Black
     * Hand vampires {@code +1} stealth and optional {@code 2R} strike; allows controller to lock
     * a ready Black Hand vampire to cancel a Gehenna card as played (cost still paid,
     * {@code [RBK cancel-a-card]}); unlock-phase upkeep burns {@code max(1, Gehennas in play)}
     * pool or burns this card; burns whenever another watchtower enters play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder watchtowerTheWolvesFeed(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String name = "Watchtower: The Wolves Feed";
        String upkeepActionId = id + ":upkeep";
        return CardBuilder.create(id)
                .name(name)
                .type(MasterCardHelpers.MASTER_TYPE)
                .watchtower()
                .poolCost(1)
                .burnOption()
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
                        if (provider == null || host == null || provider.game() == null) {
                            return false;
                        }
                        Game game = provider.game();
                        return isActiveInPlayPermanent(game, provider)
                                && isReady().test(game, host)
                                && !host.isAnyContested()
                                && isVampire().test(game, host)
                                && isBlackHand().test(game, host);
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        int base = Conversions.toInteger(current.value());
                        return current.alter(String.valueOf(base + 1), "+1 stealth from " + name);
                    }
                })
                .combatEffect(CombatEffectDefinition.builder(id + ":strike_2r")
                        .duration(CombatEffectDuration.ROUND)
                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                id + ":strike_2r",
                                StrikeKind.SPECIAL,
                                2,
                                DamageType.NORMAL,
                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                false))
                        .build())
                .gameAction(playWatchtower(1, (game, subject) -> countGehennasInPlay(game) >= 1))
                .gameAction(GameActionDefinitionBuilder.create(upkeepActionId)
                        .name("Watchtower: The Wolves Feed: Unlock-Phase Upkeep")
                        .use()
                        .usable((game, subject) -> false)
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose whether to burn pool for Watchtower: The Wolves Feed or burn it")
                                .options(av -> {
                                    Game g = av.game();
                                    int cost = Math.max(1, countGehennasInPlay(g));
                                    PlayerView ctrl = g.hasView(av.controllerId())
                                            ? g.view().player(av.controllerId())
                                            : null;
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    if (ctrl != null && !ctrl.isOusted() && ctrl.pool() >= cost) {
                                        items.add(new ArgumentPromptSpec.OptionItem(
                                                OPTION_PAY, "Burn " + cost + " pool"));
                                    }
                                    items.add(new ArgumentPromptSpec.OptionItem(
                                            OPTION_BURN, "Burn Watchtower: The Wolves Feed"));
                                    return items;
                                })
                                .build())
                        .evaluate((game, av) -> av.provider().or(av::subject).ifPresent(wt -> {
                            if (!isActiveInPlayPermanent(game, wt)) {
                                return;
                            }
                            PlayerView ctrl = game.hasView(av.controllerId())
                                    ? game.view().player(av.controllerId())
                                    : null;
                            int cost = Math.max(1, countGehennasInPlay(game));
                            String choice = av.optionalString(Attributes.OPTION).orElse(OPTION_BURN);
                            if (OPTION_PAY.equalsIgnoreCase(choice)
                                    && ctrl != null
                                    && !ctrl.isOusted()
                                    && ctrl.pool() >= cost) {
                                StandardGameActions.payPool(game, ctrl, cost);
                                GameEventHandler.enqueueCheckGameState(game);
                            } else {
                                StandardGameActions.burnPermanentToAshHeap(game, wt);
                            }
                            game.reconcile();
                        })))
                .trigger(TriggerDefinitionBuilder.create(id + ":unlock_upkeep")
                        .name("Watchtower: The Wolves Feed: Unlock-Phase Upkeep Prompt")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .optional(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(wt -> isActiveInPlayPermanent(game, wt))
                                .filter(wt -> context.subjectId() != null
                                        && context.subjectId().equals(wt.controllerId()))
                                .ifPresent(wt -> {
                                    PlayerView ctrl = game.view().player(wt.controllerId());
                                    if (ctrl != null && !ctrl.isOusted()) {
                                        StandardGameActions.openFollowUpPrompt(
                                                game,
                                                upkeepActionId,
                                                ctrl.id(),
                                                wt.id(),
                                                null,
                                                Map.of(Attributes.PROVIDER, wt.id().toString()));
                                    }
                                })))
                .trigger(watchtowerBurnOnOtherEnterPlay(id, name))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_gehenna")
                        .name("Watchtower: The Wolves Feed: Lock Black Hand Vampire to Cancel Gehenna Card")
                        .use()
                        .cancelWindow()
                        .allowOutOfTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inWindow(GameWindow.CANCEL_WINDOW),
                                hasPriority(),
                                (game, subject) -> isGehennaBeingPlayed(game)))
                        .usable((game, provider, subject) -> isActivePermanentControlledByPlayer(
                                game, provider, subject)
                                && !readyUnlockedControlledBlackHandIds(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready unlocked Black Hand vampire to lock and cancel the Gehenna card")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> readyUnlockedControlledBlackHandIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(wt -> {
                            Optional<GameActionView> parentOpt = av.parent() != null
                                    ? Optional.of(av.parent())
                                    : game.view().currentGameAction().filter(ga -> !ga.id().equals(av.id()));
                            if (!isActivePermanentControlledByPlayer(game, wt, av.controller())
                                    || parentOpt.filter(MasterShard7StubHelpersWtoZ::isGehennaGameAction).isEmpty()) {
                                return;
                            }
                            UUID ctrlId = av.controllerId();
                            View bh = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isReadyUnlockedControlledBlackHand(game, v, ctrlId))
                                    .orElse(null);
                            if (bh == null) {
                                return;
                            }
                            bh.set(Attributes.LOCKED, true);
                            parentOpt.ifPresent(parent -> parent.set(Attributes.COST_STILL_PAID, true));
                            av.cancelParent();
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 11. 102166 — Week of Nightmares
    // =========================================================================

    /**
     * Builds {@code Week of Nightmares} ({@code 102166}): Ravnos Master, 0 cost, once per game;
     * enters with 10 nightmare counters; Ravnos get {@code +1} bleed, {@code +1} strength, and
     * cannot hunt normally; provides a once-per-turn {@code +1 stealth (D)} special hunt action
     * for Ravnos to steal hunt-value blood from another ready Ravnos (even if target has 0 blood,
     * {@code [LSJ 20050720-2]}); during each Methuselah's unlock phase, that Methuselah may move
     * 1 nightmare counter to a Ravnos; when counters reach 0, each Ravnos burns blood equal to
     * their nightmare counters or is burned, all nightmare counters are cleared, and this card
     * burns.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder weekOfNightmares(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String huntActionId = id + ":hunt";
        return CardBuilder.create(id)
                .name("Week of Nightmares")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_RAVNOS)
                .usesCounters(Attributes.NIGHTMARE_COUNTERS)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(allOf(
                                controlsReadyClan(Clan.RAVNOS),
                                (game, subject) -> !game.view().optionalBoolean(
                                        Attributes.WEEK_OF_NIGHTMARES_PLAYED, false)))
                        .evaluate((game, av) -> Optional.ofNullable(av.controller())
                                .ifPresent(player -> {
                                    game.view().set(Attributes.WEEK_OF_NIGHTMARES_PLAYED, true);
                                    StandardGameActions.putPlayedMasterInPlay(game, av, player);
                                    av.provider().ifPresent(card -> card.set(Attributes.NIGHTMARE_COUNTERS, 10));
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(huntActionId)
                        .name("Week of Nightmares: Steal 1 Blood from Another Ravnos")
                        .action(ActionDefinition.builder(huntActionId)
                                .hunt()
                                .directed(true)
                                .baseStealth(1)
                                .requiredClans(CLAN_RAVNOS)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    int want = actor.optionalInteger(Attributes.DISEASE_COUNTERS, 0) > 0
                                            ? 0
                                            : action.huntAmount();
                                    int stolen = (target != null
                                            && target.isInPlay()
                                            && !target.isAnyContested()
                                            && want > 0)
                                            ? Math.min(want, target.optionalInteger(Attributes.BLOOD, 0))
                                            : 0;
                                    if (stolen > 0) {
                                        StandardGameActions.payBlood(target, stolen);
                                        StandardGameActions.gainBloodCapped(actor, stolen);
                                        if (isVampire().test(game, actor)) {
                                            game.view().set(Attributes.XTC_HUNT_WINDOW_VAMP, actor.id());
                                        }
                                        game.view().fireTriggersNow(TriggerContext.huntBloodGained(
                                                actor.id(), action.id(), stolen));
                                    }
                                    game.view().fireTriggersNow(TriggerContext.huntResolved(
                                            actor.id(), action.id(), stolen));
                                })
                                .build())
                        .assignable(vampireOfClan(Clan.RAVNOS))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null
                                        && !subject.isAnyContested()
                                        && !subject.isUsedThisTurn(huntActionId)
                                        && !otherReadyRavnosIds(game, subject.id()).isEmpty()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose another ready Ravnos to steal blood from")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.READY)
                                .candidates(av -> av.subject()
                                        .map(actor -> otherReadyRavnosIds(av.game(), actor.id()))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, av) -> av.subject()
                                .ifPresent(actor -> actor.markUsedThisTurn(huntActionId))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_counter")
                        .name("Week of Nightmares: Move Nightmare Counter to a Ravnos")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isWeekOfNightmaresCounterMovable(
                                game, provider, subject))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a Ravnos to receive a nightmare counter")
                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> inPlayRavnosIds(av.game()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            if (!isWeekOfNightmaresCounterMovable(game, provider, av.controller())) {
                                return;
                            }
                            View target = av.optionalId(Attributes.TARGET_MINION)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isInPlayUncontestedRavnos(game, v))
                                    .orElse(null);
                            if (target == null) {
                                return;
                            }
                            String marker = game.view().optionalInteger(Attributes.ROUND, 1)
                                    + ":" + av.controllerId();
                            game.view().set(Attributes.WEEK_OF_NIGHTMARES_MOVED_TURN, marker);
                            int remaining = Math.max(
                                    0,
                                    provider.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0) - 1);
                            provider.set(Attributes.NIGHTMARE_COUNTERS, remaining);
                            target.set(
                                    Attributes.NIGHTMARE_COUNTERS,
                                    target.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0) + 1);
                            if (remaining <= 0) {
                                resolveWeekOfNightmaresDepletion(game, provider);
                            }
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 12. 102167 — Weeping Stone
    // =========================================================================

    /**
     * Builds {@code Weeping Stone} ({@code 102167}): unique location, cost 3 pool, {@code +1}
     * hand size, unlock-phase blood gain for a ready Black Hand vampire, burnable by any Banu
     * Haqim for 1 pool as a directed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder weepingStone(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Weeping Stone")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(3)
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(StandardGameActions.locationPlay(3, null))
                .providedGameAction(StandardGameActions.weepingStoneGainBlood())
                .providedGameAction(StandardGameActions.weepingStoneBurn());
    }

    // =========================================================================
    // 13. 102176 — Whispers of the Nictuku
    // =========================================================================

    /**
     * Builds {@code Whispers of the Nictuku} ({@code 102176}): unique Master, 0 cost; every
     * Nosferatu burns 1 additional blood to unlock during their controller's unlock phase; any
     * Methuselah may burn 1 pool and spend 4 transfers during their influence phase to burn this
     * card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder whispersOfTheNictuku(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Whispers of the Nictuku")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .gameAction(MasterCardHelpers.putInPlayMasterAction(0, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Whispers of the Nictuku: Burn 1 Pool and Spend 4 Transfers to Burn")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.INFLUENCE),
                                inWindow(GameWindow.INFLUENCE_PHASE),
                                isActivePlayer(),
                                noActiveGameAction(),
                                canPayPool(1),
                                (game, subject) -> subject instanceof PlayerView p && p.transfers() >= 4))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            if (!isActiveInPlayPermanent(game, card)) {
                                return;
                            }
                            PlayerView player = game.view().player(av.controllerId());
                            if (player == null || player.isOusted()
                                    || player.pool() < 1 || player.transfers() < 4) {
                                return;
                            }
                            StandardGameActions.payPool(game, player, 1);
                            player.set(Attributes.TRANSFERS, Math.max(0, player.transfers() - 4));
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            GameEventHandler.enqueueCheckGameState(game);
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 14. 102180 — Wider View
    // =========================================================================

    /**
     * Builds {@code Wider View} ({@code 102180}): trifle Master, cost 1 pool; spend 1 transfer
     * to draw 1 crypt card and remove an uncontrolled crypt card from the game; spend 4 transfers
     * to burn this card and gain 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder widerView(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Wider View")
                .type(MasterCardHelpers.MASTER_TYPE)
                .trifle()
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(canPayCardPool(1))
                        .evaluate((game, av) -> {
                            PlayerView player = av.controller().as(PlayerView.class);
                            StandardGameActions.putPlayedMasterInPlay(game, av, player);
                            av.subject().ifPresent(View::syncProvidedGameActions);
                        }))
                .gameAction(MasterLocationActions.widerViewRemoveUncontrolled())
                .providedGameAction(StandardGameActions.widerViewCycleCrypt())
                .providedGameAction(StandardGameActions.widerViewBurnForPool());
    }

    // =========================================================================
    // 15. 102189 — WMRH Talk Radio
    // =========================================================================

    /**
     * Builds {@code WMRH Talk Radio} ({@code 102189}): unique location, cost 1 pool; lock to give
     * a blocking minion (yours or another Methuselah's on your impulse) {@code +1} intercept,
     * burning 1 pool after action resolution if that minion does not block the action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder wmrhTalkRadio(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("WMRH Talk Radio")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, null))
                .providedGameAction(MasterLocationActions.wmrhIntercept())
                .providedGameAction(MasterLocationActions.wmrhInterceptOther());
    }

    // =========================================================================
    // 16. 102198 — XTC-Laced Blood
    // =========================================================================

    /**
     * Builds {@code XTC-Laced Blood} ({@code 102198}): out-of-turn Master (playable on own turn),
     * 0 cost; playable when a vampire successfully hunts ({@code [LSJ 20050720-2]}); attaches to
     * that vampire forcing mandatory hunts even at capacity; any vampire may burn this card as a
     * {@code +1 stealth (D)} action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder xtcLacedBlood(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String burnActionId = id + ":burn";
        return CardBuilder.create(id)
                .name("XTC-Laced Blood")
                .type(MasterCardHelpers.MASTER_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .masterOutOfTurnPlayableOnOwnTurn()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                noActiveGameAction(),
                                (game, subject) -> findXtcHuntWindowVampire(game).isPresent()))
                        .evaluate((game, av) -> findXtcHuntWindowVampire(game).ifPresentOrElse(
                                vamp -> {
                                    StandardGameActions.putPlayedMasterInPlay(game, av, vamp);
                                    av.provider()
                                            .or(() -> av.optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                                                    .filter(game::hasView)
                                                    .map(game::getView))
                                            .ifPresent(card -> {
                                                card.set(Attributes.MANDATORY_HUNT_ATTACHED, true);
                                                card.syncProvidedGameActions();
                                            });
                                    game.view().set(Attributes.XTC_HUNT_WINDOW_VAMP, (UUID) null);
                                    game.reconcile();
                                },
                                () -> StandardGameActions.discardPlayedMasterCard(game, av))))
                .providedGameAction(GameActionDefinitionBuilder.create(burnActionId)
                        .name("XTC-Laced Blood: Burn (+1 Stealth)")
                        .action(ActionDefinition.builder(burnActionId)
                                .directed(true)
                                .baseStealth(1)
                                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(card -> card.isInPlay() && !card.isAnyContested())
                                        .ifPresent(card -> {
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                            game.reconcile();
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(
                                isVampire(),
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && !subject.isAnyContested()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)));
    }

    // =========================================================================
    // 17. 102199 — Yawp Court
    // =========================================================================

    /**
     * Builds {@code Yawp Court} ({@code 102199}): unique Sabbat location, 0 cost; pre-referendum
     * combat intercept and end-of-combat environmental damage are handled by the action/combat
     * engine hooks.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder yawpCourt(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Yawp Court")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .gameAction(StandardGameActions.locationPlay(
                        0,
                        controlsMinionMatching(allOf(isReady(), isVampire(), hasSect(Sect.SABBAT)))));
    }

    // =========================================================================
    // 18. 102201 — Yoruba Shrine
    // =========================================================================

    /**
     * Builds {@code Yoruba Shrine} ({@code 102201}): unique Banu Haqim location, cost 1 pool;
     * lock as a directed action targeting a ready Banu Haqim you control is announced, or during
     * polling of a referendum choosing a ready Banu Haqim you control before votes/ballots are
     * cast, to unlock the acting minion and fail the action or referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder yorubaShrine(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Yoruba Shrine")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .location()
                .clan(CLAN_BANU_HAQIM)
                .poolCost(1)
                .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan(Clan.BANU_HAQIM)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_action")
                        .name("Yoruba Shrine: Lock to Fail Directed Action")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveAction(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                inActionState(
                                        ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                        ActionState.SELECT_BLOCKERS),
                                hasImpulse(),
                                (game, subject) -> subject != null
                                        && isYorubaActionEligible(game, subject.id())))
                        .usable(providerUnlockedControlledBySubject())
                        .evaluate((game, av) -> av.provider().ifPresent(shrine -> {
                            UUID ctrlId = av.controllerId();
                            if (!providerUnlockedControlledBySubject().test(game, shrine, av.controller())
                                    || !isYorubaActionEligible(game, ctrlId)) {
                                return;
                            }
                            shrine.set(Attributes.LOCKED, true);
                            game.view().currentAction().ifPresent(action -> {
                                action.actingMinion().set(Attributes.LOCKED, false);
                                action.failFromEffect();
                            });
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":fail_referendum")
                        .name("Yoruba Shrine: Lock to Fail Referendum")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveReferendum(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                inReferendumState(ReferendumState.POLLING),
                                hasImpulse(),
                                (game, subject) -> subject != null
                                        && isYorubaReferendumEligible(game, subject.id())))
                        .usable(providerUnlockedControlledBySubject())
                        .evaluate((game, av) -> av.provider().ifPresent(shrine -> {
                            UUID ctrlId = av.controllerId();
                            if (!providerUnlockedControlledBySubject().test(game, shrine, av.controller())
                                    || !isYorubaReferendumEligible(game, ctrlId)) {
                                return;
                            }
                            shrine.set(Attributes.LOCKED, true);
                            game.view().currentReferendum().ifPresent(ref -> {
                                ref.callingMinion().ifPresent(m -> m.set(Attributes.LOCKED, false));
                                ref.action()
                                        .map(ActionView::actingMinion)
                                        .ifPresent(m -> m.set(Attributes.LOCKED, false));
                                ref.failFromEffect();
                            });
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 19. 102207 — Zillah's Valley
    // =========================================================================

    /**
     * Builds {@code Zillah's Valley} ({@code 102207}): Master, cost 5 pool; add 4 blood to a
     * vampire in your uncontrolled region with capacity 8 or more.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder zillahsValley(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Zillah's Valley")
                .type(MasterCardHelpers.MASTER_TYPE)
                .poolCost(5)
                .gameAction(GameActionDefinitionBuilder.create()
                        .master()
                        .usable(canPayCardPool(5))
                        .usable(hasUncontrolledVampireMatching(hasMinCapacity(8)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a vampire in your uncontrolled region with capacity 8 or more")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.UNCONTROLLED)
                                .candidates(av -> av.game().views()
                                        .filter(v -> isControlledUncontrolledCap8Vampire(
                                                av.game(), v, av.controllerId()))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isControlledUncontrolledCap8Vampire(game, v, av.controllerId()))
                                    .ifPresent(target -> StandardGameActions.gainBlood(target, 4));
                            StandardGameActions.discardPlayedMasterCard(game, av);
                        }));
    }

    // =========================================================================
    // 20. 102211 — Zoning Board
    // =========================================================================

    /**
     * Builds {@code Zoning Board} ({@code 102211}): unique Master, cost 1 pool; once per
     * controller's master phase choose a location controlled by another Methuselah; until the end
     * of controller's minion phase any minion can move that location to its owner's library as a
     * directed action (shuffling owner's library and granting that controller pool equal to its
     * printed pool cost); any vampire can call a {@code +1 stealth} referendum to burn this card;
     * controller can lock this card to cast 1 direct vote in that referendum.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder zoningBoard(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        String bounceActionId = id + ":bounce_location";
        String burnRefId = id + ":burn_referendum";
        return CardBuilder.create(id)
                .name("Zoning Board")
                .type(MasterCardHelpers.MASTER_TYPE)
                .unique()
                .poolCost(1)
                .referendumDefinition(MasterCardHelpers.referendumBurnMasterDef(burnRefId, 0))
                .gameAction(MasterCardHelpers.putInPlayMasterAction(1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":choose_location")
                        .name("Zoning Board: Choose Opponent's Location")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.MASTER),
                                inWindow(GameWindow.MASTER_PHASE),
                                isActivePlayer(),
                                noActiveGameAction()))
                        .usable((game, provider, subject) -> isActivePermanentControlledByPlayer(
                                game, provider, subject)
                                && !provider.isUsedThisTurn()
                                && !otherPlayersLocationIds(game, subject.id()).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a location controlled by another Methuselah")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> otherPlayersLocationIds(av.game(), av.controllerId()))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(board -> {
                            UUID ctrlId = av.controllerId();
                            if (!isActivePermanentControlledByPlayer(game, board, av.controller())
                                    || board.isUsedThisTurn()) {
                                return;
                            }
                            View loc = av.optionalId(Attributes.TARGET_CARD)
                                    .filter(game::hasView)
                                    .map(game::getView)
                                    .filter(v -> isOtherPlayersActiveLocation(v, ctrlId))
                                    .orElse(null);
                            if (loc == null) {
                                return;
                            }
                            board.set(Attributes.ZONING_BOARD_TARGET, loc.id());
                            board.markUsedThisTurn();
                            game.reconcile();
                        })))
                .providedGameAction(GameActionDefinitionBuilder.create(bounceActionId)
                        .name("Zoning Board: Move Chosen Location to Owner's Library")
                        .action(ActionDefinition.builder(bounceActionId)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View board = action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    View loc = action.targetCard()
                                            .or(() -> board != null
                                                    ? board.optionalId(Attributes.ZONING_BOARD_TARGET)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    : Optional.empty())
                                            .filter(v -> v.isInPlay() && !v.isAnyContested())
                                            .orElse(null);
                                    if (loc == null) {
                                        return;
                                    }
                                    int poolGrant = loc.optionalCard()
                                            .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST))
                                            .orElse(0);
                                    UUID locCtrlId = loc.controllerId();
                                    LibraryCardSupport.shuffleIntoOwnerLibrary(game, loc);
                                    if (poolGrant > 0 && locCtrlId != null && game.hasView(locCtrlId)) {
                                        PlayerView locCtrl = game.view().player(locCtrlId);
                                        if (locCtrl != null && !locCtrl.isOusted()) {
                                            locCtrl.set(Attributes.POOL, locCtrl.pool() + poolGrant);
                                        }
                                    }
                                    if (board != null) {
                                        board.set(Attributes.ZONING_BOARD_TARGET, (UUID) null);
                                    }
                                    game.reconcile();
                                }))
                        .assignable(isMinion())
                        .usable(allOf(
                                isMinion(),
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && !subject.isAnyContested()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)
                                && findZoningBoardTarget(game, provider).isPresent())
                        .evaluate((game, av) -> av.provider()
                                .flatMap(board -> findZoningBoardTarget(game, board))
                                .ifPresent(loc -> {
                                    av.set(Attributes.TARGET_CARD, loc.id());
                                    if (loc.controllerId() != null) {
                                        av.set(Attributes.TARGET_PLAYER, loc.controllerId());
                                    }
                                })))
                .providedGameAction(GameActionDefinitionBuilder.create(burnRefId)
                        .name("Zoning Board: Call Referendum to Burn (+1 Stealth)")
                        .action(ActionDefinition.builder(burnRefId)
                                .actionKind(ActionKind.POLITICAL)
                                .baseStealth(1)
                                .directed(false)
                                .referendumDefinitionId(burnRefId))
                        .assignable(isVampire())
                        .usable(allOf(
                                isVampire(),
                                isReadyAndUnlocked(),
                                (game, subject) -> subject != null && !subject.isAnyContested()))
                        .usable((game, provider, subject) -> isActiveInPlayPermanent(game, provider)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock_vote")
                        .name("Zoning Board: Lock for 1 Vote in Burn Referendum")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                hasActiveReferendum(),
                                inReferendumState(ReferendumState.POLLING),
                                hasImpulse(),
                                noActiveGameAction(),
                                notInWindow(GameWindow.CANCEL_WINDOW, GameWindow.PAY_COST),
                                (game, subject) -> isZoningBoardBurnReferendumPolling(game, burnRefId)))
                        .usable((game, provider, subject) -> isUnlockedActivePermanentControlledByPlayer(
                                game, provider, subject))
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.VOTE_SIDE, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose how to cast the 1 vote from Zoning Board")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(VoteSide.FOR.name(), "For"),
                                        new ArgumentPromptSpec.OptionItem(VoteSide.AGAINST.name(), "Against")))
                                .build())
                        .evaluate((game, av) -> av.provider().ifPresent(board -> {
                            if (!isUnlockedActivePermanentControlledByPlayer(game, board, av.controller())
                                    || !isZoningBoardBurnReferendumPolling(game, burnRefId)) {
                                return;
                            }
                            board.set(Attributes.LOCKED, true);
                            VoteSide side = VoteSide.valueOf(
                                    av.mandatoryString(Attributes.VOTE_SIDE).toUpperCase());
                            game.view().currentReferendum().ifPresent(ref -> ref.castDirectVotes(
                                    av.controllerId(), board.id(), side, 1));
                            game.reconcile();
                        })));
    }

    // =========================================================================
    // 21. 102212 — Zoo Hunting Ground
    // =========================================================================

    /**
     * Builds {@code Zoo Hunting Ground} ({@code 102212}): unique Gangrel hunting ground location,
     * cost 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder zooHuntingGround(String id) {
        Objects.requireNonNull(id, ERR_CARD_ID_NULL);
        return CardBuilder.create(id)
                .name("Zoo Hunting Ground")
                .type(MasterCardHelpers.MASTER_TYPE)
                .clan(CLAN_GANGREL)
                .poolCost(2)
                .unique()
                .location()
                .huntingGround()
                .gameAction(StandardGameActions.clanHuntingGroundPlay(CLAN_GANGREL, 2))
                .providedGameAction(StandardGameActions.huntingGroundGainBlood());
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static boolean isActiveInPlayPermanent(Game game, View provider) {
        return game != null
                && provider != null
                && provider.isInPlay()
                && !provider.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, provider);
    }

    private static boolean isActivePermanentControlledByPlayer(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && subject instanceof PlayerView player
                && player.id().equals(provider.controllerId());
    }

    private static boolean isUnlockedActivePermanentControlledByPlayer(Game game, View provider, View subject) {
        return isActivePermanentControlledByPlayer(game, provider, subject)
                && !provider.optionalBoolean(Attributes.LOCKED, false);
    }

    private static boolean isUnlockedActivePermanentControlledBySubject(Game game, View provider, View subject) {
        return isActiveInPlayPermanent(game, provider)
                && !provider.optionalBoolean(Attributes.LOCKED, false)
                && subject != null
                && provider.controllerId().equals(subject.controllerId());
    }

    private static boolean isInvestmentWithBlood(View view) {
        return view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && view.optionalCard().map(Card::isInvestment).orElse(false)
                && view.optionalInteger(Attributes.BLOOD, 0) >= 1;
    }

    private static List<UUID> investmentCardsWithBlood(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(MasterShard7StubHelpersWtoZ::isInvestmentWithBlood)
                .map(View::id)
                .toList();
    }

    private static List<UUID> warningSirensInterceptTargets(Game game) {
        if (game == null) {
            return List.of();
        }
        ActionView action = game.view().currentAction()
                .filter(ActionView::isDirected)
                .orElse(null);
        if (action == null) {
            return List.of();
        }
        return action.targetMinion()
                .or(() -> action.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView))
                .filter(v -> v.isInPlay() && !v.isAnyContested() && isMinion().test(game, v))
                .map(v -> List.of(v.id()))
                .orElse(List.of());
    }

    private static List<UUID> activeCombatantIds(Game game) {
        if (game == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return List.of();
        }
        List<UUID> ids = new ArrayList<>(2);
        for (UUID cid : List.of(combat.actingMinionId(), combat.defendingMinionId())) {
            if (cid != null && game.hasView(cid)) {
                View v = game.getView(cid);
                if (v.isInPlay() && !v.isAnyContested() && !ids.contains(cid)) {
                    ids.add(cid);
                }
            }
        }
        return ids;
    }

    private static boolean isWarsawUnlockActionEligible(Game game) {
        if (game == null) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null
                || action.isDirected()
                || action.optionalBoolean(Attributes.WARSAW_STATION_UNLOCK, false)) {
            return false;
        }
        ActionState state = action.state();
        boolean inWindow = state == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                || (state == ActionState.SELECT_BLOCKERS
                && action.blockAttempt() == 0
                && action.attachedEffects().isEmpty());
        if (!inWindow) {
            return false;
        }
        View actor = action.actingMinion();
        return actor != null
                && isVampire().test(game, actor)
                && hasClan(Clan.NOSFERATU).test(game, actor);
    }

    private static boolean isTorporNosferatu(Game game, View view) {
        return view != null
                && view.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                && !view.isAnyContested()
                && isVampire().test(game, view)
                && hasClan(Clan.NOSFERATU).test(game, view);
    }

    private static List<UUID> torporNosferatuIds(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isTorporNosferatu(game, v))
                .map(View::id)
                .toList();
    }

    private static GameActionDefinitionBuilder playWatchtower(
            int poolCost, BiPredicate<Game, View> extraRequirement) {
        GameActionDefinitionBuilder builder = GameActionDefinitionBuilder.create()
                .master()
                .assignable(isPlayer())
                .usable(canPayCardPool(poolCost))
                .usable(controlsMinionMatching(allOf(isReady(), isVampire(), isSeraph())));
        if (extraRequirement != null) {
            builder.usable(extraRequirement);
        }
        return builder.evaluate((game, av) -> {
            PlayerView ctrl = game.view().player(av.controllerId());
            View played = av.provider()
                    .or(() -> av.optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                            .filter(game::hasView)
                            .map(game::getView))
                    .orElse(null);
            MasterCardHelpers.burnOtherWatchtowers(game, played);
            StandardGameActions.putPlayedMasterInPlay(game, av, ctrl);
        });
    }

    private static TriggerDefinitionBuilder watchtowerBurnOnOtherEnterPlay(String id, String name) {
        return TriggerDefinitionBuilder.create(id + ":burn_on_watchtower_enter")
                .name(name + ": Burn If Another Watchtower Enters Play")
                .onCardEnterPlay()
                .subjectScope(TriggerSubjectScope.SELF)
                .matchSubject(false)
                .optional(false)
                .effect((game, trigger, context) -> trigger.source(game)
                        .filter(src -> src.isInPlay()
                                && context.subjectId() != null
                                && !src.id().equals(context.subjectId())
                                && game.hasView(context.subjectId()))
                        .filter(src -> {
                            View entering = game.getView(context.subjectId());
                            return MasterCardHelpers.isWatchtowerCard(entering)
                                    || entering.optionalCard().map(Card::isWatchtower).orElse(false);
                        })
                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src)));
    }

    private static boolean isLockedReadyBlackHandVampire(Game game, View view) {
        return view != null
                && !view.isAnyContested()
                && isReady().test(game, view)
                && isVampire().test(game, view)
                && isBlackHand().test(game, view)
                && view.optionalBoolean(Attributes.LOCKED, false);
    }

    private static List<UUID> lockedReadyBlackHandVampireIds(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isLockedReadyBlackHandVampire(game, v))
                .map(View::id)
                .toList();
    }

    private static int countGehennasInPlay(Game game) {
        if (game == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && v.optionalCard().map(Card::isGehenna).orElse(false))
                .count();
    }

    private static boolean isGehennaBeingPlayed(Game game) {
        if (game == null) {
            return false;
        }
        return game.view().currentGameAction()
                .filter(MasterShard7StubHelpersWtoZ::isGehennaGameAction)
                .isPresent();
    }

    private static boolean isGehennaGameAction(GameActionView ga) {
        return ga != null
                && ga.state() != GameActionState.CANCELLED
                && ga.provider().or(ga::subject)
                .flatMap(View::optionalCard)
                .map(Card::isGehenna)
                .orElse(false);
    }

    private static boolean isReadyUnlockedControlledBlackHand(Game game, View view, UUID controllerId) {
        return view != null
                && controllerId != null
                && !view.isAnyContested()
                && controllerId.equals(view.optionalId(Attributes.CONTROLLER).orElse(null))
                && isReadyAndUnlocked().test(game, view)
                && isVampire().test(game, view)
                && isBlackHand().test(game, view);
    }

    private static List<UUID> readyUnlockedControlledBlackHandIds(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isReadyUnlockedControlledBlackHand(game, v, controllerId))
                .map(View::id)
                .toList();
    }

    private static List<UUID> otherReadyRavnosIds(Game game, UUID actorId) {
        if (game == null || actorId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && !v.id().equals(actorId)
                        && isVampire().test(game, v)
                        && hasClan(Clan.RAVNOS).test(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isInPlayUncontestedRavnos(Game game, View view) {
        return view != null
                && view.isInPlay()
                && !view.isAnyContested()
                && isVampire().test(game, view)
                && hasClan(Clan.RAVNOS).test(game, view);
    }

    private static List<UUID> inPlayRavnosIds(Game game) {
        if (game == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isInPlayUncontestedRavnos(game, v))
                .map(View::id)
                .toList();
    }

    private static boolean isWeekOfNightmaresCounterMovable(Game game, View provider, View subject) {
        if (!isActiveInPlayPermanent(game, provider)
                || provider.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0) <= 0
                || subject == null) {
            return false;
        }
        String marker = game.view().optionalInteger(Attributes.ROUND, 1) + ":" + subject.id();
        if (marker.equals(game.view().optionalString(Attributes.WEEK_OF_NIGHTMARES_MOVED_TURN).orElse(null))) {
            return false;
        }
        return !inPlayRavnosIds(game).isEmpty();
    }

    private static void resolveWeekOfNightmaresDepletion(Game game, View provider) {
        game.views()
                .filter(v -> v.isInPlay()
                        && isVampire().test(game, v)
                        && hasClan(Clan.RAVNOS).test(game, v)
                        && v.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0) > 0)
                .toList()
                .forEach(ravnos -> {
                    int counters = ravnos.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0);
                    if (ravnos.optionalInteger(Attributes.BLOOD, 0) >= counters) {
                        StandardGameActions.payBlood(ravnos, counters);
                    } else {
                        game.queue().push(Events.changeMinionRegion(
                                ravnos.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                    }
                });
        game.views()
                .filter(v -> v.isInPlay() && v.optionalInteger(Attributes.NIGHTMARE_COUNTERS, 0) > 0)
                .toList()
                .forEach(v -> v.set(Attributes.NIGHTMARE_COUNTERS, (String) null));
        StandardGameActions.burnPermanentToAshHeap(game, provider);
    }

    private static Optional<View> findXtcHuntWindowVampire(Game game) {
        if (game == null) {
            return Optional.empty();
        }
        return game.view().optionalId(Attributes.XTC_HUNT_WINDOW_VAMP)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> v.isInPlay() && !v.isAnyContested() && isVampire().test(game, v));
    }

    private static boolean isYorubaActionEligible(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        return game.view().currentAction()
                .filter(ActionView::isDirected)
                .filter(a -> a.blockAttempt() == 0
                        && a.attachedEffects().stream()
                        .allMatch(e -> e.definition().isAsActionIsAnnounced()))
                .filter(a -> actionTargetsControlledReadyBanuHaqim(game, a, controllerId))
                .isPresent();
    }

    private static boolean actionTargetsControlledReadyBanuHaqim(Game game, ActionView action, UUID controllerId) {
        if (action.targetMinion().filter(v -> isControlledReadyBanuHaqim(game, v, controllerId)).isPresent()) {
            return true;
        }
        if (action.targetCard().filter(v -> isControlledReadyBanuHaqim(game, v, controllerId)).isPresent()) {
            return true;
        }
        if (action.optionalId(Attributes.TARGET_MINION)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> isControlledReadyBanuHaqim(game, v, controllerId))
                .isPresent()) {
            return true;
        }
        return action.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(v -> isControlledReadyBanuHaqim(game, v, controllerId))
                .isPresent();
    }

    private static boolean isYorubaReferendumEligible(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return false;
        }
        return game.view().currentReferendum()
                .filter(ref -> ref.castVotesFor() == 0
                        && ref.castVotesAgainst() == 0
                        && ref.ballotsFor() == 0
                        && ref.ballotsAgainst() == 0
                        && !ref.optionalBoolean(Attributes.AUTO_PASSED, false))
                .filter(ref -> referendumChoosesControlledReadyBanuHaqim(game, ref, controllerId))
                .isPresent();
    }

    private static boolean isControlledUncontrolledCap8Vampire(Game game, View view, UUID controllerId) {
        return view != null
                && controllerId != null
                && controllerId.equals(view.optionalId(Attributes.CONTROLLER).orElse(null))
                && view.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && isVampire().test(game, view)
                && hasMinCapacity(8).test(game, view);
    }

    private static boolean isOtherPlayersActiveLocation(View view, UUID controllerId) {
        return view != null
                && controllerId != null
                && view.isInPlay()
                && !view.isAnyContested()
                && view.optionalCard().map(Card::isLocation).orElse(false)
                && !controllerId.equals(view.optionalId(Attributes.CONTROLLER).orElse(null));
    }

    private static List<UUID> otherPlayersLocationIds(Game game, UUID controllerId) {
        if (game == null || controllerId == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> isOtherPlayersActiveLocation(v, controllerId))
                .map(View::id)
                .toList();
    }

    private static Optional<View> findZoningBoardTarget(Game game, View board) {
        if (game == null || board == null) {
            return Optional.empty();
        }
        return board.optionalId(Attributes.ZONING_BOARD_TARGET)
                .filter(game::hasView)
                .map(game::getView)
                .filter(loc -> loc.isInPlay() && !loc.isAnyContested());
    }

    private static boolean isZoningBoardBurnReferendumPolling(Game game, String burnRefId) {
        if (game == null) {
            return false;
        }
        return game.view().currentReferendum()
                .filter(ref -> burnRefId.equals(ref.referendumDefinitionId()))
                .isPresent();
    }
}
