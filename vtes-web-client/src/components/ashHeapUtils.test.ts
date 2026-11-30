import { describe, expect, it } from 'vitest';

import type { ClientEntity, KrcgCard } from '../types/protocol';
import { condenseAshHeapCards, getTopAshHeapCard } from './ashHeapUtils';

function makeAshEntity(id: string, cardId: string | null, index: string): ClientEntity {
  return {
    id,
    type: 'CARD',
    cardId,
    region: 'ASH_HEAP',
    controllerId: 'p1',
    attributes: { index },
  };
}

const CARDS_BY_ID: Record<string, KrcgCard> = {
  '100845': {
    id: '100845',
    name: 'Govern the Unaligned',
    types: ['Action'],
    url: 'https://static.krcg.org/card/governtheunaligned.jpg',
  },
  '100104': {
    id: '100104',
    name: 'Ascendance',
    types: ['Master'],
    url: 'https://static.krcg.org/card/ascendance.jpg',
  },
};

describe('ashHeapUtils', () => {
  it('returns null for empty ash heap and last card for non-empty ash heap', () => {
    expect(getTopAshHeapCard([])).toBeNull();

    const first = makeAshEntity('e1', '100845', '0');
    const second = makeAshEntity('e2', '100104', '1');
    expect(getTopAshHeapCard([first])).toBe(first);
    expect(getTopAshHeapCard([first, second])).toBe(second);
  });

  it('condenses duplicate cards into single entries ordered by most recent placement', () => {
    expect(condenseAshHeapCards([], CARDS_BY_ID)).toEqual([]);

    const e1 = makeAshEntity('e1', '100845', '0');
    const e2 = makeAshEntity('e2', '100104', '1');
    const e3 = makeAshEntity('e3', '100845', '2');
    const e4 = makeAshEntity('e4', '999999', '3');

    const condensed = condenseAshHeapCards([e1, e2, e3, e4], CARDS_BY_ID);

    expect(condensed).toEqual([
      {
        key: '999999',
        cardId: '999999',
        name: '999999',
        imageUrl: null,
        count: 1,
        entityIds: ['e4'],
        latestEntityId: 'e4',
      },
      {
        key: '100845',
        cardId: '100845',
        name: 'Govern the Unaligned',
        imageUrl: 'https://static.krcg.org/card/governtheunaligned.jpg',
        count: 2,
        entityIds: ['e3', 'e1'],
        latestEntityId: 'e3',
      },
      {
        key: '100104',
        cardId: '100104',
        name: 'Ascendance',
        imageUrl: 'https://static.krcg.org/card/ascendance.jpg',
        count: 1,
        entityIds: ['e2'],
        latestEntityId: 'e2',
      },
    ]);
  });
});
