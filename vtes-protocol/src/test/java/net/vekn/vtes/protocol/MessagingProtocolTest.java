package net.vekn.vtes.protocol;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessagingProtocolTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void shouldRoundTripMessagingSessionAndCreationContracts() throws Exception {
        LeaseRenewalRequest renewal = new LeaseRenewalRequest("backend-1", 4L, 30_000L);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(renewal), LeaseRenewalRequest.class))
                .isEqualTo(renewal);

        UUID playerId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();

        InboundMessageEnvelope inbound = new InboundMessageEnvelope(
                playerId, gameId, 2L, "{\"type\":\"PassActionImpulse\"}");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(inbound), InboundMessageEnvelope.class))
                .isEqualTo(inbound);

        OutboundMessageEnvelope outbound = new OutboundMessageEnvelope(
                playerId, gameId, 7L, "{\"type\":\"GameStateMessage\",\"sequence\":7}");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(outbound), OutboundMessageEnvelope.class))
                .isEqualTo(outbound);

        SubscribeGameRequest subscribe = new SubscribeGameRequest(playerId, gameId, 2L, true);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(subscribe), SubscribeGameRequest.class))
                .isEqualTo(subscribe);

        List<String> mutableCrypt = new ArrayList<>(List.of("201557"));
        List<String> mutableLib = new ArrayList<>(List.of("100845"));
        CreateGameRequest.PlayerSeat aliceSeat = new CreateGameRequest.PlayerSeat(
                playerId, "Alice", mutableCrypt, mutableLib);
        CreateGameRequest.PlayerSeat emptyDeckSeat = new CreateGameRequest.PlayerSeat(
                UUID.randomUUID(), "Bob", null, null);
        mutableCrypt.add("mutated");
        mutableLib.add("mutated");
        assertThat(aliceSeat.cryptCardIds()).containsExactly("201557");
        assertThat(aliceSeat.libraryCardIds()).containsExactly("100845");
        assertThat(emptyDeckSeat.cryptCardIds()).isEmpty();
        assertThat(emptyDeckSeat.libraryCardIds()).isEmpty();

        List<CreateGameRequest.PlayerSeat> seats = new ArrayList<>(List.of(aliceSeat, emptyDeckSeat));
        CreateGameRequest autoIdCreate = new CreateGameRequest(null, seats);
        seats.clear();
        assertThat(autoIdCreate.players()).hasSize(2);
        JsonNode createNode = MAPPER.readTree(MAPPER.writeValueAsString(autoIdCreate));
        assertThat(createNode.has("gameId")).isFalse();
        assertThat(MAPPER.treeToValue(createNode, CreateGameRequest.class)).isEqualTo(autoIdCreate);

        CreateGameResponse created = new CreateGameResponse(
                gameId, "backend-1", "http://vtes-backend:8080", 1L);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(created), CreateGameResponse.class))
                .isEqualTo(created);

        ErrorResponse globalErr = new ErrorResponse("UNAUTHENTICATED", "Missing token", null);
        JsonNode errNode = MAPPER.readTree(MAPPER.writeValueAsString(globalErr));
        assertThat(errNode.has("gameId")).isFalse();
        assertThat(MAPPER.treeToValue(errNode, ErrorResponse.class)).isEqualTo(globalErr);

        ErrorResponse gameErr = new ErrorResponse("STALE_LEASE", "Lease fenced", gameId);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(gameErr), ErrorResponse.class))
                .isEqualTo(gameErr);

        assertThat(WsFrameTypes.SUBSCRIBE_GAME).isEqualTo("SUBSCRIBE_GAME");
        assertThat(WsFrameTypes.UNSUBSCRIBE_GAME).isEqualTo("UNSUBSCRIBE_GAME");
        assertThat(WsFrameTypes.PING).isEqualTo("PING");
        assertThat(WsFrameTypes.PONG).isEqualTo("PONG");
        assertThat(WsFrameTypes.ERROR).isEqualTo("ERROR");

        CreateGameRequest.PlayerSeat vdbSeat = new CreateGameRequest.PlayerSeat(
                playerId,
                "Alice",
                " https://vdb.im/decks/11906 ",
                null,
                null);
        assertThat(vdbSeat.deckUrl()).isEqualTo("https://vdb.im/decks/11906");
        assertThat(vdbSeat.hasDeckUrl()).isTrue();
        CreateGameRequest vdbCreate = new CreateGameRequest(gameId, List.of(vdbSeat));
        assertThat(vdbCreate.initialize()).isTrue();
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(vdbCreate), CreateGameRequest.class))
                .isEqualTo(vdbCreate);

        GameLobby.CreateLobbyRequest createLobby = new GameLobby.CreateLobbyRequest(
                null, "  Friday Night VTES  ", playerId, "Alice", " https://vdb.im/decks/11906 ", null, null);
        assertThat(createLobby.gameName()).isEqualTo("Friday Night VTES");
        assertThat(createLobby.gameMode()).isEqualTo(GameLobby.GameMode.NORMAL);
        assertThat(createLobby.deckValidator()).isEqualTo(GameLobby.DeckValidatorType.STANDARD);
        assertThat(createLobby.maxPlayers()).isEqualTo(5);
        assertThat(createLobby.hostDeckUrl()).isEqualTo("https://vdb.im/decks/11906");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(createLobby), GameLobby.CreateLobbyRequest.class))
                .isEqualTo(createLobby);

        GameLobby.CreateLobbyRequest blankNameLobby = new GameLobby.CreateLobbyRequest(
                null, "   ", playerId, "Alice", null, null, null);
        assertThat(blankNameLobby.gameName()).isNull();

        GameLobby.CreateLobbyRequest twoPlayerLobby = new GameLobby.CreateLobbyRequest(
                null, playerId, "Alice", null, GameLobby.GameMode.TWO_PLAYER, null);
        assertThat(twoPlayerLobby.deckValidator()).isEqualTo(GameLobby.DeckValidatorType.TWO_PLAYER);
        assertThat(twoPlayerLobby.maxPlayers()).isEqualTo(2);

        GameLobby.JoinLobbyRequest joinLobby = new GameLobby.JoinLobbyRequest(
                playerId, "Bob", "https://vdb.im/decks/V5:Ventrue");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(joinLobby), GameLobby.JoinLobbyRequest.class))
                .isEqualTo(joinLobby);

        GameLobby.SelectDeckRequest selectDeck = new GameLobby.SelectDeckRequest(
                playerId, " https://vdb.im/decks/11906 ");
        assertThat(selectDeck.deckUrl()).isEqualTo("https://vdb.im/decks/11906");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(selectDeck), GameLobby.SelectDeckRequest.class))
                .isEqualTo(selectDeck);

        GameLobby.StartLobbyRequest startLobby = new GameLobby.StartLobbyRequest(playerId);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(startLobby), GameLobby.StartLobbyRequest.class))
                .isEqualTo(startLobby);

        GameLobby.SeatState seatState = new GameLobby.SeatState(
                playerId,
                "Alice",
                true,
                "https://vdb.im/decks/11906",
                "Flipmode is the greatest!",
                "Milos Krstic",
                12,
                60,
                true);
        GameLobby.LobbyState lobbyState = new GameLobby.LobbyState(
                gameId,
                "Friday Night VTES",
                GameLobby.LobbyStatus.OPEN,
                playerId,
                GameLobby.GameMode.NORMAL,
                GameLobby.DeckValidatorType.STANDARD,
                5,
                "backend-1",
                "http://vtes-backend-1:8080",
                1L,
                List.of(seatState),
                false);
        assertThat(lobbyState.gameName()).isEqualTo("Friday Night VTES");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(lobbyState), GameLobby.LobbyState.class))
                .isEqualTo(lobbyState);
    }

    @Test
    void shouldRejectNullAndInvalidArguments() {
        UUID playerId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        CreateGameRequest.PlayerSeat seat = new CreateGameRequest.PlayerSeat(
                playerId, "Alice", List.of("201557"), List.of("100845"));

        assertThatThrownBy(() -> new LeaseRenewalRequest(null, 1L, 1000L))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new LeaseRenewalRequest(" ", 1L, 1000L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LeaseRenewalRequest("b1", 0L, 1000L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LeaseRenewalRequest("b1", 1L, 0L))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new InboundMessageEnvelope(null, gameId, 1L, "{}"))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new InboundMessageEnvelope(playerId, null, 1L, "{}"))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new InboundMessageEnvelope(playerId, gameId, 0L, "{}"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new InboundMessageEnvelope(playerId, gameId, 1L, "   "))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new OutboundMessageEnvelope(playerId, gameId, -1L, "{}"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new OutboundMessageEnvelope(playerId, gameId, 0L, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new OutboundMessageEnvelope(playerId, gameId, 0L, ""))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new SubscribeGameRequest(playerId, gameId, 0L, false))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new CreateGameRequest.PlayerSeat(null, "Alice", List.of(), List.of()))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new CreateGameRequest.PlayerSeat(playerId, " ", List.of(), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateGameRequest(gameId, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new CreateGameRequest(gameId, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        List<CreateGameRequest.PlayerSeat> withNullElement = new ArrayList<>();
        withNullElement.add(seat);
        withNullElement.add(null);
        assertThatThrownBy(() -> new CreateGameRequest(gameId, withNullElement))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new CreateGameResponse(null, "b1", "http://b", 1L))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new CreateGameResponse(gameId, "b1", " ", 1L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateGameResponse(gameId, "b1", "http://b", 0L))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new ErrorResponse(null, "msg", null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ErrorResponse(" ", "msg", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ErrorResponse("CODE", "   ", null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new CreateGameRequest.PlayerSeat(
                playerId, "Alice", "   ", List.of(), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateGameRequest.PlayerSeat(
                playerId, "Alice", "https://vdb.im/decks/11906", List.of("201557"), List.of()))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new GameLobby.CreateLobbyRequest(null, playerId, " ", null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GameLobby.CreateLobbyRequest(
                null, "x".repeat(GameLobby.MAX_GAME_NAME_LENGTH + 1), playerId, "Alice", null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GameLobby.CreateLobbyRequest(null, playerId, "Alice", "  ", null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GameLobby.CreateLobbyRequest(
                null, playerId, "Alice", null, GameLobby.GameMode.NORMAL, GameLobby.DeckValidatorType.TWO_PLAYER))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GameLobby.CreateLobbyRequest(
                null, playerId, "Alice", null, GameLobby.GameMode.TWO_PLAYER, GameLobby.DeckValidatorType.STANDARD))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GameLobby.SelectDeckRequest(playerId, "   "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GameLobby.SeatState(playerId, "Alice", true, null, null, null, -1, 0, false))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GameLobby.LobbyState(
                gameId,
                GameLobby.LobbyStatus.OPEN,
                playerId,
                GameLobby.GameMode.NORMAL,
                GameLobby.DeckValidatorType.STANDARD,
                5,
                "backend-1",
                "http://b",
                0L,
                List.of(),
                false))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
