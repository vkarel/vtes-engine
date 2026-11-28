import { describe, expect, it } from 'vitest';

import type { ClientEntity, ClientPlayer } from '../types/protocol';
import {
  computeCardRowPositions,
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

  it('groups READY/TORPOR/IN_PLAY/CONTESTED/INCAPACITATED, UNCONTROLLED, ASH_HEAP, AS_IS_PLAYED, and viewer HAND', () => {
    const players: Record<string, ClientPlayer> = {
      p1: { id: 'p1', attributes: { name: 'Alice' }, cryptCount: 10, libraryCount: 55, handCount: 7 },
      p2: {
        id: 'p2',
        attributes: { playerName: 'Bob' },
        cryptCount: 11,
        libraryCount: 59,
        handCount: 7,
      },
      p3: { id: 'p3-uuid-fallback', attributes: {}, cryptCount: 12, libraryCount: 60, handCount: 7 },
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
      perm1: {
        id: 'perm1',
        type: 'CARD',
        region: 'IN_PLAY',
        controllerId: 'p1',
        cardId: '100001',
        attributes: { index: '1' },
      },
      contested1: {
        id: 'contested1',
        type: 'MINION',
        region: 'CONTESTED',
        controllerId: 'p1',
        cardId: '200016',
        attributes: { index: '2' },
      },
      torpor1: {
        id: 'torpor1',
        type: 'MINION',
        region: 'TORPOR',
        controllerId: 'p2',
        cardId: '201529',
        attributes: { index: '0' },
      },
      incap1: {
        id: 'incap1',
        type: 'MINION',
        region: 'INCAPACITATED',
        controllerId: 'p2',
        cardId: '200022',
        attributes: { index: '1' },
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
      played1: {
        id: 'played1',
        type: 'CARD',
        region: 'AS_IS_PLAYED',
        controllerId: 'p1',
        cardId: '100845',
      },
    };

    expect(readPlayerName(players.p1)).toBe('Alice');
    expect(readPlayerName(players.p2)).toBe('Bob');
    expect(readPlayerName(players['p3'])).toBe('p3-uuid-');

    const projection = groupTableByPlayer(['p1', 'p2'], players, entities, 'p1');
    expect(projection.viewerHand.map((e) => e.id)).toEqual(['hand1']);
    expect(projection.asIsPlayed.map((e) => e.id)).toEqual(['played1']);
    expect(projection.seats[0].inPlay.map((e) => e.id)).toEqual([
      'minion1',
      'perm1',
      'contested1',
    ]);
    expect(projection.seats[0].uncontrolled.map((e) => e.id)).toEqual(['uncontrolled1']);
    expect(projection.seats[0].ashHeap).toEqual([]);
    expect(projection.seats[0].ashHeapCount).toBe(0);
    expect(projection.seats[1].inPlay.map((e) => e.id)).toEqual(['torpor1', 'incap1']);
    expect(projection.seats[1].ashHeap.map((e) => e.id)).toEqual(['ash1']);
    expect(projection.seats[1].ashHeapCount).toBe(1);
  });

  it('computes full spacing when cards fit and compresses overlaps when row width is cramped', () => {
    expect(computeCardRowPositions(0, 92, 10, 500)).toEqual([]);
    expect(computeCardRowPositions(1, 92, 10, 500)).toEqual([0]);
    expect(computeCardRowPositions(3, 92, 10, 400)).toEqual([0, 102, 204]);

    const cramped = computeCardRowPositions(6, 92, 10, 342);
    expect(cramped).toHaveLength(6);
    expect(cramped[0]).toBe(0);
    // (342 - 92) / 5 = 50px step, final right edge = 250 + 92 = 342
    expect(cramped).toEqual([0, 50, 100, 150, 200, 250]);
    expect(cramped[cramped.length - 1] + 92).toBeLessThanOrEqual(342);
  });
});
