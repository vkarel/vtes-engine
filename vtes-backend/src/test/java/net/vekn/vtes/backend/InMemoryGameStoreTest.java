package net.vekn.vtes.backend;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryGameStoreTest {

    @Test
    void shouldCreateLoadSaveIncrementVersionAndEnforceFencing() {
        InMemoryGameStore store = new InMemoryGameStore(
                java.time.Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));
        UUID gameId = UUID.randomUUID();

        GameStore.StoredGameSnapshot created = store.create(gameId, 1L, "[{\"id\":\"1\"}]");
        assertThat(created.version()).isEqualTo(1L);
        assertThat(created.leaseEpoch()).isEqualTo(1L);
        assertThat(store.load(gameId)).contains(created);

        assertThatThrownBy(() -> store.create(gameId, 1L, "[]"))
                .isInstanceOf(IllegalStateException.class);

        GameStore.StoredGameSnapshot v2 = store.save(gameId, 1L, 1L, "[{\"id\":\"2\"}]");
        assertThat(v2.version()).isEqualTo(2L);

        // Wrong expectedVersion throws StaleLeaseException
        assertThatThrownBy(() -> store.save(gameId, 1L, 1L, "[]"))
                .isInstanceOf(GameStore.StaleLeaseException.class);

        // Newer leaseEpoch succeeds when version matches, and subsequent lower epoch is fenced
        GameStore.StoredGameSnapshot v3 = store.save(gameId, 2L, 2L, "[{\"id\":\"3\"}]");
        assertThat(v3.leaseEpoch()).isEqualTo(2L);
        assertThat(v3.version()).isEqualTo(3L);

        assertThatThrownBy(() -> store.save(gameId, 1L, 3L, "[]"))
                .isInstanceOf(GameStore.StaleLeaseException.class);

        store.delete(gameId);
        assertThat(store.load(gameId)).isEmpty();
        assertThatThrownBy(() -> store.save(gameId, 2L, 3L, "[]"))
                .isInstanceOf(GameStore.GameNotFoundException.class);
    }
}
