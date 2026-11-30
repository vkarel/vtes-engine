import { describe, expect, it } from 'vitest';

import {
  buildProvideArgumentCommand,
  canConfirmSingleEntityTarget,
  extractPromptCandidateIds,
  resolveEntityLabel,
  validateAllocationDraft,
} from './argumentPromptUtils';
import type { ClientArgumentPrompt } from '../types/protocol';

describe('argumentPromptUtils', () => {
  it('extracts candidate IDs for entity choice and allocation prompts and formats entity labels', () => {
    const p1 = '11111111-1111-1111-1111-111111111111';
    const m1 = '22222222-2222-2222-2222-222222222222';

    const entityPrompt: ClientArgumentPrompt = {
      gameActionId: 'ga-1',
      gameActionDefinitionId: '101055',
      actionName: 'Kindred Spirits',
      argumentName: 'targetPlayer',
      remainingArgumentNames: ['targetPlayer'],
      spec: {
        kind: 'ENTITY_CHOICE',
        entityTypes: ['PLAYER'],
        candidateIds: [p1],
        minSelections: 1,
        maxSelections: 1,
      },
    };
    expect([...extractPromptCandidateIds(entityPrompt)]).toEqual([p1]);

    const numberPrompt: ClientArgumentPrompt = {
      gameActionId: 'ga-2',
      gameActionDefinitionId: 'standard_influence_to',
      argumentName: 'amount',
      remainingArgumentNames: ['amount'],
      spec: {
        kind: 'NUMBER_RANGE',
        min: 1,
        max: 4,
        step: 1,
        unit: 'transfers',
      },
    };
    expect(extractPromptCandidateIds(numberPrompt).size).toBe(0);

    const label = resolveEntityLabel(
      m1,
      {
        [p1]: {
          id: p1,
          attributes: { playerName: 'Alice', pool: '26' },
          cryptCount: 8,
          libraryCount: 53,
          handCount: 7,
        },
      },
      {
        [m1]: {
          id: m1,
          type: 'MINION',
          region: 'TORPOR',
          controllerId: p1,
          cardId: '200016',
        },
      },
      {
        '200016': {
          id: '200016',
          name: 'Adrianne (G1)',
          url: 'https://static.krcg.org/card/adrianne.jpg',
          types: ['Vampire'],
        },
      },
    );
    expect(label).toBe('Adrianne (G1) [TORPOR] — Alice');
  });

  it('validates Kine Resources Contested allocation bounds and perTargetMax caps', () => {
    const p1 = '11111111-1111-1111-1111-111111111111';
    const p2 = '22222222-2222-2222-2222-222222222222';
    const spec = {
      kind: 'ALLOCATION' as const,
      targetEntityTypes: ['PLAYER' as const],
      candidateIds: [p1, p2],
      minTotal: 4,
      maxTotal: 4,
      minTargets: 2,
      minPerTarget: 1,
      maxPerTarget: 3,
      perTargetMax: { [p2]: 2 },
      unit: 'pool',
    };

    expect(validateAllocationDraft(spec, { [p1]: 4 }).valid).toBe(false);
    expect(validateAllocationDraft(spec, { [p1]: 1, [p2]: 3 }).valid).toBe(false);

    const valid = validateAllocationDraft(spec, { [p1]: 2, [p2]: 2 });
    expect(valid.valid).toBe(true);
    expect(valid.total).toBe(4);
    expect(valid.targetCount).toBe(2);

    const cmd = buildProvideArgumentCommand(
      'game-1',
      p1,
      {
        gameActionId: 'ga-krc',
        gameActionDefinitionId: 'card:101056:referendum:terms',
        argumentName: 'allocations',
        remainingArgumentNames: ['allocations'],
        spec,
      },
      { kind: 'ALLOCATION', allocations: { [p1]: 2, [p2]: 2 } },
    );
    expect(cmd.type).toBe('PROVIDE_GAME_ACTION_ARGUMENT');
    expect(cmd.value).toBe(`${p1}=2,${p2}=2`);
    expect(cmd.argumentValue?.kind).toBe('ALLOCATION');
  });

  it('builds typed commands for number range, entity choice, and clan option prompts', () => {
    const numCmd = buildProvideArgumentCommand(
      'game-1',
      'p-1',
      {
        gameActionId: 'ga-1',
        gameActionDefinitionId: 'standard_influence_to',
        argumentName: 'amount',
        remainingArgumentNames: ['amount'],
      },
      { kind: 'NUMBER', value: 3 },
    );
    expect(numCmd.value).toBe('3');
    expect(numCmd.argumentValue).toEqual({ kind: 'NUMBER', value: 3 });

    const clanCmd = buildProvideArgumentCommand(
      'game-1',
      'p-1',
      {
        gameActionId: 'ga-2',
        gameActionDefinitionId: 'choose_clan',
        argumentName: 'clan',
        remainingArgumentNames: ['clan'],
      },
      { kind: 'OPTIONS', values: ['TOREADOR'] },
    );
    expect(clanCmd.value).toBe('TOREADOR');
    expect(clanCmd.argumentValue).toEqual({ kind: 'OPTIONS', values: ['TOREADOR'] });
  });

  it('checks whether a single-select entity choice prompt can confirm a target', () => {
    const m1 = '22222222-2222-2222-2222-222222222222';
    const m2 = '33333333-3333-3333-3333-333333333333';

    const singlePrompt: ClientArgumentPrompt = {
      gameActionId: 'ga-1',
      gameActionDefinitionId: '101055',
      actionName: 'Bleed',
      argumentName: 'target',
      remainingArgumentNames: ['target'],
      spec: {
        kind: 'ENTITY_CHOICE',
        entityTypes: ['MINION'],
        candidateIds: [m1],
        minSelections: 1,
        maxSelections: 1,
      },
    };
    expect(canConfirmSingleEntityTarget(singlePrompt, m1)).toBe(true);
    expect(canConfirmSingleEntityTarget(singlePrompt, m2)).toBe(false);

    const multiPrompt: ClientArgumentPrompt = {
      ...singlePrompt,
      spec: {
        kind: 'ENTITY_CHOICE',
        entityTypes: ['MINION'],
        candidateIds: [m1, m2],
        minSelections: 1,
        maxSelections: 2,
      },
    };
    expect(canConfirmSingleEntityTarget(multiPrompt, m1)).toBe(false);

    const allocPrompt: ClientArgumentPrompt = {
      ...singlePrompt,
      spec: {
        kind: 'ALLOCATION',
        targetEntityTypes: ['PLAYER'],
        candidateIds: [m1],
        minTotal: 1,
        maxTotal: 1,
        minTargets: 1,
        minPerTarget: 1,
        maxPerTarget: 1,
      },
    };
    expect(canConfirmSingleEntityTarget(allocPrompt, m1)).toBe(false);

    const numberPrompt: ClientArgumentPrompt = {
      ...singlePrompt,
      spec: {
        kind: 'NUMBER_RANGE',
        min: 1,
        max: 3,
        step: 1,
      },
    };
    expect(canConfirmSingleEntityTarget(numberPrompt, m1)).toBe(false);
    expect(canConfirmSingleEntityTarget(null, m1)).toBe(false);
    expect(canConfirmSingleEntityTarget(undefined, m1)).toBe(false);
  });
});
