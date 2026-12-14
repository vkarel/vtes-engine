package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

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
            if (!source.isInPlay() || source.isContested()) {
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
        if (minion.isContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isContested()) {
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
        if (minion.isContested()) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isContested()) {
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
        if (minion.isContested()) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!source.isInPlay() || source.isContested()) {
                continue;
            }
            for (ReferendumModifier mod : modifiersOf(source)) {
                total += mod.minionVoteBonus(game, referendum, source, minion);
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
            if (!source.isInPlay() || source.isContested()
                    || sourceRegion == Region.TORPOR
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
}
