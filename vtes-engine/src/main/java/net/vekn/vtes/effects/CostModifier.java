package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Functional interface for cards and active effects that automatically modify
 * the blood or pool cost of playing a card or resolving an action.
 */
@FunctionalInterface
public interface CostModifier {

    /**
     * Computes the blood and pool cost delta contributed by this modifier for the
     * given cost evaluation context.
     *
     * @param context the cost evaluation context, must not be null
     * @return the cost delta (positive to increase cost, negative to reduce cost)
     */
    CostDelta delta(CostContext context);

    /**
     * Source-aware variant of {@link #delta(CostContext)}, defaulting to {@link #delta(CostContext)}.
     *
     * @param source  the in-play entity view providing this cost modifier, may be null
     * @param context the cost evaluation context, must not be null
     * @return the cost delta (positive to increase cost, negative to reduce cost)
     */
    default CostDelta delta(View source, CostContext context) {
        return delta(context);
    }

    /**
     * Creates a source-aware {@link CostModifier} delegating {@link #delta(View, CostContext)} to
     * {@code fn} (removing the need for a dummy single-arg {@link #delta(CostContext)} override).
     *
     * @param fn source-aware cost delta function, must not be null
     * @return cost modifier instance
     */
    static CostModifier of(java.util.function.BiFunction<View, CostContext, CostDelta> fn) {
        java.util.Objects.requireNonNull(fn, "fn is null");
        return new CostModifier() {
            @Override
            public CostDelta delta(CostContext context) {
                return CostDelta.ZERO;
            }

            @Override
            public CostDelta delta(View source, CostContext context) {
                CostDelta result = fn.apply(source, context);
                return result != null ? result : CostDelta.ZERO;
            }
        };
    }

    /**
     * Creates a source-aware {@link CostModifier} that applies {@code fn} only while {@code source}
     * is an active in-play entity ({@link View#isActiveInPlay()}).
     *
     * @param fn source-aware cost delta function, must not be null
     * @return cost modifier instance guarded by {@link View#isActiveInPlay()}
     */
    static CostModifier activePermanent(java.util.function.BiFunction<View, CostContext, CostDelta> fn) {
        java.util.Objects.requireNonNull(fn, "fn is null");
        return of((source, context) -> source != null && source.isActiveInPlay()
                ? fn.apply(source, context)
                : CostDelta.ZERO);
    }

    /**
     * Optional pre-addition blood cost multiplier evaluated before additive/subtractive
     * {@link #delta(View, CostContext)} modifiers (e.g., {@code Thin-Blooded Seer} {@code 101971}
     * per {@code [PIB 20150917]} / {@code [RTR 20070707]}). Values {@code <= 1} have no effect.
     *
     * @param source  the in-play entity view providing this cost modifier, may be null
     * @param context the cost evaluation context, must not be null
     * @return integer multiplier ({@code 1} for no change, {@code 2} to double blood cost)
     */
    default int bloodMultiplier(View source, CostContext context) {
        return 1;
    }

    /**
     * Optional post-reduction adjustment evaluated after primary cost reductions have been applied
     * and clamped at {@code 0}. Used for conditional surcharges such as {@code Jenna Cross}
     * ({@code 200688}, {@code [ANK 20200709]}) that only apply when a card still costs blood after
     * controller-ordered cost reductions.
     *
     * @param source       the in-play entity view providing this cost modifier, may be null
     * @param context      the cost evaluation context, must not be null
     * @param currentBlood non-negative blood cost after primary modifiers
     * @param currentPool  non-negative pool cost after primary modifiers
     * @return post-reduction cost delta
     */
    default CostDelta postReductionDelta(View source, CostContext context, int currentBlood, int currentPool) {
        return CostDelta.ZERO;
    }

    /**
     * Immutable blood and pool cost adjustment pair.
     *
     * @param bloodDelta delta applied to blood cost
     * @param poolDelta  delta applied to pool cost
     */
    record CostDelta(int bloodDelta, int poolDelta) {
        /**
         * Zero cost adjustment.
         */
        public static final CostDelta ZERO = new CostDelta(0, 0);

        /**
         * Creates a blood-only cost adjustment.
         *
         * @param delta blood cost delta
         * @return cost delta instance
         */
        public static CostDelta blood(int delta) {
            return delta == 0 ? ZERO : new CostDelta(delta, 0);
        }

        /**
         * Creates a pool-only cost adjustment.
         *
         * @param delta pool cost delta
         * @return cost delta instance
         */
        public static CostDelta pool(int delta) {
            return delta == 0 ? ZERO : new CostDelta(0, delta);
        }
    }

    /**
     * Context passed to {@link CostModifier} and {@link AlternateCostSource}
     * implementations when evaluating effective card cost or affordability.
     *
     * @param game                   current game instance
     * @param card                   static card definition being paid for, may be null
     * @param sourceCardView         entity view of the card being played, may be null
     * @param actionType             classification of the game action or card play, may be null
     * @param payingMinion           minion paying blood or conviction cost, may be null
     * @param payingPlayer           Methuselah paying pool cost (or controlling the paying minion), may be null
     * @param effectLevel            optional discipline effect level ({@code inferior}/{@code superior}), may be null
     * @param baseBloodCost          printed blood cost of the card
     * @param basePoolCost           printed pool cost of the card
     * @param variableBloodCost      additional variable (X) blood cost
     * @param variablePoolCost       additional variable (X) pool cost
     * @param baseConvictionCost     printed conviction cost of the card
     * @param variableConvictionCost additional variable (X) conviction cost
     * @param gameActionDefinition   optional game action definition being evaluated, may be null
     */
    record CostContext(
            Game game,
            Card card,
            View sourceCardView,
            GameActionType actionType,
            View payingMinion,
            PlayerView payingPlayer,
            String effectLevel,
            int baseBloodCost,
            int basePoolCost,
            int variableBloodCost,
            int variablePoolCost,
            int baseConvictionCost,
            int variableConvictionCost,
            GameActionDefinition gameActionDefinition) {

        /**
         * Creates a cost context without a specific {@link GameActionDefinition}.
         *
         * @param game                   current game instance
         * @param card                   static card definition being paid for, may be null
         * @param sourceCardView         entity view of the card being played, may be null
         * @param actionType             classification of the game action or card play, may be null
         * @param payingMinion           minion paying blood or conviction cost, may be null
         * @param payingPlayer           Methuselah paying pool cost, may be null
         * @param effectLevel            optional discipline effect level, may be null
         * @param baseBloodCost          printed blood cost of the card
         * @param basePoolCost           printed pool cost of the card
         * @param variableBloodCost      additional variable blood cost
         * @param variablePoolCost       additional variable pool cost
         * @param baseConvictionCost     printed conviction cost of the card
         * @param variableConvictionCost additional variable conviction cost
         */
        public CostContext(
                Game game,
                Card card,
                View sourceCardView,
                GameActionType actionType,
                View payingMinion,
                PlayerView payingPlayer,
                String effectLevel,
                int baseBloodCost,
                int basePoolCost,
                int variableBloodCost,
                int variablePoolCost,
                int baseConvictionCost,
                int variableConvictionCost) {
            this(game, card, sourceCardView, actionType, payingMinion, payingPlayer, effectLevel,
                    baseBloodCost, basePoolCost, variableBloodCost, variablePoolCost,
                    baseConvictionCost, variableConvictionCost, null);
        }

        /**
         * Creates a blood/pool cost context with zero conviction cost.
         *
         * @param game              current game instance
         * @param card              static card definition being paid for, may be null
         * @param sourceCardView    entity view of the card being played, may be null
         * @param actionType        classification of the game action or card play, may be null
         * @param payingMinion      minion paying blood cost, may be null
         * @param payingPlayer      Methuselah paying pool cost, may be null
         * @param effectLevel       optional discipline effect level, may be null
         * @param baseBloodCost     printed blood cost of the card
         * @param basePoolCost      printed pool cost of the card
         * @param variableBloodCost additional variable blood cost
         * @param variablePoolCost  additional variable pool cost
         */
        public CostContext(
                Game game,
                Card card,
                View sourceCardView,
                GameActionType actionType,
                View payingMinion,
                PlayerView payingPlayer,
                String effectLevel,
                int baseBloodCost,
                int basePoolCost,
                int variableBloodCost,
                int variablePoolCost) {
            this(game, card, sourceCardView, actionType, payingMinion, payingPlayer, effectLevel,
                    baseBloodCost, basePoolCost, variableBloodCost, variablePoolCost, 0, 0, null);
        }

        /**
         * Returns {@code true} if this cost context represents a Political Action (either a
         * {@code Political Action} library card or a political action provided by a Master,
         * Location, Equipment, or Vampire such as {@code Black Forest Base} or
         * {@code Bureaucratic Overload}).
         *
         * @return {@code true} for political actions
         */
        public boolean isPoliticalAction() {
            if (actionType != null && actionType != GameActionType.ACTION) {
                return false;
            }
            if (card != null) {
                String type = card.get(Card.TYPE);
                if (type != null && type.contains("Political Action")) {
                    return true;
                }
            }
            if (game != null && gameActionDefinition != null) {
                boolean defPolitical = game.actionDefinitions().findById(gameActionDefinition.id())
                        .map(d -> d.actionKind() == net.vekn.vtes.enums.ActionKind.POLITICAL)
                        .orElse(false);
                if (defPolitical) {
                    return true;
                }
            }
            if (game != null && actionType == GameActionType.ACTION) {
                return game.view().currentAction()
                        .map(a -> a.actionKind() == net.vekn.vtes.enums.ActionKind.POLITICAL)
                        .orElse(false);
            }
            return false;
        }

        /**
         * Returns {@code true} if this cost context represents a Bleed action (either innate
         * {@code standard_bleed} or a bleed action card / provided bleed action, e.g. for
         * {@code Greater Curse} {@code 100854}).
         *
         * @return {@code true} for bleed actions
         */
        public boolean isBleedAction() {
            if (actionType != null && actionType != GameActionType.ACTION) {
                return false;
            }
            if (gameActionDefinition != null) {
                if (net.vekn.vtes.effects.standard.StandardGameActions.BLEED.equals(gameActionDefinition.id())) {
                    return true;
                }
                if (game != null) {
                    boolean defBleed = game.actionDefinitions().findById(gameActionDefinition.id())
                            .map(d -> d.actionKind() == net.vekn.vtes.enums.ActionKind.BLEED)
                            .orElse(false);
                    if (defBleed) {
                        return true;
                    }
                }
            }
            if (game != null && actionType == GameActionType.ACTION) {
                return game.view().currentAction()
                        .map(a -> a.actionKind() == net.vekn.vtes.enums.ActionKind.BLEED)
                        .orElse(false);
            }
            return false;
        }
    }

    /**
     * Interface for cards in play (such as <em>The Line</em> or <em>Shard of London</em>)
     * that can contribute blood or pool from alternate sources when checking card
     * usability/affordability prior to interactive {@code PAY_COST} resolution.
     */
    interface AlternateCostSource {

        /**
         * Returns the maximum blood cost that this alternate source can cover for the
         * given context given the already-committed effective pool cost.
         *
         * @param context           the cost evaluation context
         * @param effectivePoolCost the effective pool cost required
         * @return non-negative blood cost contribution
         */
        default int availableBloodContribution(CostContext context, int effectivePoolCost) {
            return 0;
        }

        /**
         * Returns the maximum pool cost that this alternate source can cover for the
         * given context given the already-committed effective blood cost.
         *
         * @param context            the cost evaluation context
         * @param effectiveBloodCost the effective blood cost required
         * @return non-negative pool cost contribution
         */
        default int availablePoolContribution(CostContext context, int effectiveBloodCost) {
            return 0;
        }

        /**
         * Returns a shared counter budget that may be split across both blood and pool costs of the
         * same card play (e.g. {@code Ravnos Cache} {@code 101552}, {@code [RTR 19960112]}), or
         * {@code -1} if blood and pool contributions are independent.
         *
         * @param context the cost evaluation context
         * @return non-negative shared blood+pool budget, or {@code -1} when not shared
         */
        default int sharedBloodAndPoolContribution(CostContext context) {
            return -1;
        }
    }

    /**
     * Functional interface for in-play cards that modify the blood cost paid during
     * the unlock phase to contest a title (e.g., Vasily).
     */
    @FunctionalInterface
    interface TitleContestCostModifier {

        /**
         * Returns the additional blood cost (may be negative, zero, or positive) applied when
         * {@code contestingVampire} pays to contest a title during its controller's unlock phase.
         *
         * @param game              the current game
         * @param source            the in-play entity providing this modifier
         * @param contestingVampire the vampire contesting a title
         * @return blood cost delta
         */
        int extraBloodCost(Game game, View source, View contestingVampire);
    }

    /**
     * Functional interface for in-play cards (vampires, attachments, masters, locations, events)
     * that modify the blood cost paid when {@code actor} rescues {@code target} from torpor
     * (including self-rescue when {@code actor.id().equals(target.id())}).
     */
    @FunctionalInterface
    interface RescueCostModifier {

        /**
         * Returns the signed blood cost delta (negative for a discount, positive for a surcharge)
         * contributed by {@code source} when {@code actor} rescues {@code target} from torpor.
         *
         * @param game   current game instance
         * @param source the in-play uncontested entity providing this modifier
         * @param actor  the rescuing vampire view, may be null
         * @param target the rescued vampire view in torpor, may be null
         * @return signed blood cost delta
         */
        int bloodCostDelta(Game game, View source, View actor, View target);
    }
}
