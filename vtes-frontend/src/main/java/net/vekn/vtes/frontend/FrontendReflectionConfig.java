package net.vekn.vtes.frontend;

import io.quarkus.runtime.annotations.RegisterForReflection;
import net.vekn.vtes.protocol.*;

/**
 * Registers shared {@code vtes-protocol} wire records for Jackson reflection in GraalVM native
 * image builds of {@code vtes-frontend}.
 */
@RegisterForReflection(targets = {
        BackendInstanceRegistration.class,
        FrontendInstanceRegistration.class,
        PlayerRegistrationRequest.class,
        PlayerRoute.class,
        PlayerRegistrationResponse.class,
        ClaimGameRequest.class,
        CreateScenarioRequest.class,
        CreateScenarioRequest.ScenarioPlayer.class,
        CreateScenarioRequest.ScenarioCard.class,
        GameRoute.class,
        InboundMessageEnvelope.class,
        OutboundMessageEnvelope.class,
        SubscribeGameRequest.class,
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
        ErrorResponse.class
})
public final class FrontendReflectionConfig {
    private FrontendReflectionConfig() {
    }
}
