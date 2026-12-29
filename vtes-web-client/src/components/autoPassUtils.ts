import type {
  ClientCombat,
  ClientEntity,
  ClientPlayer,
  ClientPrompts,
  OutboundGameplayCommand,
} from '../types/protocol';
import { buildChooseStrikeCommand } from './combatPromptUtils';

export interface AutoPassParams {
  gameId: string | null;
  viewerPlayerId: string | null;
  isSpectator: boolean;
  viewer: ClientPlayer | null;
  entitiesById: Record<string, ClientEntity>;
  prompts: ClientPrompts | null;
}

export interface CommittedCombatParams extends AutoPassParams {
  combat: ClientCombat | null;
}

/**
 * Resolves an automatic combat command when the viewer is already committed to their sole outcome
 * and has no playable cards or abilities to modify it (always active, regardless of the user's
 * {@code autoPassOnlyOption} preference):
 * <ul>
 *   <li>{@code CHOOSE_STRIKES}: {@code strikeCommitted === true} with a single legal strike option
 *       (e.g., {@code .44 Magnum} maneuver commitment, {@code Meia Lua [CEL][POT]} fixed additional
 *       hand strike, or forced {@code NONE}).</li>
 *   <li>{@code GAIN_ADDITIONAL_STRIKE}: the viewer's combatant already has at least one queued
 *       additional strike and can legally pass impulse.</li>
 * </ul>
 */
export function resolveCommittedCombatCommand({
  gameId,
  viewerPlayerId,
  isSpectator,
  viewer,
  entitiesById,
  combat,
  prompts,
}: CommittedCombatParams): OutboundGameplayCommand | null {
  if (
    !gameId ||
    !viewerPlayerId ||
    isSpectator ||
    !viewer ||
    !combat ||
    !prompts?.combatPrompt ||
    prompts.argumentPrompt
  ) {
    return null;
  }

  for (const entity of Object.values(entitiesById)) {
    if ((entity.usableGameActions?.length ?? 0) > 0) {
      return null;
    }
  }
  if ((viewer.possibleGameActions?.length ?? 0) > 0) {
    return null;
  }

  const cp = prompts.combatPrompt;
  if (cp.step === 'CHOOSE_STRIKES' && cp.strikeCommitted && cp.strikeOptions.length === 1) {
    return buildChooseStrikeCommand(gameId, viewerPlayerId, cp.strikeOptions[0]);
  }

  if (cp.step === 'GAIN_ADDITIONAL_STRIKE' && cp.canPassImpulse) {
    const viewerAdditionalStrikes =
      cp.minionId === combat.actingMinionId
        ? combat.actingAdditionalStrikes
        : cp.minionId === combat.defendingMinionId
          ? combat.defendingAdditionalStrikes
          : 0;
    if (viewerAdditionalStrikes > 0) {
      return {
        type: 'PASS_COMBAT_IMPULSE',
        gameId,
        playerId: viewerPlayerId,
      };
    }
  }

  return null;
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
