package net.vekn.vtes.backend;

import io.opentelemetry.api.OpenTelemetry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.Locale;

/**
 * CDI producer selecting the configured {@link GameStore} implementation ({@code memory},
 * {@code file}, or {@code registry}) for {@code vtes-backend}.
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
     * @param storeType       store backend identifier ({@code memory}, {@code file}, or {@code registry})
     * @param storeDir        filesystem directory used when {@code storeType} is {@code file}
     * @param registryBaseUrl base URL of {@code vtes-registry} used when {@code storeType} is {@code registry}
     * @param objectMapper    Jackson object mapper managed by Quarkus
     * @param openTelemetry   OpenTelemetry entry point for trace header propagation
     * @return configured {@link GameStore} instance
     * @throws IllegalArgumentException if {@code storeType} is unsupported
     */
    @Produces
    @ApplicationScoped
    public GameStore produceGameStore(
            @ConfigProperty(name = "vtes.backend.store.type", defaultValue = "memory") String storeType,
            @ConfigProperty(name = "vtes.backend.store.dir", defaultValue = "target/vtes-games") String storeDir,
            @ConfigProperty(name = "vtes.backend.registry-url", defaultValue = "http://localhost:8081")
            String registryBaseUrl,
            ObjectMapper objectMapper,
            OpenTelemetry openTelemetry) {
        String normalized = storeType == null ? "" : storeType.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "memory" -> new InMemoryGameStore();
            case "file" -> new FileGameStore(Path.of(storeDir), objectMapper);
            case "registry" -> new RegistryGameStore(registryBaseUrl, objectMapper, openTelemetry);
            default -> throw new IllegalArgumentException("Unsupported vtes.backend.store.type: " + storeType);
        };
    }
}
