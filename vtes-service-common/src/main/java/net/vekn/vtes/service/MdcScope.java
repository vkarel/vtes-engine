package net.vekn.vtes.service;

import net.vekn.vtes.protocol.TraceHeaders;
import org.slf4j.MDC;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * {@link AutoCloseable} SLF4J {@link MDC} scope that binds correlation, game, and/or player
 * identifiers for a try-with-resources block and reliably restores all previous MDC values on
 * {@link #close()}.
 */
public final class MdcScope implements AutoCloseable {

    private final Map<String, String> previous;

    private MdcScope(Map<String, String> updates) {
        this.previous = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : updates.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value == null || value.isBlank()) {
                continue;
            }
            previous.put(key, MDC.get(key));
            MDC.put(key, value);
        }
    }

    /**
     * Creates a builder for binding one or more MDC entries in a scoped block.
     *
     * @return new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Convenience factory binding {@link TraceHeaders#MDC_GAME_ID} (when non-null).
     *
     * @param gameId game UUID, may be {@code null}
     * @return active MDC scope
     */
    public static MdcScope withGame(UUID gameId) {
        return builder().gameId(gameId).open();
    }

    /**
     * Convenience factory binding {@link TraceHeaders#MDC_GAME_ID} and
     * {@link TraceHeaders#MDC_PLAYER_ID} (each when non-null).
     *
     * @param gameId   game UUID, may be {@code null}
     * @param playerId player UUID, may be {@code null}
     * @return active MDC scope
     */
    public static MdcScope withGameAndPlayer(UUID gameId, UUID playerId) {
        return builder().gameId(gameId).playerId(playerId).open();
    }

    /**
     * Convenience factory binding correlation, game, and player identifiers (each when non-null/non-blank).
     *
     * @param correlationId correlation ID, may be {@code null}
     * @param gameId        game UUID, may be {@code null}
     * @param playerId      player UUID, may be {@code null}
     * @return active MDC scope
     */
    public static MdcScope with(String correlationId, UUID gameId, UUID playerId) {
        return builder()
                .correlationId(correlationId)
                .gameId(gameId)
                .playerId(playerId)
                .open();
    }

    @Override
    public void close() {
        for (Map.Entry<String, String> entry : previous.entrySet()) {
            String prev = entry.getValue();
            if (prev == null) {
                MDC.remove(entry.getKey());
            } else {
                MDC.put(entry.getKey(), prev);
            }
        }
    }

    /**
     * Fluent builder for {@link MdcScope}.
     */
    public static final class Builder {
        private final Map<String, String> updates = new LinkedHashMap<>();

        private Builder() {
        }

        /**
         * Binds {@link TraceHeaders#MDC_CORRELATION_ID} when non-blank.
         *
         * @param correlationId correlation ID
         * @return this builder
         */
        public Builder correlationId(String correlationId) {
            if (correlationId != null && !correlationId.isBlank()) {
                updates.put(TraceHeaders.MDC_CORRELATION_ID, correlationId);
            }
            return this;
        }

        /**
         * Binds {@link TraceHeaders#MDC_GAME_ID} when non-null.
         *
         * @param gameId game UUID
         * @return this builder
         */
        public Builder gameId(UUID gameId) {
            if (gameId != null) {
                updates.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
            }
            return this;
        }

        /**
         * Binds {@link TraceHeaders#MDC_PLAYER_ID} when non-null.
         *
         * @param playerId player UUID
         * @return this builder
         */
        public Builder playerId(UUID playerId) {
            if (playerId != null) {
                updates.put(TraceHeaders.MDC_PLAYER_ID, playerId.toString());
            }
            return this;
        }

        /**
         * Applies all configured bindings to {@link MDC} and returns the closable scope.
         *
         * @return opened {@link MdcScope}
         */
        public MdcScope open() {
            return new MdcScope(updates);
        }
    }
}
