import type {
  ClientEntity,
  ClientPlayer,
  ClientPrompts,
  OutboundGameplayCommand,
} from '../types/protocol';

export interface AutoPassParams {
  gameId: string | null;
  viewerPlayerId: string | null;
  isSpectator: boolean;
  viewer: ClientPlayer | null;
  entitiesById: Record<string, ClientEntity>;
  prompts: ClientPrompts | null;
}

/**
 * Returns the sole legal pass command when passing is the only action available to the viewer
 * in the current window (cancel, action, referendum, or combat), or {@code null} otherwise.
 */
export function resolveAutoPassCommand({
  gameId,
  viewerPlayerId,
  isSpectator,
  viewer,
  entitiesById,
  prompts,
}: AutoPassParams): OutboundGameplayCommand | null {
  if (!gameId || !viewerPlayerId || isSpectator || !viewer) {
    return null;
  }
  if (prompts?.argumentPrompt) {
    return null;
  }

  for (const entity of Object.values(entitiesById)) {
    if ((entity.usableGameActions?.length ?? 0) > 0) {
      return null;
    }
  }

  const playerActions = viewer.possibleGameActions ?? [];

  if (
    playerActions.length === 1 &&
    playerActions[0].actionId === 'standard_pass_cancel_priority' &&
    !prompts?.actionPrompt &&
    !prompts?.referendumPrompt &&
    !prompts?.combatPrompt
  ) {
    const choice = playerActions[0];
    return {
      type: 'CHOOSE_GAME_ACTION',
      gameId,
      playerId: viewerPlayerId,
      actionId: choice.actionId,
      ...(choice.subjectId ? { subjectId: choice.subjectId } : {}),
      ...(choice.providerId ? { providerId: choice.providerId } : {}),
    };
  }

  if (playerActions.length > 0) {
    return null;
  }

  if (prompts?.actionPrompt) {
    const ap = prompts.actionPrompt;
    if (
      ap.canPassImpulse &&
      !ap.canDeclineBlocks &&
      !ap.canCeaseBlock &&
      !ap.canDeclareBlocked &&
      ap.eligibleBlockerIds.length === 0
    ) {
      return {
        type: 'PASS_ACTION_IMPULSE',
        gameId,
        playerId: viewerPlayerId,
      };
    }
    return null;
  }

  if (prompts?.referendumPrompt) {
    const rp = prompts.referendumPrompt;
    if (
      rp.canPassImpulse &&
      !rp.canBurnEdge &&
      rp.availablePlayerVotes === 0 &&
      rp.availableMinionVotes.length === 0 &&
      rp.availableBallotMinionIds.length === 0
    ) {
      return {
        type: 'PASS_REFERENDUM_IMPULSE',
        gameId,
        playerId: viewerPlayerId,
      };
    }
    return null;
  }

  if (prompts?.combatPrompt) {
    const cp = prompts.combatPrompt;
    if (
      cp.canPassImpulse &&
      cp.maneuverOptions.length === 0 &&
      cp.strikeOptions.length === 0 &&
      cp.preventionOptions.length === 0 &&
      cp.pressOptions.length === 0
    ) {
      return {
        type: 'PASS_COMBAT_IMPULSE',
        gameId,
        playerId: viewerPlayerId,
      };
    }
    return null;
  }

  return null;
}
