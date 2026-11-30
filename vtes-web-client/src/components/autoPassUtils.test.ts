import { describe, expect, it } from 'vitest';

import type { ClientEntity, ClientPlayer } from '../types/protocol';
import { resolveAutoPassCommand } from './autoPassUtils';

const gameId = 'game-1';
const viewerPlayerId = 'player-1';

function makePlayer(possibleGameActions: ClientPlayer['possibleGameActions'] = []): ClientPlayer {
  return {
    id: viewerPlayerId,
    attributes: { name: 'Alice' },
    cryptCount: 12,
    libraryCount: 60,
    handCount: 7,
    possibleGameActions,
  };
}

function makeEntityWithAction(actionId: string): Record<string, ClientEntity> {
  return {
    'entity-1': {
      id: 'entity-1',
      type: 'CARD',
      region: 'READY',
      controllerId: viewerPlayerId,
      usableGameActions: [{ actionId, subjectId: 'entity-1' }],
    },
  };
}

describe('autoPassUtils', () => {
  it('auto-passes cancel window when standard_pass_cancel_priority is the sole action', () => {
    const cmd = resolveAutoPassCommand({
      gameId,
      viewerPlayerId,
      isSpectator: false,
      viewer: makePlayer([
        { actionId: 'standard_pass_cancel_priority', subjectId: viewerPlayerId },
      ]),
      entitiesById: {},
      prompts: null,
    });
    expect(cmd).toEqual({
      type: 'CHOOSE_GAME_ACTION',
      gameId,
      playerId: viewerPlayerId,
      actionId: 'standard_pass_cancel_priority',
      subjectId: viewerPlayerId,
    });

    // Suppressed when another action (e.g. Sudden Reversal) is also possible
    const suppressed = resolveAutoPassCommand({
      gameId,
      viewerPlayerId,
      isSpectator: false,
      viewer: makePlayer([
        { actionId: 'standard_pass_cancel_priority', subjectId: viewerPlayerId },
        { actionId: '101896', subjectId: 'card-1', providerId: 'card-1' },
      ]),
      entitiesById: {},
      prompts: null,
    });
    expect(suppressed).toBeNull();
  });

  it('auto-passes action window only when pass is the sole legal option', () => {
    const cmd = resolveAutoPassCommand({
      gameId,
      viewerPlayerId,
      isSpectator: false,
      viewer: makePlayer(),
      entitiesById: {},
      prompts: {
        actionPrompt: {
          actionId: 'act-1',
          state: 'SELECT_BLOCKERS',
          canPassImpulse: true,
          canDeclineBlocks: false,
          canCeaseBlock: false,
          canDeclareBlocked: false,
          eligibleBlockerIds: [],
        },
      },
    });
    expect(cmd).toEqual({
      type: 'PASS_ACTION_IMPULSE',
      gameId,
      playerId: viewerPlayerId,
    });

    // Suppressed when eligible blockers or decline/declareBlocked exist
    expect(
      resolveAutoPassCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: {},
        prompts: {
          actionPrompt: {
            actionId: 'act-1',
            state: 'SELECT_BLOCKERS',
            canPassImpulse: true,
            canDeclineBlocks: true,
            canCeaseBlock: false,
            canDeclareBlocked: false,
            eligibleBlockerIds: ['vamp-1'],
          },
        },
      }),
    ).toBeNull();

    // Suppressed when a minion/hand card has a usable modifier/reaction
    expect(
      resolveAutoPassCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: makeEntityWithAction('100401'),
        prompts: {
          actionPrompt: {
            actionId: 'act-1',
            state: 'BLOCK_ATTEMPT',
            canPassImpulse: true,
            canDeclineBlocks: false,
            canCeaseBlock: false,
            canDeclareBlocked: false,
            eligibleBlockerIds: [],
          },
        },
      }),
    ).toBeNull();
  });

  it('auto-passes referendum window only when no votes, ballots, or Edge burn are available', () => {
    const cmd = resolveAutoPassCommand({
      gameId,
      viewerPlayerId,
      isSpectator: false,
      viewer: makePlayer(),
      entitiesById: {},
      prompts: {
        referendumPrompt: {
          referendumId: 'ref-1',
          state: 'POLLING',
          canPassImpulse: true,
          canBurnEdge: false,
          availablePlayerVotes: 0,
          availableMinionVotes: [],
          availableBallotMinionIds: [],
        },
      },
    });
    expect(cmd).toEqual({
      type: 'PASS_REFERENDUM_IMPULSE',
      gameId,
      playerId: viewerPlayerId,
    });

    expect(
      resolveAutoPassCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: {},
        prompts: {
          referendumPrompt: {
            referendumId: 'ref-1',
            state: 'POLLING',
            canPassImpulse: true,
            canBurnEdge: false,
            availablePlayerVotes: 0,
            availableMinionVotes: [{ minionId: 'vamp-1', availableVotes: 2 }],
            availableBallotMinionIds: [],
          },
        },
      }),
    ).toBeNull();
  });

  it('auto-passes combat window only when no maneuver, strike, prevention, or press options exist', () => {
    const cmd = resolveAutoPassCommand({
      gameId,
      viewerPlayerId,
      isSpectator: false,
      viewer: makePlayer(),
      entitiesById: {},
      prompts: {
        combatPrompt: {
          combatId: 'comb-1',
          step: 'BEFORE_RANGE',
          minionId: 'vamp-1',
          canPassImpulse: true,
          mandatoryManeuverRequired: false,
          mandatoryPressRequired: false,
          maneuverOptions: [],
          strikeOptions: [],
          preventionOptions: [],
          pressOptions: [],
        },
      },
    });
    expect(cmd).toEqual({
      type: 'PASS_COMBAT_IMPULSE',
      gameId,
      playerId: viewerPlayerId,
    });

    expect(
      resolveAutoPassCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: {},
        prompts: {
          combatPrompt: {
            combatId: 'comb-1',
            step: 'CHOOSE_STRIKES',
            minionId: 'vamp-1',
            canPassImpulse: false,
            mandatoryManeuverRequired: false,
            mandatoryPressRequired: false,
            maneuverOptions: [],
            strikeOptions: [
              { kind: 'HAND_STRIKE', firstStrike: false, allowedRanges: ['CLOSE'] },
            ],
            preventionOptions: [],
            pressOptions: [],
          },
        },
      }),
    ).toBeNull();
  });

  it('never auto-passes end_phase, argument prompts, or spectators', () => {
    expect(
      resolveAutoPassCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer([{ actionId: 'standard_end_phase', subjectId: viewerPlayerId }]),
        entitiesById: {},
        prompts: null,
      }),
    ).toBeNull();

    expect(
      resolveAutoPassCommand({
        gameId,
        viewerPlayerId,
        isSpectator: true,
        viewer: makePlayer([
          { actionId: 'standard_pass_cancel_priority', subjectId: viewerPlayerId },
        ]),
        entitiesById: {},
        prompts: null,
      }),
    ).toBeNull();

    expect(
      resolveAutoPassCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: {},
        prompts: {
          argumentPrompt: {
            gameActionId: 'ga-1',
            gameActionDefinitionId: '100845',
            actionName: 'Govern',
            argumentName: 'targetPlayer',
            remainingArgumentNames: [],
          },
          actionPrompt: {
            actionId: 'act-1',
            state: 'SELECT_BLOCKERS',
            canPassImpulse: true,
            canDeclineBlocks: false,
            canCeaseBlock: false,
            canDeclareBlocked: false,
            eligibleBlockerIds: [],
          },
        },
      }),
    ).toBeNull();
  });
});
