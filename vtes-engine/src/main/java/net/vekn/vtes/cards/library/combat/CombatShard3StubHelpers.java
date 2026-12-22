package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.standard.CombatContinuationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Arrays;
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
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Helper implementations for complex cards in Combat Shard 3 ({@link CombatCardsFtoL}).
 */
public final class CombatShard3StubHelpers {

    private static final String AYE_CARD_ID = "100120";
    private static final String UNLOCKED_NORMALLY_THIS_TURN = "unlockedNormallyThisTurn";

    private CombatShard3StubHelpers() {
    }

    // -------------------------------------------------------------------------
    // Fata Amria (100706)
    // -------------------------------------------------------------------------

    /**
     * Attaches the played {@code Fata Amria} ({@code 100706}) source card to {@code target}
     * in play during combat strike resolution, transferring control to {@code target}'s controller
     * and syncing its provided unlock-phase burn action.
     *
     * @param game    the current game instance
     * @param striker the striking vampire view
     * @param source  the strike source view (effect or card)
     * @param target  the opposing vampire view receiving {@code Fata Amria}
     */
    public static void attachFataAmriaInCombat(Game game, View striker, View source, View target) {
        if (game == null || striker == null || target == null || !isVampire().test(game, target)) {
            return;
        }
        View cardView = CombatCardHelpers.resolveCardFromStrikeSource(game, source);
        if (cardView == null) {
            return;
        }
        cardView.moveTo(Region.IN_PLAY);
        cardView.set(Attributes.CONTROLLER, target.controllerId());
        target.attachView(cardView);
        cardView.syncProvidedGameActions();
        target.reconcile();
        game.view().player(striker.controllerId()).reconcile();
        if (!Objects.equals(striker.controllerId(), target.controllerId())) {
            game.view().player(target.controllerId()).reconcile();
        }
        game.reconcile();
    }

    /**
     * Returns {@code true} if {@code host}'s controller may burn an attached {@code Fata Amria}
     * ({@code 100706}) during their unlock phase instead of unlocking as normal
     * ({@code [LSJ 20010814-3]} {@code [LSJ 20020109]}): allowed even if already unlocked,
     * disallowed if the vampire would not unlock as normal (e.g., Infernal, Sensory Deprivation,
     * stun counters, skip-next-unlock, or no-unlock-in-torpor).
     *
     * @param game     the current game instance
     * @param provider the in-play {@code Fata Amria} card view
     * @param subject  the active controller {@link PlayerView}
     * @return {@code true} when {@code Fata Amria} can be burned instead of unlocking
     */
    public static boolean canBurnFataAmriaInsteadOfUnlocking(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isContested()) {
            return false;
        }
        View host = provider.attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .orElse(null);
        if (host == null || !host.isInPlay() || !subject.id().equals(host.controllerId())) {
            return false;
        }
        if (host.isUsedThisTurn("100706:unlock_burn")) {
            return false;
        }
        if (host.booleanValue(Card.INFERNAL, false).value()
                || host.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value() > 0
                || host.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)
                || host.optionalInteger(Attributes.STUN_COUNTERS, 0) > 0) {
            return false;
        }
        return !(host.region() == Region.TORPOR
                && host.integerValue(Attributes.NO_UNLOCK_IN_TORPOR, 0).value() > 0);
    }

    /**
     * Resolves {@code Fata Amria}'s ({@code 100706}) unlock-phase burn action: if the attached
     * vampire was locked (or unlocked normally earlier this turn), it stays locked; if it was
     * already unlocked entering the unlock phase, it remains unlocked ({@code [LSJ 20010814-3]}).
     *
     * @param game the current game instance
     * @param av   the resolving {@link GameActionView}
     */
    public static void resolveFataAmriaBurnInsteadOfUnlocking(Game game, GameActionView av) {
        av.provider().ifPresent(provider -> {
            provider.attachedToId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .ifPresent(host -> {
                        boolean unlockedNormally = host.optionalBoolean(UNLOCKED_NORMALLY_THIS_TURN, false);
                        boolean currentlyLocked = host.optionalBoolean(Attributes.LOCKED, false);
                        if (unlockedNormally || currentlyLocked) {
                            host.set(Attributes.LOCKED, true);
                            host.set(UNLOCKED_NORMALLY_THIS_TURN, (String) null);
                        }
                        host.markUsedThisTurn("100706:unlock_burn");
                    });
            StandardGameActions.burnPermanentToAshHeap(game, provider);
            game.reconcile();
        });
    }

    // -------------------------------------------------------------------------
    // Fear of the Void Below (100711)
    // -------------------------------------------------------------------------

    /**
     * Schedules the next round of {@code combat} to default to {@link CombatRange#LONG} without
     * skipping {@link CombatStep#DETERMINE_RANGE}, unless a higher-priority next-round range lock
     * (such as {@code Immortal Grapple [POT]} or {@code Neutral Guard}) is already set.
     *
     * @param combat the active combat view
     */
    public static void applyFearOfTheVoidNextRoundLong(CombatView combat) {
        if (combat == null) {
            return;
        }
        boolean hasExistingLock = combat.optionalString(Attributes.NEXT_ROUND_RANGE_LOCK)
                .filter(s -> !s.isBlank())
                .isPresent();
        if (!hasExistingLock && !combat.optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false)) {
            combat.setNextRoundRangeLock(CombatRange.LONG, false);
        }
    }

    /**
     * Resolves {@code Fear of the Void Below [DAI]} ({@code 100711}) during normal strike
     * resolution: discards 1 random card from the opposing minion's controller's hand, updates
     * hand/ash-heap indices, reconciles, and enqueues replacement draw.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached combat effect view
     */
    public static void resolveFearOfTheVoidRandomDiscard(
            Game game, CombatView combat, CombatEffectView eff) {
        if (combat.strikePass() != 0) {
            return;
        }
        eff.subjectId().ifPresent(sid -> {
            UUID oppId = combat.opposingMinionId(sid);
            if (oppId == null) {
                return;
            }
            PlayerView oppCtrl = game.view().player(combat.controllerOf(oppId));
            List<CardView> hand = oppCtrl.hand();
            if (!hand.isEmpty()) {
                CardView victim = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                CombatShard2StubHelpers.discardAndReplaceHandCards(game, oppCtrl, List.of(victim));
            }
        });
    }

    // -------------------------------------------------------------------------
    // Fire in the Blood (100734)
    // -------------------------------------------------------------------------

    /**
     * Builds the dynamic round-scaling strength {@link AttributeEffect} for
     * {@code Fire in the Blood [POT]} ({@code 100734}): grants {@code +1} strength in the round
     * it was played and increases by {@code +1} on each subsequent round (never mid-round during
     * {@link CombatStep#END_OF_ROUND}).
     *
     * @return dynamic scaling {@link AttributeEffect}
     */
    public static AttributeEffect fireInTheBloodScalingStrength() {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                int playedRound = host != null ? host.optionalInteger(Attributes.PLAYED_ROUND, 1) : 1;
                int currentRound = host != null
                        ? host.game().view().currentCombat().map(CombatView::round).orElse(playedRound)
                        : playedRound;
                int bonus = Math.max(1, (currentRound - playedRound) + 1);
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + bonus), "Fire in the Blood (+" + bonus + ")");
            }
        };
    }

    // -------------------------------------------------------------------------
    // Flow Within the Mountain (100751) & Form of Mist (100771)
    // -------------------------------------------------------------------------

    /**
     * Returns {@code true} if {@code striker} is legally eligible to continue a blocked parent
     * action "as if unblocked" after combat ends ({@code [RTR 19970630]}, {@code [ANK 20250613-2]},
     * {@code [LSJ 20070808-1]}).
     *
     * @param game    the current game instance
     * @param combat  the active combat view
     * @param striker the acting vampire attempting to continue
     * @return {@code true} when continuation is legal
     */
    public static boolean canContinueBlockedAction(Game game, CombatView combat, View striker) {
        if (game == null || combat == null || striker == null) {
            return false;
        }
        if (!combat.isActingMinion(striker.id())) {
            return false;
        }
        if (CombatContinuationActions.hasQueuedCombat(game)
                || game.view().optionalBoolean("queuedCombatAfterAction", false)) {
            return false;
        }
        ActionView action = combat.parentAction().orElse(null);
        if (action == null
                || !striker.id().equals(action.actingMinionId())
                || action.outcome().orElse(null) != ActionOutcome.BLOCKED) {
            return false;
        }
        // [LSJ 20070808-1]: If the action came from an action card, that card must still be in
        // the Ash Heap (or Limbo/In-Play if not yet moved); if removed from Ash Heap it cannot continue.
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

    /**
     * Resolves {@code Flow Within the Mountain [VIS]} ({@code 100751}): marks the blocked parent
     * action to continue as if unblocked only when {@link #canContinueBlockedAction} holds.
     *
     * @param game    the current game instance
     * @param combat  the active combat view
     * @param striker the striking vampire view
     */
    public static void resolveFlowWithinMountainSuperior(Game game, CombatView combat, View striker) {
        if (canContinueBlockedAction(game, combat, striker)) {
            combat.setContinueActionAfterCombat(true);
        }
    }

    /**
     * Resolves {@code Form of Mist [PRO]} ({@code 100771}): checks {@link #canContinueBlockedAction}
     * and raw blood availability, setting {@link Attributes#FORM_OF_MIST_CONTINUE_PENDING} when
     * continuing immediately or stamping {@link Attributes#FORM_OF_MIST_SUP_STRIKER} when eligible
     * to decide after combat ends.
     *
     * @param game     the current game instance
     * @param combat   the active combat view
     * @param striker  the striking vampire view
     * @param source   the strike source view
     * @param declared the declared strike
     * @param opposing the opposing declared strike
     */
    public static void resolveFormOfMistSuperior(
            Game game,
            CombatView combat,
            View striker,
            View source,
            DeclaredStrike declared,
            DeclaredStrike opposing) {
        if (combat == null || striker == null || declared == null) {
            return;
        }
        boolean canContinue = canContinueBlockedAction(game, combat, striker);
        if (declared.continueActionAfterCombat()) {
            if (canContinue && striker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                combat.set(Attributes.FORM_OF_MIST_CONTINUE_PENDING, true);
            } else {
                combat.setContinueActionAfterCombat(false);
            }
        } else if (canContinue) {
            combat.set(Attributes.FORM_OF_MIST_SUP_STRIKER, striker.id());
        }
    }

    // -------------------------------------------------------------------------
    // Forearm Block (100763)
    // -------------------------------------------------------------------------

    /**
     * Applies {@code Forearm Block}'s ({@code 100763}) mandatory pre-damage prevention of up to 2
     * damage from the opposing minion's next hand strike in the same round (including a
     * currently-resolving hand strike), with no carryover ({@code [ANK 20200318]} {@code [RTR 20041202]}).
     *
     * @param combat the active combat view
     * @param eff    the attached {@code Forearm Block} combat effect view
     */
    public static void applyForearmBlockPrevention(CombatView combat, CombatEffectView eff) {
        if (combat == null || eff == null) {
            return;
        }
        if (combat.round() != eff.optionalInteger(Attributes.PLAYED_ROUND, 1)) {
            return;
        }
        if (!"resolved".equals(eff.optionalString(Attributes.OPTION).orElse(""))
                || eff.isUsedInCombatRound("forearm_block_used")) {
            return;
        }
        UUID sid = eff.subjectId().orElse(null);
        if (sid == null) {
            return;
        }
        int remainingBudget = 2;
        boolean matchedHandStrike = false;
        for (DamagePacket p : combat.pendingDamagePackets()) {
            if (sid.equals(p.targetMinionId())
                    && p.sourceKind() == DamageSourceKind.MINION
                    && p.fromHandStrike()
                    && !p.unpreventable()
                    && p.remaining() > 0) {
                matchedHandStrike = true;
                if (remainingBudget > 0) {
                    int take = Math.min(remainingBudget, p.remaining());
                    combat.applyPreDamagePrevention(p.packetId(), take);
                    remainingBudget -= take;
                }
            }
        }
        if (matchedHandStrike) {
            eff.markUsedInCombatRound("forearm_block_used");
        }
    }

    // -------------------------------------------------------------------------
    // Variable X blood costs: Fractura (100783), Hidden Strength (100918),
    // Groaning Corpse (100859), Loving Agony (101128)
    // -------------------------------------------------------------------------

    /**
     * Computes the maximum affordable {@code X} for a combat card with printed blood cost
     * {@code "X"} (accounting for cost modifiers via {@link CardCostCalculator}, per
     * {@code [LSJ 19970224]}).
     *
     * @param game        the current game instance
     * @param av          the initializing {@link GameActionView}
     * @param cardId      KRCG card ID
     * @param effectLevel {@link Attributes#EFFECT_LEVEL_INFERIOR} or {@link Attributes#EFFECT_LEVEL_SUPERIOR}
     * @return maximum non-negative {@code X} affordable by the subject
     */
    public static int maxVariableBloodX(
            Game game, GameActionView av, String cardId, String effectLevel) {
        View subject = av.subject().orElse(null);
        if (game == null || subject == null) {
            return 0;
        }
        int availBlood = subject.optionalInteger(Attributes.BLOOD, 0);
        Card card = game.cards().byId(cardId);
        View provider = av.provider().orElse(null);
        PlayerView controller = game.view().player(subject.controllerId());
        // Check effective blood cost at X = availBlood + 10 (upper bound covering cost reductions).
        int upper = availBlood + 10;
        int best = 0;
        for (int x = 0; x <= upper; x++) {
            int effCost = CardCostCalculator.effectiveCost(new CostContext(
                    game, card, provider, GameActionType.COMBAT, subject, controller, effectLevel,
                    0, 0, x, 0)).bloodCost();
            if (effCost <= availBlood) {
                best = x;
            } else {
                break;
            }
        }
        return best;
    }

    /**
     * Tests whether {@code subject} can afford playing {@code cardId} with {@code printedBloodCost}
     * (reduced by {@link CardCostCalculator}) plus an additional non-reducible {@code extraRawBlood}
     * effect burn ({@code [ANK 20210226]}).
     *
     * @param game             the current game instance
     * @param subject          the vampire paying the costs
     * @param cardId           KRCG card ID
     * @param printedBloodCost printed card blood cost
     * @param effectLevel      discipline level string
     * @param extraRawBlood    non-reducible raw blood burned by card effect
     * @return {@code true} when {@code subject} has enough blood for both
     */
    public static boolean canPayCardCostPlusRawBlood(
            Game game,
            View subject,
            String cardId,
            int printedBloodCost,
            String effectLevel,
            int extraRawBlood) {
        if (game == null || subject == null) {
            return false;
        }
        Card card = game.cards().byId(cardId);
        PlayerView controller = game.view().player(subject.controllerId());
        int effCardCost = CardCostCalculator.effectiveCost(new CostContext(
                game, card, null, GameActionType.COMBAT, subject, controller, effectLevel,
                printedBloodCost, 0, 0, 0)).bloodCost();
        return subject.optionalInteger(Attributes.BLOOD, 0) >= effCardCost + extraRawBlood;
    }

    /**
     * Builds the {@link Attributes#AMOUNT} numeric argument for {@code Fractura} ({@code 100783}).
     *
     * @param allowZero {@code true} for {@code [STR]} (may pay 0 just for +1 strength), {@code false} for {@code [str]}
     * @return configured {@link NumberRangeArgument}
     */
    public static NumberRangeArgument fracturaXBloodArgument(boolean allowZero) {
        String level = allowZero ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR;
        int floor = allowZero ? 0 : 1;
        return NumberRangeArgument.builder(Attributes.AMOUNT)
                .description("Choose X blood to spend for X limited additional hand strikes")
                .min(floor)
                .max(av -> Math.max(floor, maxVariableBloodX(av.game(), av, "100783", level)))
                .unit("blood")
                .build();
    }

    /**
     * Tests whether {@code subject} can afford the minimum legal {@code X} for {@code Fractura}
     * ({@code X = 0} at superior, {@code X = 1} effective cost at basic).
     *
     * @param game     the current game instance
     * @param subject  the vampire playing {@code Fractura}
     * @param superior {@code true} for {@code [STR]}, {@code false} for {@code [str]}
     * @return {@code true} when affordable
     */
    public static boolean canPayFracturaMinCost(Game game, View subject, boolean superior) {
        if (game == null || subject == null) {
            return false;
        }
        if (superior) {
            return true;
        }
        Card card = game.cards().byId("100783");
        PlayerView controller = game.view().player(subject.controllerId());
        int effCost = CardCostCalculator.effectiveCost(new CostContext(
                game, card, null, GameActionType.COMBAT, subject, controller,
                Attributes.EFFECT_LEVEL_INFERIOR, 0, 0, 1, 0)).bloodCost();
        return subject.optionalInteger(Attributes.BLOOD, 0) >= effCost;
    }

    /**
     * Attaches {@code Fractura} ({@code 100783}): grants {@code X} limited additional strikes for
     * the current round and attaches {@code COMBAT}-duration strike-grant sub-effects ({@code 1}
     * limited + {@code X - 1} extra) so every subsequent round automatically receives {@code X}
     * limited additional strikes at round start.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Fractura} combat effect view
     */
    public static void attachFractura(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            int x = Math.max(0, eff.optionalInteger(Attributes.AMOUNT, 0));
            eff.set(Attributes.COUNTERS, x);
            if (x > 0) {
                if (combat.canGainLimitedAdditionalStrike(sid)) {
                    combat.addLimitedAdditionalStrikes(sid, x);
                }
                CombatCardHelpers.attachCombatSubEffect(
                        game, combat, "100783:lim", CombatEffectDuration.COMBAT, sid, -1);
                for (int i = 1; i < x; i++) {
                    CombatCardHelpers.attachCombatSubEffect(
                            game, combat, "100783:extra", CombatEffectDuration.COMBAT, sid, -1);
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // Free Fight (100789)
    // -------------------------------------------------------------------------

    /**
     * Lists ready, unlocked, uncontested same-circle Blood Brothers controlled by {@code subject}'s
     * controller (excluding {@code subject}).
     *
     * @param game    the current game instance
     * @param subject the Blood Brother playing {@code Free Fight}
     * @return eligible same-circle Blood Brother {@link View}s
     */
    public static List<View> eligibleSameCircleBloodBrothers(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay()
                        && !v.isContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReadyAndUnlocked().test(game, v)
                        && hasClan(Clan.BLOOD_BROTHER).test(game, v)
                        && ActionModifier.sameBloodBrotherCircleForSanguinus(subject, v))
                .toList();
    }

    /**
     * Builds the multi-select argument for {@code Free Fight} ({@code 100789}) allowing the player
     * to lock any number of ready unlocked members of the same circle.
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument freeFightCircleArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose any number of ready unlocked same-circle Blood Brothers to lock")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .minSelections(av -> 0)
                .maxSelections(av -> av.subject()
                        .map(s -> eligibleSameCircleBloodBrothers(av.game(), s).size())
                        .orElse(0))
                .candidates(av -> av.subject()
                        .map(s -> eligibleSameCircleBloodBrothers(av.game(), s).stream()
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Attaches {@code Free Fight} ({@code 100789}): locks the acting Blood Brother and each chosen
     * ready unlocked same-circle Blood Brother, records {@link Attributes#FREE_FIGHT_PARTICIPANTS}
     * and {@link Attributes#FREE_FIGHT_CONTROLLER}, moves the card into play attached to the
     * combatant so {@code 100789:swap} is available, and at {@code [SAN]} grants 1 current-round
     * optional press to each locked Blood Brother ({@code [TOM 19960521]}).
     *
     * @param game     the current game instance
     * @param combat   the active combat view
     * @param eff      the attached {@code Free Fight} effect view
     * @param superior {@code true} for {@code [SAN]}, {@code false} for {@code [san]}
     */
    public static void attachFreeFight(
            Game game, CombatView combat, CombatEffectView eff, boolean superior) {
        eff.subjectId().ifPresent(sid -> {
            View self = game.getView(sid);
            self.set(Attributes.LOCKED, true);
            Set<UUID> participants = new LinkedHashSet<>();
            participants.add(sid);
            String raw = eff.optionalString(Attributes.TARGET_MINION).orElse("");
            for (String token : raw.split(",")) {
                String trimmed = token.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    UUID cid = UUID.fromString(trimmed);
                    if (game.hasView(cid)) {
                        View bb = game.getView(cid);
                        if (bb.isInPlay()
                                && !bb.isContested()
                                && !bb.id().equals(sid)
                                && Objects.equals(bb.controllerId(), self.controllerId())
                                && isReadyAndUnlocked().test(game, bb)
                                && hasClan(Clan.BLOOD_BROTHER).test(game, bb)
                                && ActionModifier.sameBloodBrotherCircleForSanguinus(self, bb)) {
                            bb.set(Attributes.LOCKED, true);
                            participants.add(bb.id());
                        }
                    }
                } catch (IllegalArgumentException ignored) {
                    // Ignore non-UUID tokens
                }
            }
            combat.set(Attributes.FREE_FIGHT_PARTICIPANTS,
                    String.join(",", participants.stream().map(UUID::toString).toList()));
            combat.set(Attributes.FREE_FIGHT_CONTROLLER, self.controllerId());

            eff.optionalId(Attributes.SOURCE_CARD)
                    .filter(game::hasView)
                    .map(game::getView)
                    .ifPresent(card -> {
                        card.moveTo(Region.IN_PLAY);
                        card.set(Attributes.CONTROLLER, self.controllerId());
                        self.attachView(card);
                        card.syncProvidedGameActions();
                        self.reconcile();
                        game.view().player(self.controllerId()).reconcile();
                    });

            if (superior) {
                for (UUID pid : participants) {
                    CombatCardHelpers.attachCombatSubEffect(
                            game, combat, "100789:press", CombatEffectDuration.ROUND, pid, 1);
                }
            }
            game.reconcile();
        });
    }

    /**
     * Lists ready, uncontested {@code Free Fight} participants eligible to swap in for
     * {@code currentCombatantId}.
     *
     * @param game               the current game instance
     * @param combat             the active combat view
     * @param currentCombatantId the controller's current combatant UUID
     * @return list of ready participant UUIDs excluding {@code currentCombatantId}
     */
    public static List<UUID> eligibleFreeFightSwapTargets(
            Game game, CombatView combat, UUID currentCombatantId) {
        if (game == null || combat == null || currentCombatantId == null) {
            return List.of();
        }
        String raw = combat.optionalString(Attributes.FREE_FIGHT_PARTICIPANTS).orElse("");
        if (raw.isBlank()) {
            return List.of();
        }
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                UUID pid = UUID.fromString(trimmed);
                if (!pid.equals(currentCombatantId) && game.hasView(pid)) {
                    View v = game.getView(pid);
                    if (isReady().test(game, v) && !v.isContested()) {
                        result.add(pid);
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed tokens
            }
        }
        return result;
    }

    /**
     * Tests whether {@code Free Fight}'s ({@code 100789}) combatant-swap ability is currently
     * usable: once per round before range is determined, OR whenever the controller's combatant
     * is leaving the ready region.
     *
     * @param game     the current game instance
     * @param provider the in-play {@code Free Fight} card view
     * @param subject  the current combatant Blood Brother view
     * @return {@code true} when a swap is legal
     */
    public static boolean canUseFreeFightSwap(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay() || provider.isContested()) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return false;
        }
        if (!combat.optionalId(Attributes.FREE_FIGHT_CONTROLLER)
                .map(subject.controllerId()::equals)
                .orElse(false)) {
            return false;
        }
        if (eligibleFreeFightSwapTargets(game, combat, subject.id()).isEmpty()) {
            return false;
        }
        boolean leavingReady = !combat.isCombatantReadyAndStaying(subject.id());
        boolean beforeRangeUnused = combat.step() == CombatStep.BEFORE_RANGE
                && combat.optionalInteger(Attributes.FREE_FIGHT_SWAPPED_ROUND, 0) != combat.round();
        return leavingReady || beforeRangeUnused;
    }

    /**
     * Builds the target selection argument for {@code Free Fight}'s ({@code 100789}) swap ability.
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument freeFightSwapArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ready Blood Brother from Free Fight to become the combatant")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> {
                    CombatView combat = av.game().view().currentCombat().orElse(null);
                    View subject = av.subject().orElse(null);
                    if (combat == null || subject == null) {
                        return List.of();
                    }
                    return eligibleFreeFightSwapTargets(av.game(), combat, subject.id());
                })
                .build();
    }

    /**
     * Resolves {@code Free Fight}'s ({@code 100789}) combatant swap: replaces the controller's
     * combatant slot on {@code combat} with the chosen ready Blood Brother, moves the in-play
     * {@code Free Fight} card onto the new combatant, and records the swap round if used before
     * range.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the swap effect view carrying {@link Attributes#TARGET_MINION}
     */
    public static void resolveFreeFightSwap(Game game, CombatView combat, CombatEffectView eff) {
        UUID oldId = eff.subjectId().orElse(null);
        UUID newId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (oldId == null || newId == null || !combat.isCombatant(oldId) || !game.hasView(newId)) {
            return;
        }
        if (!eligibleFreeFightSwapTargets(game, combat, oldId).contains(newId)) {
            return;
        }
        if (combat.isActingMinion(oldId)) {
            combat.set(Attributes.ACTING_MINION, newId);
        } else {
            combat.set(Attributes.DEFENDING_MINION, newId);
        }
        if (combat.step() == CombatStep.BEFORE_RANGE) {
            combat.set(Attributes.FREE_FIGHT_SWAPPED_ROUND, combat.round());
        }
        View newCombatant = game.getView(newId);
        eff.optionalId(Attributes.SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .ifPresent(card -> {
                    card.attachedTo().ifPresent(prev -> prev.detachView(card));
                    newCombatant.attachView(card);
                    card.syncProvidedGameActions();
                });
        combat.reconcile();
        game.reconcile();
    }

    /**
     * Burns the in-play {@code Free Fight} ({@code 100789}) card at end of combat.
     *
     * @param game the current game instance
     * @param eff  the attached {@code Free Fight} effect view
     */
    public static void cleanupFreeFightOnCombatEnd(Game game, CombatEffectView eff) {
        eff.optionalId(Attributes.SOURCE_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
    }

    // -------------------------------------------------------------------------
    // Gemini's Mirror (100814)
    // -------------------------------------------------------------------------

    /**
     * Resolves {@code Gemini's Mirror [OBF]} ({@code 100814}) during {@code onDamageQueued}:
     * flips a coin once per incoming opposing strike (ignoring {@code NONE}, {@code DODGE}, and
     * {@code COMBAT_ENDS}). On tails, negates all strike damage packets targeting the vampire
     * (even unpreventable packets, leaving equipment/retainers unprotected per
     * {@code [LSJ 20031118]}) and clears {@link RegionChangeCause#CARD_EFFECT} pending region
     * changes on the vampire; on heads, ends the effect.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Gemini's Mirror [OBF]} combat effect view
     */
    public static void applyGeminisMirrorOnDamageQueued(
            Game game, CombatView combat, CombatEffectView eff) {
        if (eff.optionalBoolean(Attributes.OPTION, false)) {
            return;
        }
        UUID sid = eff.subjectId().orElse(null);
        if (sid == null || !combat.isCombatant(sid)) {
            return;
        }
        UUID oppId = combat.opposingMinionId(sid);
        DeclaredStrike oppStrike = combat.declaredStrike(oppId).orElse(null);
        boolean hasIncomingMinionPacket = combat.pendingDamagePackets().stream()
                .anyMatch(p -> sid.equals(p.targetMinionId())
                        && p.sourceKind() == DamageSourceKind.MINION
                        && p.remaining() > 0);
        boolean oppOffensiveStrike = oppStrike != null
                && oppStrike.kind() != StrikeKind.NONE
                && oppStrike.kind() != StrikeKind.DODGE
                && oppStrike.kind() != StrikeKind.COMBAT_ENDS;
        if (!hasIncomingMinionPacket && !oppOffensiveStrike) {
            return;
        }
        // Distinguish First Strike vs normal pass via packet sequence / pass key so we flip once per strike.
        boolean oppFirstStrike = oppStrike != null && oppStrike.firstStrike();
        String passKey = "gm_pass_" + combat.strikePass() + "_" + (oppFirstStrike ? "fs" : "n");
        if (eff.isUsedInCombatRound(passKey)) {
            return;
        }
        eff.markUsedInCombatRound(passKey);
        boolean tails = ThreadLocalRandom.current().nextBoolean();
        if (tails) {
            List<DamagePacket> kept = new ArrayList<>();
            boolean removed = false;
            for (DamagePacket p : combat.pendingDamagePackets()) {
                if (sid.equals(p.targetMinionId()) && p.sourceKind() == DamageSourceKind.MINION) {
                    removed = true;
                } else {
                    kept.add(p);
                }
            }
            if (removed) {
                combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(kept));
            }
            combat.pendingRegionChange(sid)
                    .filter(prc -> prc.cause() == RegionChangeCause.CARD_EFFECT)
                    .ifPresent(prc -> combat.removePendingRegionChange(sid));
        } else {
            eff.set(Attributes.OPTION, true);
        }
    }

    // -------------------------------------------------------------------------
    // Glaser Rounds (100836)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} currently has a declared gun strike in {@code RESOLVE_STRIKES}
     * that is at least the 2nd strike made with that gun this combat ({@code [RTR 19941109]}) and
     * has not yet had an Ammo card played on it this combat (including canceled ammo plays).
     *
     * @param game    the current game instance
     * @param subject the minion playing {@code Glaser Rounds}
     * @return {@code true} when {@code Glaser Rounds} is usable
     */
    public static boolean hasGlaserEligibleGun(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .flatMap(c -> CombatCardHelpers.findSubjectGun(game, c, subject.id())
                        .filter(g -> c.gunStrikeCountThisCombat(g.id()) >= 2
                                && !c.hasCombatUsedAction("ammo:" + g.id())
                                && !c.hasPlayedCombatModeInCombat(subject.id(), "100836:ammo")))
                .isPresent();
    }

    /**
     * Attaches {@code Glaser Rounds} ({@code 100836}) to the declared gun and marks the 1-ammo
     * limit for that gun.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Glaser Rounds} effect view
     */
    public static void attachGlaserRounds(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> CombatCardHelpers.findSubjectGun(game, combat, sid).ifPresent(gun -> {
            combat.markCombatUsedAction("ammo:" + gun.id());
            eff.set(Attributes.TARGET_CARD, gun.id());
        }));
    }

    /**
     * Adds {@code +2} damage to every unbuffed pending damage packet queued by the {@code Glaser Rounds}
     * ({@code 100836}) gun across First Strikes, normal strikes, and additional strikes, preserving
     * all base damage properties ({@code [TOM 19960225]}).
     *
     * @param combat the active combat view
     * @param eff    the attached {@code Glaser Rounds} effect view
     */
    public static void applyGlaserRoundsOnDamageQueued(CombatView combat, CombatEffectView eff) {
        UUID wid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (wid == null) {
            return;
        }
        for (DamagePacket p : List.copyOf(combat.pendingDamagePackets())) {
            if ((wid.equals(p.weaponEntityId()) || wid.equals(p.sourceEntityId()))
                    && p.initialAmount() > 0) {
                String pktKey = "glaser_pkt_" + p.packetId();
                if (!eff.isUsedInCombatRound(pktKey)) {
                    eff.markUsedInCombatRound(pktKey);
                    combat.updateDamagePacket(p.withInitialAmount(p.initialAmount() + 2));
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Next-round close range lock: Grasp of the Python (100850),
    // Immortal Grapple (100959), Lam Into (101071)
    // -------------------------------------------------------------------------

    /**
     * Locks the next round of {@code combat} to {@link CombatRange#CLOSE} and skips
     * {@link CombatStep#DETERMINE_RANGE} ({@code [RTR 19970630]}), respecting higher-priority
     * {@code Neutral Guard} long-range lock ({@code [PIB 20120214]}).
     *
     * @param combat the active combat view
     */
    public static void setNextRoundCloseIfNotNeutralGuard(CombatView combat) {
        if (combat != null && !combat.optionalBoolean(Attributes.NEUTRAL_GUARD_LONG_RANGE, false)) {
            combat.setNextRoundRangeLock(CombatRange.CLOSE, true);
        }
    }

    // -------------------------------------------------------------------------
    // Groaning Corpse (100859)
    // -------------------------------------------------------------------------

    /**
     * Counts the number of {@code Groaning Corpse} ({@code 100859}) cards already played in
     * {@code combat} (including attached copies and any canceled plays recorded in
     * {@link Attributes#COMBAT_PLAYED_CARDS}).
     *
     * @param combat the active combat view
     * @return count {@code X} of prior {@code Groaning Corpse} plays this combat
     */
    public static int groaningCorpsePriorCount(CombatView combat) {
        if (combat == null) {
            return 0;
        }
        Map<UUID, Integer> attachedPerMinion = new LinkedHashMap<>();
        int totalAttached = 0;
        for (CombatEffectView e : combat.attachedEffects()) {
            String defId = e.definition().id();
            if ("100859:inf".equals(defId) || "100859:sup".equals(defId)) {
                totalAttached++;
                e.subjectId().ifPresent(sid -> attachedPerMinion.merge(sid, 1, Integer::sum));
            }
        }
        int canceledExtra = 0;
        String rawPlayed = combat.optionalString(Attributes.COMBAT_PLAYED_CARDS).orElse("");
        if (!rawPlayed.isBlank()) {
            for (String token : rawPlayed.split(",")) {
                String trimmed = token.trim();
                if (trimmed.endsWith(":100859")) {
                    String sidStr = trimmed.substring(0, trimmed.length() - ":100859".length());
                    try {
                        UUID sid = UUID.fromString(sidStr);
                        if (attachedPerMinion.getOrDefault(sid, 0) == 0) {
                            canceledExtra++;
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Ignore malformed token
                    }
                }
            }
        }
        return totalAttached + canceledExtra;
    }

    /**
     * Returns the variable blood cost {@code X} for playing {@code Groaning Corpse} ({@code 100859})
     * in the current combat.
     *
     * @param game the current game instance
     * @return {@code X} blood cost
     */
    public static int groaningCorpseVariableCost(Game game) {
        return game == null ? 0 : game.view().currentCombat()
                .map(CombatShard3StubHelpers::groaningCorpsePriorCount)
                .orElse(0);
    }

    /**
     * Checks whether {@code subject} can afford {@code Groaning Corpse}'s ({@code 100859})
     * effective blood cost {@code X} via {@link CardCostCalculator}.
     *
     * @param game     the current game instance
     * @param subject  the vampire playing {@code Groaning Corpse}
     * @param superior {@code true} for {@code [THN]}, {@code false} for {@code [thn]}
     * @return {@code true} when {@code subject} can pay the effective cost
     */
    public static boolean canPayGroaningCorpseCost(Game game, View subject, boolean superior) {
        if (game == null || subject == null) {
            return false;
        }
        int x = groaningCorpseVariableCost(game);
        Card card = game.cards().byId("100859");
        PlayerView controller = game.view().player(subject.controllerId());
        String level = superior ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR;
        int effCost = CardCostCalculator.effectiveCost(new CostContext(
                game, card, null, GameActionType.COMBAT, subject, controller, level,
                0, 0, x, 0)).bloodCost();
        return subject.optionalInteger(Attributes.BLOOD, 0) >= effCost;
    }

    // -------------------------------------------------------------------------
    // Groundfighting (100861)
    // -------------------------------------------------------------------------

    /**
     * Predicate matching only combat cards played by the opposing minion that would restrict
     * {@code subject}'s choice of strikes this round ({@code [LSJ 20050221]},
     * {@code [LSJ 20050224-2]}): matches grapple/strike-choice restrictions, {@code Thoughts Betrayed [DOM]},
     * {@code Shape Mastery} strike-cancel, and equipment-prohibiting cards ONLY when {@code subject}
     * has an equipped weapon. Excludes maneuvers, range-setters, undodgeable strikes, additional-strike
     * preventers, total no-strike cards (e.g., {@code Lapse [TEM]}), equipment destruction/stealing,
     * and discipline restrictions.
     *
     * @return usability predicate for {@code Groundfighting}'s cancel mode
     */
    public static BiPredicate<Game, View> opposingPlayingStrikeRestrictionCard() {
        return (game, subject) -> {
            GameActionView parent = CombatCardHelpers.currentOpposingGameAction(game, subject).orElse(null);
            if (parent == null || parent.actionType() != GameActionType.COMBAT) {
                return false;
            }
            Card card = parent.provider().flatMap(View::optionalCard).orElse(null);
            if (card == null) {
                return false;
            }
            String cardId = card.id();
            CombatEffectDefinition effDef = parent.definition().combatEffectDefinition().orElse(null);
            // [LSJ 20050224-2]: Explicitly allow Thoughts Betrayed [DOM] (101976) and Shape Mastery (101754) cancel mode.
            if ("101976".equals(cardId) && parent.definition().id().contains("_2")) {
                return true;
            }
            if ("101754".equals(cardId) && effDef == null) {
                return true;
            }
            // [LSJ 20050221]: Exclude total no-strike effects like Lapse [TEM] (101072).
            if ("101072".equals(cardId)) {
                return false;
            }
            if (card.isGrapple()) {
                return true;
            }
            if (effDef == null) {
                return false;
            }
            // [LSJ 20050221]: Equipment/weapon-forbidding cards restrict strike choices ONLY if subject has a weapon.
            if ((effDef.opponentWeaponsForbidden() || effDef.equipmentForbidden())
                    && !CombatCardHelpers.weaponsOf(subject).isEmpty()) {
                return true;
            }
            // Cards that restrict strike kinds (e.g., hand strikes only, no S:CE, etc.).
            if (effDef.forbidsGrappleCards()) {
                return false;
            }
            if (!effDef.strikeRestrictions().isEmpty()) {
                return !effDef.additionalStrikesForbidden();
            }
            return false;
        };
    }

    // -------------------------------------------------------------------------
    // Haymaker (100900)
    // -------------------------------------------------------------------------

    /**
     * Tests whether {@code subject} did not play {@code Haymaker} ({@code 100900}) last round
     * (or already this round).
     *
     * @param game    the current game instance
     * @param subject the combatant minion view
     * @return {@code true} when {@code Haymaker} may be played
     */
    public static boolean canPlayHaymaker(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return false;
        }
        int lastRound = readIntMap(combat.optionalString(Attributes.HAYMAKER_PLAYED_ROUND).orElse(""))
                .getOrDefault(subject.id().toString(), -1);
        return lastRound != combat.round() - 1 && lastRound != combat.round();
    }

    /**
     * Attaches {@code Haymaker} ({@code 100900}): records {@link Attributes#HAYMAKER_PLAYED_ROUND}
     * and grants the opposing minion initial First Strike this round.
     *
     * @param game             the current game instance
     * @param combat           the active combat view
     * @param eff              the attached {@code Haymaker} effect view
     * @param oppFirstStrikeId definition ID of the opposing initial-only First Strike sub-effect
     */
    public static void attachHaymaker(
            Game game, CombatView combat, CombatEffectView eff, String oppFirstStrikeId) {
        eff.subjectId().ifPresent(sid -> {
            Map<String, Integer> map = readIntMap(
                    combat.optionalString(Attributes.HAYMAKER_PLAYED_ROUND).orElse(""));
            map.put(sid.toString(), combat.round());
            combat.set(Attributes.HAYMAKER_PLAYED_ROUND, writeIntMap(map));
            UUID oppId = combat.opposingMinionId(sid);
            if (oppId != null) {
                CombatCardHelpers.attachCombatSubEffect(
                        game, combat, oppFirstStrikeId, CombatEffectDuration.ROUND, oppId, -1);
            }
        });
    }

    /**
     * Grants {@code Haymaker}'s ({@code 100900}) optional press at {@link CombatStep#PRESS} ONLY
     * to whichever combatant inflicted strictly more damage during the current round.
     *
     * @param game          the current game instance
     * @param combat        the active combat view
     * @param eff           the attached {@code Haymaker} effect view
     * @param winnerPressId definition ID of the single-use round press sub-effect
     */
    public static void grantHaymakerWinnerPress(
            Game game, CombatView combat, CombatEffectView eff, String winnerPressId) {
        eff.subjectId().ifPresent(sid -> {
            UUID oppId = combat.opposingMinionId(sid);
            if (oppId == null) {
                return;
            }
            int selfInflicted = combat.damageInflictedThisRound(oppId);
            int oppInflicted = combat.damageInflictedThisRound(sid);
            if (selfInflicted > oppInflicted) {
                CombatCardHelpers.attachCombatSubEffect(
                        game, combat, winnerPressId, CombatEffectDuration.ROUND, sid, 1);
            } else if (oppInflicted > selfInflicted) {
                CombatCardHelpers.attachCombatSubEffect(
                        game, combat, winnerPressId, CombatEffectDuration.ROUND, oppId, 1);
            }
        });
    }

    // -------------------------------------------------------------------------
    // Heaven's Gate (100907)
    // -------------------------------------------------------------------------

    /**
     * Lists ally combatants in the active combat that currently have pending damage preventable by
     * {@code Heaven's Gate [nec]} ({@code 100907}, {@code [LSJ 20001114]}).
     *
     * @param game the current game instance
     * @return list of eligible ally combatant {@link View}s
     */
    public static List<View> alliesWithPendingDamage(Game game) {
        if (game == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return List.of();
        }
        Set<String> necDisc = Set.of("nec");
        List<View> result = new ArrayList<>();
        for (View m : List.of(combat.actingMinion(), combat.defendingMinion())) {
            if (isAlly().test(game, m)) {
                boolean hasDmg = combat.pendingDamagePackets().stream()
                        .anyMatch(p -> m.id().equals(p.targetMinionId())
                                && p.remaining() > 0
                                && !p.unpreventable()
                                && p.allowsPreventionByDisciplines(necDisc));
                if (hasDmg) {
                    result.add(m);
                }
            }
        }
        return result;
    }

    /**
     * Lists ally combatants in the active combat that are currently scheduled to be burned
     * ({@link Region#ASH_HEAP} pending region change) for {@code Heaven's Gate [obe]/[OBE]}
     * ({@code 100907}).
     *
     * @param game the current game instance
     * @return list of dying ally combatant {@link View}s
     */
    public static List<View> dyingAlliesInCombat(Game game) {
        if (game == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return List.of();
        }
        List<View> result = new ArrayList<>();
        for (View m : List.of(combat.actingMinion(), combat.defendingMinion())) {
            if (isAlly().test(game, m)
                    && combat.pendingRegionChange(m.id())
                    .map(prc -> prc.targetRegion() == Region.ASH_HEAP)
                    .orElse(false)) {
                result.add(m);
            }
        }
        return result;
    }

    /**
     * Builds the optional ally target argument for {@code Heaven's Gate [nec]} ({@code 100907}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument heavensGateNecTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose an ally in combat to prevent 1 damage")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(0, 1)
                .candidates(av -> alliesWithPendingDamage(av.game()).stream().map(View::id).toList())
                .build();
    }

    /**
     * Builds the optional ally target argument for {@code Heaven's Gate [obe]/[OBE]} ({@code 100907}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument heavensGateObeTargetArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose an ally about to be burned in combat to save")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .selections(0, 1)
                .candidates(av -> dyingAlliesInCombat(av.game()).stream().map(View::id).toList())
                .build();
    }

    /**
     * Resolves {@code Heaven's Gate [nec]} ({@code 100907}): prevents 1 damage to the chosen
     * (or sole) ally combatant with pending damage.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached effect view
     */
    public static void resolveHeavensGateNec(Game game, CombatView combat, CombatEffectView eff) {
        List<View> candidates = alliesWithPendingDamage(game);
        if (candidates.isEmpty()) {
            return;
        }
        UUID chosenId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        View ally = candidates.stream()
                .filter(v -> v.id().equals(chosenId))
                .findFirst()
                .orElse(candidates.getFirst());
        CombatCardHelpers.preventDamageTo(combat, ally.id(), 1, false, false, Set.of("nec"));
    }

    /**
     * Resolves {@code Heaven's Gate [obe]/[OBE]} ({@code 100907}): cancels the pending burn on the
     * chosen dying ally, restores {@code 1} or up to {@code 2} life (capped at starting life) if
     * at 0 life, marks the ally restricted from acting/blocking/entering combat for the rest of
     * the turn ({@code [ANK 20220429]}), and ends combat.
     *
     * @param game     the current game instance
     * @param combat   the active combat view
     * @param eff      the attached effect view
     * @param lifeGain {@code 1} for {@code [obe]}, {@code 2} for {@code [OBE]}
     */
    public static void resolveHeavensGateObe(
            Game game, CombatView combat, CombatEffectView eff, int lifeGain) {
        List<View> candidates = dyingAlliesInCombat(game);
        if (candidates.isEmpty()) {
            return;
        }
        UUID chosenId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        View ally = candidates.stream()
                .filter(v -> v.id().equals(chosenId))
                .findFirst()
                .orElse(candidates.getFirst());
        combat.removePendingRegionChange(ally.id());
        int startLife = ally.optionalCard()
                .map(c -> CardCostCalculator.parsePrintedCost(c, Card.LIFE))
                .orElse(lifeGain);
        if (ally.optionalInteger(Attributes.LIFE, 0) <= 0) {
            ally.set(Attributes.LIFE, Math.min(Math.max(1, startLife), lifeGain));
        }
        ally.markUsedThisTurn("100907:restricted");
        net.vekn.vtes.effects.TimedMinionRestrictions.apply(
                ally,
                net.vekn.vtes.enums.MinionRestriction.CANNOT_ACT,
                net.vekn.vtes.enums.EffectDuration.END_OF_TURN,
                null,
                "100907");
        combat.enterEndOfCombat();
    }

    // -------------------------------------------------------------------------
    // Hell-for-Leather (100910)
    // -------------------------------------------------------------------------

    /**
     * Combat-global, cancel-safe predicate ensuring no minion has played (or had canceled) a
     * combat card mode matching {@code modeKey} during the current combat
     * ({@code Hell-for-Leather} {@code 100910}, {@code [ANK 20190104]}).
     *
     * @param modeKey combat effect definition ID suffix (e.g., {@code "100910:ani"})
     * @return combat-global uniqueness predicate
     */
    public static BiPredicate<Game, View> notPlayedCombatModeGlobally(String modeKey) {
        String suffix = ":" + modeKey;
        return (game, subject) -> game != null && game.view().currentCombat()
                .map(c -> {
                    String raw = c.optionalString(Attributes.COMBAT_PLAYED_MODES).orElse("");
                    if (raw.isBlank()) {
                        return true;
                    }
                    for (String token : raw.split(",")) {
                        if (token.trim().endsWith(suffix)) {
                            return false;
                        }
                    }
                    return true;
                })
                .orElse(false);
    }

    // -------------------------------------------------------------------------
    // Horrid Reality (100935)
    // -------------------------------------------------------------------------

    /**
     * Resolves {@code Horrid Reality} ({@code 100935}) on attach: searches the library from top
     * for the first weapon, ALWAYS shuffles the library afterward, burns the weapon if requirements
     * are not met ({@code [RTR 20010711]}), or equips it for free as non-contesting and syncs its
     * provided game actions.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Horrid Reality} combat effect view
     */
    public static void attachHorridReality(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            View vamp = game.getView(sid);
            PlayerView ctrl = game.view().player(vamp.controllerId());
            Optional<CardView> found = ctrl.library().stream()
                    .filter(c -> c.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                    .findFirst();
            if (found.isPresent()) {
                CardView w = found.get();
                boolean cannotEquip = vamp.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                        || vamp.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value();
                boolean meetsReq = !cannotEquip && w.optionalCard()
                        .map(c -> {
                            var actions = c.gameActions(game).toList();
                            return actions.isEmpty() || actions.stream().anyMatch(ga -> ga.isAssignable(game, vamp));
                        })
                        .orElse(true);
                if (!meetsReq) {
                    w.set(Attributes.INDEX, ctrl.ashHeap().size());
                    w.moveTo(Region.ASH_HEAP);
                    ctrl.reconcile();
                } else {
                    w.moveTo(Region.IN_PLAY);
                    w.set(Attributes.CONTROLLER, vamp.controllerId());
                    w.set(Attributes.NON_CONTESTING, true);
                    vamp.attachView(w);
                    w.syncProvidedGameActions();
                    eff.set(Attributes.TARGET_CARD, w.id());
                    vamp.reconcile();
                    ctrl.reconcile();
                }
            }
            ctrl.shuffle(ctrl.library());
            game.reconcile();
        });
    }

    /**
     * Resolves {@code Horrid Reality} ({@code 100935}) at end of combat: if the weapon is still in
     * play (even if transferred to another minion, {@code [LSJ 20001019]}), burns it at basic or
     * detaches, restores owner control, and shuffles it into its owner's library at superior.
     *
     * @param game         the current game instance
     * @param eff          the attached {@code Horrid Reality} effect view
     * @param shuffleOnEnd {@code true} for {@code [CHI]}, {@code false} for {@code [chi]}
     */
    public static void endHorridReality(Game game, CombatEffectView eff, boolean shuffleOnEnd) {
        eff.optionalId(Attributes.TARGET_CARD)
                .filter(game::hasView)
                .map(game::getView)
                .filter(View::isInPlay)
                .ifPresent(w -> {
                    w.set(Attributes.NON_CONTESTING, (String) null);
                    if (shuffleOnEnd) {
                        w.attachedTo().ifPresent(host -> host.detachView(w));
                        w.set(Attributes.ATTACHED_TO, (UUID) null);
                        w.optionalId(Attributes.OWNER).ifPresent(ownerId -> w.set(Attributes.CONTROLLER, ownerId));
                        LibraryCardSupport.shuffleIntoOwnerLibrary(game, w);
                    } else {
                        StandardGameActions.burnPermanentToAshHeap(game, w);
                    }
                    game.reconcile();
                });
    }

    // -------------------------------------------------------------------------
    // Illusions of the Kindred (100954)
    // -------------------------------------------------------------------------

    /**
     * Resolves {@code Illusions of the Kindred} ({@code 100954}) at end of combat: fires ONLY if
     * {@link Attributes#ILLUSIONS_OF_THE_KINDRED_PENDING} is still set (not canceled by combat
     * continuing per {@code [RTR 20020501]}) and no other combat is queued. Pulls the bottom crypt
     * card into ready as non-contesting ({@code [LSJ 20030419]}) with
     * {@link Attributes#ILLUSION_REMOVE_AFTER_COMBAT} ({@code [PIB 20110810]}), immediately removes
     * Imbued ({@code [LSJ 20060323]}), and otherwise queues a new combat between the illusion and
     * the opposing minion.
     *
     * @param game         the current game instance
     * @param combat       the finishing combat view
     * @param eff          the attached {@code Illusions of the Kindred} combat effect view
     * @param fullCapacity {@code true} for {@code [CHI]}, {@code false} for {@code [chi]}
     */
    public static void resolveIllusionsOfTheKindredOnCombatEnd(
            Game game, CombatView combat, CombatEffectView eff, boolean fullCapacity) {
        if (combat.optionalString(Attributes.ILLUSIONS_OF_THE_KINDRED_PENDING).isEmpty()
                || CombatContinuationActions.hasQueuedCombat(game)) {
            return;
        }
        combat.set(Attributes.ILLUSIONS_OF_THE_KINDRED_PENDING, (String) null);
        UUID sid = eff.subjectId().orElse(null);
        if (sid == null || !game.hasView(sid)) {
            return;
        }
        PlayerView ctrl = game.view().player(game.getView(sid).controllerId());
        List<CardView> crypt = ctrl.crypt();
        if (crypt.isEmpty()) {
            return;
        }
        CardView illusion = crypt.get(crypt.size() - 1);
        if (isImbued().test(game, illusion)) {
            // [LSJ 20060323]: An Imbued briefly enters play, becomes incapacitated, and is removed.
            illusion.moveTo(Region.REMOVED);
            ctrl.reconcile();
            game.reconcile();
            return;
        }
        int cap = CombatCardHelpers.capacityOf_Wave23(illusion);
        int blood = fullCapacity ? cap : (cap / 2);
        illusion.set(Attributes.NON_CONTESTING, true);
        illusion.set(Attributes.ILLUSION_REMOVE_AFTER_COMBAT, true);
        illusion.set(Attributes.CONTROLLER, ctrl.id());
        illusion.moveTo(Region.READY);
        illusion.set(Attributes.BLOOD, blood);
        illusion.syncProvidedGameActions();
        ctrl.reconcile();
        game.reconcile();

        UUID oppId = combat.opposingMinionId(sid);
        if (oppId != null && combat.isCombatantReadyAndStaying(oppId)) {
            UUID queuedActing = combat.isActingMinion(sid) ? illusion.id() : oppId;
            UUID queuedDefending = combat.isActingMinion(sid) ? oppId : illusion.id();
            game.view().set(Attributes.QUEUED_COMBAT_ACTING, queuedActing);
            game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, queuedDefending);
            game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, combat.parentActionId().orElse(null));
        } else {
            // [LSJ 19991110]: If the illusion cannot enter combat, remove it from the game.
            illusion.set(Attributes.ILLUSION_REMOVE_AFTER_COMBAT, (String) null);
            illusion.set(Attributes.NON_CONTESTING, (String) null);
            illusion.moveTo(Region.REMOVED);
            game.reconcile();
        }
    }

    // -------------------------------------------------------------------------
    // Imprison (100963)
    // -------------------------------------------------------------------------

    /**
     * Passive {@link CostModifier} for {@code Imprison} ({@code 100963}): adds {@code +1} blood
     * cost to non-S:CE combat strike cards played from hand by the imprisoned monster
     * ({@code [LSJ 20090529]}, {@code [LSJ 20070829-1]}).
     *
     * @param ctx the cost calculation context
     * @return {@code +1} blood delta when applicable, otherwise {@link CostDelta#ZERO}
     */
    public static CostDelta imprisonStrikeCardCostModifier(CostContext ctx) {
        if (ctx == null || ctx.game() == null || ctx.card() == null
                || ctx.payingMinion() == null || ctx.actionType() != GameActionType.COMBAT) {
            return CostDelta.ZERO;
        }
        if (ctx.sourceCardView() != null && ctx.sourceCardView().isInPlay()) {
            return CostDelta.ZERO;
        }
        CombatView combat = ctx.game().view().currentCombat().orElse(null);
        if (combat == null) {
            return CostDelta.ZERO;
        }
        UUID payerId = ctx.payingMinion().id();
        boolean isImprisoned = combat.attachedEffects().stream()
                .anyMatch(e -> "100963:debuff".equals(e.definition().id())
                        && Optional.of(payerId).equals(e.subjectId()));
        if (!isImprisoned) {
            return CostDelta.ZERO;
        }
        boolean hasNonSceStrike = ctx.card().definedCombatEffectDefinitions().stream()
                .flatMap(d -> d.strikeDefinition().stream())
                .anyMatch(sd -> sd.kind() != StrikeKind.COMBAT_ENDS && sd.kind() != StrikeKind.NONE);
        return hasNonSceStrike ? CostDelta.blood(1) : CostDelta.ZERO;
    }

    // -------------------------------------------------------------------------
    // Increased Strength (100971)
    // -------------------------------------------------------------------------

    /**
     * Returns {@code true} if {@code packet} came from a damaging strike requiring Potence:
     * checks {@link DamagePacket#hasUsedDiscipline(String)} first ({@code [LSJ 20011204-3]},
     * {@code [LSJ 20030611]} {@code Improvised Tactics [pot]}), falling back to single-discipline
     * Potence cards when {@code usedDisciplines} was not stamped.
     *
     * @param game   the current game instance
     * @param packet the damage packet to inspect
     * @return {@code true} when {@code packet} is from a Potence-requiring strike
     */
    public static boolean isPotenceStrikePacket(Game game, DamagePacket packet) {
        if (packet == null) {
            return false;
        }
        if (packet.usedDisciplines() != null && !packet.usedDisciplines().isBlank()) {
            return packet.hasUsedDiscipline("pot");
        }
        Optional<String> cid = packet.optionalSourceCardId();
        if (cid.isEmpty()) {
            return false;
        }
        Card card = game.cards().byId(cid.get());
        if (card == null || card.get(Disciplines.POTENCE) == null) {
            return false;
        }
        for (String disc : Disciplines.ALL) {
            if (!Disciplines.POTENCE.equals(disc) && card.get(disc) != null) {
                return false;
            }
        }
        return true;
    }

    /**
     * Applies {@code Increased Strength} ({@code 100971}) during {@code onDamageQueued} across
     * First Strikes, normal strikes, and additional strikes, adding {@code bonus} once per
     * qualifying Potence strike packet made by the subject vampire.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Increased Strength} effect view
     * @param bonus  {@code +1} at basic or {@code +2} at superior
     */
    public static void applyIncreasedStrengthBonus(
            Game game, CombatView combat, CombatEffectView eff, int bonus) {
        eff.subjectId().ifPresent(sid -> {
            for (DamagePacket p : List.copyOf(combat.pendingDamagePackets())) {
                if (p.sourceKind() == DamageSourceKind.MINION
                        && sid.equals(p.sourceEntityId())
                        && !sid.equals(p.targetMinionId())
                        && p.initialAmount() > 0
                        && isPotenceStrikePacket(game, p)) {
                    String pktKey = "inc_str_pkt_" + p.packetId();
                    if (!eff.isUsedInCombatRound(pktKey)) {
                        eff.markUsedInCombatRound(pktKey);
                        combat.updateDamagePacket(p.withInitialAmount(p.initialAmount() + bonus));
                    }
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // Infection (100977)
    // -------------------------------------------------------------------------

    /**
     * Predicate requiring {@code subject} to have pending opposing minion strike damage
     * preventable by Fortitude ({@code Infection [for]} {@code 100977},
     * {@code King of the Mountain [for]} {@code 101057}, {@code [LSJ 20001114]}).
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> hasFortitudePreventableOpposingStrikeDamage() {
        Set<String> forDisc = Set.of("for");
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                .map(c -> c.pendingDamagePackets().stream()
                        .anyMatch(p -> subject.id().equals(p.targetMinionId())
                                && p.sourceKind() == DamageSourceKind.MINION
                                && p.remaining() > 0
                                && !p.unpreventable()
                                && !p.fortitudeUnpreventable()
                                && p.allowsPreventionByDisciplines(forDisc)))
                .orElse(false);
    }

    /**
     * Lists all ghoul allies and ghoul retainers in the active combat that currently have pending
     * damage preventable by {@code Infection [thn]} ({@code 100977}).
     *
     * @param game the current game instance
     * @return list of eligible ghoul {@link View}s
     */
    public static List<View> ghoulsWithPendingDamageInCombat(Game game) {
        if (game == null) {
            return List.of();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return List.of();
        }
        Set<String> thnDisc = Set.of("thn");
        List<View> result = new ArrayList<>();
        for (View m : List.of(combat.actingMinion(), combat.defendingMinion())) {
            if (isAlly().test(game, m) && CombatCardHelpers.isSubtype(m, "Ghoul")
                    && hasPreventablePacketFor(combat, m.id(), thnDisc)) {
                result.add(m);
            }
            for (View att : m.attachedViews()) {
                if (att.isInPlay() && !att.isContested()
                        && CombatCardHelpers.isRetainerView(att)
                        && CombatCardHelpers.isSubtype(att, "Ghoul")
                        && hasPreventablePacketFor(combat, att.id(), thnDisc)) {
                    result.add(att);
                }
            }
        }
        return result;
    }

    private static boolean hasPreventablePacketFor(CombatView combat, UUID targetId, Set<String> discs) {
        return combat.pendingDamagePackets().stream()
                .anyMatch(p -> targetId.equals(p.targetMinionId())
                        && p.remaining() > 0
                        && !p.unpreventable()
                        && p.allowsPreventionByDisciplines(discs));
    }

    /**
     * Builds the optional ghoul selection argument for {@code Infection [thn]} ({@code 100977}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument ghoulInCombatArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .description("Choose a ghoul ally or retainer in combat to prevent all damage")
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY, Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> ghoulsWithPendingDamageInCombat(av.game()).stream().map(View::id).toList())
                .build();
    }

    /**
     * Resolves {@code Infection [thn]} ({@code 100977}): prevents all pending damage to the chosen
     * (or sole) ghoul ally or retainer in combat.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached effect view
     */
    public static void resolveInfectionThn(Game game, CombatView combat, CombatEffectView eff) {
        List<View> candidates = ghoulsWithPendingDamageInCombat(game);
        if (candidates.isEmpty()) {
            return;
        }
        UUID chosenId = eff.optionalId(Attributes.TARGET_MINION).orElse(null);
        View ghoul = candidates.stream()
                .filter(v -> v.id().equals(chosenId))
                .findFirst()
                .orElse(candidates.getFirst());
        CombatCardHelpers.preventDamageTo(combat, ghoul.id(), Integer.MAX_VALUE, false, false, Set.of("thn"));
    }

    // -------------------------------------------------------------------------
    // Inflict (100982) & King of the Mountain (101057)
    // -------------------------------------------------------------------------

    /**
     * Returns {@code true} if {@code packet} came from a hand strike or melee weapon strike.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param oppId  the opposing minion UUID
     * @param packet the damage packet to inspect
     * @return {@code true} when {@code packet} is from a hand or melee weapon strike
     */
    public static boolean isHandOrMeleePacket(
            Game game, CombatView combat, UUID oppId, DamagePacket packet) {
        if (packet.fromHandStrike()) {
            return true;
        }
        if (packet.optionalWeaponEntityId()
                .filter(game::hasView)
                .map(game::getView)
                .flatMap(View::optionalCard)
                .flatMap(Card::weaponDefinition)
                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                .orElse(false)) {
            return true;
        }
        DeclaredStrike strike = combat.declaredStrike(oppId).orElse(null);
        if (strike == null) {
            return false;
        }
        if (strike.kind() == StrikeKind.HAND_STRIKE) {
            return true;
        }
        if (strike.kind() == StrikeKind.WEAPON_STRIKE) {
            return strike.optionalWeaponCardId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .flatMap(View::optionalCard)
                    .flatMap(Card::weaponDefinition)
                    .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                    .orElse(false);
        }
        return false;
    }

    /**
     * Resolves {@code Inflict} ({@code 100982}) during {@code onDamageQueued} across all strike
     * passes and retainer damage: reflects hand-strike, melee-weapon, and retainer damage packets
     * onto the striking minion or damage-dealing retainer via proper {@link DamagePacket}s.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Inflict} combat effect view
     * @param cardId KRCG card ID ({@code "100982"})
     */
    public static void applyInflictReflection(
            Game game, CombatView combat, CombatEffectView eff, String cardId) {
        View imbued = eff.subject().orElse(null);
        if (imbued == null || !combat.isCombatant(imbued.id())) {
            return;
        }
        UUID oppId = combat.opposingMinionId(imbued.id());
        if (oppId == null) {
            return;
        }
        for (DamagePacket packet : List.copyOf(combat.pendingDamagePackets())) {
            if (!imbued.id().equals(packet.targetMinionId()) || packet.initialAmount() <= 0) {
                continue;
            }
            String pktKey = "inflict_pkt_" + packet.packetId();
            if (eff.isUsedInCombatRound(pktKey)) {
                continue;
            }
            if (packet.sourceKind() == DamageSourceKind.MINION
                    && isHandOrMeleePacket(game, combat, oppId, packet)) {
                eff.markUsedInCombatRound(pktKey);
                combat.addPendingDamagePacket(DamagePacket.builder()
                        .packetId(combat.nextDamageSequence())
                        .targetMinionId(oppId)
                        .sourceKind(DamageSourceKind.CARD)
                        .sourceEntityId(imbued.id())
                        .sourceCardId(cardId)
                        .damageType(DamageType.NORMAL)
                        .initialAmount(packet.initialAmount())
                        .build());
            } else if (packet.sourceKind() == DamageSourceKind.RETAINER
                    && game.hasView(packet.sourceEntityId())) {
                eff.markUsedInCombatRound(pktKey);
                combat.addPendingDamagePacket(DamagePacket.builder()
                        .packetId(combat.nextDamageSequence())
                        .targetMinionId(packet.sourceEntityId())
                        .sourceKind(DamageSourceKind.CARD)
                        .sourceEntityId(imbued.id())
                        .sourceCardId(cardId)
                        .damageType(DamageType.NORMAL)
                        .initialAmount(packet.initialAmount())
                        .build());
            }
        }
    }

    /**
     * Resolves {@code King of the Mountain [for]} ({@code 101057}): prevents all Fortitude-preventable
     * damage from the opposing minion's strike and burns the opposing melee weapon (checking
     * {@link CombatView#lastDeclaredWeaponId(UUID)}, declared strike weapon, and pending packet
     * weapon ID).
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached effect view
     */
    public static void resolveKingOfTheMountainInf(
            Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            UUID oppId = combat.opposingMinionId(sid);
            Optional<UUID> meleeWeaponId = combat.lastDeclaredWeaponId(oppId)
                    .or(() -> combat.declaredStrike(oppId).flatMap(DeclaredStrike::optionalWeaponCardId))
                    .or(() -> combat.pendingDamagePackets().stream()
                            .filter(p -> sid.equals(p.targetMinionId())
                                    && p.sourceKind() == DamageSourceKind.MINION)
                            .map(DamagePacket::optionalWeaponEntityId)
                            .flatMap(Optional::stream)
                            .findFirst());
            CombatCardHelpers.preventDamageTo(
                    combat, sid, Integer.MAX_VALUE, true, true, Set.of("for"));
            meleeWeaponId
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(View::isInPlay)
                    .filter(w -> w.optionalCard().flatMap(Card::weaponDefinition)
                            .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.MELEE)
                            .orElse(false))
                    .ifPresent(w -> StandardGameActions.burnPermanentToAshHeap(game, w));
        });
    }

    /**
     * Resolves {@code King of the Mountain [FOR]} ({@code 101057}) during {@code onDamageQueued}:
     * reflects ONLY hand-strike damage packets from the opposing minion across First Strike,
     * normal strikes, and additional strikes as environmental damage ({@code [RTR 19970630]}).
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code King of the Mountain [FOR]} combat effect view
     * @param cardId KRCG card ID ({@code "101057"})
     */
    public static void applyKingOfTheMountainReflection(
            Game game, CombatView combat, CombatEffectView eff, String cardId) {
        eff.subjectId().ifPresent(sid -> {
            UUID oppId = combat.opposingMinionId(sid);
            if (oppId == null) {
                return;
            }
            for (DamagePacket p : List.copyOf(combat.pendingDamagePackets())) {
                if (sid.equals(p.targetMinionId())
                        && p.sourceKind() == DamageSourceKind.MINION
                        && oppId.equals(p.sourceEntityId())
                        && p.fromHandStrike()
                        && p.initialAmount() > 0) {
                    String pktKey = "kotm_pkt_" + p.packetId();
                    if (!eff.isUsedInCombatRound(pktKey)) {
                        eff.markUsedInCombatRound(pktKey);
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(oppId)
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(sid)
                                .sourceCardId(cardId)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(p.initialAmount())
                                .build());
                    }
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // Invoke Poison Glands (101005)
    // -------------------------------------------------------------------------

    /**
     * Returns {@code true} if {@code minion} is an Animal ally, a Mortal ally, or an Imbued
     * (all Imbued are mortals) — excluding Demons, Werewolves, Ghouls, Wraiths, Mummies, etc.
     *
     * @param game   the current game instance
     * @param minion the opposing combatant view
     * @return {@code true} when {@code minion} is an animal or mortal
     */
    public static boolean isAnimalOrMortal(Game game, View minion) {
        if (game == null || minion == null) {
            return false;
        }
        if (isImbued().test(game, minion)) {
            return true;
        }
        return isAlly().test(game, minion)
                && (CombatCardHelpers.isSubtype(minion, "Animal")
                || CombatCardHelpers.isSubtype(minion, "Mortal"));
    }

    /**
     * Predicate requiring the opposing combatant to be an animal or mortal (for
     * {@code Invoke Poison Glands [ABO]} {@code 101005}).
     *
     * @return usability predicate
     */
    public static BiPredicate<Game, View> opposingIsAnimalOrMortal() {
        return (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isAnimalOrMortal(game, opp))
                .orElse(false);
    }

    // -------------------------------------------------------------------------
    // The Jones (101023)
    // -------------------------------------------------------------------------

    /**
     * Cancel-safe once-per-round predicate for {@code The Jones [SER]} ({@code 101023}): rejects
     * if {@code subject} already resolved {@code [SER]} this round OR played and had {@code [SER]}
     * canceled in this round ({@code [ANK 20190104]}).
     *
     * @param game    the current game instance
     * @param subject the vampire playing {@code The Jones [SER]}
     * @return {@code true} when {@code [SER]} has not been played this round
     */
    public static boolean canPlayTheJonesSuperior(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .map(c -> !c.hasRoundUsedAction(subject.id() + ":101023:sup")
                        && !(c.hasPlayedCombatCardInRound(subject.id(), "101023")
                        && c.hasPlayedCombatModeInCombat(subject.id(), "101023_2")))
                .orElse(false);
    }

    // -------------------------------------------------------------------------
    // Jua Vema (101027)
    // -------------------------------------------------------------------------

    /**
     * Builds the optional Aye selection argument for {@code Jua Vema [FOR]} ({@code 101027}).
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument unlockedAyeArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose an unlocked Aye on this vampire to lock")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.subject()
                        .map(s -> s.attachedViews().stream()
                                .filter(v -> v.isInPlay() && !v.isContested()
                                        && AYE_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        && !v.optionalBoolean(Attributes.LOCKED, false))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Attaches {@code Jua Vema [FOR]} ({@code 101027}): locks the chosen unlocked Aye (defaulting
     * to the first unlocked Aye if omitted) and records {@code sid} on the parent action's
     * {@link Attributes#JUA_VEMA_ACTION_IMMUNE_AGG} so the protection persists for the remainder
     * of the action across any subsequent combats.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Jua Vema [FOR]} combat effect view
     */
    public static void attachJuaVemaSuperior(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            View vamp = game.getView(sid);
            UUID chosenAyeId = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
            Optional<View> aye = vamp.attachedViews().stream()
                    .filter(v -> v.isInPlay() && !v.isContested()
                            && AYE_CARD_ID.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && !v.optionalBoolean(Attributes.LOCKED, false)
                            && (chosenAyeId == null || chosenAyeId.equals(v.id())))
                    .findFirst()
                    .or(() -> CombatCardHelpers.findUnlockedAye(vamp));
            aye.ifPresent(a -> a.set(Attributes.LOCKED, true));
            combat.parentAction().ifPresent(action -> {
                String existing = action.optionalString(Attributes.JUA_VEMA_ACTION_IMMUNE_AGG).orElse("");
                String sidStr = sid.toString();
                if (existing.isBlank()) {
                    action.set(Attributes.JUA_VEMA_ACTION_IMMUNE_AGG, sidStr);
                } else if (!Arrays.asList(existing.split(",")).contains(sidStr)) {
                    action.set(Attributes.JUA_VEMA_ACTION_IMMUNE_AGG, existing + "," + sidStr);
                }
            });
        });
    }

    // -------------------------------------------------------------------------
    // The Khabar: Honor (101044)
    // -------------------------------------------------------------------------

    /**
     * Predicate requiring {@code subject} to have been chosen for an active in-play uncontested
     * Contract attached to the opposing combatant (or recorded as {@link Attributes#CONTRACT_HUNTER_ID}
     * on the active combat).
     *
     * @return usability predicate for {@code The Khabar: Honor} ({@code 101044})
     */
    public static BiPredicate<Game, View> isChosenForContractOnOpposingMinion() {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(subject.id())) {
                return false;
            }
            if (Optional.of(subject.id()).equals(combat.optionalId(Attributes.CONTRACT_HUNTER_ID))) {
                return true;
            }
            View opp = game.getView(combat.opposingMinionId(subject.id()));
            String sid = subject.id().toString();
            return opp.attachedViews().stream()
                    .filter(att -> att.isInPlay() && !att.isContested())
                    .filter(att -> att.optionalCard()
                            .map(c -> {
                                String sub = c.get(Card.SUBTYPE);
                                return sub != null && sub.toLowerCase(Locale.ROOT).contains("contract");
                            })
                            .orElse(false))
                    .anyMatch(att -> subject.id().equals(att.optionalId(Attributes.PRIORITY_CONTRACT_HUNTER).orElse(null))
                            || sid.equals(att.optionalString(Attributes.OPTION).orElse(null)));
        };
    }

    // -------------------------------------------------------------------------
    // Kraken's Kiss (101066)
    // -------------------------------------------------------------------------

    /**
     * Attaches {@code Kraken's Kiss} ({@code 101066}) sub-effects: a {@code COMBAT}-duration
     * post-play damage tracker ({@code 4+} damage -> torpor per {@code [LSJ 20010610]}), plus at
     * {@code [VIC]} a {@code ROUND}-duration optional press to continue ({@code [TOM 19960521]})
     * and a {@code COMBAT}-duration once-per-round ranged steal-2 strike ({@code [RTR 20010711]}).
     *
     * @param game     the current game instance
     * @param combat   the active combat view
     * @param eff      the attached {@code Kraken's Kiss} strike effect view
     * @param superior {@code true} for {@code [VIC]}, {@code false} for {@code [vic]}
     */
    public static void attachKrakensKiss(
            Game game, CombatView combat, CombatEffectView eff, boolean superior) {
        eff.subjectId().ifPresent(sid -> {
            CombatEffectView watch = CombatCardHelpers.attachCombatSubEffect(
                    game, combat, "101066:torpor_watch", CombatEffectDuration.COMBAT, sid, -1);
            watch.set(Attributes.KRAKENS_KISS_DAMAGE_TAKEN, 0);
            if (superior) {
                CombatCardHelpers.attachCombatSubEffect(
                        game, combat, "101066:press", CombatEffectDuration.ROUND, sid, 1);
                CombatCardHelpers.attachCombatSubEffect(
                        game, combat, "101066:steal_2", CombatEffectDuration.COMBAT, sid, -1);
            }
        });
    }

    /**
     * Tracks damage inflicted on the {@code Kraken's Kiss} ({@code 101066}) striker after the card
     * was played; if cumulative post-play damage reaches {@code 4} or more, schedules torpor for
     * the striker ({@code [LSJ 20010610]}).
     *
     * @param combat      the active combat view
     * @param eff         the attached {@code 101066:torpor_watch} combat effect view
     * @param victimId    the damaged combatant UUID
     * @param totalDamage total unprevented damage inflicted in this resolution
     */
    public static void onKrakensKissDamageInflicted(
            CombatView combat, CombatEffectView eff, UUID victimId, int totalDamage) {
        if (totalDamage <= 0 || victimId == null) {
            return;
        }
        eff.subjectId().filter(victimId::equals).ifPresent(sid -> {
            int updated = eff.optionalInteger(Attributes.KRAKENS_KISS_DAMAGE_TAKEN, 0) + totalDamage;
            eff.set(Attributes.KRAKENS_KISS_DAMAGE_TAKEN, updated);
            if (updated >= 4) {
                combat.recordPendingRegionChange(
                        new PendingRegionChange(sid, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
            }
        });
    }

    // -------------------------------------------------------------------------
    // Lessons in the Steel (101096)
    // -------------------------------------------------------------------------

    /**
     * Builds the optional hand-card choice argument for {@code Lessons in the Steel [AUS][FOR]}
     * ({@code 101096}) letting the player choose which card the opposing controller discards.
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument opposingControllerHandCardArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a card from the opposing minion's controller's hand to discard")
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .selections(0, 1)
                .candidates(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> av.game().view().player(opp.controllerId()).hand().stream()
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Attaches {@code Lessons in the Steel} ({@code 101096}): records the inspecting controller in
     * {@link Attributes#LESSONS_IN_THE_STEEL_REVEALED_TO} and, at {@code [AUS][FOR]}, discards the
     * chosen card (or first hand card if omitted) from the opposing controller's hand with standard
     * index update, reconciliation, and replacement draw.
     *
     * @param game        the current game instance
     * @param combat      the active combat view
     * @param eff         the attached {@code Lessons in the Steel} combat effect view
     * @param discardCard {@code true} for {@code [AUS][FOR]}, {@code false} for {@code [aus][for]}
     */
    public static void attachLessonsInTheSteel(
            Game game, CombatView combat, CombatEffectView eff, boolean discardCard) {
        eff.subjectId().ifPresent(sid -> {
            View self = game.getView(sid);
            UUID viewerId = self.controllerId();
            String existing = combat.optionalString(Attributes.LESSONS_IN_THE_STEEL_REVEALED_TO).orElse("");
            if (existing.isBlank()) {
                combat.set(Attributes.LESSONS_IN_THE_STEEL_REVEALED_TO, viewerId.toString());
            } else if (!Arrays.asList(existing.split(",")).contains(viewerId.toString())) {
                combat.set(Attributes.LESSONS_IN_THE_STEEL_REVEALED_TO, existing + "," + viewerId);
            }
            if (discardCard) {
                UUID oppId = combat.opposingMinionId(sid);
                PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
                List<CardView> hand = oppCtrl.hand();
                if (!hand.isEmpty()) {
                    UUID chosenId = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
                    CardView victim = hand.stream()
                            .filter(c -> c.id().equals(chosenId))
                            .findFirst()
                            .orElse(hand.getFirst());
                    CombatShard2StubHelpers.discardAndReplaceHandCards(game, oppCtrl, List.of(victim));
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // Liquefy the Mortal Coil (101111)
    // -------------------------------------------------------------------------

    /**
     * Attaches {@code Liquefy the Mortal Coil [VIC]} ({@code 101111}): stores
     * {@code LIQUEFY_DIABLERIE_ROUND = combat.round() + 1} and attaches the next-round initial
     * diablerie strike sub-effect ({@code 101111:diablerie_strike}).
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Liquefy the Mortal Coil [VIC]} combat effect view
     */
    public static void attachLiquefySuperior(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            int nextRound = combat.round() + 1;
            eff.set(Attributes.LIQUEFY_DIABLERIE_ROUND, nextRound);
            CombatEffectView strikeEff = CombatCardHelpers.attachCombatSubEffect(
                    game, combat, "101111:diablerie_strike", CombatEffectDuration.COMBAT, sid, -1);
            strikeEff.set(Attributes.LIQUEFY_DIABLERIE_ROUND, nextRound);
        });
    }

    /**
     * Builds the {@code 101111:diablerie_strike} sub-effect for {@code Liquefy the Mortal Coil [VIC]}:
     * usable only as the vampire's initial strike ({@code strikePass == 0}) on the target round
     * against a younger opposing vampire, performing combat diablerie when not dodged.
     *
     * @param id KRCG card ID ({@code "101111"})
     * @return configured {@link CombatEffectDefinition}
     */
    public static CombatEffectDefinition liquefyDiablerieStrikeEffect(String id) {
        String strikeDefId = id + ":diablerie_strike:s";
        return CombatEffectDefinition.builder(id + ":diablerie_strike")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(-1)
                .forbidsStrike((game, combat, eff, striker, candidate) -> {
                    if (!strikeDefId.equals(candidate.strikeDefinitionId())) {
                        return Optional.empty();
                    }
                    int targetRound = eff.optionalInteger(Attributes.LIQUEFY_DIABLERIE_ROUND, -1);
                    if (combat.round() != targetRound || combat.strikePass() != 0) {
                        return Optional.of("Liquefy the Mortal Coil diablerie strike is only usable as initial strike next round");
                    }
                    UUID oppId = combat.opposingMinionId(striker.id());
                    View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                    boolean younger = opp != null && isVampire().test(game, opp)
                            && CombatCardHelpers.capacityOf_Wave23(opp) < CombatCardHelpers.capacityOf_Wave23(striker);
                    return younger
                            ? Optional.empty()
                            : Optional.of("Liquefy the Mortal Coil diablerie strike requires a younger opposing vampire");
                })
                .strikeDefinition(StrikeDefinition.builder(strikeDefId, StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (oppId == null || !game.hasView(oppId)) {
                                return;
                            }
                            View opp = game.getView(oppId);
                            if (opp.isInPlay()
                                    && isVampire().test(game, opp)
                                    && CombatCardHelpers.capacityOf_Wave23(opp)
                                    < CombatCardHelpers.capacityOf_Wave23(striker)) {
                                StandardGameActions.performCombatDiablerie(game, combat, striker, opp);
                            }
                        })
                        .build())
                .build();
    }

    // -------------------------------------------------------------------------
    // Loving Agony (101128)
    // -------------------------------------------------------------------------

    /**
     * Builds the {@code [val]} or {@code [VAL]} {@code Strike: combat ends} + 1 post-combat
     * unpreventable damage effect for {@code Loving Agony} ({@code 101128}), properly checking
     * opposing dodge ({@code [LSJ 19980526]}), combat continuation/queued combat
     * ({@code [RTR 20020501]}), and arming optional deferred unlock at {@code [VAL]}
     * ({@code [ANK 20180618]}).
     *
     * @param defId           effect definition ID
     * @param superior        {@code true} for {@code [VAL]}
     * @param immediateUnlock {@code true} for the immediate-unlock convenience mode
     * @return configured {@link CombatEffectDefinition.Builder}
     */
    public static CombatEffectDefinition.Builder lovingAgonyValEffect(
            String defId, boolean superior, boolean immediateUnlock) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (immediateUnlock) {
                                StandardGameActions.payBlood(striker, 1);
                                striker.set(Attributes.LOCKED, false);
                            } else if (superior) {
                                // [ANK 20180618]: Keep card in play attached to striker until combat
                                // ends so the vampire may optionally burn 1 raw blood to unlock.
                                View cardView = CombatCardHelpers.resolveCardFromStrikeSource(game, source);
                                if (cardView != null) {
                                    cardView.moveTo(Region.IN_PLAY);
                                    cardView.set(Attributes.CONTROLLER, striker.controllerId());
                                    cardView.set(Attributes.LOVING_AGONY_UNLOCK_READY, true);
                                    striker.attachView(cardView);
                                    cardView.syncProvidedGameActions();
                                    striker.reconcile();
                                    game.view().player(striker.controllerId()).reconcile();
                                    game.reconcile();
                                }
                            }
                            boolean dealDmg = opposing.kind() != StrikeKind.DODGE
                                    && combat.range() == CombatRange.CLOSE;
                            if (source != null) {
                                source.set(Attributes.COUNTERS, dealDmg ? 1 : 0);
                            }
                        })
                        .build())
                .onCombatEnd((game, combat, eff) -> {
                    eff.optionalId(Attributes.SOURCE_CARD)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(View::isInPlay)
                            .ifPresent(card -> {
                                card.set(Attributes.LOVING_AGONY_UNLOCK_READY, (String) null);
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            });
                    int dmg = eff.optionalInteger(Attributes.COUNTERS, 0);
                    if (dmg > 0
                            && !CombatContinuationActions.hasQueuedCombat(game)
                            && !game.view().optionalBoolean("queuedCombatAfterAction", false)) {
                        eff.subjectId().ifPresent(subId ->
                                combat.applyPostCombatUnpreventableDamage(combat.opposingMinionId(subId), dmg));
                    }
                });
    }

    // -------------------------------------------------------------------------
    // Utility map serialization
    // -------------------------------------------------------------------------

    private static Map<String, Integer> readIntMap(String raw) {
        Map<String, Integer> result = new LinkedHashMap<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String entry : raw.split(",", -1)) {
            int eq = entry.lastIndexOf('=');
            if (eq > 0 && eq < entry.length() - 1) {
                try {
                    result.put(entry.substring(0, eq).trim(), Integer.parseInt(entry.substring(eq + 1).trim()));
                } catch (NumberFormatException ignored) {
                    // Ignore malformed map entries
                }
            }
        }
        return result;
    }

    private static String writeIntMap(Map<String, Integer> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        List<String> parts = new ArrayList<>(map.size());
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            parts.add(e.getKey() + "=" + e.getValue());
        }
        return String.join(",", parts);
    }
}
