package net.vekn.vtes.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReferendumEnumsTest {

    @Test
    void shouldUseOfficialTitleVoteAndBallotCountsIncludingPrinceTwoVotes() {
        assertThat(Title.PRINCE.getVotes()).isEqualTo(2);
        assertThat(Title.PRIMOGEN.getVotes()).isEqualTo(1);
        assertThat(Title.BARON.getVotes()).isEqualTo(2);
        assertThat(Title.JUSTICAR.getVotes()).isEqualTo(3);
        assertThat(Title.INNER_CIRCLE.getVotes()).isEqualTo(4);
        assertThat(Title.PRISCUS.getVotes()).isZero();
        assertThat(Title.PRISCUS.getBallots()).isEqualTo(1);
    }

    @Test
    void shouldExposeReferendumLifecycleEnumsAndEntityAndWindowTypes() {
        assertThat(EntityType.REFERENDUM).isNotNull();
        assertThat(ActionState.REFERENDUM).isNotNull();
        assertThat(GameActionType.REFERENDUM).isNotNull();
        assertThat(GameWindow.values()).contains(
                GameWindow.REFERENDUM_TERMS,
                GameWindow.REFERENDUM_PRE_POLLING,
                GameWindow.REFERENDUM_POLLING,
                GameWindow.REFERENDUM_POST);
        assertThat(ReferendumState.values()).containsExactly(
                ReferendumState.PRE_POLLING,
                ReferendumState.POLLING,
                ReferendumState.RESOLVING,
                ReferendumState.POST_REFERENDUM,
                ReferendumState.RESOLVED);
        assertThat(ReferendumOutcome.values()).containsExactly(
                ReferendumOutcome.PASSED,
                ReferendumOutcome.FAILED,
                ReferendumOutcome.CANCELLED);
        assertThat(VoteSide.values()).containsExactly(VoteSide.FOR, VoteSide.AGAINST);
    }
}
