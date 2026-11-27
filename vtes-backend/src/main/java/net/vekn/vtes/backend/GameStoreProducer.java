package net.vekn.vtes.backend;

import java.nio.file.Path;
import java.util.Locale;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * CDI producer selecting the configured {@link GameStore} implementation ({@code memory} or
 * {@code file}) for {@code vtes-backend}.
 */
@ApplicationScoped
public class GameStoreProducer {

    /**
     * Creates a CDI-managed store producer.
     */
    public GameStoreProducer() {
    }

    /**
     * Produces the singleton {@link GameStore} instance matching {@code vtes.backend.store.type}.
     *
     * @param storeType    store backend identifier ({@code memory} or {@code file})
     * @param storeDir     filesystem directory used when {@code storeType} is {@code file}
     * @param objectMapper Jackson object mapper managed by Quarkus
     * @return configured {@link GameStore} instance
     * @throws IllegalArgumentException if {@code storeType} is unsupported
     */
    @Produces
    @ApplicationScoped
    public GameStore produceGameStore(
            @ConfigProperty(name = "vtes.backend.store.type", defaultValue = "memory") String storeType,
            @ConfigProperty(name = "vtes.backend.store.dir", defaultValue = "target/vtes-games") String storeDir,
            ObjectMapper objectMapper) {
        String normalized = storeType == null ? "" : storeType.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "memory" -> new InMemoryGameStore();
            case "file" -> new FileGameStore(Path.of(storeDir), objectMapper);
            default -> throw new IllegalArgumentException("Unsupported vtes.backend.store.type: " + storeType);
        };
    }
}
