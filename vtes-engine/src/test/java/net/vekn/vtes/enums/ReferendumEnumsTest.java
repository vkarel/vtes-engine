package net.vekn.vtes.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReferendumEnumsTest {

    @Test
    void shouldUseOfficialTitleVoteAndBallotCountsIncludingPrinceTwoVotes() {
        assertThat(Title.PRINCE.votes()).isEqualTo(2);
        assertThat(Title.PRINCE.displayName()).isEqualTo("Prince");
        assertThat(Title.PRINCE.uniqueness()).isEqualTo(TitleUniqueness.PER_CITY);
        assertThat(Title.PRINCE.sect()).isEqualTo(Sect.CAMARILLA);
        assertThat(Title.PRIMOGEN.votes()).isEqualTo(1);
        assertThat(Title.BARON.votes()).isEqualTo(2);
        assertThat(Title.JUSTICAR.votes()).isEqualTo(3);
        assertThat(Title.INNER_CIRCLE.votes()).isEqualTo(4);
        assertThat(Title.LIAISON.votes()).isEqualTo(5);
        assertThat(Title.LIAISON.displayName()).isEqualTo("Liaison");
        assertThat(Title.PRISCUS.votes()).isZero();
        assertThat(Title.PRISCUS.ballots()).isEqualTo(1);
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
