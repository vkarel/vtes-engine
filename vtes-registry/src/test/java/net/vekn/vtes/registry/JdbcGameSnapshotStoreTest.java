package net.vekn.vtes.registry;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.GameSnapshot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@QuarkusTest
class JdbcGameSnapshotStoreTest {

    @Inject
    GameSnapshotStore snapshotStore;

    @Inject
    DataSource dataSource;

    @BeforeEach
    void setUp() {
        snapshotStore.clear();
    }

    @Test
    void shouldApplyLiquibaseMigrationsAtStartup() throws Exception {
        List<String> appliedIds = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT ID FROM DATABASECHANGELOG ORDER BY ORDEREXECUTED");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                appliedIds.add(rs.getString(1));
            }
        }
        assertThat(appliedIds).contains("001-create-game-snapshots", "004-create-game-participants");
    }

    @Test
    void shouldCreateLoadSaveListAndDeleteSnapshotsWithFencing() {
        UUID game1 = UUID.randomUUID();
        UUID game2 = UUID.randomUUID();

        assertThat(snapshotStore.load(game1)).isEmpty();
        assertThat(snapshotStore.listSummaries()).isEmpty();

        // Create initial version 1 snapshot
        GameSnapshot.Snapshot created = snapshotStore.create(game1, 1L, "[{\"id\":\"g1\",\"step\":1}]");
        assertThat(created.gameId()).isEqualTo(game1);
        assertThat(created.leaseEpoch()).isEqualTo(1L);
        assertThat(created.version()).isEqualTo(1L);
        assertThat(created.stateJson()).isEqualTo("[{\"id\":\"g1\",\"step\":1}]");

        // Duplicate create fails
        assertThatThrownBy(() -> snapshotStore.create(game1, 1L, "[{\"id\":\"dup\"}]"))
                .isInstanceOf(GameSnapshotStore.SnapshotAlreadyExistsException.class);

        // Load matches created snapshot
        assertThat(snapshotStore.load(game1)).contains(created);

        // Save advances version and epoch
        GameSnapshot.Snapshot saved = snapshotStore.save(game1, 2L, 1L, "[{\"id\":\"g1\",\"step\":2}]");
        assertThat(saved.leaseEpoch()).isEqualTo(2L);
        assertThat(saved.version()).isEqualTo(2L);
        assertThat(snapshotStore.load(game1)).contains(saved);

        // Stale lease epoch rejected
        assertThatThrownBy(() -> snapshotStore.save(game1, 1L, 2L, "[{\"stale\":true}]"))
                .isInstanceOf(GameSnapshotStore.StaleLeaseException.class)
                .hasMessageContaining("leaseEpoch");

        // Stale version rejected
        assertThatThrownBy(() -> snapshotStore.save(game1, 2L, 1L, "[{\"stale\":true}]"))
                .isInstanceOf(GameSnapshotStore.StaleLeaseException.class)
                .hasMessageContaining("version");

        // Missing game save throws SnapshotNotFoundException
        assertThatThrownBy(() -> snapshotStore.save(game2, 1L, 1L, "[{\"missing\":true}]"))
                .isInstanceOf(GameSnapshotStore.SnapshotNotFoundException.class);

        // Create second game and verify listSummaries
        snapshotStore.create(game2, 1L, "[{\"id\":\"g2\"}]");
        List<GameSnapshot.Summary> summaries = snapshotStore.listSummaries();
        assertThat(summaries)
                .extracting(GameSnapshot.Summary::gameId)
                .containsExactlyInAnyOrder(game1, game2);

        // Delete removes snapshot cleanly
        snapshotStore.delete(game1);
        assertThat(snapshotStore.load(game1)).isEmpty();
        assertThat(snapshotStore.listSummaries())
                .extracting(GameSnapshot.Summary::gameId)
                .containsExactly(game2);
    }

    @Test
    void shouldIndexActiveGameParticipantsAndHideFinishedGames() {
        UUID gameId = UUID.randomUUID();
        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();

        GameSnapshot.Metadata initialMeta = new GameSnapshot.Metadata(
                "Friday Night VTES",
                GameSnapshot.STATUS_ACTIVE,
                1,
                "UNLOCK",
                null,
                List.of(
                        new GameSnapshot.Participant(alice, "Alice", 0, false),
                        new GameSnapshot.Participant(bob, "Bob", 1, false)));
        snapshotStore.create(gameId, 1L, "[{\"id\":\"g1\"}]", initialMeta);

        List<GameSnapshot.ActiveGameSummary> aliceGames = snapshotStore.listActiveGamesForPlayer(alice);
        assertThat(aliceGames).hasSize(1);
        assertThat(aliceGames.getFirst().gameName()).isEqualTo("Friday Night VTES");
        assertThat(aliceGames.getFirst().round()).isEqualTo(1);
        assertThat(aliceGames.getFirst().participants()).hasSize(2);
        assertThat(snapshotStore.listActiveGamesForPlayer(bob)).hasSize(1);

        // Saving updated round/phase reflects immediately
        GameSnapshot.Metadata round3Meta = new GameSnapshot.Metadata(
                "Friday Night VTES",
                GameSnapshot.STATUS_ACTIVE,
                3,
                "MINION",
                null,
                List.of(
                        new GameSnapshot.Participant(alice, "Alice", 0, false),
                        new GameSnapshot.Participant(bob, "Bob", 1, true)));
        snapshotStore.save(gameId, 1L, 1L, "[{\"id\":\"g1\",\"r\":3}]", round3Meta);
        GameSnapshot.ActiveGameSummary updated = snapshotStore.listActiveGamesForPlayer(alice).getFirst();
        assertThat(updated.round()).isEqualTo(3);
        assertThat(updated.phase()).isEqualTo("MINION");
        assertThat(updated.participants().get(1).ousted()).isTrue();

        // Finishing the game hides it from active games
        GameSnapshot.Metadata finishedMeta = new GameSnapshot.Metadata(
                "Friday Night VTES",
                GameSnapshot.STATUS_FINISHED,
                4,
                "MINION",
                alice,
                round3Meta.participants());
        snapshotStore.save(gameId, 1L, 2L, "[{\"id\":\"g1\",\"done\":true}]", finishedMeta);
        assertThat(snapshotStore.listActiveGamesForPlayer(alice)).isEmpty();
    }
}
