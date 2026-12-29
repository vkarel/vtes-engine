import { describe, expect, it } from 'vitest';

import type { ClientPlayer } from '../types/protocol';
import {
  buildPlayersCircleLayout,
  formatVpStars,
  PLAYERS_CIRCLE_CX,
  PLAYERS_CIRCLE_CY,
  PLAYERS_CIRCLE_RADIUS,
} from './playersSummaryUtils';

function makePlayer(
  id: string,
  name: string,
  pool: string,
  vp: string,
  prey?: string,
  ousted = false,
): ClientPlayer {
  return {
    id,
    cryptCount: 12,
    libraryCount: 60,
    handCount: 7,
    attributes: {
      name,
      pool,
      victoryPoints: vp,
      ...(prey ? { prey } : {}),
      ...(ousted ? { ousted: 'true' } : {}),
    },
  };
}

describe('playersSummaryUtils', () => {
  it('formats Victory Points as golden stars (and optional half-star)', () => {
    expect(formatVpStars('0')).toBe('');
    expect(formatVpStars(0)).toBe('');
    expect(formatVpStars('1')).toBe('★');
    expect(formatVpStars('3')).toBe('★★★');
    expect(formatVpStars('1.5')).toBe('★½');
    expect(formatVpStars(null)).toBe('');
  });

  it('orders active players clockwise along prey links starting from viewer at bottom and filters ousted players', () => {
    const playersById: Record<string, ClientPlayer> = {
      p1: makePlayer('p1', 'Alice', '28', '1', 'p2'),
      p2: makePlayer('p2', 'Bob', '22', '0', 'p3'),
      p3: makePlayer('p3', 'Carol', '19', '2', 'p4'),
      p4: makePlayer('p4', 'Dave', '25', '0', 'p1'),
      p5: makePlayer('p5', 'Eve', '0', '1', undefined, true),
    };

    const layout = buildPlayersCircleLayout(['p1', 'p2', 'p3', 'p4', 'p5'], playersById, 'p2');

    // Ring starts at viewer (p2) and follows prey chain: p2 -> p3 -> p4 -> p1
    expect(layout.activeNodes.map((n) => n.id)).toEqual(['p2', 'p3', 'p4', 'p1']);
    expect(layout.activeNodes.map((n) => `${n.name} (${n.pool})`)).toEqual([
      'Bob (22)',
      'Carol (19)',
      'Dave (25)',
      'Alice (28)',
    ]);
    expect(layout.activeNodes.map((n) => n.vpStars)).toEqual(['', '★★', '', '★']);

    // 4-player positions: bottom, left, top, right
    expect(layout.activeNodes[0].x).toBeCloseTo(PLAYERS_CIRCLE_CX, 4);
    expect(layout.activeNodes[0].y).toBeCloseTo(PLAYERS_CIRCLE_CY + PLAYERS_CIRCLE_RADIUS, 4);
    expect(layout.activeNodes[1].x).toBeCloseTo(PLAYERS_CIRCLE_CX - PLAYERS_CIRCLE_RADIUS, 4);
    expect(layout.activeNodes[1].y).toBeCloseTo(PLAYERS_CIRCLE_CY, 4);
    expect(layout.activeNodes[2].x).toBeCloseTo(PLAYERS_CIRCLE_CX, 4);
    expect(layout.activeNodes[2].y).toBeCloseTo(PLAYERS_CIRCLE_CY - PLAYERS_CIRCLE_RADIUS, 4);
    expect(layout.activeNodes[3].x).toBeCloseTo(PLAYERS_CIRCLE_CX + PLAYERS_CIRCLE_RADIUS, 4);
    expect(layout.activeNodes[3].y).toBeCloseTo(PLAYERS_CIRCLE_CY, 4);

    // 4 clockwise prey arrows at midpoints (135, 225, 315, 45 deg -> tangents 225, 315, 45, 135 deg)
    expect(layout.arrows).toHaveLength(4);
    expect(layout.arrows.map((a) => `${a.fromPlayerId}->${a.toPlayerId}`)).toEqual([
      'p2->p3',
      'p3->p4',
      'p4->p1',
      'p1->p2',
    ]);
    expect(layout.arrows.map((a) => Math.round(a.rotationDeg))).toEqual([225, 315, 45, 135]);

    // Ousted player separated cleanly
    expect(layout.oustedPlayers).toHaveLength(1);
    expect(layout.oustedPlayers[0].name).toBe('Eve');
    expect(layout.oustedPlayers[0].vpStars).toBe('★');
  });

  it('places 2 active players at bottom and top with left/right prey arrows', () => {
    const playersById: Record<string, ClientPlayer> = {
      p1: makePlayer('p1', 'Alice', '30', '0', 'p2'),
      p2: makePlayer('p2', 'Bob', '29', '0', 'p1'),
    };
    const layout = buildPlayersCircleLayout(['p1', 'p2'], playersById, 'p1');
    expect(layout.activeNodes.map((n) => n.id)).toEqual(['p1', 'p2']);
    expect(layout.arrows).toHaveLength(2);
    // Arrow 0 (p1 bottom -> p2 top) sits on left (180 deg) pointing up (270 deg)
    expect(Math.round(layout.arrows[0].rotationDeg)).toBe(270);
    // Arrow 1 (p2 top -> p1 bottom) sits on right (0 deg) pointing down (90 deg)
    expect(Math.round(layout.arrows[1].rotationDeg)).toBe(90);
  });
});
