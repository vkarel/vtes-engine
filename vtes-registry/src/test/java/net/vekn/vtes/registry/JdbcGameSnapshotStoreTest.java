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
        assertThat(appliedIds).contains("001-create-game-snapshots");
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
}
