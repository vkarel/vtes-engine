package net.vekn.vtes.backend;

import io.quarkus.runtime.annotations.RegisterForReflection;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.client.ClientAction;
import net.vekn.vtes.client.ClientActionEffect;
import net.vekn.vtes.client.ClientActionLogEntry;
import net.vekn.vtes.client.ClientActionPrompt;
import net.vekn.vtes.client.ClientArgumentPrompt;
import net.vekn.vtes.client.ClientCastBallot;
import net.vekn.vtes.client.ClientCastVote;
import net.vekn.vtes.client.ClientChooseAction;
import net.vekn.vtes.client.ClientCombat;
import net.vekn.vtes.client.ClientCombatEffect;
import net.vekn.vtes.client.ClientCombatLogEntry;
import net.vekn.vtes.client.ClientCombatPrompt;
import net.vekn.vtes.client.ClientDamagePacket;
import net.vekn.vtes.client.ClientDeclaredStrike;
import net.vekn.vtes.client.ClientEntity;
import net.vekn.vtes.client.ClientGame;
import net.vekn.vtes.client.ClientGameAction;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientLocalizedText;
import net.vekn.vtes.client.ClientManeuverOption;
import net.vekn.vtes.client.ClientPayCostPrompt;
import net.vekn.vtes.client.ClientPendingRegionChange;
import net.vekn.vtes.client.ClientPlayer;
import net.vekn.vtes.client.ClientPressOption;
import net.vekn.vtes.client.ClientPreventionOption;
import net.vekn.vtes.client.ClientPrompts;
import net.vekn.vtes.client.ClientReferendum;
import net.vekn.vtes.client.ClientReferendumPrompt;
import net.vekn.vtes.client.ClientSecretChoicePrompt;
import net.vekn.vtes.client.ClientStrikeOption;
import net.vekn.vtes.client.ClientValue;
import net.vekn.vtes.client.ClientVoteSource;
import net.vekn.vtes.messages.ArgumentValue;
import net.vekn.vtes.messages.CancelGameAction;
import net.vekn.vtes.messages.CastBallot;
import net.vekn.vtes.messages.CastVotes;
import net.vekn.vtes.messages.CeaseBlock;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclareBlocked;
import net.vekn.vtes.messages.DeclareManeuver;
import net.vekn.vtes.messages.DeclarePress;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.GameMessage;
import net.vekn.vtes.messages.GameStateMessage;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.messages.OutboundGameMessage;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.PreventDamage;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.ClaimGameRequest;
import net.vekn.vtes.protocol.CreateGameRequest;
import net.vekn.vtes.protocol.CreateGameResponse;
import net.vekn.vtes.protocol.CreateScenarioRequest;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.FrontendInstanceRegistration;
import net.vekn.vtes.protocol.GameLobby;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.InboundMessageEnvelope;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.PlayerRegistrationRequest;
import net.vekn.vtes.protocol.PlayerRegistrationResponse;
import net.vekn.vtes.protocol.PlayerRoute;
import net.vekn.vtes.protocol.SubscribeGameRequest;

/**
 * Registers Jackson-bound {@code vtes-protocol}, {@code vtes-backend}, and {@code vtes-engine}
 * model, message, and client-projection types for GraalVM native-image reflection.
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
        ErrorResponse.class,
        GameStore.StoredGameSnapshot.class,
        Entity.class,
        GameMessage.class,
        InboundGameMessage.class,
        OutboundGameMessage.class,
        ChooseGameAction.class,
        ProvideGameActionArgument.class,
        CancelGameAction.class,
        ArgumentValue.class,
        ArgumentValue.NumberValue.class,
        ArgumentValue.EntitiesValue.class,
        ArgumentValue.AllocationValue.class,
        ArgumentValue.OptionsValue.class,
        DeclareBlock.class,
        CeaseBlock.class,
        DeclineBlocks.class,
        DeclareBlocked.class,
        PassActionImpulse.class,
        CastVotes.class,
        CastBallot.class,
        PassReferendumImpulse.class,
        DeclareManeuver.class,
        ChooseStrike.class,
        PreventDamage.class,
        DeclarePress.class,
        PassCombatImpulse.class,
        GameStateMessage.class,
        ClientGameUpdate.class,
        ClientGame.class,
        ClientPlayer.class,
        ClientEntity.class,
        ClientValue.class,
        ClientGameAction.class,
        ClientAction.class,
        ClientActionEffect.class,
        ClientActionLogEntry.class,
        ClientReferendum.class,
        ClientCastVote.class,
        ClientCastBallot.class,
        ClientVoteSource.class,
        ClientCombat.class,
        ClientCombatEffect.class,
        ClientCombatLogEntry.class,
        ClientDeclaredStrike.class,
        ClientDamagePacket.class,
        ClientPendingRegionChange.class,
        ClientPrompts.class,
        ClientChooseAction.class,
        ClientLocalizedText.class,
        ClientPayCostPrompt.class,
        ClientSecretChoicePrompt.class,
        ClientSecretChoicePrompt.PlayerStatus.class,
        ClientArgumentPrompt.class,
        ArgumentPromptSpec.class,
        ArgumentPromptSpec.NumberRangeSpec.class,
        ArgumentPromptSpec.EntityChoiceSpec.class,
        ArgumentPromptSpec.AllocationSpec.class,
        ArgumentPromptSpec.OptionChoiceSpec.class,
        ArgumentPromptSpec.OptionDomain.class,
        ArgumentPromptSpec.OptionItem.class,
        ClientActionPrompt.class,
        ClientReferendumPrompt.class,
        ClientCombatPrompt.class,
        ClientManeuverOption.class,
        ClientStrikeOption.class,
        ClientPreventionOption.class,
        ClientPressOption.class
})
public final class BackendReflectionConfig {
    private BackendReflectionConfig() {
    }
}
