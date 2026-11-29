package net.vekn.vtes.frontend;

import io.quarkus.runtime.annotations.RegisterForReflection;
import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.ClaimGameRequest;
import net.vekn.vtes.protocol.CreateScenarioRequest;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.FrontendInstanceRegistration;
import net.vekn.vtes.protocol.GameLobby;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.InboundMessageEnvelope;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.PlayerRegistrationRequest;
import net.vekn.vtes.protocol.PlayerRegistrationResponse;
import net.vekn.vtes.protocol.PlayerRoute;
import net.vekn.vtes.protocol.SubscribeGameRequest;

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
