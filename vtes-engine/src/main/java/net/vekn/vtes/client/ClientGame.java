package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Projected root game header containing the game UUID, current active and impulse Methuselah
 * UUIDs, and configured global attributes.
 *
 * @param id              game entity UUID, must not be null
 * @param activePlayerId  UUID of the currently active Methuselah whose turn it is, or {@code null}
 *                        before turn order is initialized
 * @param impulsePlayerId UUID of the Methuselah currently holding impulse or priority across the
 *                        active context (argument gathering, cancel window, combat, referendum,
 *                        action, or active turn phase), or {@code null} when none applies
 * @param attributes      immutable map of configured global game attributes
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientGame(
        UUID id,
        UUID activePlayerId,
        UUID impulsePlayerId,
        Map<String, String> attributes) {

    /**
     * Convenience constructor producing a {@link ClientGame} without explicit top-level
     * {@code activePlayerId} or {@code impulsePlayerId} fields.
     *
     * @param id         game entity UUID, must not be null
     * @param attributes immutable map of configured global game attributes
     */
    public ClientGame(UUID id, Map<String, String> attributes) {
        this(id, null, null, attributes);
    }

    /**
     * Constructs a {@link ClientGame}, validating {@code id} and defensively copying attributes.
     */
    public ClientGame {
        Objects.requireNonNull(id, "id is null");
        attributes = attributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(attributes))
                : Map.of();
    }
}
