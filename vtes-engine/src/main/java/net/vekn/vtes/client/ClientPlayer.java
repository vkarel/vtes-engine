package net.vekn.vtes.client;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Viewer-specific projection of a player entity.
 *
 * @param id                  player entity UUID, must not be null
 * @param attributes          immutable map of configured plain player attributes
 * @param evaluatedAttributes immutable map of configured evaluated player attributes (e.g. {@code handSize}), nullable
 * @param cryptCount          current number of cards in crypt
 * @param libraryCount        current number of cards in library
 * @param handCount           current number of cards in hand
 * @param possibleGameActions player-scoped usable actions ({@code self} only; null for others and spectators)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientPlayer(
        UUID id,
        Map<String, String> attributes,
        Map<String, ClientValue> evaluatedAttributes,
        int cryptCount,
        int libraryCount,
        int handCount,
        List<ClientChooseAction> possibleGameActions) {

    /**
     * Constructs a {@link ClientPlayer}, validating {@code id} and defensively copying collections.
     */
    public ClientPlayer {
        Objects.requireNonNull(id, "id is null");
        attributes = attributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(attributes))
                : Map.of();
        evaluatedAttributes = evaluatedAttributes != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(evaluatedAttributes))
                : null;
        possibleGameActions = possibleGameActions != null ? List.copyOf(possibleGameActions) : null;
    }
}
