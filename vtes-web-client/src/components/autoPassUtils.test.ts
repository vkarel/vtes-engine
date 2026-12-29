import { describe, expect, it } from 'vitest';

import type { ClientCombat, ClientEntity, ClientPlayer } from '../types/protocol';
import { resolveAutoPassCommand, resolveCommittedCombatCommand } from './autoPassUtils';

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
            availableMinionVotes: [{ sourceId: 'vamp-1', availableVotes: 2 }],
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

describe('resolveCommittedCombatCommand', () => {
  const baseCombat: ClientCombat = {
    id: 'comb-1',
    actingMinionId: 'vamp-1',
    defendingMinionId: 'vamp-2',
    actingPlayerId: viewerPlayerId,
    defendingPlayerId: 'player-2',
    round: 1,
    step: 'CHOOSE_STRIKES',
    range: 'LONG',
    strikePass: 0,
    consecutivePasses: 0,
    pressContinues: false,
    combatEndedByStrike: false,
    continueActionAfterCombat: false,
    actingStrength: 3,
    defendingStrength: 1,
    actingAdditionalStrikes: 0,
    defendingAdditionalStrikes: 0,
    actingDodged: false,
    defendingDodged: false,
  };

  it('auto-declares a committed weapon strike (.44 Magnum) when no playable cards exist, but prompts if Target Vitals is usable', () => {
    const prompt = {
      combatPrompt: {
        combatId: 'comb-1',
        step: 'CHOOSE_STRIKES',
        minionId: 'vamp-1',
        canPassImpulse: false,
        mandatoryManeuverRequired: false,
        mandatoryPressRequired: false,
        maneuverOptions: [],
        strikeOptions: [
          {
            kind: 'WEAPON_STRIKE',
            weaponCardId: 'magnum-1',
            strikeDefinitionId: '100001:strike',
            firstStrike: false,
            allowedRanges: ['CLOSE', 'LONG'],
          },
        ],
        preventionOptions: [],
        pressOptions: [],
        strikeCommitted: true,
      },
    };

    expect(
      resolveCommittedCombatCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: {},
        combat: baseCombat,
        prompts: prompt,
      }),
    ).toEqual({
      type: 'CHOOSE_STRIKE',
      gameId,
      playerId: viewerPlayerId,
      kind: 'WEAPON_STRIKE',
      weaponCardId: 'magnum-1',
      strikeDefinitionId: '100001:strike',
      firstStrike: false,
    });

    // If a CHOOSE_STRIKES modifier like Target Vitals is playable, do NOT auto-submit
    expect(
      resolveCommittedCombatCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: makeEntityWithAction('101942'),
        combat: baseCombat,
        prompts: prompt,
      }),
    ).toBeNull();
  });

  it('auto-passes GAIN_ADDITIONAL_STRIKE when additional strike is already gained and auto-declares Meia Lua fixed hand strike', () => {
    expect(
      resolveCommittedCombatCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: {},
        combat: {
          ...baseCombat,
          step: 'GAIN_ADDITIONAL_STRIKE',
          actingAdditionalStrikes: 1,
        },
        prompts: {
          combatPrompt: {
            combatId: 'comb-1',
            step: 'GAIN_ADDITIONAL_STRIKE',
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
      }),
    ).toEqual({
      type: 'PASS_COMBAT_IMPULSE',
      gameId,
      playerId: viewerPlayerId,
    });

    // When additional strikes are 0, GAIN_ADDITIONAL_STRIKE still prompts normally
    expect(
      resolveCommittedCombatCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: {},
        combat: {
          ...baseCombat,
          step: 'GAIN_ADDITIONAL_STRIKE',
          actingAdditionalStrikes: 0,
        },
        prompts: {
          combatPrompt: {
            combatId: 'comb-1',
            step: 'GAIN_ADDITIONAL_STRIKE',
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
      }),
    ).toBeNull();

    // Meia Lua committed additional hand strike (damage 5) auto-submits when no modifiers exist
    expect(
      resolveCommittedCombatCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: {},
        combat: {
          ...baseCombat,
          range: 'CLOSE',
          strikePass: 1,
        },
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
              { kind: 'HAND_STRIKE', firstStrike: false, allowedRanges: ['CLOSE'], damage: 5 },
            ],
            preventionOptions: [],
            pressOptions: [],
            strikeCommitted: true,
          },
        },
      }),
    ).toEqual({
      type: 'CHOOSE_STRIKE',
      gameId,
      playerId: viewerPlayerId,
      kind: 'HAND_STRIKE',
      firstStrike: false,
    });
  });

  it('does not auto-submit a normal uncommitted hand strike', () => {
    expect(
      resolveCommittedCombatCommand({
        gameId,
        viewerPlayerId,
        isSpectator: false,
        viewer: makePlayer(),
        entitiesById: {},
        combat: { ...baseCombat, range: 'CLOSE' },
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
              { kind: 'HAND_STRIKE', firstStrike: false, allowedRanges: ['CLOSE'], damage: 3 },
            ],
            preventionOptions: [],
            pressOptions: [],
            strikeCommitted: false,
          },
        },
      }),
    ).toBeNull();
  });
});
