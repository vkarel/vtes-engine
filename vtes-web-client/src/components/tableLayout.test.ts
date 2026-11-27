import { describe, expect, it } from 'vitest';

import type { ClientEntity, ClientPlayer } from '../types/protocol';
import {
  groupTableByPlayer,
  isEntityLocked,
  readEntityAttr,
  readPlayerName,
} from './tableLayout';

describe('tableLayout projection helpers', () => {
  it('reads evaluated attributes over plain attributes and detects locked state', () => {
    const entity: ClientEntity = {
      id: 'e1',
      type: 'MINION',
      region: 'READY',
      controllerId: 'p1',
      cardId: '201557',
      attributes: { blood: '2', locked: 'false' },
      evaluatedAttributes: {
        blood: { value: '4', explanations: ['+2 bleed'] },
        locked: { value: 'true' },
      },
    };

    expect(readEntityAttr(entity, 'blood')).toBe('4');
    expect(isEntityLocked(entity)).toBe(true);
    expect(readEntityAttr(entity, 'missing')).toBeNull();
  });

  it('groups READY/TORPOR, UNCONTROLLED, ASH_HEAP counts, and viewer HAND', () => {
    const players: Record<string, ClientPlayer> = {
      p1: { id: 'p1', attributes: { playerName: 'Alice' }, cryptCount: 10, libraryCount: 55, handCount: 7 },
      p2: { id: 'p2', attributes: {}, cryptCount: 11, libraryCount: 59, handCount: 7 },
    };

    const entities: Record<string, ClientEntity> = {
      hand1: {
        id: 'hand1',
        type: 'CARD',
        region: 'HAND',
        controllerId: 'p1',
        cardId: '100845',
        attributes: { index: '1' },
      },
      minion1: {
        id: 'minion1',
        type: 'MINION',
        region: 'READY',
        controllerId: 'p1',
        cardId: '201557',
        attributes: { index: '0' },
      },
      torpor1: {
        id: 'torpor1',
        type: 'MINION',
        region: 'TORPOR',
        controllerId: 'p2',
        cardId: '201529',
        attributes: { index: '0' },
      },
      uncontrolled1: {
        id: 'uncontrolled1',
        type: 'MINION',
        region: 'UNCONTROLLED',
        controllerId: 'p1',
        cardId: null,
        attributes: { index: '0' },
      },
      ash1: {
        id: 'ash1',
        type: 'CARD',
        region: 'ASH_HEAP',
        controllerId: 'p2',
        cardId: '100845',
      },
    };

    expect(readPlayerName(players.p1)).toBe('Alice');
    expect(readPlayerName(players.p2)).toBe('p2');

    const projection = groupTableByPlayer(['p1', 'p2'], players, entities, 'p1');
    expect(projection.viewerHand.map((e) => e.id)).toEqual(['hand1']);
    expect(projection.seats[0].inPlay.map((e) => e.id)).toEqual(['minion1']);
    expect(projection.seats[0].uncontrolled.map((e) => e.id)).toEqual(['uncontrolled1']);
    expect(projection.seats[0].ashHeapCount).toBe(0);
    expect(projection.seats[1].inPlay.map((e) => e.id)).toEqual(['torpor1']);
    expect(projection.seats[1].ashHeapCount).toBe(1);
  });
});
