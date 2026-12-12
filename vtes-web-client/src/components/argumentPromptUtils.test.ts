import { describe, expect, it } from 'vitest';

import {
  buildProvideArgumentCommand,
  canConfirmSingleEntityTarget,
  canTargetEntityFromPrompt,
  computeNumberRangeSplit,
  computePromptKey,
  extractChosenGameActionTargetIds,
  extractPromptCandidateIds,
  resolveEntityLabel,
  togglePromptTargetSelection,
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

    // Table targeting menu supports single-select, optional single-select, and multi-select prompts
    expect(canTargetEntityFromPrompt(singlePrompt, m1)).toBe(true);
    expect(canTargetEntityFromPrompt(multiPrompt, m1)).toBe(true);
    expect(canTargetEntityFromPrompt(multiPrompt, m2)).toBe(true);
    expect(canTargetEntityFromPrompt(allocPrompt, m1)).toBe(false);
    expect(canTargetEntityFromPrompt(numberPrompt, m1)).toBe(false);
    expect(canTargetEntityFromPrompt(null, m1)).toBe(false);

    // Multi-target selection toggling enforces maxSelections and preserves order
    expect(togglePromptTargetSelection([], m1, 2)).toEqual([m1]);
    expect(togglePromptTargetSelection([m1], m2, 2)).toEqual([m1, m2]);
    expect(togglePromptTargetSelection([m1, m2], 'other', 2)).toEqual([m1, m2]);
    expect(togglePromptTargetSelection([m1, m2], m1, 2)).toEqual([m2]);

    // Prompt key & already-committed target extraction from sequential GameAction arguments
    expect(computePromptKey(multiPrompt)).toBe('ga-1:target');
    expect(computePromptKey(null)).toBeNull();

    const extracted = extractChosenGameActionTargetIds(
      {
        id: 'ga-1',
        gameActionId: '100058:lock_vampires',
        actionType: 'USE',
        state: 'GATHERING_ARGUMENTS',
        controllerId: 'p1',
        arguments: {
          targetMinion: `${m1},${m2}`,
          amount: '2',
        },
      },
      {
        [m1]: { id: m1, type: 'MINION', region: 'READY', controllerId: 'p2', cardId: '200016' },
        [m2]: { id: m2, type: 'MINION', region: 'READY', controllerId: 'p2', cardId: '200017' },
      },
      {},
    );
    expect(extracted).toEqual([m1, m2]);
  });

  it('computes pool-to-cards split counts for split-slider NumberRangeSpec prompts', () => {
    expect(
      computeNumberRangeSplit({ kind: 'NUMBER_RANGE', min: 0, max: 3, step: 1, unit: 'blood' }, 2),
    ).toBeNull();

    const fullSpec = {
      kind: 'NUMBER_RANGE' as const,
      min: 0,
      max: 3,
      step: 1,
      splitTotal: 3,
      leftLabel: 'pool',
      rightLabel: 'cards',
    };
    expect(computeNumberRangeSplit(fullSpec, 0)).toEqual({
      total: 3,
      value: 0,
      leftCount: 3,
      rightCount: 0,
      leftLabel: 'pool',
      rightLabel: 'cards',
      capped: false,
    });
    expect(computeNumberRangeSplit(fullSpec, 2)).toEqual({
      total: 3,
      value: 2,
      leftCount: 1,
      rightCount: 2,
      leftLabel: 'pool',
      rightLabel: 'cards',
      capped: false,
    });
    expect(computeNumberRangeSplit(fullSpec, 3)).toEqual({
      total: 3,
      value: 3,
      leftCount: 0,
      rightCount: 3,
      leftLabel: 'pool',
      rightLabel: 'cards',
      capped: false,
    });

    // When available cards < counters on card, right side is capped while left absorbs remainder
    const cappedSpec = {
      kind: 'NUMBER_RANGE' as const,
      min: 0,
      max: 1,
      step: 1,
      splitTotal: 3,
      leftLabel: 'pool',
      rightLabel: 'cards',
    };
    expect(computeNumberRangeSplit(cappedSpec, 3)).toEqual({
      total: 3,
      value: 1,
      leftCount: 2,
      rightCount: 1,
      leftLabel: 'pool',
      rightLabel: 'cards',
      capped: true,
    });
  });
});
