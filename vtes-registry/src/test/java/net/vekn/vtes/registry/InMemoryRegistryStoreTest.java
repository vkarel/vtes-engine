package net.vekn.vtes.registry;

import net.vekn.vtes.protocol.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryRegistryStoreTest {

    private static final class MutableClock extends Clock {
        private Instant current;

        private MutableClock(Instant initial) {
            this.current = initial;
        }

        private void advanceMillis(long deltaMs) {
            current = current.plusMillis(deltaMs);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }

    @Test
    void shouldSelectLeastLoadedBackendSupportPreferredHintAndFailoverWithMonotonicEpochs() {
        MutableClock clock = new MutableClock(Instant.ofEpochMilli(1_700_000_000_000L));
        InMemoryRegistryStore store = new InMemoryRegistryStore(clock);
        UUID gameId = UUID.randomUUID();

        // No healthy backend -> claimGame returns empty
        assertThat(store.claimGame(new ClaimGameRequest(gameId, null, 0L), 30_000L)).isEmpty();

        store.registerBackend(new BackendInstanceRegistration("backend-2", "http://b2:8080", 3, 10_000L));
        store.registerBackend(new BackendInstanceRegistration("backend-1", "http://b1:8080", 1, 10_000L));

        // Least-loaded backend is backend-1 with epoch 1
        GameRoute initial = store.claimGame(new ClaimGameRequest(gameId, null, 0L), 30_000L).orElseThrow();
        assertThat(initial.backendInstanceId()).isEqualTo("backend-1");
        assertThat(initial.leaseEpoch()).isEqualTo(1L);

        // Idempotent claim returns same route & epoch while lease and backend are live
        GameRoute secondClaim = store.claimGame(new ClaimGameRequest(gameId, "backend-2", 0L), 30_000L).orElseThrow();
        assertThat(secondClaim).isEqualTo(initial);

        // Preferred backend wins for a brand-new game when live
        UUID preferredGameId = UUID.randomUUID();
        GameRoute preferredRoute = store.claimGame(
                new ClaimGameRequest(preferredGameId, "backend-2", 5_000L), 30_000L).orElseThrow();
        assertThat(preferredRoute.backendInstanceId()).isEqualTo("backend-2");
        assertThat(preferredRoute.leaseEpoch()).isEqualTo(1L);

        // Lease renewal works for owner & epoch, conflicts for wrong owner or wrong epoch
        RegistryStore.LeaseRenewalResult conflictOwner = store.renewGameLease(
                gameId, new LeaseRenewalRequest("backend-2", 1L, 15_000L));
        assertThat(conflictOwner.status()).isEqualTo(RegistryStore.LeaseRenewalResult.Status.CONFLICT);

        RegistryStore.LeaseRenewalResult renewed = store.renewGameLease(
                gameId, new LeaseRenewalRequest("backend-1", 1L, 15_000L));
        assertThat(renewed.status()).isEqualTo(RegistryStore.LeaseRenewalResult.Status.RENEWED);
        assertThat(renewed.route().expiresAtEpochMs()).isEqualTo(clock.millis() + 15_000L);

        // Unregistering backend-1 forces next claim to fail over to backend-2 with epoch 2
        store.unregisterBackend("backend-1");
        assertThat(store.findGame(gameId)).isEmpty();

        GameRoute failedOver = store.claimGame(new ClaimGameRequest(gameId, null, 0L), 30_000L).orElseThrow();
        assertThat(failedOver.backendInstanceId()).isEqualTo("backend-2");
        assertThat(failedOver.leaseEpoch()).isEqualTo(2L);

        // Compare-and-release rejects stale epoch and succeeds with active epoch
        assertThat(store.releaseGame(gameId, "backend-2", 1L)).isEqualTo(RegistryStore.DeletionResult.CONFLICT);
        assertThat(store.releaseGame(gameId, "backend-2", 2L)).isEqualTo(RegistryStore.DeletionResult.DELETED);
        assertThat(store.releaseGame(gameId, "backend-2", 2L)).isEqualTo(RegistryStore.DeletionResult.NOT_FOUND);

        // After lease TTL expires, next claim increments epoch to 3
        store.registerBackend(new BackendInstanceRegistration("backend-1", "http://b1:8080", 0, 20_000L));
        GameRoute reClaimed = store.claimGame(new ClaimGameRequest(gameId, null, 2_000L), 30_000L).orElseThrow();
        assertThat(reClaimed.leaseEpoch()).isEqualTo(3L);
        clock.advanceMillis(2_500L);
        assertThat(store.findGame(gameId)).isEmpty();
        GameRoute afterExpiry = store.claimGame(new ClaimGameRequest(gameId, null, 5_000L), 30_000L).orElseThrow();
        assertThat(afterExpiry.leaseEpoch()).isEqualTo(4L);
    }

    @Test
    void shouldTrackPlayerRoutesWithEpochOrderingConditionalDeleteAndTtlEviction() {
        MutableClock clock = new MutableClock(Instant.ofEpochMilli(1_700_000_000_000L));
        InMemoryRegistryStore store = new InMemoryRegistryStore(clock);
        UUID playerId = UUID.randomUUID();

        store.registerFrontend(new FrontendInstanceRegistration("fe-1", "http://fe1:8080", 10_000L));
        store.registerFrontend(new FrontendInstanceRegistration("fe-2", "http://fe2:8080", 10_000L));

        PlayerRegistrationResponse first = store.registerPlayer(
                new PlayerRegistrationRequest(playerId, "fe-1", "http://fe1:8080", 1L, 5_000L, "key-1"));
        assertThat(first.currentRoute().frontendInstanceId()).isEqualTo("fe-1");
        assertThat(first.currentRoute().deliveryKey()).isEqualTo("key-1");
        assertThat(first.previousRoute()).isNull();

        // Reconnect on fe-2 at epoch 2 returns superseded fe-1 route
        PlayerRegistrationResponse second = store.registerPlayer(
                new PlayerRegistrationRequest(playerId, "fe-2", "http://fe2:8080", 2L, 5_000L, "key-2"));
        assertThat(second.currentRoute().frontendInstanceId()).isEqualTo("fe-2");
        assertThat(second.currentRoute().deliveryKey()).isEqualTo("key-2");
        assertThat(second.previousRoute()).isNotNull();
        assertThat(second.previousRoute().frontendInstanceId()).isEqualTo("fe-1");
        assertThat(second.previousRoute().deliveryKey()).isEqualTo("key-1");

        // Stale epoch registration from fe-1 (epoch 1) is ignored cleanly
        PlayerRegistrationResponse stale = store.registerPlayer(
                new PlayerRegistrationRequest(playerId, "fe-1", "http://fe1:8080", 1L, 5_000L, "key-stale"));
        assertThat(stale.currentRoute().frontendInstanceId()).isEqualTo("fe-2");
        assertThat(stale.currentRoute().connectionEpoch()).isEqualTo(2L);
        assertThat(stale.currentRoute().deliveryKey()).isEqualTo("key-2");
        assertThat(stale.previousRoute()).isNull();

        // Conditional delete with old epoch 1 fails with CONFLICT; epoch 2 succeeds
        assertThat(store.unregisterPlayer(playerId, 1L)).isEqualTo(RegistryStore.DeletionResult.CONFLICT);
        assertThat(store.findPlayer(playerId)).map(PlayerRoute::frontendInstanceId).contains("fe-2");
        assertThat(store.unregisterPlayer(playerId, 2L)).isEqualTo(RegistryStore.DeletionResult.DELETED);
        assertThat(store.unregisterPlayer(playerId, 2L)).isEqualTo(RegistryStore.DeletionResult.NOT_FOUND);

        // TTL expiry + evictExpired cleans expired routes
        store.registerPlayer(new PlayerRegistrationRequest(playerId, "fe-1", "http://fe1:8080", 3L, 1_000L, "key-3"));
        clock.advanceMillis(1_500L);
        store.evictExpired();
        Optional<PlayerRoute> afterTtl = store.findPlayer(playerId);
        assertThat(afterTtl).isEmpty();
    }

    @Test
    void shouldFailOverImmediatelyWhenFailedBackendIdIsReportedBeforeLeaseExpiry() {
        MutableClock clock = new MutableClock(Instant.ofEpochMilli(1_700_000_000_000L));
        InMemoryRegistryStore store = new InMemoryRegistryStore(clock);

        store.registerBackend(new BackendInstanceRegistration("backend-1", "http://be1:8082", 0, 30_000L));
        store.registerBackend(new BackendInstanceRegistration("backend-2", "http://be2:8083", 5, 30_000L));

        UUID gameId = UUID.randomUUID();
        GameRoute initial = store.claimGame(new ClaimGameRequest(gameId, null, 30_000L), 30_000L).orElseThrow();
        assertThat(initial.backendInstanceId()).isEqualTo("backend-1");
        assertThat(initial.leaseEpoch()).isEqualTo(1L);

        // Even while backend-1's 30s lease is still live, reporting failedBackendId="backend-1"
        // immediately moves the lease to backend-2 with leaseEpoch=2.
        GameRoute failedOver = store.claimGame(
                new ClaimGameRequest(gameId, null, 30_000L, "backend-1"), 30_000L).orElseThrow();
        assertThat(failedOver.backendInstanceId()).isEqualTo("backend-2");
        assertThat(failedOver.leaseEpoch()).isEqualTo(2L);

        // Unregister backend-1; if backend-2 is the only remaining backend and reported failed,
        // keep returning backend-2 rather than dropping the game route completely.
        store.unregisterBackend("backend-1");
        GameRoute solo = store.claimGame(
                new ClaimGameRequest(gameId, null, 30_000L, "backend-2"), 30_000L).orElseThrow();
        assertThat(solo.backendInstanceId()).isEqualTo("backend-2");
        assertThat(solo.leaseEpoch()).isEqualTo(2L);
    }
}
