package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Projected root game header containing the game UUID and configured global attributes.
 *
 * @param id         game entity UUID, must not be null
 * @param attributes immutable map of configured global game attributes
 */
public record ClientGame(
        UUID id,
        Map<String, String> attributes) {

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
