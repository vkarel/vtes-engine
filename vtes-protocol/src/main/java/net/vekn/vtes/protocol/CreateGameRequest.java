package net.vekn.vtes.protocol;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request sent to {@code vtes-backend} to initialize and persist a new VTES match with seated
 * players and deck definitions.
 *
 * @param gameId  optional pre-allocated game UUID, or {@code null} to let the backend generate one
 * @param players ordered list of seated players, must not be null or empty
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateGameRequest(
        UUID gameId,
        List<PlayerSeat> players) {

    /**
     * Validates and defensively copies the seated players list.
     */
    public CreateGameRequest {
        Objects.requireNonNull(players, "players is null");
        players = List.copyOf(players);
        if (players.isEmpty()) {
            throw new IllegalArgumentException("players must not be empty");
        }
    }

    /**
     * Seat specification for one Methuselah in a new match.
     *
     * @param playerExternalId external player UUID used for authentication and routing, must not be null
     * @param name             display name of the player, must not be null or blank
     * @param cryptCardIds     card definition IDs comprising the player's crypt (defensively copied; empty when null)
     * @param libraryCardIds   card definition IDs comprising the player's library (defensively copied; empty when null)
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PlayerSeat(
            UUID playerExternalId,
            String name,
            List<String> cryptCardIds,
            List<String> libraryCardIds) {

        /**
         * Validates player identity and defensively copies card ID lists.
         */
        public PlayerSeat {
            Objects.requireNonNull(playerExternalId, "playerExternalId is null");
            Objects.requireNonNull(name, "name is null");
            if (name.isBlank()) {
                throw new IllegalArgumentException("name is blank");
            }
            cryptCardIds = cryptCardIds != null ? List.copyOf(cryptCardIds) : List.of();
            libraryCardIds = libraryCardIds != null ? List.copyOf(libraryCardIds) : List.of();
        }
    }
}
