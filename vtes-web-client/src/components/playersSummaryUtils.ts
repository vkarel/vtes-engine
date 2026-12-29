import type { ClientPlayer } from '../types/protocol';

export const PLAYERS_CIRCLE_VIEWBOX_W = 280;
export const PLAYERS_CIRCLE_VIEWBOX_H = 220;
export const PLAYERS_CIRCLE_CX = 140;
export const PLAYERS_CIRCLE_CY = 110;
export const PLAYERS_CIRCLE_RADIUS = 72;

export interface ActiveCirclePlayerNode {
  player: ClientPlayer;
  id: string;
  name: string;
  pool: string;
  vp: number;
  vpStars: string;
  preyId: string | null;
  angleRad: number;
  x: number;
  y: number;
  leftPct: number;
  topPct: number;
}

export interface PreyArrowMarker {
  key: string;
  fromPlayerId: string;
  toPlayerId: string;
  x: number;
  y: number;
  rotationDeg: number;
}

export interface PlayersCircleLayout {
  activeNodes: ActiveCirclePlayerNode[];
  arrows: PreyArrowMarker[];
  oustedPlayers: Array<{
    player: ClientPlayer;
    id: string;
    name: string;
    vp: number;
    vpStars: string;
  }>;
}

/**
 * Formats Victory Points into star symbols (one {@code ★} per full VP, plus {@code ½} for a half VP).
 */
export function formatVpStars(vpValue: string | number | null | undefined): string {
  const num = typeof vpValue === 'number' ? vpValue : Number.parseFloat(String(vpValue ?? '0'));
  if (!Number.isFinite(num) || num <= 0) {
    return '';
  }
  const full = Math.floor(num + 1e-6);
  const remainder = num - full;
  const half = remainder >= 0.45 && remainder < 0.95 ? '½' : '';
  return '★'.repeat(full) + half;
}

function parseVpNumber(raw: string | undefined): number {
  const num = Number.parseFloat(raw ?? '0');
  return Number.isFinite(num) && num > 0 ? num : 0;
}

/**
 * Orders active (non-ousted) players into a clockwise predator-to-prey ring starting from the
 * viewer (if active) or the first active player in {@code playerOrder}, computes evenly spaced
 * coordinates on the sidebar circle, and places directional prey arrows at each arc midpoint.
 */
export function buildPlayersCircleLayout(
  playerOrder: readonly string[],
  playersById: Record<string, ClientPlayer>,
  viewerPlayerId: string | null,
): PlayersCircleLayout {
  const activeIds: string[] = [];
  const oustedPlayers: PlayersCircleLayout['oustedPlayers'] = [];

  for (const playerId of playerOrder) {
    const player = playersById[playerId];
    if (!player) {
      continue;
    }
    const name = player.attributes?.name ?? playerId.slice(0, 8);
    const vp = parseVpNumber(player.attributes?.victoryPoints);
    if (player.attributes?.ousted === 'true') {
      oustedPlayers.push({
        player,
        id: playerId,
        name,
        vp,
        vpStars: formatVpStars(vp),
      });
    } else {
      activeIds.push(playerId);
    }
  }

  if (activeIds.length === 0) {
    return { activeNodes: [], arrows: [], oustedPlayers };
  }

  const activeSet = new Set(activeIds);
  const anchorId =
    viewerPlayerId && activeSet.has(viewerPlayerId) ? viewerPlayerId : activeIds[0];

  const orderedActiveIds: string[] = [];
  const visited = new Set<string>();
  let cursor: string | undefined = anchorId;
  while (cursor && activeSet.has(cursor) && !visited.has(cursor)) {
    visited.add(cursor);
    orderedActiveIds.push(cursor);
    const nextPrey: string | undefined = playersById[cursor]?.attributes?.prey;
    cursor = nextPrey && nextPrey.trim().length > 0 ? nextPrey.trim() : undefined;
  }
  for (const id of activeIds) {
    if (!visited.has(id)) {
      visited.add(id);
      orderedActiveIds.push(id);
    }
  }

  const count = orderedActiveIds.length;
  const activeNodes: ActiveCirclePlayerNode[] = orderedActiveIds.map((playerId, index) => {
    const player = playersById[playerId];
    const name = player.attributes?.name ?? playerId.slice(0, 8);
    const pool = player.attributes?.pool ?? '0';
    const vp = parseVpNumber(player.attributes?.victoryPoints);
    const rawPrey = player.attributes?.prey?.trim();
    const preyId = rawPrey && activeSet.has(rawPrey) && rawPrey !== playerId ? rawPrey : null;

    // Anchor index 0 at bottom (90 deg = PI/2) and step clockwise (+2*PI/n per seat in screen coords)
    const angleRad = Math.PI / 2 + (2 * Math.PI * index) / count;
    const x = PLAYERS_CIRCLE_CX + PLAYERS_CIRCLE_RADIUS * Math.cos(angleRad);
    const y = PLAYERS_CIRCLE_CY + PLAYERS_CIRCLE_RADIUS * Math.sin(angleRad);

    return {
      player,
      id: playerId,
      name,
      pool,
      vp,
      vpStars: formatVpStars(vp),
      preyId,
      angleRad,
      x,
      y,
      leftPct: (x / PLAYERS_CIRCLE_VIEWBOX_W) * 100,
      topPct: (y / PLAYERS_CIRCLE_VIEWBOX_H) * 100,
    };
  });

  const arrows: PreyArrowMarker[] = [];
  if (count >= 2) {
    for (let i = 0; i < count; i += 1) {
      const from = activeNodes[i];
      const to = activeNodes[(i + 1) % count];
      const midAngle = from.angleRad + Math.PI / count;
      const x = PLAYERS_CIRCLE_CX + PLAYERS_CIRCLE_RADIUS * Math.cos(midAngle);
      const y = PLAYERS_CIRCLE_CY + PLAYERS_CIRCLE_RADIUS * Math.sin(midAngle);
      // Tangent vector for increasing angleRad (clockwise on screen) is (-sin, cos) = midAngle + 90 deg
      const rotationDeg = ((midAngle * 180) / Math.PI + 90) % 360;
      arrows.push({
        key: `${from.id}->${to.id}`,
        fromPlayerId: from.id,
        toPlayerId: to.id,
        x,
        y,
        rotationDeg,
      });
    }
  }

  return { activeNodes, arrows, oustedPlayers };
}
