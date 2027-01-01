package net.vekn.vtes.backend;

import io.quarkus.runtime.annotations.RegisterForReflection;
import net.vekn.vtes.client.*;
import net.vekn.vtes.messages.*;
import net.vekn.vtes.model.Entity;

/**
 * Registers Jackson-bound {@code vtes-backend} and {@code vtes-engine} model, message, and
 * client-projection types for GraalVM native-image reflection. Shared {@code vtes-protocol}
 * records are registered centrally by {@link net.vekn.vtes.service.ProtocolReflectionConfig}.
 */
@RegisterForReflection(targets = {
        GameStore.StoredGameSnapshot.class,
        Entity.class,
        GameMessage.class,
        InboundGameMessage.class,
        AbstractInboundGameMessage.class,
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
        SendChatMessage.class,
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
