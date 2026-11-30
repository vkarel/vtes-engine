import { describe, expect, it } from 'vitest';

import type { ClientEntity, ClientPlayer, KrcgCard } from '../types/protocol';
import {
  computeActionableHighlights,
  findPairedActions,
  formatPairedActionOptionLabel,
} from './cardInteractionUtils';

const GOVERN_CARD: KrcgCard = {
  id: '100845',
  name: 'Govern the Unaligned',
  types: ['Action'],
  disciplines: ['dom'],
  url: 'https://static.krcg.org/card/governtheunaligned.jpg',
};

const HEART_OF_CITY_CARD: KrcgCard = {
  id: '100904',
  name: 'Heart of the City',
  types: ['Action'],
  disciplines: ['pre'],
  url: 'https://static.krcg.org/card/heartofthecity.jpg',
};

describe('cardInteractionUtils', () => {
  const entitiesById: Record<string, ClientEntity> = {
    vamp1: {
      id: 'vamp1',
      type: 'CARD',
      cardId: '200040',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [
        { actionId: 'standard_bleed', subjectId: 'vamp1', providerId: null },
        { actionId: '100845', subjectId: 'vamp1', providerId: 'handGovern' },
        { actionId: '100845_2', subjectId: 'vamp1', providerId: 'handGovern' },
      ],
    },
    vamp2: {
      id: 'vamp2',
      type: 'CARD',
      cardId: '200330',
      region: 'READY',
      controllerId: 'p1',
      usableGameActions: [
        { actionId: '100904', subjectId: 'vamp2', providerId: 'handHotc' },
      ],
    },
    vampIdle: {
      id: 'vampIdle',
      type: 'CARD',
      cardId: '200016',
      region: 'TORPOR',
      controllerId: 'p1',
      usableGameActions: [],
    },
    handGovern: {
      id: 'handGovern',
      type: 'CARD',
      cardId: '100845',
      region: 'HAND',
      controllerId: 'p1',
    },
    handHotc: {
      id: 'handHotc',
      type: 'CARD',
      cardId: '100904',
      region: 'HAND',
      controllerId: 'p1',
    },
    handMaster: {
      id: 'handMaster',
      type: 'CARD',
      cardId: '100104',
      region: 'HAND',
      controllerId: 'p1',
    },
    handUnusable: {
      id: 'handUnusable',
      type: 'CARD',
      cardId: '100999',
      region: 'HAND',
      controllerId: 'p1',
    },
  };

  const viewer: ClientPlayer = {
    id: 'p1',
    attributes: { name: 'Alice' },
    cryptCount: 8,
    libraryCount: 40,
    handCount: 4,
    possibleGameActions: [
      { actionId: '100104', subjectId: 'handMaster', providerId: 'handMaster' },
      { actionId: 'standard_end_phase', subjectId: 'p1', providerId: null },
    ],
  };

  it('highlights all actionable entities and hand/provider cards when nothing is selected', () => {
    const result = computeActionableHighlights(null, entitiesById, viewer);
    expect(Array.from(result.actionableIds).sort()).toEqual([
      'handGovern',
      'handHotc',
      'handMaster',
      'vamp1',
      'vamp2',
    ]);
    expect(result.pairedIds.size).toBe(0);
  });

  it('highlights only minions that can use the selected hand card', () => {
    const governResult = computeActionableHighlights('handGovern', entitiesById, viewer);
    expect(Array.from(governResult.pairedIds)).toEqual(['vamp1']);
    expect(governResult.actionableIds.size).toBe(0);

    const hotcResult = computeActionableHighlights('handHotc', entitiesById, viewer);
    expect(Array.from(hotcResult.pairedIds)).toEqual(['vamp2']);
  });

  it('highlights only hand/provider cards usable by the selected minion', () => {
    const vamp1Result = computeActionableHighlights('vamp1', entitiesById, viewer);
    expect(Array.from(vamp1Result.pairedIds)).toEqual(['handGovern']);

    const vamp2Result = computeActionableHighlights('vamp2', entitiesById, viewer);
    expect(Array.from(vamp2Result.pairedIds)).toEqual(['handHotc']);
  });

  it('finds paired actions in both directions (hand -> minion and minion -> hand)', () => {
    expect(findPairedActions(entitiesById.handGovern, entitiesById.vamp1)).toEqual([
      { actionId: '100845', subjectId: 'vamp1', providerId: 'handGovern' },
      { actionId: '100845_2', subjectId: 'vamp1', providerId: 'handGovern' },
    ]);
    expect(findPairedActions(entitiesById.vamp1, entitiesById.handGovern)).toEqual([
      { actionId: '100845', subjectId: 'vamp1', providerId: 'handGovern' },
      { actionId: '100845_2', subjectId: 'vamp1', providerId: 'handGovern' },
    ]);
    expect(findPairedActions(entitiesById.handHotc, entitiesById.vamp2)).toEqual([
      { actionId: '100904', subjectId: 'vamp2', providerId: 'handHotc' },
    ]);
    expect(findPairedActions(entitiesById.handGovern, entitiesById.vamp2)).toEqual([]);
  });

  it('formats inferior/superior and colon-suffixed menu labels cleanly', () => {
    const twoChoices = [
      { actionId: '100845', subjectId: 'vamp1', providerId: 'handGovern' },
      { actionId: '100845_2', subjectId: 'vamp1', providerId: 'handGovern' },
    ];
    expect(formatPairedActionOptionLabel(twoChoices[0], 0, twoChoices, GOVERN_CARD)).toBe(
      'Inferior [dom]',
    );
    expect(formatPairedActionOptionLabel(twoChoices[1], 1, twoChoices, GOVERN_CARD)).toBe(
      'Superior [DOM]',
    );

    const specialChoice = [{ actionId: '101030:add_blood', subjectId: 'p1', providerId: 'x' }];
    expect(
      formatPairedActionOptionLabel(specialChoice[0], 0, specialChoice, HEART_OF_CITY_CARD),
    ).toBe('add_blood');
  });
});
