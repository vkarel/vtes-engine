package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.CostModifier.AlternateCostSource;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.*;

import java.util.*;

/**
 * Centralized cost calculation, automatic cost modifier aggregation, alternate
 * cost-source affordability checks, and {@code PAY_COST} {@link GameActionView}
 * lifecycle management.
 */
public final class CardCostCalculator {

    /**
     * GameActionDefinition ID for the internal {@code PAY_COST} window holder.
     */
    public static final String PAY_COST_ACTION_ID = "payCost";

    /**
     * GameActionDefinition ID for paying remaining cost from default sources.
     */
    public static final String PAY_REMAINING_COST_ACTION_ID = "payRemainingCost";

    /**
     * Effective blood, pool, and conviction cost after applying all active {@link CostModifier}s.
     *
     * @param bloodCost      effective blood cost (non-negative)
     * @param poolCost       effective pool cost (non-negative)
     * @param convictionCost effective conviction cost (non-negative)
     */
    public record EffectiveCost(int bloodCost, int poolCost, int convictionCost) {
        /**
         * Creates an effective cost with zero conviction cost.
         *
         * @param bloodCost effective blood cost (non-negative)
         * @param poolCost  effective pool cost (non-negative)
         */
        public EffectiveCost(int bloodCost, int poolCost) {
            this(bloodCost, poolCost, 0);
        }

        /**
         * Returns {@code true} if effective blood, pool, and conviction costs are all zero.
         *
         * @return {@code true} when nothing needs to be paid
         */
        public boolean isZero() {
            return bloodCost <= 0 && poolCost <= 0 && convictionCost <= 0;
        }
    }

    /**
     * Outcome of initiating cost payment for a played card or successful action.
     */
    public enum PaymentStatus {
        /**
         * Cost was zero or automatically paid in full without prompting.
         */
        PAID_IMMEDIATELY,
        /**
         * An interactive {@code PAY_COST} window is open awaiting player choice.
         */
        AWAITING_PAYMENT,
        /**
         * Cost could not be paid and no alternate payment actions were usable.
         */
        FIZZLED
    }

    private CardCostCalculator() {
    }

    /**
     * Parses a printed integer cost attribute (such as {@link Card#BLOOD_COST} or
     * {@link Card#POOL_COST}) from a {@link Card}. Non-numeric values (such as {@code "X"})
     * or missing values return {@code 0}.
     *
     * @param card      the card definition, may be null
     * @param attribute the card attribute key
     * @return non-negative printed integer cost
     */
    public static int parsePrintedCost(Card card, String attribute) {
        if (card == null || attribute == null) {
            return 0;
        }
        String raw = card.get(attribute);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /**
     * Computes the effective pool cost of an in-play equipment card, taking into account host-specific
     * equipment cost modifiers such as {@code Black Cat} ({@code 200201}, {@code [RTR 19941109]}).
     * When the equipment is attached to an in-play host, any cost modifiers applicable to that host
     * dynamically adjust its effective pool cost (floored at {@code 0}); otherwise returns its printed
     * pool cost.
     *
     * @param game          current game instance, may be null
     * @param equipmentView equipment card view, may be null
     * @return non-negative effective pool cost
     */
    public static int effectiveEquipmentPoolCost(Game game, View equipmentView) {
        if (equipmentView == null) {
            return 0;
        }
        Card card = equipmentView.optionalCard().orElse(null);
        int printedPool = parsePrintedCost(card, Card.POOL_COST);
        if (game == null || card == null) {
            return printedPool;
        }
        View host = equipmentView.attachedTo().orElse(null);
        if (host == null || !host.isInPlay() || host.isContested()) {
            return printedPool;
        }
        PlayerView controller = host.optionalId(Attributes.CONTROLLER)
                .map(game.view()::player)
                .orElse(null);
        CostContext ctx = new CostContext(
                game,
                card,
                equipmentView,
                GameActionType.ACTION,
                host,
                controller,
                null,
                parsePrintedCost(card, Card.BLOOD_COST),
                printedPool,
                0,
                0,
                0,
                0);
        return effectiveCost(ctx).poolCost();
    }

    /**
     * Computes the effective blood and pool cost for the given {@link CostContext},
     * summing base printed costs, variable costs, and all active {@link CostModifier}s,
     * floored at {@code 0}.
     *
     * @param context the cost evaluation context, must not be null
     * @return non-negative effective blood and pool cost
     */
    public static EffectiveCost effectiveCost(CostContext context) {
        Objects.requireNonNull(context, "CostContext is null");
        int blood = context.baseBloodCost() + context.variableBloodCost();
        int pool = context.basePoolCost() + context.variablePoolCost();
        int conviction = context.baseConvictionCost() + context.variableConvictionCost();

        Game game = context.game();
        if (game != null) {
            // Pre-addition blood cost multipliers (e.g. Thin-Blooded Seer 101971 [PIB 20150917] [RTR 20070707])
            if (blood > 0) {
                for (View view : game.views().toList()) {
                    if (!isInPlayRegion(view)
                            || view.isAnyContested()
                            || CombatModifier.isPermanentSuppressed(game, view)
                            || CardRequirements.isMinionSpecialAbilitiesSuppressed(game, view)) {
                        continue;
                    }
                    Optional<Card> cardOpt = view.optionalCard();
                    if (cardOpt.isPresent()) {
                        for (CostModifier modifier : cardOpt.get().costModifiers()) {
                            int mult = modifier.bloodMultiplier(view, context);
                            if (mult > 1) {
                                blood *= mult;
                            }
                        }
                    }
                    Optional<Card> mergedOpt = view.optionalMergedCard();
                    if (mergedOpt.isPresent()
                            && (cardOpt.isEmpty() || !mergedOpt.get().id().equals(cardOpt.get().id()))) {
                        for (CostModifier modifier : mergedOpt.get().costModifiers()) {
                            int mult = modifier.bloodMultiplier(view, context);
                            if (mult > 1) {
                                blood *= mult;
                            }
                        }
                    }
                }
            }
            for (View view : game.views().toList()) {
                if (!isInPlayRegion(view)
                        || view.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, view)
                        || CardRequirements.isMinionSpecialAbilitiesSuppressed(game, view)) {
                    continue;
                }
                Optional<Card> cardOpt = view.optionalCard();
                if (cardOpt.isEmpty()) {
                    continue;
                }
                if ("101100".equals(view.optionalString(Attributes.CARD_ID).orElse(null))
                        && isLibertasSurchargeApplicable(game, view, context)) {
                    blood += 1;
                }
                for (CostModifier modifier : cardOpt.get().costModifiers()) {
                    CostDelta delta = modifier.delta(view, context);
                    if (delta != null) {
                        blood += delta.bloodDelta();
                        pool += delta.poolDelta();
                    }
                }
                Optional<Card> mergedOpt = view.optionalMergedCard();
                if (mergedOpt.isPresent() && !mergedOpt.get().id().equals(cardOpt.get().id())) {
                    for (CostModifier modifier : mergedOpt.get().costModifiers()) {
                        CostDelta delta = modifier.delta(view, context);
                        if (delta != null) {
                            blood += delta.bloodDelta();
                            pool += delta.poolDelta();
                        }
                    }
                }
            }
            // Active action-card cost modifiers while in Region.AS_IS_PLAYED
            // (e.g., Suspension of Disbelief [CHI] 101911).
            View activeActionSource = game.view().currentAction()
                    .flatMap(ActionView::sourceCard)
                    .filter(src -> !isInPlayRegion(src))
                    .orElse(null);
            if (activeActionSource != null) {
                Optional<Card> srcCard = activeActionSource.optionalCard();
                if (srcCard.isPresent()) {
                    for (CostModifier modifier : srcCard.get().costModifiers()) {
                        CostDelta delta = modifier.delta(activeActionSource, context);
                        if (delta != null) {
                            blood += delta.bloodDelta();
                            pool += delta.poolDelta();
                        }
                    }
                }
            }
            Optional<ActionView> currentAction = game.view().currentAction();
            if (currentAction.isPresent()) {
                for (ActionEffectView effectView : currentAction.get().attachedEffects()) {
                    for (CostModifier modifier : effectView.definition().costModifiers()) {
                        CostDelta delta = modifier.delta(effectView, context);
                        if (delta != null) {
                            blood += delta.bloodDelta();
                            pool += delta.poolDelta();
                        }
                    }
                }
            }
            Optional<CombatView> currentCombat = game.view().currentCombat();
            if (currentCombat.isPresent()) {
                for (CombatEffectView effectView : currentCombat.get().attachedEffects()) {
                    for (CostModifier modifier : effectView.definition().costModifiers()) {
                        CostDelta delta = modifier.delta(effectView, context);
                        if (delta != null) {
                            blood += delta.bloodDelta();
                            pool += delta.poolDelta();
                        }
                    }
                }
                if (blood > 0
                        && context.actionType() == GameActionType.COMBAT
                        && context.payingMinion() != null
                        && (context.sourceCardView() == null || !isInPlayRegion(context.sourceCardView()))) {
                    boolean hasInnerEssence = currentCombat.get().attachedEffects().stream()
                            .anyMatch(e -> Optional.of(context.payingMinion().id()).equals(e.subjectId())
                                    && e.optionalBoolean(Attributes.INNER_ESSENCE_DISCOUNT_READY, false)
                                    && !e.optionalBoolean(Attributes.INNER_ESSENCE_DISCOUNT_OPT_OUT, false));
                    if (hasInnerEssence) {
                        blood -= 1;
                    }
                }
                // Father Anthony (102380): cards requiring a Discipline played by a vampire in combat
                // with Father Anthony cost an additional blood.
                if (context.actionType() == GameActionType.COMBAT
                        && context.payingMinion() != null
                        && (context.sourceCardView() == null || !isInPlayRegion(context.sourceCardView()))
                        && net.vekn.vtes.cards.CardRequirements.isVampire().test(game, context.payingMinion())
                        && cardRequiresAnyDiscipline(context)) {
                    CombatView combat = currentCombat.get();
                    if (combat.isCombatant(context.payingMinion().id())) {
                        UUID oppId = combat.opposingMinionId(context.payingMinion().id());
                        if (oppId != null && game.hasView(oppId)) {
                            View opp = game.getView(oppId);
                            if (opp.isInPlay()
                                    && !opp.isAnyContested()
                                    && !CombatModifier.isPermanentSuppressed(game, opp)
                                    && "102380".equals(opp.optionalString(Attributes.CARD_ID).orElse(null))) {
                                blood += 1;
                            }
                        }
                    }
                }
            }
        }
        blood = Math.max(0, blood);
        pool = Math.max(0, pool);
        if (game != null) {
            int postBlood = 0;
            int postPool = 0;
            for (View view : game.views().toList()) {
                if (!isInPlayRegion(view)) {
                    continue;
                }
                Optional<Card> cardOpt = view.optionalCard();
                if (cardOpt.isEmpty()) {
                    continue;
                }
                for (CostModifier modifier : cardOpt.get().costModifiers()) {
                    CostDelta delta = modifier.postReductionDelta(view, context, blood, pool);
                    if (delta != null) {
                        postBlood += delta.bloodDelta();
                        postPool += delta.poolDelta();
                    }
                }
                Optional<Card> mergedOpt = view.optionalMergedCard();
                if (mergedOpt.isPresent() && !mergedOpt.get().id().equals(cardOpt.get().id())) {
                    for (CostModifier modifier : mergedOpt.get().costModifiers()) {
                        CostDelta delta = modifier.postReductionDelta(view, context, blood, pool);
                        if (delta != null) {
                            postBlood += delta.bloodDelta();
                            postPool += delta.poolDelta();
                        }
                    }
                }
            }
            blood = Math.max(0, blood + postBlood);
            pool = Math.max(0, pool + postPool);
        }
        return new EffectiveCost(blood, pool, Math.max(0, conviction));
    }

    private static boolean isLibertasSurchargeApplicable(Game game, View libertasView, CostContext context) {
        if (context.card() == null || context.payingMinion() == null) {
            return false;
        }
        if (context.sourceCardView() != null && isInPlayRegion(context.sourceCardView())) {
            return false;
        }
        boolean usesDomOrPre;
        List<String> usedDiscs = context.gameActionDefinition() != null
                ? context.gameActionDefinition().requiredDisciplines()
                : List.of();
        if (!usedDiscs.isEmpty()) {
            usesDomOrPre = usedDiscs.stream().anyMatch(d -> "dom".equalsIgnoreCase(d)
                    || "pre".equalsIgnoreCase(d)
                    || Disciplines.DOMINATE.equalsIgnoreCase(d)
                    || Disciplines.PRESENCE.equalsIgnoreCase(d));
        } else {
            usesDomOrPre = context.card().get(Disciplines.DOMINATE) != null
                    || context.card().get(Disciplines.PRESENCE) != null;
        }
        if (!usesDomOrPre) {
            return false;
        }
        UUID hostId = libertasView.attachedToId().orElse(null);
        if (hostId == null || hostId.equals(context.payingMinion().id())) {
            return false;
        }
        View host = game.views().filter(v -> hostId.equals(v.id())).findFirst().orElse(null);
        if (host == null || !host.isInPlay() || host.isAnyContested()
                || !CardRequirements.hasSect(Sect.ANARCH).test(game, host)) {
            return false;
        }
        boolean acting = game.view().currentAction()
                .filter(a -> hostId.equals(a.actingMinionId()))
                .isPresent();
        boolean attemptingBlock = game.view().currentAction()
                .filter(a -> a.blockingMinionId().map(hostId::equals).orElse(false))
                .isPresent();
        boolean inCombat = game.view().currentCombat()
                .filter(c -> c.isCombatant(hostId))
                .isPresent();
        return acting || attemptingBlock || inCombat;
    }

    /**
     * Checks whether the paying minion/player can cover the effective cost of
     * {@code context} using default sources (minion blood / player pool) plus any
     * active {@link AlternateCostSource}s in play.
     *
     * @param context the cost evaluation context, must not be null
     * @return {@code true} if the effective cost can be paid
     */
    public static boolean canPayEffectiveCost(CostContext context) {
        Objects.requireNonNull(context, "CostContext is null");
        EffectiveCost effective = effectiveCost(context);
        if (effective.isZero()) {
            return true;
        }
        int availableBlood = availableMinionBlood(context.payingMinion());
        int availablePool = context.payingPlayer() != null
                ? context.payingPlayer().pool()
                : 0;

        int sharedBloodAndPool = 0;
        Game game = context.game();
        if (game != null) {
            for (View view : game.views().toList()) {
                if (!isInPlayRegion(view)
                        || view.isAnyContested()
                        || CombatModifier.isPermanentSuppressed(game, view)
                        || CardRequirements.isMinionSpecialAbilitiesSuppressed(game, view)) {
                    continue;
                }
                Optional<Card> cardOpt = view.optionalCard();
                if (cardOpt.isPresent()) {
                    for (AlternateCostSource source : cardOpt.get().alternateCostSources()) {
                        int shared = source.sharedBloodAndPoolContribution(context);
                        if (shared >= 0) {
                            sharedBloodAndPool += shared;
                        } else {
                            availableBlood += Math.max(0, source.availableBloodContribution(context, effective.poolCost()));
                            availablePool += Math.max(0, source.availablePoolContribution(context, effective.bloodCost()));
                        }
                    }
                }
                Optional<Card> mergedOpt = view.optionalMergedCard();
                if (mergedOpt.isPresent()) {
                    for (AlternateCostSource source : mergedOpt.get().alternateCostSources()) {
                        int shared = source.sharedBloodAndPoolContribution(context);
                        if (shared >= 0) {
                            sharedBloodAndPool += shared;
                        } else {
                            availableBlood += Math.max(0, source.availableBloodContribution(context, effective.poolCost()));
                            availablePool += Math.max(0, source.availablePoolContribution(context, effective.bloodCost()));
                        }
                    }
                }
            }
        }
        int availableConviction = StandardGameActions.convictionCount(context.payingMinion());
        int bloodShortfall = Math.max(0, effective.bloodCost() - availableBlood);
        int poolShortfall = Math.max(0, effective.poolCost() - availablePool);
        return (bloodShortfall + poolShortfall) <= sharedBloodAndPool
                && availableConviction >= effective.convictionCost();
    }

    /**
     * Checks whether any alternate-payment {@link GameActionDefinition} (excluding
     * {@link #PAY_COST_ACTION_ID} and {@link #PAY_REMAINING_COST_ACTION_ID}) is
     * currently assignable and usable for {@code payingPlayerId} while
     * {@link GameWindow#PAY_COST} is open.
     *
     * @param game           the current game instance
     * @param payingPlayerId the paying player's UUID
     * @return {@code true} if at least one alternate-payment sub-action is usable
     */
    public static boolean hasUsableAlternatePaymentActions(Game game, UUID payingPlayerId) {
        Objects.requireNonNull(game, "game is null");
        if (payingPlayerId == null) {
            return false;
        }
        PlayerView player = game.view().player(payingPlayerId);

        List<View> candidateViews = game.views()
                .filter(v -> v.type() != EntityType.GAME_ACTION)
                .filter(v -> payingPlayerId.equals(v.controllerId()))
                .toList();

        for (View view : candidateViews) {
            for (GameActionDefinition def : view.gameActions()) {
                if (def == null || isInternalPayCostAction(def.id())) {
                    continue;
                }
                if (def.type() == GameActionType.USE
                        && def.isUsableInPayCost()
                        && def.isAssignable(game, view)
                        && def.isUsable(game, view, view)) {
                    return true;
                }
            }
            List<String> providedIds = view.optionalCard()
                    .map(Card::providedGameActionIds)
                    .orElse(List.of());
            for (String providedId : providedIds) {
                if (isInternalPayCostAction(providedId)) {
                    continue;
                }
                GameActionDefinition def = resolveDefinition(game, providedId);
                if (def == null || def.type() != GameActionType.USE || !def.isUsableInPayCost()) {
                    continue;
                }
                if (def.isAssignable(game, player) && def.isUsable(game, view, player)) {
                    return true;
                }
                for (View subject : candidateViews) {
                    if (def.isAssignable(game, subject) && def.isUsable(game, view, subject)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Initiates or automatically resolves cost payment for a played
     * {@link GameActionView} (Master, Modifier, Reaction, or Combat card).
     *
     * @param game             the current game instance
     * @param targetActionView the played game action awaiting cost payment
     * @return payment outcome status
     */
    public static PaymentStatus openOrAutoPayForGameAction(Game game, GameActionView targetActionView) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(targetActionView, "Target GameActionView is null");
        View sourceCardView = targetActionView.provider()
                .filter(v -> v.type() == EntityType.CARD)
                .or(() -> targetActionView.subject().filter(v -> v.type() == EntityType.CARD))
                .orElse(null);
        Card card = sourceCardView != null ? sourceCardView.optionalCard().orElse(null) : null;
        if (card == null) {
            card = targetActionView.definition().cardId()
                    .flatMap(id -> Optional.ofNullable(game.cards().byId(id)))
                    .orElse(null);
        }
        View payingMinion = targetActionView.subject()
                .filter(v -> v.type() == EntityType.MINION || v.optionalCard().map(Card::isCrypt).orElse(false)
                        || "Ally".equals(v.get(Card.TYPE)))
                .orElse(null);
        PlayerView payingPlayer = targetActionView.controller() instanceof PlayerView pv ? pv : null;
        String effectLevel = targetActionView.optionalString(Attributes.EFFECT_LEVEL).orElse(null);

        boolean fromInPlayPermanent = sourceCardView != null
                && (isInPlayRegion(sourceCardView)
                || (card != null && card.providedGameActionIds().contains(targetActionView.definition().id())));
        String masterCardId = card != null ? card.id() : null;
        boolean isMinionTap = "101217".equals(masterCardId);
        boolean isVillein = "102121".equals(masterCardId);
        int targetSurcharge = (!fromInPlayPermanent && targetActionView.definition().type() == GameActionType.MASTER)
                ? computeTargetMasterSurcharge(game, targetActionView, isVillein)
                : 0;
        // Villein (102121): "Cards named Minion Tap cost you +1 pool to play" (player-wide per active Villein).
        int minionTapVilleinSurcharge = (!fromInPlayPermanent && isMinionTap && payingPlayer != null)
                ? countControlledActiveVilleins(game, payingPlayer.id())
                : 0;
        CostContext context = new CostContext(
                game,
                card,
                sourceCardView,
                targetActionView.definition().type(),
                payingMinion,
                payingPlayer,
                effectLevel,
                fromInPlayPermanent ? 0 : parsePrintedCost(card, Card.BLOOD_COST)
                        + targetActionView.definition().bloodCostDelta(),
                fromInPlayPermanent ? 0 : parsePrintedCost(card, Card.POOL_COST),
                targetActionView.definition().variableBloodCost(game, targetActionView),
                targetActionView.definition().variablePoolCost(game, targetActionView)
                        + targetSurcharge + minionTapVilleinSurcharge,
                fromInPlayPermanent ? 0 : parsePrintedCost(card, Card.CONVICTION_COST),
                0,
                targetActionView.definition());

        return openOrAutoPay(game, context, targetActionView, null);
    }

    /**
     * Checks whether {@code subject} can pay the effective blood cost (including active combat
     * surcharges such as {@code Wave of Lethargy} or {@code Terror Frenzy [ANI]}) for playing
     * {@code def} as a hand-played combat card.
     *
     * @param game     current game instance
     * @param provider card view being played, may be null
     * @param subject  acting/paying minion view
     * @param def      game action definition being evaluated
     * @return {@code true} when effective blood cost is {@code 0} or affordable
     */
    public static boolean canAffordCombatCardAction(
            Game game, View provider, View subject, GameActionDefinition def) {
        if (game == null || subject == null || def == null) {
            return true;
        }
        if (provider != null && isInPlayRegion(provider)) {
            return true;
        }
        Card card = provider != null ? provider.optionalCard().orElse(null) : null;
        if (card == null) {
            card = def.cardId().flatMap(id -> Optional.ofNullable(game.cards().byId(id))).orElse(null);
        }
        if (card == null) {
            return true;
        }
        int printedBlood = parsePrintedCost(card, Card.BLOOD_COST) + def.bloodCostDelta();
        PlayerView payingPlayer = subject.optionalId(Attributes.CONTROLLER)
                .filter(game::hasView)
                .map(id -> game.getView(id, PlayerView.class))
                .orElse(null);
        CostContext ctx = new CostContext(
                game,
                card,
                provider,
                def.type(),
                subject,
                payingPlayer,
                null,
                printedBlood,
                parsePrintedCost(card, Card.POOL_COST),
                0,
                0,
                parsePrintedCost(card, Card.CONVICTION_COST),
                0,
                def);
        return canPayEffectiveCost(ctx);
    }

    /**
     * Counts all active, uncontested, non-suppressed {@code Villein} ({@code 102121}) cards
     * controlled by {@code playerId} (each adding {@code +1} pool to any {@code Minion Tap} played
     * by that Methuselah).
     *
     * @param game     active game
     * @param playerId Methuselah UUID
     * @return count of active controlled Villein cards
     */
    public static int countControlledActiveVilleins(Game game, UUID playerId) {
        if (game == null || playerId == null) {
            return 0;
        }
        return (int) game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, v)
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "102121".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static int computeTargetMasterSurcharge(
            Game game, GameActionView masterAction, boolean includeAttachedVillein) {
        Set<UUID> checkedMinions = new java.util.HashSet<>();
        int surcharge = 0;
        for (String attr : List.of(
                Attributes.TARGET_MINION,
                Attributes.TARGET_MINION_2,
                Attributes.TARGET,
                Attributes.TARGET_MINIONS)) {
            String raw = masterAction.optionalString(attr).orElse(null);
            if (raw == null || raw.isBlank()) {
                continue;
            }
            for (String token : raw.split(",")) {
                String trimmed = token.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                UUID targetId;
                try {
                    targetId = UUID.fromString(trimmed);
                } catch (IllegalArgumentException ignored) {
                    continue;
                }
                if (!checkedMinions.add(targetId)) {
                    continue;
                }
                View target = game.hasView(targetId) ? game.getView(targetId) : null;
                if (target == null) {
                    continue;
                }
                boolean hasSecureHaven = target.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "101711".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                if (hasSecureHaven) {
                    surcharge++;
                }
                if (includeAttachedVillein) {
                    long villeinCount = target.attachedViews().stream().filter(att -> att.isInPlay()
                                    && !att.isAnyContested()
                                    && !CombatModifier.isPermanentSuppressed(game, att)
                                    && "102121".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                            .count();
                    surcharge += (int) villeinCount;
                }
            }
        }
        return surcharge;
    }

    /**
     * Initiates or automatically resolves cost payment for a successful
     * {@link ActionView} (Action, Political Action, Equipment, Ally, or Retainer).
     *
     * @param game         the current game instance
     * @param targetAction the successful minion action awaiting cost payment
     * @return payment outcome status
     */
    public static PaymentStatus openOrAutoPayForAction(Game game, ActionView targetAction) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(targetAction, "Target ActionView is null");
        View sourceCardView = targetAction.sourceCard().orElse(null);
        Card card = sourceCardView != null ? sourceCardView.optionalCard().orElse(null) : null;
        View payingMinion = targetAction.actingMinion();
        PlayerView payingPlayer = targetAction.actingPlayer();
        String effectLevel = targetAction.optionalString(Attributes.EFFECT_LEVEL).orElse(null);

        boolean fromInPlayPermanent = sourceCardView != null
                && (isInPlayRegion(sourceCardView)
                || targetAction.optionalBoolean("requireProviderAttachedToActor", false)
                || (card != null && card.providedGameActionIds().contains(targetAction.definition().id())));
        net.vekn.vtes.effects.definitions.GameActionDefinition gaDef = game.gameActionDefinitions()
                .findById(targetAction.definition().id())
                .orElse(null);
        int aliaPoolSurcharge = (targetAction.isDirected()
                && targetAction.targetMinion()
                .filter(m -> m.isInPlay()
                        && !m.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, m)
                        && "100039".equals(m.optionalString(Attributes.CARD_ID).orElse(null)))
                .isPresent()) ? 1 : 0;
        // Kaymakli Barrier (101034): directed actions cost the attached vampire an additional blood.
        int kaymakliBloodSurcharge = (targetAction.isDirected() && payingMinion != null)
                ? (int) payingMinion.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "101034".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count()
                : 0;
        // Lock (101118) [LSJ 20080809-2]: other Methuselahs' actions targeting the locked minion
        // cost monsters an additional blood (vampire) or life (monster ally).
        int lockMonsterSurcharge = countLockMonsterTargetSurcharge(game, targetAction, payingMinion);
        if (lockMonsterSurcharge > 0
                && payingMinion != null
                && !CardRequirements.isVampire().test(game, payingMinion)) {
            int life = payingMinion.optionalInteger(Attributes.LIFE, 0);
            if (life < lockMonsterSurcharge) {
                return PaymentStatus.FIZZLED;
            }
            int nextLife = life - lockMonsterSurcharge;
            payingMinion.set(Attributes.LIFE, nextLife);
            if (nextLife <= 0) {
                game.queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                        payingMinion.id(), Region.ASH_HEAP, net.vekn.vtes.enums.RegionChangeCause.ZERO_LIFE));
            }
            lockMonsterSurcharge = 0;
        }
        int printedBlood = fromInPlayPermanent
                ? 0
                : Math.max(0, parsePrintedCost(card, Card.BLOOD_COST)
                + (gaDef != null ? gaDef.bloodCostDelta() : 0));
        CostContext context = new CostContext(
                game,
                card,
                sourceCardView,
                GameActionType.ACTION,
                payingMinion,
                payingPlayer,
                effectLevel,
                printedBlood,
                fromInPlayPermanent ? 0 : parsePrintedCost(card, Card.POOL_COST),
                targetAction.definition().variableBloodCost(game, targetAction)
                        + kaymakliBloodSurcharge + lockMonsterSurcharge,
                targetAction.definition().variablePoolCost(game, targetAction) + aliaPoolSurcharge,
                fromInPlayPermanent ? 0 : parsePrintedCost(card, Card.CONVICTION_COST),
                0,
                gaDef);

        return openOrAutoPay(game, context, null, targetAction);
    }

    private static int countLockMonsterTargetSurcharge(Game game, ActionView targetAction, View payingMinion) {
        if (game == null || targetAction == null || payingMinion == null
                || !CardRequirements.isMonster().test(game, payingMinion)) {
            return 0;
        }
        UUID actingCtrl = targetAction.actingPlayerId();
        java.util.Set<UUID> targetIds = new java.util.LinkedHashSet<>();
        for (String attr : List.of(
                Attributes.TARGET_MINION, Attributes.TARGET_MINION_2, Attributes.TARGET_CARD, Attributes.TARGET)) {
            targetAction.optionalString(attr).ifPresent(raw -> {
                String trimmed = raw.trim();
                if (!trimmed.isEmpty()) {
                    try {
                        targetIds.add(UUID.fromString(trimmed));
                    } catch (IllegalArgumentException ignored) {
                        // ignore non-UUID option strings (e.g. "CORRUPTION")
                    }
                }
            });
        }
        String multi = targetAction.optionalString(Attributes.TARGET_MINIONS).orElse("");
        if (!multi.isBlank()) {
            for (String tok : multi.split(",")) {
                String t = tok.trim();
                if (!t.isEmpty()) {
                    try {
                        targetIds.add(UUID.fromString(t));
                    } catch (IllegalArgumentException ignored) {
                        // ignore non-UUID tokens
                    }
                }
            }
        }
        int surcharge = 0;
        for (UUID tid : targetIds) {
            if (!game.hasView(tid)) {
                continue;
            }
            View target = game.getView(tid);
            if (!target.isInPlay()
                    || actingCtrl.equals(target.optionalId(Attributes.CONTROLLER).orElse(null))) {
                continue;
            }
            surcharge += (int) target.attachedViews().stream()
                    .filter(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !CombatModifier.isPermanentSuppressed(game, att)
                            && "101118".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
        }
        return surcharge;
    }

    private static PaymentStatus openOrAutoPay(
            Game game,
            CostContext context,
            GameActionView targetGameAction,
            ActionView targetAction) {
        View targetView = targetGameAction != null ? targetGameAction : targetAction;
        EffectiveCost effective = effectiveCost(context);
        if (context.payingPlayer() != null
                && context.card() != null
                && (context.card().isLocation()
                || "Equipment".equalsIgnoreCase(context.card().get(Card.TYPE)))
                && (context.baseBloodCost() + context.variableBloodCost() > 0
                || context.basePoolCost() + context.variablePoolCost() > 0)) {
            UUID payerId = context.payingPlayer().id();
            game.views()
                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                            && !v.isContested()
                            && payerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && "200164".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && !v.isUsedThisTurn("200164:cost_reduction"))
                    .findFirst()
                    .ifPresent(baldesar -> baldesar.markUsedThisTurn("200164:cost_reduction"));
        }
        if (context.actionType() == GameActionType.COMBAT
                && context.payingMinion() != null
                && (context.sourceCardView() == null || !isInPlayRegion(context.sourceCardView()))
                && (context.baseBloodCost() + context.variableBloodCost()) > 0) {
            game.view().currentCombat().ifPresent(combat -> combat.attachedEffects().stream()
                    .filter(e -> Optional.of(context.payingMinion().id()).equals(e.subjectId())
                            && e.optionalBoolean(Attributes.INNER_ESSENCE_DISCOUNT_READY, false)
                            && !e.optionalBoolean(Attributes.INNER_ESSENCE_DISCOUNT_OPT_OUT, false))
                    .findFirst()
                    .ifPresent(e -> {
                        // Only consume Inner Essence if it actually reduced blood cost (>0 before Inner Essence).
                        e.set(Attributes.INNER_ESSENCE_DISCOUNT_OPT_OUT, true);
                        int bloodWithoutInnerEssence = effectiveCost(context).bloodCost();
                        e.set(Attributes.INNER_ESSENCE_DISCOUNT_OPT_OUT, false);
                        if (bloodWithoutInnerEssence > effective.bloodCost()) {
                            e.set(Attributes.INNER_ESSENCE_DISCOUNT_READY, false);
                        }
                    }));
        }
        if (targetAction != null && effective.bloodCost() > 0) {
            targetAction.set(Attributes.PAID_BLOOD_COST, effective.bloodCost());
        }
        if (effective.isZero()) {
            targetView.set(Attributes.COST_PAID, true);
            return PaymentStatus.PAID_IMMEDIATELY;
        }

        UUID payingPlayerId = context.payingPlayer() != null ? context.payingPlayer().id() : null;
        if (payingPlayerId == null) {
            targetView.set(Attributes.COST_FIZZLED, true);
            return PaymentStatus.FIZZLED;
        }

        UUID payCostId = UUID.randomUUID();
        GameWindow prevWindow = game.view().currentWindow();
        Entity.Builder builder = Entity.builder()
                .id(payCostId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, payingPlayerId)
                .attribute(Attributes.CONTROLLER, payingPlayerId)
                .attribute(Attributes.GAME_ACTION_ID, PAY_COST_ACTION_ID)
                .attribute(Attributes.ACTION_STATE, GameActionState.GATHERING_ARGUMENTS)
                .attribute(Attributes.BLOOD_COST_REMAINING, Integer.toString(effective.bloodCost()))
                .attribute(Attributes.POOL_COST_REMAINING, Integer.toString(effective.poolCost()))
                .attribute(Attributes.CONVICTION_COST_REMAINING, Integer.toString(effective.convictionCost()))
                .attribute(Attributes.COST_PAYING_PLAYER, payingPlayerId)
                .attribute(Attributes.PREVIOUS_GAME_WINDOW, prevWindow);

        if (context.sourceCardView() != null) {
            builder.attribute(Attributes.COST_SOURCE_CARD, context.sourceCardView().id());
        }
        if (context.payingMinion() != null) {
            builder.attribute(Attributes.COST_PAYING_MINION, context.payingMinion().id());
        }
        if (targetGameAction != null) {
            builder.attribute(Attributes.COST_TARGET_GAME_ACTION, targetGameAction.id());
        }
        if (targetAction != null) {
            builder.attribute(Attributes.COST_TARGET_ACTION, targetAction.id());
        }
        game.view().optionalId(Attributes.GAME_ACTION)
                .ifPresent(parentId -> builder.attribute(Attributes.PARENT, parentId));

        game.registerEntity(builder.build());
        GameActionView payCostView = game.getView(payCostId, GameActionView.class);
        payCostView.reconcile();
        game.view().set(Attributes.GAME_ACTION, payCostId);
        game.view().setWindow(GameWindow.PAY_COST);
        game.view().setPriorityPlayer(payingPlayerId);

        if (!hasUsableAlternatePaymentActions(game, payingPlayerId)) {
            if (canPayRemainingFromDefault(game, payCostView)) {
                deductRemainingFromDefault(game, payCostView);
                targetView.set(Attributes.COST_PAID, true);
                restoreWindowAndRemovePayCost(game, payCostView, prevWindow);
                return PaymentStatus.PAID_IMMEDIATELY;
            }
            targetView.set(Attributes.COST_FIZZLED, true);
            restoreWindowAndRemovePayCost(game, payCostView, prevWindow);
            return PaymentStatus.FIZZLED;
        }

        return PaymentStatus.AWAITING_PAYMENT;
    }

    /**
     * Reduces the remaining blood and/or pool cost on the active {@code PAY_COST}
     * {@link GameActionView} (either the current game action or its parent).
     *
     * @param game      the current game instance
     * @param bloodPaid amount of blood cost covered
     * @param poolPaid  amount of pool cost covered
     */
    public static void reduceRemainingCost(Game game, int bloodPaid, int poolPaid) {
        findActivePayCostView(game).ifPresent(payCostView -> {
            int remBlood = Math.max(0, payCostView.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0) - bloodPaid);
            int remPool = Math.max(0, payCostView.optionalInteger(Attributes.POOL_COST_REMAINING, 0) - poolPaid);
            payCostView.set(Attributes.BLOOD_COST_REMAINING, remBlood);
            payCostView.set(Attributes.POOL_COST_REMAINING, remPool);
        });
    }

    /**
     * Checks whether the paying minion and paying player on {@code payCostView} have
     * enough blood and pool to cover the remaining unpaid cost from default sources.
     *
     * @param game        the current game instance
     * @param payCostView the active {@code PAY_COST} game action view
     * @return {@code true} if default sources can pay the remaining cost
     */
    public static boolean canPayRemainingFromDefault(Game game, GameActionView payCostView) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(payCostView, "payCostView is null");
        int remBlood = payCostView.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0);
        int remPool = payCostView.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
        int remConviction = payCostView.optionalInteger(Attributes.CONVICTION_COST_REMAINING, 0);
        if (remBlood > 0) {
            View minion = payCostView.optionalId(Attributes.COST_PAYING_MINION)
                    .map(game::getView)
                    .orElse(null);
            if (minion == null || availableMinionBlood(minion) < remBlood) {
                return false;
            }
        }
        if (remPool > 0) {
            PlayerView player = payCostView.optionalId(Attributes.COST_PAYING_PLAYER)
                    .map(id -> game.getView(id, PlayerView.class))
                    .orElse(null);
            if (player == null || player.pool() < remPool) {
                return false;
            }
        }
        if (remConviction > 0) {
            View minion = payCostView.optionalId(Attributes.COST_PAYING_MINION)
                    .map(game::getView)
                    .orElse(null);
            if (minion == null || StandardGameActions.convictionCount(minion) < remConviction) {
                return false;
            }
        }
        return true;
    }

    /**
     * Deducts the remaining blood and pool cost from default sources without yet
     * popping the {@code PAY_COST} view (used by {@code PAY_REMAINING_COST} so
     * {@code handleGameActionFinalize} can pop the sub-action first and then
     * auto-complete {@code PAY_COST}).
     *
     * @param game        the current game instance
     * @param payCostView the active {@code PAY_COST} game action view
     */
    public static void payRemainingOnly(Game game, GameActionView payCostView) {
        if (!canPayRemainingFromDefault(game, payCostView)) {
            return;
        }
        deductRemainingFromDefault(game, payCostView);
    }

    /**
     * Deducts the remaining blood and pool cost from default sources and completes
     * the interactive {@code PAY_COST} window.
     *
     * @param game        the current game instance
     * @param payCostView the active {@code PAY_COST} game action view
     */
    public static void payRemainingAndComplete(Game game, GameActionView payCostView) {
        if (!canPayRemainingFromDefault(game, payCostView)) {
            completePayCost(game, payCostView, true);
            return;
        }
        deductRemainingFromDefault(game, payCostView);
        completePayCost(game, payCostView, false);
    }

    /**
     * Checks after a child alternate-payment {@code USE} action finishes whether
     * the parent {@code PAY_COST} action is now fully paid or has no remaining usable
     * alternate-payment actions.
     *
     * @param game        the current game instance
     * @param payCostView the parent {@code PAY_COST} game action view
     */
    public static void checkAutoCompleteAfterSubAction(Game game, GameActionView payCostView) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(payCostView, "payCostView is null");
        int remBlood = payCostView.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0);
        int remPool = payCostView.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
        int remConviction = payCostView.optionalInteger(Attributes.CONVICTION_COST_REMAINING, 0);
        if (remBlood <= 0 && remPool <= 0 && remConviction <= 0) {
            completePayCost(game, payCostView, false);
            return;
        }
        UUID payingPlayerId = payCostView.optionalId(Attributes.COST_PAYING_PLAYER).orElse(null);
        if (!hasUsableAlternatePaymentActions(game, payingPlayerId)) {
            payRemainingAndComplete(game, payCostView);
        }
    }

    /**
     * Finds the currently active {@code PAY_COST} {@link GameActionView}, checking both
     * the top of the stack and its immediate parent.
     *
     * @param game the current game instance
     * @return optional active {@code PAY_COST} view
     */
    public static Optional<GameActionView> findActivePayCostView(Game game) {
        Objects.requireNonNull(game, "game is null");
        Optional<GameActionView> current = game.view().currentGameAction();
        if (current.isEmpty()) {
            return Optional.empty();
        }
        GameActionView view = current.get();
        if (PAY_COST_ACTION_ID.equals(view.get(Attributes.GAME_ACTION_ID))) {
            return Optional.of(view);
        }
        GameActionView parent = view.parent();
        if (parent != null && PAY_COST_ACTION_ID.equals(parent.get(Attributes.GAME_ACTION_ID))) {
            return Optional.of(parent);
        }
        return Optional.empty();
    }

    private static void captureRetainQuickBlood(Game game, GameActionView payCostView, View minion, int spentBlood) {
        if (game == null || payCostView == null || minion == null || spentBlood <= 0) {
            return;
        }
        GameActionView parent = payCostView.parent();
        if (parent == null || parent.provider().filter(View::isInPlay).isPresent()) {
            return;
        }
        boolean usesCelOrQui = parent.definition().requiredDisciplines().stream()
                .anyMatch(d -> "cel".equalsIgnoreCase(d) || "qui".equalsIgnoreCase(d));
        if (!usesCelOrQui) {
            usesCelOrQui = parent.provider()
                    .flatMap(View::optionalCard)
                    .map(c -> c.get(Disciplines.CELERITY) != null || c.get(Disciplines.QUIETUS) != null)
                    .orElse(false);
        }
        if (!usesCelOrQui) {
            return;
        }
        minion.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "101618".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .ifPresent(rtqb -> rtqb.set(Attributes.BLOOD, rtqb.optionalInteger(Attributes.BLOOD, 0) + spentBlood));
    }

    private static int availableMinionBlood(View minion) {
        if (minion == null) {
            return 0;
        }
        return CardRequirements.paysBloodWithLife(minion)
                ? minion.optionalInteger(Attributes.LIFE, 0)
                : minion.optionalInteger(Attributes.BLOOD, 0);
    }

    private static void deductRemainingFromDefault(Game game, GameActionView payCostView) {
        int remBlood = payCostView.optionalInteger(Attributes.BLOOD_COST_REMAINING, 0);
        int remPool = payCostView.optionalInteger(Attributes.POOL_COST_REMAINING, 0);
        int remConviction = payCostView.optionalInteger(Attributes.CONVICTION_COST_REMAINING, 0);
        if (remBlood > 0) {
            payCostView.optionalId(Attributes.COST_PAYING_MINION)
                    .map(game::getView)
                    .ifPresent(minion -> {
                        StandardGameActions.payBlood(minion, remBlood);
                        captureRetainQuickBlood(game, payCostView, minion, remBlood);
                    });
            payCostView.set(Attributes.BLOOD_COST_REMAINING, 0);
        }
        if (remPool > 0) {
            payCostView.optionalId(Attributes.COST_PAYING_PLAYER)
                    .map(id -> game.getView(id, PlayerView.class))
                    .ifPresent(player -> StandardGameActions.payPool(game, player, remPool));
            payCostView.set(Attributes.POOL_COST_REMAINING, 0);
        }
        if (remConviction > 0) {
            payCostView.optionalId(Attributes.COST_PAYING_MINION)
                    .map(game::getView)
                    .ifPresent(minion -> StandardGameActions.payConviction(minion, remConviction));
            payCostView.set(Attributes.CONVICTION_COST_REMAINING, 0);
        }
    }

    private static void completePayCost(Game game, GameActionView payCostView, boolean fizzled) {
        GameWindow prevWindow = payCostView.optionalEnum(Attributes.PREVIOUS_GAME_WINDOW,
                GameWindow.class, GameWindow.MINION_PHASE_ACTION);

        Optional<UUID> targetGameActionId = payCostView.optionalId(Attributes.COST_TARGET_GAME_ACTION);
        Optional<UUID> targetActionId = payCostView.optionalId(Attributes.COST_TARGET_ACTION);

        targetGameActionId.map(id -> game.getView(id, GameActionView.class)).ifPresent(target -> {
            target.set(Attributes.COST_PAID, !fizzled);
            target.set(Attributes.COST_FIZZLED, fizzled);
        });
        targetActionId.map(id -> game.getView(id, ActionView.class)).ifPresent(target -> {
            target.set(Attributes.COST_PAID, !fizzled);
            target.set(Attributes.COST_FIZZLED, fizzled);
        });

        restoreWindowAndRemovePayCost(game, payCostView, prevWindow);

        targetGameActionId.ifPresent(id -> game.queue().pushFirst(Events.gameActionFinalize(id)));
        targetActionId.ifPresent(id -> game.queue().pushFirst(Events.resolveAction(id)));
    }

    private static void restoreWindowAndRemovePayCost(Game game, GameActionView payCostView, GameWindow prevWindow) {
        game.view().set(Attributes.PRIORITY_PLAYER, (UUID) null);
        game.view().setWindow(prevWindow);
        game.removeGameAction(payCostView);
    }

    private static boolean cardRequiresAnyDiscipline(CostContext context) {
        if (context == null) {
            return false;
        }
        if (context.gameActionDefinition() != null
                && !context.gameActionDefinition().requiredDisciplines().isEmpty()) {
            return true;
        }
        Card card = context.card();
        if (card == null) {
            return false;
        }
        for (String d : net.vekn.vtes.cards.Disciplines.ALL) {
            if (card.get(d) != null) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInPlayRegion(View view) {
        if (view.isContested()) {
            return false;
        }
        Region region = view.optionalEnum(Attributes.REGION, Region.class, null);
        return region == Region.IN_PLAY || region == Region.READY || region == Region.TORPOR;
    }

    private static boolean isInternalPayCostAction(String actionId) {
        return PAY_COST_ACTION_ID.equals(actionId) || PAY_REMAINING_COST_ACTION_ID.equals(actionId);
    }

    private static GameActionDefinition resolveDefinition(Game game, String actionId) {
        try {
            return game.gameActionDefinitions().byId(actionId);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
