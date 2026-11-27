package net.vekn.vtes.enums;

/**
 * Lifecycle states of an active referendum represented by {@link net.vekn.vtes.views.ReferendumView}.
 */
public enum ReferendumState {
    /**
     * Terms have been declared; players exchange impulse for pre-polling cards before votes or ballots are cast.
     */
    PRE_POLLING,

    /**
     * Polling step during which players exchange impulse to cast votes, ballots, or play polling effects.
     */
    POLLING,

    /**
     * Polling has closed or the referendum was cancelled and resolution is pending execution.
     */
    RESOLVING,

    /**
     * Referendum has been tallied and resolved; players exchange final post-referendum impulse (e.g. Voter Captivation).
     */
    POST_REFERENDUM,

    /**
     * Referendum has fully concluded and been cleaned up.
     */
    RESOLVED
}
