package net.vekn.vtes.protocol;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request sent to {@code vtes-backend} to initialize and persist a new VTES match with seated
 * players and deck definitions.
 *
 * @param gameId     optional pre-allocated game UUID, or {@code null} to let the backend generate one
 * @param players    ordered list of seated players, must not be null or empty
 * @param initialize whether to shuffle decks, draw initial uncontrolled crypts/hands, and drain {@code GameInitEvent}
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateGameRequest(
        UUID gameId,
        List<PlayerSeat> players,
        boolean initialize) {

    /**
     * Backward-compatible constructor defaulting {@code initialize} to {@code true} when any seat
     * specifies a {@code deckUrl}, or {@code false} for explicit raw card ID setups.
     *
     * @param gameId  optional pre-allocated game UUID
     * @param players ordered list of seated players, must not be null or empty
     */
    public CreateGameRequest(UUID gameId, List<PlayerSeat> players) {
        this(
                gameId,
                players,
                players != null && players.stream().filter(Objects::nonNull).anyMatch(PlayerSeat::hasDeckUrl));
    }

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
     * @param deckUrl          optional {@code vdb.im} deck URL imported and validated by the backend
     * @param cryptCardIds     card definition IDs comprising the player's crypt (defensively copied; empty when null)
     * @param libraryCardIds   card definition IDs comprising the player's library (defensively copied; empty when null)
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PlayerSeat(
            UUID playerExternalId,
            String name,
            String deckUrl,
            List<String> cryptCardIds,
            List<String> libraryCardIds) {

        /**
         * Backward-compatible constructor for explicit card ID lists without a {@code deckUrl}.
         *
         * @param playerExternalId external player UUID
         * @param name             player display name
         * @param cryptCardIds     crypt card IDs
         * @param libraryCardIds   library card IDs
         */
        public PlayerSeat(
                UUID playerExternalId,
                String name,
                List<String> cryptCardIds,
                List<String> libraryCardIds) {
            this(playerExternalId, name, null, cryptCardIds, libraryCardIds);
        }

        /**
         * Validates player identity, optional VDB deck URL, and defensively copies card ID lists.
         */
        public PlayerSeat {
            Objects.requireNonNull(playerExternalId, "playerExternalId is null");
            Objects.requireNonNull(name, "name is null");
            if (name.isBlank()) {
                throw new IllegalArgumentException("name is blank");
            }
            if (deckUrl != null) {
                deckUrl = deckUrl.trim();
                if (deckUrl.isEmpty()) {
                    throw new IllegalArgumentException("deckUrl must not be blank");
                }
            }
            cryptCardIds = cryptCardIds != null ? List.copyOf(cryptCardIds) : List.of();
            libraryCardIds = libraryCardIds != null ? List.copyOf(libraryCardIds) : List.of();
            if (deckUrl != null && (!cryptCardIds.isEmpty() || !libraryCardIds.isEmpty())) {
                throw new IllegalArgumentException(
                        "PlayerSeat cannot specify both deckUrl and explicit card ID lists");
            }
        }

        /**
         * Returns {@code true} if this seat imports its deck from a VDB deck link.
         *
         * @return {@code true} when {@code deckUrl} is present
         */
        public boolean hasDeckUrl() {
            return deckUrl != null;
        }
    }
}
