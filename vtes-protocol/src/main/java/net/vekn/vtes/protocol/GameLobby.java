package net.vekn.vtes.protocol;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Shared wire contracts for pre-game multi-player lobbies where each Methuselah joins a room and
 * submits a {@code vdb.im} deck link prior to starting the match.
 */
public final class GameLobby {

    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 5;

    private GameLobby() {
    }

    /**
     * Lifecycle state of a pre-game setup lobby.
     */
    public enum LobbyStatus {
        /** Lobby accepts joining players and deck selection updates. */
        OPEN,
        /** Match has started and live gameplay entities have been persisted. */
        STARTED
    }

    /**
     * Request to open a new pre-game setup lobby hosted on {@code vtes-backend}.
     *
     * @param gameId         optional pre-allocated game UUID, or {@code null} to generate one
     * @param hostExternalId external UUID of the host player creating the lobby
     * @param hostName       display name of the host player
     * @param hostDeckUrl    optional initial {@code vdb.im} deck URL for the host
     * @param maxPlayers     optional table capacity in {@code [2, 5]}, defaulting to {@code 5} when {@code null}
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CreateLobbyRequest(
            UUID gameId,
            UUID hostExternalId,
            String hostName,
            String hostDeckUrl,
            Integer maxPlayers) {

        /**
         * Validates host identity, optional deck URL, and seat limit.
         */
        public CreateLobbyRequest {
            Objects.requireNonNull(hostExternalId, "hostExternalId is null");
            Objects.requireNonNull(hostName, "hostName is null");
            if (hostName.isBlank()) {
                throw new IllegalArgumentException("hostName must not be blank");
            }
            if (hostDeckUrl != null) {
                hostDeckUrl = hostDeckUrl.trim();
                if (hostDeckUrl.isEmpty()) {
                    throw new IllegalArgumentException("hostDeckUrl must not be blank");
                }
            }
            int limit = maxPlayers != null ? maxPlayers : MAX_PLAYERS;
            if (limit < MIN_PLAYERS || limit > MAX_PLAYERS) {
                throw new IllegalArgumentException("maxPlayers must be between 2 and 5");
            }
            maxPlayers = limit;
        }
    }

    /**
     * Request by a player to join an open pre-game lobby and optionally submit an initial deck link.
     *
     * @param playerExternalId external player UUID
     * @param name             player display name
     * @param deckUrl          optional {@code vdb.im} deck link
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record JoinLobbyRequest(
            UUID playerExternalId,
            String name,
            String deckUrl) {

        /**
         * Validates player identity, display name, and optional deck link.
         */
        public JoinLobbyRequest {
            Objects.requireNonNull(playerExternalId, "playerExternalId is null");
            Objects.requireNonNull(name, "name is null");
            if (name.isBlank()) {
                throw new IllegalArgumentException("name must not be blank");
            }
            if (deckUrl != null) {
                deckUrl = deckUrl.trim();
                if (deckUrl.isEmpty()) {
                    throw new IllegalArgumentException("deckUrl must not be blank");
                }
            }
        }
    }

    /**
     * Request by a seated player to import and validate their {@code vdb.im} deck link.
     *
     * @param playerExternalId external UUID of the seated player
     * @param deckUrl          {@code vdb.im} deck link
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SelectDeckRequest(
            UUID playerExternalId,
            String deckUrl) {

        /**
         * Validates non-null player ID and non-blank VDB deck URL.
         */
        public SelectDeckRequest {
            Objects.requireNonNull(playerExternalId, "playerExternalId is null");
            Objects.requireNonNull(deckUrl, "deckUrl is null");
            deckUrl = deckUrl.trim();
            if (deckUrl.isEmpty()) {
                throw new IllegalArgumentException("deckUrl must not be blank");
            }
        }
    }

    /**
     * Request by the lobby host to validate seat readiness and initialize the match.
     *
     * @param hostExternalId external UUID of the player attempting to start the lobby
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record StartLobbyRequest(UUID hostExternalId) {

        /**
         * Validates non-null host ID.
         */
        public StartLobbyRequest {
            Objects.requireNonNull(hostExternalId, "hostExternalId is null");
        }
    }

    /**
     * Snapshot of one seated player's identity and validated deck status within a lobby.
     *
     * @param playerExternalId external player UUID
     * @param name             display name
     * @param host             whether this player is the lobby host
     * @param deckUrl          submitted {@code vdb.im} deck link, or {@code null} if not yet chosen
     * @param deckName         resolved deck title, or {@code null}
     * @param deckAuthor       resolved deck author, or {@code null}
     * @param cryptCount       validated crypt card count
     * @param libraryCount     validated library card count
     * @param ready            whether this seat currently has a valid imported deck
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SeatState(
            UUID playerExternalId,
            String name,
            boolean host,
            String deckUrl,
            String deckName,
            String deckAuthor,
            int cryptCount,
            int libraryCount,
            boolean ready) {

        /**
         * Validates seat identity and non-negative card counts.
         */
        public SeatState {
            Objects.requireNonNull(playerExternalId, "playerExternalId is null");
            Objects.requireNonNull(name, "name is null");
            if (name.isBlank()) {
                throw new IllegalArgumentException("name must not be blank");
            }
            if (cryptCount < 0) {
                throw new IllegalArgumentException("cryptCount must be >= 0");
            }
            if (libraryCount < 0) {
                throw new IllegalArgumentException("libraryCount must be >= 0");
            }
        }
    }

    /**
     * Complete lobby snapshot returned by lobby management endpoints.
     *
     * @param gameId            unique match/lobby UUID
     * @param status            current lifecycle state ({@link LobbyStatus#OPEN} or {@link LobbyStatus#STARTED})
     * @param hostExternalId    external UUID of the lobby host
     * @param maxPlayers        maximum seated players allowed ({@code [2, 5]})
     * @param backendInstanceId owning {@code vtes-backend} instance ID
     * @param backendBaseUrl    reachable HTTP base URL of the owning {@code vtes-backend}
     * @param leaseEpoch        registry lease epoch assigned to this game
     * @param seats             ordered list of currently seated players
     * @param canStart          whether at least 2 players are seated and all seats are ready
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record LobbyState(
            UUID gameId,
            LobbyStatus status,
            UUID hostExternalId,
            int maxPlayers,
            String backendInstanceId,
            String backendBaseUrl,
            long leaseEpoch,
            List<SeatState> seats,
            boolean canStart) {

        /**
         * Validates invariants and defensively copies the seats list.
         */
        public LobbyState {
            Objects.requireNonNull(gameId, "gameId is null");
            Objects.requireNonNull(status, "status is null");
            Objects.requireNonNull(hostExternalId, "hostExternalId is null");
            if (maxPlayers < MIN_PLAYERS || maxPlayers > MAX_PLAYERS) {
                throw new IllegalArgumentException("maxPlayers must be between 2 and 5");
            }
            Objects.requireNonNull(backendInstanceId, "backendInstanceId is null");
            if (backendInstanceId.isBlank()) {
                throw new IllegalArgumentException("backendInstanceId must not be blank");
            }
            Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
            if (backendBaseUrl.isBlank()) {
                throw new IllegalArgumentException("backendBaseUrl must not be blank");
            }
            if (leaseEpoch <= 0L) {
                throw new IllegalArgumentException("leaseEpoch must be > 0");
            }
            Objects.requireNonNull(seats, "seats is null");
            seats = List.copyOf(seats);
        }
    }
}
