package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Composable passive referendum modifier interface attached directly to {@link Card} definitions
 * (vampires, locations, masters, retainers, equipment, etc.) via
 * {@link net.vekn.vtes.cards.CardBuilder#referendumModifier(ReferendumModifier)}.
 * <p>
 * Active modifiers on uncontested in-play entities (including merged advanced cards) are aggregated
 * dynamically by the static evaluation helpers on this interface, eliminating centralized card-ID
 * switches.
 */
public interface ReferendumModifier {

    /**
     * Tests whether {@code minion} is forbidden from casting votes or ballots in {@code referendum}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} cannot vote or cast ballots
     */
    default boolean isMinionForbiddenFromVoting(Game game, ReferendumView referendum, View source, View minion) {
        return false;
    }

    /**
     * Tests whether {@code minion} is forbidden from casting votes or ballots <em>against</em>
     * {@code referendum}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} cannot vote or cast ballots against {@code referendum}
     */
    default boolean isMinionForbiddenFromVotingAgainst(
            Game game, ReferendumView referendum, View source, View minion) {
        return false;
    }

    /**
     * Computes bonus Priscus sub-referendum ballots granted to {@code minion} by {@code source}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param minion     candidate Priscus minion view
     * @return signed ballot delta
     */
    default int minionBallotBonus(Game game, ReferendumView referendum, View source, View minion) {
        return 0;
    }

    /**
     * Computes bonus votes granted to (or subtracted from) {@code minion} in {@code referendum} by
     * {@code source}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param minion     voting minion view
     * @return signed vote delta
     */
    default int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
        return 0;
    }

    /**
     * Computes side-specific bonus votes granted to (or subtracted from) {@code minion} in
     * {@code referendum} when casting votes on {@code side} (e.g., {@code Jason "Son" Newberry}
     * {@code 201628} getting +2 votes when casting votes against blood hunt referendums).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param minion     voting minion view
     * @param side       vote side being cast ({@link VoteSide#FOR} or {@link VoteSide#AGAINST})
     * @return signed side-specific vote delta
     */
    default int minionVoteBonusForSide(
            Game game, ReferendumView referendum, View source, View minion, VoteSide side) {
        return 0;
    }

    /**
     * Tests whether {@code minion} must burn 1 blood to cast votes against {@code referendum}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} must burn 1 blood to vote against
     */
    default boolean requiresBloodToVoteAgainst(
            Game game, ReferendumView referendum, View source, View minion) {
        return false;
    }

    /**
     * Computes additional votes granted when {@code playerId} burns the Edge for a vote in
     * {@code referendum} (e.g., {@code Nkule Galadima} {@code 201064} granting +2 additional votes).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param playerId   Methuselah burning the Edge
     * @return non-negative extra votes added to the Edge vote
     */
    default int edgeVoteBonus(Game game, ReferendumView referendum, View source, UUID playerId) {
        return 0;
    }

    /**
     * Computes a vote tally multiplier for {@code minion}'s cast votes when referendum results are
     * tallied (e.g., {@code Orlando Oriundus} {@code 201084} doubling controller's vampires' votes).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param minion     voting minion view
     * @return vote multiplier ({@code 1} for no change, {@code 2} for doubled)
     */
    default int voteMultiplier(Game game, ReferendumView referendum, View source, View minion) {
        return 1;
    }

    /**
     * Tests whether other vote-multiplier effects are forbidden from being played on or applied to
     * {@code minion} during {@code referendum} (e.g., {@code Orlando Oriundus} {@code 201084}).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param minion     target minion view
     * @return {@code true} if other vote multipliers are forbidden for {@code minion}
     */
    default boolean forbidsOtherVoteMultipliers(
            Game game, ReferendumView referendum, View source, View minion) {
        return false;
    }

    /**
     * Computes table-wide bonus votes directly added to {@code side} of {@code referendum}
     * independent of any casting minion (e.g., {@code Urban Jungle} {@code 102085} adding
     * {@code +2} votes against blood hunt referendums).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param source     uncontested in-play entity providing this modifier
     * @param side       vote side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST})
     * @return signed vote delta for {@code side}
     */
    default int referendumVoteDelta(Game game, ReferendumView referendum, View source, VoteSide side) {
        return 0;
    }

    // =========================================================================
    // Functional Static Factories
    // =========================================================================

    /**
     * Functional interface for minion vote deltas.
     */
    @FunctionalInterface
    interface VoteDeltaFn {
        /**
         * Computes a signed vote delta for {@code minion}.
         *
         * @param game       current game instance
         * @param referendum active referendum view, may be null outside a referendum
         * @param source     active modifier source view
         * @param minion     voting minion view
         * @return signed vote delta
         */
        int apply(Game game, ReferendumView referendum, View source, View minion);
    }

    /**
     * Functional interface for minion referendum predicates (e.g., voting prohibitions).
     */
    @FunctionalInterface
    interface MinionPredicate {
        /**
         * Tests {@code minion} in {@code referendum}.
         *
         * @param game       current game instance
         * @param referendum active referendum view
         * @param source     active modifier source view
         * @param minion     candidate minion view
         * @return {@code true} if predicate holds
         */
        boolean test(Game game, ReferendumView referendum, View source, View minion);
    }

    /**
     * Creates a {@link ReferendumModifier} contributing {@link #minionVoteBonus}.
     *
     * @param fn vote delta function, must not be null
     * @return referendum modifier
     */
    static ReferendumModifier voteBonus(VoteDeltaFn fn) {
        Objects.requireNonNull(fn, "fn is null");
        return new ReferendumModifier() {
            @Override
            public int minionVoteBonus(Game game, ReferendumView referendum, View source, View minion) {
                return fn.apply(game, referendum, source, minion);
            }
        };
    }

    /**
     * Creates a {@link ReferendumModifier} forbidding {@code minion} from voting.
     *
     * @param predicate voting prohibition predicate, must not be null
     * @return referendum modifier
     */
    static ReferendumModifier forbidVoting(MinionPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate is null");
        return new ReferendumModifier() {
            @Override
            public boolean isMinionForbiddenFromVoting(
                    Game game, ReferendumView referendum, View source, View minion) {
                return predicate.test(game, referendum, source, minion);
            }
        };
    }

    // =========================================================================
    // Static Aggregation Helpers
    // =========================================================================

    private static List<ReferendumModifier> modifiersOf(View source) {
        return ActiveModifiers.of(source, Card::referendumModifiers);
    }

    /**
     * Tests whether any active uncontested in-play {@link ReferendumModifier} forbids
     * {@code minion} from casting votes or ballots in {@code referendum}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} cannot vote or cast ballots
     */
    static boolean isMinionForbiddenFromVoting(Game game, ReferendumView referendum, View minion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(minion, "minion is null");
        return ActiveModifiers.anyMatch(game, Card::referendumModifiers,
                (source, mod) -> mod.isMinionForbiddenFromVoting(game, referendum, source, minion));
    }

    /**
     * Tests whether any active uncontested in-play {@link ReferendumModifier} forbids
     * {@code minion} from casting votes or ballots <em>against</em> {@code referendum}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} cannot vote or cast ballots against {@code referendum}
     */
    static boolean isMinionForbiddenFromVotingAgainst(Game game, ReferendumView referendum, View minion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(minion, "minion is null");
        if (minion.isAnyContested()) {
            return false;
        }
        return ActiveModifiers.anyMatch(game, Card::referendumModifiers,
                (source, mod) -> mod.isMinionForbiddenFromVotingAgainst(game, referendum, source, minion));
    }

    /**
     * Read-only summary of signed vote or ballot modifiers and their per-source explanations.
     *
     * @param total        signed cumulative modifier total
     * @param explanations immutable list of human-readable source explanation lines
     */
    record BonusSummary(int total, List<String> explanations) {
        /**
         * Empty zero-delta summary.
         */
        static final BonusSummary EMPTY = new BonusSummary(0, List.of());
    }

    /**
     * Evaluates bonus Priscus sub-referendum ballots granted to {@code minion} by all active
     * uncontested in-play {@link ReferendumModifier}s along with per-source explanations.
     * Safely skips referendum-scoped modifiers when {@code referendum} is {@code null}.
     *
     * @param game       current game instance
     * @param referendum active referendum view, or {@code null} outside a referendum
     * @param minion     candidate minion view
     * @return immutable {@link BonusSummary}
     */
    static BonusSummary minionBallotBonusSummary(Game game, ReferendumView referendum, View minion) {
        return collectBonusSummary(game, minion, "ballot", "ballots",
                (source, mod) -> mod.minionBallotBonus(game, referendum, source, minion));
    }

    /**
     * Evaluates bonus votes granted to (or subtracted from) {@code minion} by all active
     * uncontested in-play {@link ReferendumModifier}s along with per-source explanations.
     * Safely skips referendum-scoped modifiers when {@code referendum} is {@code null}.
     *
     * @param game       current game instance
     * @param referendum active referendum view, or {@code null} outside a referendum
     * @param minion     voting minion view
     * @return immutable {@link BonusSummary}
     */
    static BonusSummary minionVoteBonusSummary(Game game, ReferendumView referendum, View minion) {
        return collectBonusSummary(game, minion, "vote", "votes",
                (source, mod) -> mod.minionVoteBonus(game, referendum, source, minion));
    }

    private static BonusSummary collectBonusSummary(
            Game game,
            View minion,
            String singularUnit,
            String pluralUnit,
            java.util.function.ToIntBiFunction<View, ReferendumModifier> deltaFn) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(minion, "minion is null");
        if (minion.isAnyContested()) {
            return BonusSummary.EMPTY;
        }
        int total = 0;
        List<String> explanations = new ArrayList<>();
        for (View source : game.activeInPlayViews().toList()) {
            int sourceDelta = 0;
            for (ReferendumModifier mod : modifiersOf(source)) {
                try {
                    sourceDelta += deltaFn.applyAsInt(source, mod);
                } catch (NullPointerException ignored) {
                    // Modifier requires an active referendum
                }
            }
            if (sourceDelta != 0) {
                total += sourceDelta;
                String sourceName = source.optionalCard().map(Card::name).orElse("effect");
                String unit = Math.abs(sourceDelta) == 1 ? singularUnit : pluralUnit;
                explanations.add((sourceDelta > 0 ? "+" : "") + sourceDelta + " " + unit + " from " + sourceName);
            }
        }
        return explanations.isEmpty() ? BonusSummary.EMPTY : new BonusSummary(total, List.copyOf(explanations));
    }

    /**
     * Sums bonus Priscus sub-referendum ballots granted to {@code minion} by all active
     * uncontested in-play {@link ReferendumModifier}s.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate Priscus minion view
     * @return signed ballot delta
     */
    static int minionBallotBonus(Game game, ReferendumView referendum, View minion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(minion, "minion is null");
        if (minion.isAnyContested()) {
            return 0;
        }
        return ActiveModifiers.sumInt(game, Card::referendumModifiers,
                (source, mod) -> mod.minionBallotBonus(game, referendum, source, minion));
    }

    /**
     * Sums bonus votes granted to (or subtracted from) {@code minion} in {@code referendum} by all
     * active uncontested in-play {@link ReferendumModifier}s.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     voting minion view
     * @return signed vote delta
     */
    static int minionVoteBonus(Game game, ReferendumView referendum, View minion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(minion, "minion is null");
        if (minion.isAnyContested()) {
            return 0;
        }
        return ActiveModifiers.sumInt(game, Card::referendumModifiers,
                (source, mod) -> mod.minionVoteBonus(game, referendum, source, minion));
    }

    /**
     * Sums side-specific bonus votes granted to (or subtracted from) {@code minion} in
     * {@code referendum} when casting votes on {@code side} across all active uncontested in-play
     * {@link ReferendumModifier}s.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     voting minion view
     * @param side       vote side being cast
     * @return signed side-specific vote delta
     */
    static int minionVoteBonusForSide(Game game, ReferendumView referendum, View minion, VoteSide side) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(minion, "minion is null");
        Objects.requireNonNull(side, "side is null");
        if (minion.isAnyContested()) {
            return 0;
        }
        return ActiveModifiers.sumInt(game, Card::referendumModifiers,
                (source, mod) -> mod.minionVoteBonusForSide(game, referendum, source, minion, side));
    }

    /**
     * Tests whether any active uncontested in-play {@link ReferendumModifier} requires
     * {@code minion} to burn 1 blood to cast votes against {@code referendum}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} must burn 1 blood to vote against
     */
    static boolean requiresBloodToVoteAgainst(Game game, ReferendumView referendum, View minion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(minion, "minion is null");
        return ActiveModifiers.anyMatch(
                game,
                source -> source.isInPlay() && !source.isAnyContested() && !source.isInRegion(Region.INCAPACITATED),
                Card::referendumModifiers,
                (source, mod) -> mod.requiresBloodToVoteAgainst(game, referendum, source, minion));
    }

    /**
     * Sums extra votes granted to {@code playerId} when burning the Edge in {@code referendum}
     * across all active uncontested in-play {@link ReferendumModifier}s.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param playerId   Methuselah burning the Edge
     * @return non-negative cumulative extra Edge votes
     */
    static int edgeVoteBonus(Game game, ReferendumView referendum, UUID playerId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(playerId, "playerId is null");
        return ActiveModifiers.sumInt(
                game,
                source -> source.isInPlay() && !source.isAnyContested(),
                Card::referendumModifiers,
                (source, mod) -> Math.max(0, mod.edgeVoteBonus(game, referendum, source, playerId)));
    }

    /**
     * Returns the effective vote tally multiplier for {@code minion} across all active uncontested
     * in-play {@link ReferendumModifier}s (returns the highest multiplier &gt;= 1).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     voting minion view
     * @return effective vote multiplier (&gt;= 1)
     */
    static int voteMultiplier(Game game, ReferendumView referendum, View minion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(minion, "minion is null");
        int[] best = {1};
        ActiveModifiers.forEach(
                game,
                source -> source.isInPlay() && !source.isAnyContested(),
                Card::referendumModifiers,
                (source, mod) -> best[0] = Math.max(best[0], mod.voteMultiplier(game, referendum, source, minion)));
        return best[0];
    }

    /**
     * Tests whether any active uncontested in-play {@link ReferendumModifier} forbids other vote
     * multipliers on {@code minion} during {@code referendum}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     target minion view
     * @return {@code true} if other vote multipliers are forbidden
     */
    static boolean forbidsOtherVoteMultipliers(Game game, ReferendumView referendum, View minion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(minion, "minion is null");
        return ActiveModifiers.anyMatch(
                game,
                source -> source.isInPlay() && !source.isAnyContested(),
                Card::referendumModifiers,
                (source, mod) -> mod.forbidsOtherVoteMultipliers(game, referendum, source, minion));
    }

    /**
     * Sums table-wide referendum vote deltas contributed to {@code side} across all active
     * uncontested in-play {@link ReferendumModifier}s (e.g., {@code Urban Jungle} {@code 102085}).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param side       vote side ({@link VoteSide#FOR} or {@link VoteSide#AGAINST})
     * @return cumulative vote delta for {@code side}
     */
    static int referendumVoteDelta(Game game, ReferendumView referendum, VoteSide side) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(referendum, "referendum is null");
        Objects.requireNonNull(side, "side is null");
        return ActiveModifiers.sumInt(
                game,
                source -> source.isInPlay() && !source.isAnyContested(),
                Card::referendumModifiers,
                (source, mod) -> mod.referendumVoteDelta(game, referendum, source, side));
    }
}
