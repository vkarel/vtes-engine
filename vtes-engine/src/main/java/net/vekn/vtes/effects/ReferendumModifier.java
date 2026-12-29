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

    // =========================================================================
    // Static Aggregation Helpers
    // =========================================================================

    private static List<ReferendumModifier> modifiersOf(View source) {
        List<ReferendumModifier> primary = source.optionalCard()
                .map(Card::referendumModifiers)
                .orElse(List.of());
        Card merged = source.optionalMergedCard().orElse(null);
        if (merged == null || merged.referendumModifiers().isEmpty()) {
            return primary;
        }
        if (primary.isEmpty()) {
            return merged.referendumModifiers();
        }
        List<ReferendumModifier> combined = new ArrayList<>(primary.size() + merged.referendumModifiers().size());
        combined.addAll(primary);
        combined.addAll(merged.referendumModifiers());
        return combined;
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
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, source)) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                if (mod.isMinionForbiddenFromVoting(game, referendum, source, minion)) {
                    return true;
                }
            }
        }
        return false;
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
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, source)) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                if (mod.isMinionForbiddenFromVotingAgainst(game, referendum, source, minion)) {
                    return true;
                }
            }
        }
        return false;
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(minion, "minion is null");
        if (minion.isAnyContested()) {
            return BonusSummary.EMPTY;
        }
        int total = 0;
        List<String> explanations = new ArrayList<>();
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, source)) {
                continue;
            }
            int sourceDelta = 0;
            for (ReferendumModifier mod : modifiersOf(source)) {
                try {
                    sourceDelta += mod.minionBallotBonus(game, referendum, source, minion);
                } catch (NullPointerException ignored) {
                    // Modifier requires an active referendum
                }
            }
            if (sourceDelta != 0) {
                total += sourceDelta;
                String sourceName = source.optionalCard().map(Card::name).orElse("effect");
                String unit = Math.abs(sourceDelta) == 1 ? "ballot" : "ballots";
                explanations.add((sourceDelta > 0 ? "+" : "") + sourceDelta + " " + unit + " from " + sourceName);
            }
        }
        return explanations.isEmpty() ? BonusSummary.EMPTY : new BonusSummary(total, List.copyOf(explanations));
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
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(minion, "minion is null");
        if (minion.isAnyContested()) {
            return BonusSummary.EMPTY;
        }
        int total = 0;
        List<String> explanations = new ArrayList<>();
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, source)) {
                continue;
            }
            int sourceDelta = 0;
            for (ReferendumModifier mod : modifiersOf(source)) {
                try {
                    sourceDelta += mod.minionVoteBonus(game, referendum, source, minion);
                } catch (NullPointerException ignored) {
                    // Modifier requires an active referendum
                }
            }
            if (sourceDelta != 0) {
                total += sourceDelta;
                String sourceName = source.optionalCard().map(Card::name).orElse("effect");
                String unit = Math.abs(sourceDelta) == 1 ? "vote" : "votes";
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
        int total = 0;
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, source)) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                total += mod.minionBallotBonus(game, referendum, source, minion);
            }
        }
        return total;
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
        int total = 0;
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, source)) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                total += mod.minionVoteBonus(game, referendum, source, minion);
            }
        }
        return total;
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
        int total = 0;
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()
                    || CombatModifier.isPermanentSuppressed(game, source)) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                total += mod.minionVoteBonusForSide(game, referendum, source, minion, side);
            }
        }
        return total;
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
        for (View source : game.views().toList()) {
            Region sourceRegion = source.optionalEnum(Attributes.REGION, Region.class, null);
            if (!source.isInPlay() || source.isAnyContested()
                    || sourceRegion == Region.INCAPACITATED) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                if (mod.requiresBloodToVoteAgainst(game, referendum, source, minion)) {
                    return true;
                }
            }
        }
        return false;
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
        int total = 0;
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                total += Math.max(0, mod.edgeVoteBonus(game, referendum, source, playerId));
            }
        }
        return total;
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
        int best = 1;
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                best = Math.max(best, mod.voteMultiplier(game, referendum, source, minion));
            }
        }
        return best;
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
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isAnyContested()) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                if (mod.forbidsOtherVoteMultipliers(game, referendum, source, minion)) {
                    return true;
                }
            }
        }
        return false;
    }
}
