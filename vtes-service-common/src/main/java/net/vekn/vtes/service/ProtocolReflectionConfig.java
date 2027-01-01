package net.vekn.vtes.service;

import io.quarkus.runtime.annotations.RegisterForReflection;
import net.vekn.vtes.protocol.*;

/**
 * Shared GraalVM native-image reflection registration covering all {@code vtes-protocol} wire
 * records and enums across {@code vtes-registry}, {@code vtes-frontend}, and {@code vtes-backend}.
 */
@RegisterForReflection(targets = {
        BackendInstanceRegistration.class,
        FrontendInstanceRegistration.class,
        PlayerRegistrationRequest.class,
        PlayerRoute.class,
        PlayerRegistrationResponse.class,
        ClaimGameRequest.class,
        GameRoute.class,
        LeaseRenewalRequest.class,
        InboundMessageEnvelope.class,
        OutboundMessageEnvelope.class,
        SubscribeGameRequest.class,
        CreateGameRequest.class,
        CreateGameRequest.PlayerSeat.class,
        CreateGameResponse.class,
        CreateScenarioRequest.class,
        CreateScenarioRequest.ScenarioPlayer.class,
        CreateScenarioRequest.ScenarioCard.class,
        GameLobby.LobbyStatus.class,
        GameLobby.GameMode.class,
        GameLobby.DeckValidatorType.class,
        GameLobby.PreconstructedDeckSummary.class,
        GameLobby.CreateLobbyRequest.class,
        GameLobby.JoinLobbyRequest.class,
        GameLobby.SelectDeckRequest.class,
        GameLobby.StartLobbyRequest.class,
        GameLobby.SeatState.class,
        GameLobby.LobbyState.class,
        GameSnapshot.Participant.class,
        GameSnapshot.Metadata.class,
        GameSnapshot.ActiveGameSummary.class,
        GameSnapshot.Snapshot.class,
        GameSnapshot.CreateRequest.class,
        GameSnapshot.SaveRequest.class,
        GameSnapshot.Summary.class,
        PlayerAuth.AuthProvider.class,
        PlayerAuth.AuthProvidersResponse.class,
        PlayerAuth.PlayerProfile.class,
        PlayerAuth.RegisterRequest.class,
        PlayerAuth.LoginRequest.class,
        PlayerAuth.GuestLoginRequest.class,
        PlayerAuth.OAuthLoginRequest.class,
        PlayerAuth.SessionTokenRequest.class,
        PlayerAuth.AuthSessionResponse.class,
        LobbyChat.OnlinePlayer.class,
        LobbyChat.PresenceHeartbeatRequest.class,
        LobbyChat.PublicHeartbeatRequest.class,
        LobbyChat.ChatMessage.class,
        LobbyChat.SendChatRequest.class,
        LobbyChat.PublicSendChatRequest.class,
        LobbyChat.CommunityState.class,
        ErrorResponse.class
})
public final class ProtocolReflectionConfig {
    private ProtocolReflectionConfig() {
    }
}
