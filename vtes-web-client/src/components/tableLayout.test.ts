import { describe, expect, it } from 'vitest';

import i18n from '../i18n';
import type { ClientEntity, ClientPlayer } from '../types/protocol';
import {
  buildPlayerHeadlineParts,
  buildPlayerHeadlineSegments,
  computeCardRowPositions,
  computeSplitRowPositions,
  groupTableByPlayer,
  isEntityLocked,
  readEntityAttr,
  readPlayerName,
} from './tableLayout';

function makeCirclePlayers(
  names: string[],
  oustedIndices: number[] = [],
): { order: string[]; players: Record<string, ClientPlayer> } {
  const order = names.map((_, idx) => `p${idx + 1}`);
  const oustedSet = new Set(oustedIndices);
  const activeIndices = names.map((_, idx) => idx).filter((idx) => !oustedSet.has(idx));
  const players: Record<string, ClientPlayer> = {};

  names.forEach((name, idx) => {
    const id = order[idx];
    const activePos = activeIndices.indexOf(idx);
    const preyId =
      activePos >= 0 ? order[activeIndices[(activePos + 1) % activeIndices.length]] : undefined;
    const predatorId =
      activePos >= 0
        ? order[activeIndices[(activePos - 1 + activeIndices.length) % activeIndices.length]]
        : undefined;
    players[id] = {
      id,
      attributes: {
        name,
        pool: '30',
        ousted: oustedSet.has(idx) ? 'true' : 'false',
        ...(preyId ? { prey: preyId } : {}),
        ...(predatorId ? { predator: predatorId } : {}),
      },
      cryptCount: 12,
      libraryCount: 60,
      handCount: 7,
    };
  });

  return { order, players };
}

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

  it('separates locations, ready minions, torpor/incapacitated, uncontrolled, and attachments', () => {
    const players: Record<string, ClientPlayer> = {
      p1: {
        id: 'p1',
        attributes: { name: 'Alice', prey: 'p2', predator: 'p2' },
        cryptCount: 10,
        libraryCount: 55,
        handCount: 7,
      },
      p2: {
        id: 'p2',
        attributes: { playerName: 'Bob', prey: 'p1', predator: 'p1' },
        cryptCount: 11,
        libraryCount: 59,
        handCount: 7,
      },
      'p3-uuid-fallback': {
        id: 'p3-uuid-fallback',
        attributes: {},
        cryptCount: 12,
        libraryCount: 60,
        handCount: 7,
      },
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
      equip1: {
        id: 'equip1',
        type: 'CARD',
        region: 'IN_PLAY',
        controllerId: 'p1',
        cardId: '100001',
        attributes: { index: '0', attachedTo: 'minion1' },
      },
      location1: {
        id: 'location1',
        type: 'CARD',
        region: 'IN_PLAY',
        controllerId: 'p1',
        cardId: '100956',
        attributes: { index: '1' },
      },
      contestedMinion: {
        id: 'contestedMinion',
        type: 'MINION',
        region: 'CONTESTED',
        controllerId: 'p1',
        cardId: '200016',
        attributes: { index: '2' },
      },
      contestedLocation: {
        id: 'contestedLocation',
        type: 'CARD',
        region: 'CONTESTED',
        controllerId: 'p1',
        cardId: '100147',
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
      crossAttachOnTorpor: {
        id: 'crossAttachOnTorpor',
        type: 'CARD',
        region: 'IN_PLAY',
        controllerId: 'p1',
        cardId: '100707',
        attributes: { index: '0', attachedTo: 'torpor1' },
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
      attachedOnUnctrl: {
        id: 'attachedOnUnctrl',
        type: 'CARD',
        region: 'UNCONTROLLED',
        controllerId: 'p2',
        cardId: '101073',
        attributes: { attachedTo: 'uncontrolled1', index: '0' },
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
    expect(readPlayerName(players['p3-uuid-fallback'])).toBe('p3-uuid-');

    const projection = groupTableByPlayer(['p1', 'p2'], players, entities, 'p1');
    expect(projection.viewerHand.map((e) => e.id)).toEqual(['hand1']);
    expect(projection.asIsPlayed.map((e) => e.id)).toEqual(['played1']);

    const aliceSeat = projection.seats[0];
    expect(aliceSeat.locations.map((e) => e.id)).toEqual(['location1', 'contestedLocation']);
    expect(aliceSeat.readyMinions.map((e) => e.id)).toEqual(['minion1', 'contestedMinion']);
    expect(aliceSeat.torporMinions).toEqual([]);
    expect(aliceSeat.uncontrolled.map((e) => e.id)).toEqual(['uncontrolled1']);
    expect(aliceSeat.attachmentsByHostId.minion1.map((e) => e.id)).toEqual(['equip1']);
    expect(aliceSeat.attachmentsByHostId.uncontrolled1.map((e) => e.id)).toEqual([
      'attachedOnUnctrl',
    ]);

    const bobSeat = projection.seats[1];
    expect(bobSeat.locations).toEqual([]);
    expect(bobSeat.readyMinions).toEqual([]);
    expect(bobSeat.torporMinions.map((e) => e.id)).toEqual(['torpor1', 'incap1']);
    expect(bobSeat.attachmentsByHostId.torpor1.map((e) => e.id)).toEqual(['crossAttachOnTorpor']);
    expect(bobSeat.ashHeap.map((e) => e.id)).toEqual(['ash1']);
    expect(bobSeat.ashHeapCount).toBe(1);
  });

  it('arranges 5-player table into Grand Prey | Grand Predator, Prey | Predator, and Mine rows', () => {
    const { order, players } = makeCirclePlayers(['Alice', 'Bob', 'Charlie', 'Dave', 'Eve']);
    // Viewer = Charlie (p3): prey=Dave(p4), grandPrey=Eve(p5), grandPred=Alice(p1), pred=Bob(p2)
    const projection = groupTableByPlayer(order, players, {}, 'p3');

    expect(projection.seatRows.ousted).toEqual([]);
    expect(projection.seatRows.topRow.map((s) => [s.player.id, s.role])).toEqual([
      ['p5', 'GRAND_PREY'],
      ['p1', 'GRAND_PREDATOR'],
    ]);
    expect(projection.seatRows.middleRow.map((s) => [s.player.id, s.role])).toEqual([
      ['p4', 'PREY'],
      ['p2', 'PREDATOR'],
    ]);
    expect(projection.seatRows.mine?.player.id).toBe('p3');
    expect(projection.seatRows.mine?.role).toBe('MINE');
  });

  it('arranges 4p, 3p, 2p, ousted re-seating, and spectator tables cleanly', () => {
    // 4 players: top = cross-table, middle = prey | predator
    const four = makeCirclePlayers(['Alice', 'Bob', 'Charlie', 'Dave']);
    const p4 = groupTableByPlayer(four.order, four.players, {}, 'p1');
    expect(p4.seatRows.topRow.map((s) => [s.player.id, s.role])).toEqual([['p3', 'CROSS_TABLE']]);
    expect(p4.seatRows.middleRow.map((s) => [s.player.id, s.role])).toEqual([
      ['p2', 'PREY'],
      ['p4', 'PREDATOR'],
    ]);
    expect(p4.seatRows.mine?.player.id).toBe('p1');

    // 5 players with Bob (p2) ousted -> 4 active players re-seated around p1
    const fiveWithOust = makeCirclePlayers(['Alice', 'Bob', 'Charlie', 'Dave', 'Eve'], [1]);
    const pOusted = groupTableByPlayer(fiveWithOust.order, fiveWithOust.players, {}, 'p1');
    expect(pOusted.seatRows.ousted.map((s) => [s.player.id, s.role])).toEqual([['p2', 'OUSTED']]);
    expect(pOusted.seatRows.topRow.map((s) => [s.player.id, s.role])).toEqual([['p4', 'CROSS_TABLE']]);
    expect(pOusted.seatRows.middleRow.map((s) => [s.player.id, s.role])).toEqual([
      ['p3', 'PREY'],
      ['p5', 'PREDATOR'],
    ]);

    // 3 players & spectator mode (null viewer anchors to first active player with SPECTATED role)
    const three = makeCirclePlayers(['Alice', 'Bob', 'Charlie']);
    const pSpec = groupTableByPlayer(three.order, three.players, {}, null);
    expect(pSpec.seatRows.topRow).toEqual([]);
    expect(pSpec.seatRows.middleRow.map((s) => [s.player.id, s.role])).toEqual([
      ['p2', 'PREY'],
      ['p3', 'PREDATOR'],
    ]);
    expect(pSpec.seatRows.mine?.player.id).toBe('p1');
    expect(pSpec.seatRows.mine?.role).toBe('SPECTATED');

    // 2 players: middle = single opponent
    const two = makeCirclePlayers(['Alice', 'Bob']);
    const p2 = groupTableByPlayer(two.order, two.players, {}, 'p1');
    expect(p2.seatRows.topRow).toEqual([]);
    expect(p2.seatRows.middleRow.map((s) => [s.player.id, s.role])).toEqual([['p2', 'OPPONENT']]);
    expect(p2.seatRows.mine?.player.id).toBe('p1');
  });

  it('computes full spacing and cramped overlap for single and split rows', () => {
    expect(computeCardRowPositions(0, 92, 10, 500)).toEqual([]);
    expect(computeCardRowPositions(1, 92, 10, 500)).toEqual([0]);
    expect(computeCardRowPositions(3, 92, 10, 400)).toEqual([0, 102, 204]);

    const cramped = computeCardRowPositions(6, 92, 10, 342);
    expect(cramped).toHaveLength(6);
    expect(cramped[0]).toBe(0);
    expect(cramped).toEqual([0, 50, 100, 150, 200, 250]);
    expect(cramped[cramped.length - 1] + 92).toBeLessThanOrEqual(342);

    // Split row: left grows left-to-right, right anchors right edge to availableWidth
    expect(computeSplitRowPositions(0, 0, 80, 8, 500, 18)).toEqual({ left: [], right: [] });
    const rightOnly = computeSplitRowPositions(0, 2, 80, 8, 500, 18);
    expect(rightOnly.left).toEqual([]);
    expect(rightOnly.right).toEqual([332, 420]);

    const spaciousSplit = computeSplitRowPositions(2, 2, 80, 8, 500, 18);
    expect(spaciousSplit.left).toEqual([0, 88]);
    expect(spaciousSplit.right).toEqual([332, 420]);

    const crampedSplit = computeSplitRowPositions(3, 3, 80, 8, 360, 18);
    expect(crampedSplit.left).toHaveLength(3);
    expect(crampedSplit.right).toHaveLength(3);
    expect(crampedSplit.left[0]).toBe(0);
    expect(crampedSplit.right[2] + 80).toBeLessThanOrEqual(360);
    expect(crampedSplit.right[0] - (crampedSplit.left[2] + 80)).toBeGreaterThanOrEqual(18);
  });

  it('builds player headline with always-on hand size & master actions, phase-gated transfers/discards, and no pile counts', async () => {
    await i18n.changeLanguage('en');
    const player: ClientPlayer = {
      id: 'p1',
      attributes: {
        name: 'Alice',
        pool: '28',
        masterActions: '1',
        transfers: '4',
        discardActions: '1',
        victoryPoints: '1',
      },
      evaluatedAttributes: {
        handSize: { value: '7', explanations: [] },
      },
      cryptCount: 12,
      libraryCount: 55,
      handCount: 6,
    };

    // Minion phase: Hand 6/7 & Master 1 shown; no Transfers, no Discard, no L:/C:/A:
    const minionHeadline = buildPlayerHeadlineParts({
      player,
      phase: 'MINION',
      isActive: true,
      statusBadges: '[ACTIVE]',
      t: i18n.t,
    });
    expect(minionHeadline).toEqual([
      'Alice',
      'Pool 28',
      'Hand 6/7',
      'Master 1',
      'VP 1',
      '[ACTIVE]',
    ]);
    expect(minionHeadline.join(' ')).not.toMatch(/\b[LCA]:/);

    // Influence phase: Transfers shown, Discard hidden
    const influenceHeadline = buildPlayerHeadlineParts({
      player,
      phase: 'INFLUENCE',
      isActive: true,
      t: i18n.t,
    });
    expect(influenceHeadline).toEqual([
      'Alice',
      'Pool 28',
      'Hand 6/7',
      'Master 1',
      'Transfers 4',
      'VP 1',
    ]);

    // Discard phase: Discard actions shown, Transfers hidden
    const discardHeadline = buildPlayerHeadlineParts({
      player,
      phase: 'DISCARD',
      isActive: true,
      t: i18n.t,
    });
    expect(discardHeadline).toEqual([
      'Alice',
      'Pool 28',
      'Hand 6/7',
      'Master 1',
      'Discard 1',
      'VP 1',
    ]);

    // Inactive player during Discard phase with 0 discardActions omits Discard, keeps Master 0 & Hand 6/7
    const inactivePlayer: ClientPlayer = {
      ...player,
      attributes: { name: 'Bob', pool: '30', masterActions: '0', discardActions: '0', transfers: '0' },
    };
    expect(
      buildPlayerHeadlineParts({
        player: inactivePlayer,
        phase: 'DISCARD',
        isActive: false,
        t: i18n.t,
      }),
    ).toEqual(['Bob', 'Pool 30', 'Hand 6/7', 'Master 0']);

    // Tooltips and explanation flags on headline segments
    const explainedPlayer: ClientPlayer = {
      ...player,
      evaluatedAttributes: {
        handSize: {
          value: '7',
          explanations: ['Entity attribute', '+1 handSize from Elder Library', '-1 from 1 delayed card replacement'],
        },
        masterActions: {
          value: '2',
          explanations: ['+1 base master phase action (Anson)'],
        },
        transfers: {
          value: '6',
          explanations: ['+2 transfers from Information Highway'],
        },
        discardActions: {
          value: '2',
          explanations: ['+1 extraDiscardPhaseActions from Dreams of the Sphinx'],
        },
      },
    };

    const infSegs = Object.fromEntries(
      buildPlayerHeadlineSegments({
        player: explainedPlayer,
        phase: 'INFLUENCE',
        isActive: true,
        t: i18n.t,
      }).map((s) => [s.key, s]),
    );
    expect(infSegs.hand?.hasExplanations).toBe(true);
    expect(infSegs.hand?.tooltip).toContain('Hand: 6 / 7 (hand size)');
    expect(infSegs.hand?.tooltip).toContain('+1 handSize from Elder Library');
    expect(infSegs.hand?.tooltip).toContain('-1 from 1 delayed card replacement');
    expect(infSegs.hand?.tooltip).not.toContain('Entity attribute');

    expect(infSegs.masterActions?.hasExplanations).toBe(true);
    expect(infSegs.masterActions?.tooltip).toContain('Master Phase Actions: 2');
    expect(infSegs.masterActions?.tooltip).toContain('+1 base master phase action (Anson)');

    expect(infSegs.transfers?.hasExplanations).toBe(true);
    expect(infSegs.transfers?.tooltip).toContain('Influence Transfers: 6');
    expect(infSegs.transfers?.tooltip).toContain('+2 transfers from Information Highway');

    const discSegs = Object.fromEntries(
      buildPlayerHeadlineSegments({
        player: explainedPlayer,
        phase: 'DISCARD',
        isActive: true,
        t: i18n.t,
      }).map((s) => [s.key, s]),
    );
    expect(discSegs.discardActions?.hasExplanations).toBe(true);
    expect(discSegs.discardActions?.tooltip).toContain('Discard Phase Actions: 2');
    expect(discSegs.discardActions?.tooltip).toContain(
      '+1 extraDiscardPhaseActions from Dreams of the Sphinx',
    );
  });
});
