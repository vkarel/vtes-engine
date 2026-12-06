package net.vekn.vtes.backend;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileGameStoreTest {

    private static final ObjectMapper MAPPER = JsonMapper.builder().build();
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC);

    @Test
    void shouldPersistAcrossStoreInstancesEnforceFencingAndCleanUp(@TempDir Path tempDir) {
        FileGameStore storeA = new FileGameStore(tempDir, MAPPER, FIXED_CLOCK);
        FileGameStore storeB = new FileGameStore(tempDir, MAPPER, FIXED_CLOCK);
        UUID gameId = UUID.randomUUID();

        assertThat(storeA.load(gameId)).isEmpty();

        GameStore.StoredGameSnapshot created = storeA.create(gameId, 1L, "[{\"v\":1}]");
        assertThat(created.version()).isEqualTo(1L);
        assertThat(created.leaseEpoch()).isEqualTo(1L);

        assertThatThrownBy(() -> storeB.create(gameId, 2L, "[{\"v\":2}]"))
                .isInstanceOf(IllegalStateException.class);

        GameStore.StoredGameSnapshot updated = storeB.save(gameId, 2L, 1L, "[{\"v\":2}]");
        assertThat(updated.version()).isEqualTo(2L);
        assertThat(updated.leaseEpoch()).isEqualTo(2L);

        assertThatThrownBy(() -> storeA.save(gameId, 1L, 2L, "[{\"v\":3}]"))
                .isInstanceOf(GameStore.StaleLeaseException.class);
        assertThatThrownBy(() -> storeB.save(gameId, 2L, 1L, "[{\"v\":3}]"))
                .isInstanceOf(GameStore.StaleLeaseException.class);

        assertThat(storeA.load(gameId)).contains(updated);

        UUID missingId = UUID.randomUUID();
        assertThatThrownBy(() -> storeA.save(missingId, 1L, 1L, "[{}]"))
                .isInstanceOf(GameStore.GameNotFoundException.class);

        storeA.delete(gameId);
        assertThat(storeB.load(gameId)).isEmpty();

        storeA.create(gameId, 1L, "[{\"v\":4}]");
        storeA.clear();
        assertThat(storeB.load(gameId)).isEmpty();
    }
}
