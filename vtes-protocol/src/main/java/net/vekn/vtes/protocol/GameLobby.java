package net.vekn.vtes.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Shared wire contracts for pre-game multi-player lobbies where each Methuselah joins a room and
 * submits a {@code vdb.im} deck link prior to starting the match.
 */
public final class GameLobby {

    /**
     * Maximum allowed length for a user-supplied game name.
     */
    public static final int MAX_GAME_NAME_LENGTH = 100;

    private static final int MIN_PLAYERS = 2;
    private static final int NORMAL_MAX_PLAYERS = 5;
    private static final int TWO_PLAYER_MAX_PLAYERS = 2;

    private GameLobby() {
    }

    /**
     * Lifecycle state of a pre-game setup lobby.
     */
    public enum LobbyStatus {
        /**
         * Lobby accepts joining players and deck selection updates.
         */
        OPEN,
        /**
         * Match has started and live gameplay entities have been persisted.
         */
        STARTED
    }

    /**
     * Match rule-set variant selected when creating a lobby.
     */
    public enum GameMode {
        /**
         * Standard multiplayer VTES (up to 5 players, opening transfers ramp {@code 1 -> 2 -> 3 -> 4}).
         */
        NORMAL,
        /**
         * Two-player VTES format (2 players, opening transfers ramp {@code 3 -> 4 -> 4 -> ...}).
         */
        TWO_PLAYER
    }

    /**
     * Deck validation rule-set enforced for players joining a lobby.
     */
    public enum DeckValidatorType {
        /**
         * Standard tournament rules (12+ crypt, 60–90 library).
         */
        STANDARD,
        /**
         * Teaching / New Blood preconstructed rules (6+ crypt, 40–90 library).
         */
        TEACHING,
        /**
         * Two-player format rules (8+ crypt, 40–60 library, plus 2-player allowlist).
         */
        TWO_PLAYER
    }

    /**
     * Request to open a new pre-game setup room hosted on {@code vtes-backend}.
     *
     * @param gameId         optional pre-allocated game UUID, or {@code null} to generate one
     * @param gameName       optional human-readable name for the game (trimmed; blank normalized to {@code null})
     * @param hostExternalId external UUID of the host player creating the game
     * @param hostName       display name of the host player
     * @param hostDeckUrl    optional initial {@code vdb.im} deck URL for the host
     * @param gameMode       match rule-set variant, defaulting to {@link GameMode#NORMAL} when {@code null}
     * @param deckValidator  deck validator variant, defaulting to {@link DeckValidatorType#STANDARD} for
     *                       {@link GameMode#NORMAL} or {@link DeckValidatorType#TWO_PLAYER} for
     *                       {@link GameMode#TWO_PLAYER}
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CreateLobbyRequest(
            UUID gameId,
            String gameName,
            UUID hostExternalId,
            String hostName,
            String hostDeckUrl,
            GameMode gameMode,
            DeckValidatorType deckValidator) {

        /**
         * Validates optional game name, host identity, optional deck URL, game mode, and deck
         * validator compatibility.
         */
        public CreateLobbyRequest {
            gameName = normalizeGameName(gameName);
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
            gameMode = gameMode != null ? gameMode : GameMode.NORMAL;
            if (gameMode == GameMode.TWO_PLAYER) {
                if (deckValidator == null) {
                    deckValidator = DeckValidatorType.TWO_PLAYER;
                } else if (deckValidator != DeckValidatorType.TWO_PLAYER) {
                    throw new IllegalArgumentException(
                            "TWO_PLAYER gameMode requires TWO_PLAYER deckValidator");
                }
            } else {
                if (deckValidator == null) {
                    deckValidator = DeckValidatorType.STANDARD;
                } else if (deckValidator == DeckValidatorType.TWO_PLAYER) {
                    throw new IllegalArgumentException(
                            "NORMAL gameMode cannot use TWO_PLAYER deckValidator");
                }
            }
        }

        /**
         * Convenience constructor for creating an unnamed game request.
         *
         * @param gameId         optional pre-allocated game UUID, or {@code null} to generate one
         * @param hostExternalId external UUID of the host player creating the game
         * @param hostName       display name of the host player
         * @param hostDeckUrl    optional initial {@code vdb.im} deck URL for the host
         * @param gameMode       match rule-set variant, defaulting to {@link GameMode#NORMAL} when {@code null}
         * @param deckValidator  deck validator variant
         */
        public CreateLobbyRequest(
                UUID gameId,
                UUID hostExternalId,
                String hostName,
                String hostDeckUrl,
                GameMode gameMode,
                DeckValidatorType deckValidator) {
            this(gameId, null, hostExternalId, hostName, hostDeckUrl, gameMode, deckValidator);
        }

        /**
         * Returns the maximum seat capacity derived from {@link #gameMode()}.
         *
         * @return {@code 2} for {@link GameMode#TWO_PLAYER}, {@code 5} for {@link GameMode#NORMAL}
         */
        public int maxPlayers() {
            return gameMode == GameMode.TWO_PLAYER ? TWO_PLAYER_MAX_PLAYERS : NORMAL_MAX_PLAYERS;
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
     * Complete pre-game snapshot returned by game setup endpoints.
     *
     * @param gameId            unique match UUID
     * @param gameName          optional human-readable name for the game, or {@code null} if unnamed
     * @param status            current lifecycle state ({@link LobbyStatus#OPEN} or {@link LobbyStatus#STARTED})
     * @param hostExternalId    external UUID of the game host
     * @param gameMode          match rule-set variant
     * @param deckValidator     deck validation rule-set enforced by this game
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
            String gameName,
            LobbyStatus status,
            UUID hostExternalId,
            GameMode gameMode,
            DeckValidatorType deckValidator,
            int maxPlayers,
            String backendInstanceId,
            String backendBaseUrl,
            long leaseEpoch,
            List<SeatState> seats,
            boolean canStart) {

        /**
         * Validates invariants, normalizes optional game name, and defensively copies the seats list.
         */
        public LobbyState {
            Objects.requireNonNull(gameId, "gameId is null");
            gameName = normalizeGameName(gameName);
            Objects.requireNonNull(status, "status is null");
            Objects.requireNonNull(hostExternalId, "hostExternalId is null");
            Objects.requireNonNull(gameMode, "gameMode is null");
            Objects.requireNonNull(deckValidator, "deckValidator is null");
            if (maxPlayers < MIN_PLAYERS || maxPlayers > NORMAL_MAX_PLAYERS) {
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

        /**
         * Convenience constructor for an unnamed game state snapshot.
         *
         * @param gameId            unique match UUID
         * @param status            current lifecycle state
         * @param hostExternalId    external UUID of the game host
         * @param gameMode          match rule-set variant
         * @param deckValidator     deck validation rule-set
         * @param maxPlayers        maximum seated players allowed ({@code [2, 5]})
         * @param backendInstanceId owning {@code vtes-backend} instance ID
         * @param backendBaseUrl    reachable HTTP base URL of the owning {@code vtes-backend}
         * @param leaseEpoch        registry lease epoch assigned to this game
         * @param seats             ordered list of currently seated players
         * @param canStart          whether at least 2 players are seated and all seats are ready
         */
        public LobbyState(
                UUID gameId,
                LobbyStatus status,
                UUID hostExternalId,
                GameMode gameMode,
                DeckValidatorType deckValidator,
                int maxPlayers,
                String backendInstanceId,
                String backendBaseUrl,
                long leaseEpoch,
                List<SeatState> seats,
                boolean canStart) {
            this(
                    gameId,
                    null,
                    status,
                    hostExternalId,
                    gameMode,
                    deckValidator,
                    maxPlayers,
                    backendInstanceId,
                    backendBaseUrl,
                    leaseEpoch,
                    seats,
                    canStart);
        }
    }

    private static String normalizeGameName(String gameName) {
        if (gameName == null) {
            return null;
        }
        String trimmed = gameName.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > MAX_GAME_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "gameName must be at most " + MAX_GAME_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    /**
     * Summary of a bundled official preconstructed deck eligible for a specific
     * {@link DeckValidatorType}.
     *
     * @param id           preconstructed deck identifier (for example {@code 2P:BH} or {@code V5:PV})
     * @param setCode      expansion or product set code (for example {@code 2P} or {@code NB})
     * @param setName      human-readable expansion or product set name
     * @param name         preconstructed deck display title
     * @param vdbUrl       canonical {@code vdb.im} deck URL
     * @param cryptCount   total crypt card count
     * @param libraryCount total library card count
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PreconstructedDeckSummary(
            String id,
            String setCode,
            String setName,
            String name,
            String vdbUrl,
            int cryptCount,
            int libraryCount) {

        /**
         * Validates non-blank metadata fields and non-negative card counts.
         */
        public PreconstructedDeckSummary {
            requireNonBlank(id, "id");
            requireNonBlank(setCode, "setCode");
            requireNonBlank(setName, "setName");
            requireNonBlank(name, "name");
            requireNonBlank(vdbUrl, "vdbUrl");
            if (cryptCount < 0) {
                throw new IllegalArgumentException("cryptCount must be >= 0");
            }
            if (libraryCount < 0) {
                throw new IllegalArgumentException("libraryCount must be >= 0");
            }
        }

        private static void requireNonBlank(String value, String fieldName) {
            Objects.requireNonNull(value, fieldName + " is null");
            if (value.isBlank()) {
                throw new IllegalArgumentException(fieldName + " must not be blank");
            }
        }
    }
}
