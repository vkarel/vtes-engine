package net.vekn.vtes.effects.combat;

import java.util.Optional;

import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.Game;
import net.vekn.vtes.views.View;

/**
 * Predicate evaluated dynamically against a striker minion and strike candidate to determine
 * whether an attached combat effect (such as Immortal Grapple) forbids declaring that strike.
 */
@FunctionalInterface
public interface StrikeRestrictionPredicate {

    /**
     * Tests whether {@code effectView} forbids {@code striker} from declaring {@code candidate}
     * within {@code combat}.
     *
     * @param game       the current game instance
     * @param combat     the active combat view
     * @param effectView the attached combat effect enforcing the restriction
     * @param striker    the minion attempting to declare a strike
     * @param candidate  the candidate strike option being validated
     * @return non-empty diagnostic reason if forbidden, or {@link Optional#empty()} if allowed
     */
    Optional<String> forbid(
            Game game,
            CombatView combat,
            CombatEffectView effectView,
            View striker,
            StrikeCandidate candidate);
}
