import type { TFunction } from 'i18next';

import i18n from '../i18n';
import type { ClientEntity, ClientPlayer } from '../types/protocol';

export type SeatRole =
  | 'MINE'
  | 'PREY'
  | 'PREDATOR'
  | 'GRAND_PREY'
  | 'GRAND_PREDATOR'
  | 'CROSS_TABLE'
  | 'OPPONENT'
  | 'SPECTATED'
  | 'OUSTED';

export interface PlayerSeatGroup {
  player: ClientPlayer;
  role: SeatRole;
  locations: ClientEntity[];
  readyMinions: ClientEntity[];
  torporMinions: ClientEntity[];
  uncontrolled: ClientEntity[];
  attachmentsByHostId: Record<string, ClientEntity[]>;
  ashHeap: ClientEntity[];
  ashHeapCount: number;
}

export interface TableSeatRows {
  topRow: PlayerSeatGroup[];
  middleRow: PlayerSeatGroup[];
  mine: PlayerSeatGroup | null;
  ousted: PlayerSeatGroup[];
}

export interface TableProjection {
  seatRows: TableSeatRows;
  seats: PlayerSeatGroup[];
  viewerHand: ClientEntity[];
  asIsPlayed: ClientEntity[];
}

export interface SplitRowPositions {
  left: number[];
  right: number[];
}

/**
 * Reads an effective entity attribute, preferring evaluated values over plain attributes.
 */
export function readEntityAttr(entity: ClientEntity, key: string): string | null {
  const evaluated = entity.evaluatedAttributes?.[key]?.value;
  if (evaluated !== undefined && evaluated !== null) {
    return evaluated;
  }
  const plain = entity.attributes?.[key];
  return plain !== undefined && plain !== null ? plain : null;
}

export function readPlayerName(player: ClientPlayer): string {
  const raw = player.attributes.name ?? player.attributes.playerName;
  return raw && raw.trim().length > 0 ? raw : player.id.slice(0, 8);
}

export function isEntityLocked(entity: ClientEntity): boolean {
  return readEntityAttr(entity, 'locked') === 'true';
}

export function isPlayerOusted(player: ClientPlayer): boolean {
  return player.attributes.ousted === 'true';
}

function isMinionEntity(entity: ClientEntity): boolean {
  if (entity.type === 'MINION') {
    return true;
  }
  return readEntityAttr(entity, 'capacity') !== null || readEntityAttr(entity, 'blood') !== null;
}

/**
 * Computes horizontal X offsets for {@code count} cards inside {@code availableWidth}.
 * Uses full {@code cardWidth + gap} spacing when cards fit, or overlaps evenly when cramped so
 * every card remains visible and clickable.
 */
export function computeCardRowPositions(
  count: number,
  cardWidth: number,
  gap: number,
  availableWidth: number,
): number[] {
  if (count <= 0) {
    return [];
  }
  if (count === 1) {
    return [0];
  }
  const fullWidth = count * cardWidth + (count - 1) * gap;
  if (fullWidth <= availableWidth || availableWidth <= cardWidth) {
    return Array.from({ length: count }, (_, idx) => idx * (cardWidth + gap));
  }
  const step = Math.max(18, Math.floor((availableWidth - cardWidth) / (count - 1)));
  return Array.from({ length: count }, (_, idx) => idx * step);
}

/**
 * Computes left-aligned and right-aligned horizontal X offsets within {@code availableWidth}
 * for a split row (Torpor/Incapacitated on the left, Uncontrolled on the right).
 */
export function computeSplitRowPositions(
  leftCount: number,
  rightCount: number,
  cardWidth: number,
  gap: number,
  availableWidth: number,
  minCenterGap: number,
): SplitRowPositions {
  if (leftCount <= 0 && rightCount <= 0) {
    return { left: [], right: [] };
  }
  if (leftCount <= 0) {
    const rightPositions = computeCardRowPositions(rightCount, cardWidth, gap, availableWidth);
    const rightWidth =
      rightPositions.length > 0 ? rightPositions[rightPositions.length - 1] + cardWidth : 0;
    const rightStart = Math.max(0, availableWidth - rightWidth);
    return {
      left: [],
      right: rightPositions.map((pos) => rightStart + pos),
    };
  }
  if (rightCount <= 0) {
    return {
      left: computeCardRowPositions(leftCount, cardWidth, gap, availableWidth),
      right: [],
    };
  }

  const naturalWidth = (count: number) => count * cardWidth + (count - 1) * gap;
  const leftNatural = naturalWidth(leftCount);
  const rightNatural = naturalWidth(rightCount);

  if (leftNatural + minCenterGap + rightNatural <= availableWidth) {
    const leftPositions = computeCardRowPositions(leftCount, cardWidth, gap, leftNatural);
    const rightPositions = computeCardRowPositions(rightCount, cardWidth, gap, rightNatural);
    const rightStart = availableWidth - rightNatural;
    return {
      left: leftPositions,
      right: rightPositions.map((pos) => rightStart + pos),
    };
  }

  const usable = Math.max(cardWidth * 2, availableWidth - minCenterGap);
  const minLeft = Math.min(cardWidth, leftNatural);
  const minRight = Math.min(cardWidth, rightNatural);
  const extraBudget = Math.max(0, usable - minLeft - minRight);
  const totalCount = leftCount + rightCount;
  const leftBudget = minLeft + Math.floor((extraBudget * leftCount) / totalCount);
  const rightBudget = Math.max(cardWidth, usable - leftBudget);

  const leftPositions = computeCardRowPositions(leftCount, cardWidth, gap, leftBudget);
  const rightPositions = computeCardRowPositions(rightCount, cardWidth, gap, rightBudget);
  const rightWidth =
    rightPositions.length > 0 ? rightPositions[rightPositions.length - 1] + cardWidth : 0;
  const rightStart = Math.max(0, availableWidth - rightWidth);

  return {
    left: leftPositions,
    right: rightPositions.map((pos) => rightStart + pos),
  };
}

function compareByIndex(a: ClientEntity, b: ClientEntity): number {
  const idxA = Number.parseInt(readEntityAttr(a, 'index') ?? '0', 10);
  const idxB = Number.parseInt(readEntityAttr(b, 'index') ?? '0', 10);
  if (Number.isNaN(idxA) || Number.isNaN(idxB)) {
    return a.id.localeCompare(b.id);
  }
  if (idxA !== idxB) {
    return idxA - idxB;
  }
  return a.id.localeCompare(b.id);
}

function createEmptySeatGroup(player: ClientPlayer, role: SeatRole): PlayerSeatGroup {
  return {
    player,
    role,
    locations: [],
    readyMinions: [],
    torporMinions: [],
    uncontrolled: [],
    attachmentsByHostId: {},
    ashHeap: [],
    ashHeapCount: 0,
  };
}

export function buildClockwiseRing(
  activeIds: string[],
  playersById: Record<string, ClientPlayer>,
  anchorId: string,
): string[] {
  const activeSet = new Set(activeIds);
  const ring: string[] = [];
  const visited = new Set<string>();

  let cursor: string | undefined = anchorId;
  while (cursor && activeSet.has(cursor) && !visited.has(cursor)) {
    visited.add(cursor);
    ring.push(cursor);
    const nextPrey: string | undefined = playersById[cursor]?.attributes?.prey;
    cursor = nextPrey && nextPrey.trim().length > 0 ? nextPrey.trim() : undefined;
  }

  for (const id of activeIds) {
    if (!visited.has(id)) {
      visited.add(id);
      ring.push(id);
    }
  }
  return ring;
}

/**
 * Groups normalized Redux entity maps into per-player 3-row tabletop zones and arranges active
 * seats into VTES relative seating rows ({@code Grand Prey | Grand Predator}, {@code Prey | Predator},
 * {@code Mine}) alongside the viewer's face-up hand and {@code AS_IS_PLAYED} cards.
 */
export function groupTableByPlayer(
  playerOrder: string[],
  playersById: Record<string, ClientPlayer>,
  entitiesById: Record<string, ClientEntity>,
  viewerPlayerId: string | null,
): TableProjection {
  const seatsById: Record<string, PlayerSeatGroup> = {};
  const orderedIds = playerOrder.length > 0 ? playerOrder : Object.keys(playersById);

  const activeIds: string[] = [];
  const oustedSeats: PlayerSeatGroup[] = [];

  for (const playerId of orderedIds) {
    const player = playersById[playerId];
    if (!player) {
      continue;
    }
    if (isPlayerOusted(player)) {
      const group = createEmptySeatGroup(player, 'OUSTED');
      seatsById[playerId] = group;
      oustedSeats.push(group);
    } else {
      activeIds.push(playerId);
    }
  }

  const viewerIsActive = Boolean(viewerPlayerId && activeIds.includes(viewerPlayerId));
  const anchorId = viewerIsActive ? (viewerPlayerId as string) : (activeIds[0] ?? null);
  const ring = anchorId ? buildClockwiseRing(activeIds, playersById, anchorId) : [];

  const seatRows: TableSeatRows = {
    topRow: [],
    middleRow: [],
    mine: null,
    ousted: oustedSeats,
  };

  if (ring.length > 0) {
    const mineRole: SeatRole = viewerIsActive ? 'MINE' : 'SPECTATED';
    const mineGroup = createEmptySeatGroup(playersById[ring[0]], mineRole);
    seatsById[ring[0]] = mineGroup;
    seatRows.mine = mineGroup;

    if (ring.length === 2) {
      const oppGroup = createEmptySeatGroup(playersById[ring[1]], 'OPPONENT');
      seatsById[ring[1]] = oppGroup;
      seatRows.middleRow = [oppGroup];
    } else if (ring.length === 3) {
      const preyGroup = createEmptySeatGroup(playersById[ring[1]], 'PREY');
      const predGroup = createEmptySeatGroup(playersById[ring[2]], 'PREDATOR');
      seatsById[ring[1]] = preyGroup;
      seatsById[ring[2]] = predGroup;
      seatRows.middleRow = [preyGroup, predGroup];
    } else if (ring.length === 4) {
      const preyGroup = createEmptySeatGroup(playersById[ring[1]], 'PREY');
      const crossGroup = createEmptySeatGroup(playersById[ring[2]], 'CROSS_TABLE');
      const predGroup = createEmptySeatGroup(playersById[ring[3]], 'PREDATOR');
      seatsById[ring[1]] = preyGroup;
      seatsById[ring[2]] = crossGroup;
      seatsById[ring[3]] = predGroup;
      seatRows.topRow = [crossGroup];
      seatRows.middleRow = [preyGroup, predGroup];
    } else if (ring.length === 5) {
      const preyGroup = createEmptySeatGroup(playersById[ring[1]], 'PREY');
      const grandPreyGroup = createEmptySeatGroup(playersById[ring[2]], 'GRAND_PREY');
      const grandPredGroup = createEmptySeatGroup(playersById[ring[3]], 'GRAND_PREDATOR');
      const predGroup = createEmptySeatGroup(playersById[ring[4]], 'PREDATOR');
      seatsById[ring[1]] = preyGroup;
      seatsById[ring[2]] = grandPreyGroup;
      seatsById[ring[3]] = grandPredGroup;
      seatsById[ring[4]] = predGroup;
      seatRows.topRow = [grandPreyGroup, grandPredGroup];
      seatRows.middleRow = [preyGroup, predGroup];
    } else if (ring.length > 5) {
      const preyGroup = createEmptySeatGroup(playersById[ring[1]], 'PREY');
      const predGroup = createEmptySeatGroup(playersById[ring[ring.length - 1]], 'PREDATOR');
      seatsById[ring[1]] = preyGroup;
      seatsById[ring[ring.length - 1]] = predGroup;
      seatRows.middleRow = [preyGroup, predGroup];
      const topGroups: PlayerSeatGroup[] = [];
      for (let i = 2; i < ring.length - 1; i += 1) {
        const role: SeatRole = i === 2 ? 'GRAND_PREY' : i === ring.length - 2 ? 'GRAND_PREDATOR' : 'CROSS_TABLE';
        const g = createEmptySeatGroup(playersById[ring[i]], role);
        seatsById[ring[i]] = g;
        topGroups.push(g);
      }
      seatRows.topRow = topGroups;
    }
  }

  const seats: PlayerSeatGroup[] = [];
  for (const playerId of orderedIds) {
    if (seatsById[playerId]) {
      seats.push(seatsById[playerId]);
    }
  }

  const viewerHand: ClientEntity[] = [];
  const asIsPlayed: ClientEntity[] = [];
  const pendingAttachments: ClientEntity[] = [];
  const hostSeatByEntityId: Record<string, PlayerSeatGroup> = {};

  for (const entity of Object.values(entitiesById)) {
    if (entity.region === 'AS_IS_PLAYED') {
      asIsPlayed.push(entity);
      continue;
    }

    if (entity.region === 'HAND' && viewerPlayerId && entity.controllerId === viewerPlayerId) {
      viewerHand.push(entity);
      continue;
    }

    const controllerId = entity.controllerId;
    if (!controllerId) {
      continue;
    }
    const group = seatsById[controllerId];
    if (!group) {
      continue;
    }

    if (entity.region === 'ASH_HEAP') {
      group.ashHeap.push(entity);
      group.ashHeapCount += 1;
      continue;
    }

    const attachedTo = readEntityAttr(entity, 'attachedTo');
    if (
      attachedTo &&
      (entity.region === 'IN_PLAY' ||
        entity.region === 'CONTESTED' ||
        entity.region === 'READY' ||
        entity.region === 'TORPOR' ||
        entity.region === 'UNCONTROLLED')
    ) {
      pendingAttachments.push(entity);
      continue;
    }

    if (entity.region === 'UNCONTROLLED') {
      group.uncontrolled.push(entity);
      hostSeatByEntityId[entity.id] = group;
      continue;
    }

    if (entity.region === 'READY') {
      group.readyMinions.push(entity);
      hostSeatByEntityId[entity.id] = group;
    } else if (entity.region === 'TORPOR' || entity.region === 'INCAPACITATED') {
      group.torporMinions.push(entity);
      hostSeatByEntityId[entity.id] = group;
    } else if (entity.region === 'CONTESTED') {
      if (isMinionEntity(entity)) {
        group.readyMinions.push(entity);
      } else {
        group.locations.push(entity);
      }
      hostSeatByEntityId[entity.id] = group;
    } else if (entity.region === 'IN_PLAY') {
      group.locations.push(entity);
      hostSeatByEntityId[entity.id] = group;
    }
  }

  for (const attachment of pendingAttachments) {
    const hostId = readEntityAttr(attachment, 'attachedTo');
    const hostSeat = hostId ? hostSeatByEntityId[hostId] : undefined;
    if (hostId && hostSeat) {
      if (!hostSeat.attachmentsByHostId[hostId]) {
        hostSeat.attachmentsByHostId[hostId] = [];
      }
      hostSeat.attachmentsByHostId[hostId].push(attachment);
    } else if (attachment.controllerId && seatsById[attachment.controllerId]) {
      seatsById[attachment.controllerId].locations.push(attachment);
    }
  }

  for (const group of seats) {
    group.locations.sort(compareByIndex);
    group.readyMinions.sort(compareByIndex);
    group.torporMinions.sort(compareByIndex);
    group.uncontrolled.sort(compareByIndex);
    group.ashHeap.sort(compareByIndex);
    for (const hostAttachments of Object.values(group.attachmentsByHostId)) {
      hostAttachments.sort(compareByIndex);
    }
  }
  viewerHand.sort(compareByIndex);
  asIsPlayed.sort(compareByIndex);

  return { seatRows, seats, viewerHand, asIsPlayed };
}

export interface PlayerHeadlineParams {
  player: ClientPlayer;
  phase?: string | null;
  isActive: boolean;
  statusBadges?: string;
  t?: TFunction;
}

export interface PlayerHeadlineSegment {
  key: string;
  label: string;
  tooltip: string | null;
  hasExplanations: boolean;
}

function readPlayerExplanations(player: ClientPlayer, attr: string): string[] {
  const raw = player.evaluatedAttributes?.[attr]?.explanations;
  if (!raw || raw.length === 0) {
    return [];
  }
  return raw
    .map((line) => line.trim())
    .filter((line) => line.length > 0 && line.toLowerCase() !== 'entity attribute');
}

function formatHeadlineTooltip(header: string, explanations: string[]): string {
  return explanations.length > 0 ? `${header}\n${explanations.join('\n')}` : header;
}

/**
 * Builds structured player seat headline segments displayed on the table, attaching descriptive
 * tooltips and evaluated modifier explanations to hand size, master actions, transfers, and
 * discard phase actions:
 * <ul>
 *   <li>Always shows player name, pool, hand count / hand size, and master actions.</li>
 *   <li>Shows transfers only during {@code INFLUENCE} phase.</li>
 *   <li>Shows discard phase actions only during {@code DISCARD} phase.</li>
 *   <li>Omits library, crypt, and ash heap pile counts.</li>
 * </ul>
 */
export function buildPlayerHeadlineSegments(params: PlayerHeadlineParams): PlayerHeadlineSegment[] {
  const { player, phase, isActive, statusBadges, t = i18n.t } = params;
  const normalizedPhase = phase?.trim().toUpperCase() ?? '';
  const pool = player.attributes.pool ?? '0';
  const masterActions =
    player.evaluatedAttributes?.masterActions?.value ?? player.attributes.masterActions ?? '0';
  const transfers = player.evaluatedAttributes?.transfers?.value ?? player.attributes.transfers;
  const discardActions =
    player.evaluatedAttributes?.discardActions?.value ?? player.attributes.discardActions;
  const handSize = player.evaluatedAttributes?.handSize?.value ?? player.attributes.handSize ?? null;
  const vp = player.attributes.victoryPoints;

  const handExplanations = readPlayerExplanations(player, 'handSize');
  const masterExplanations = readPlayerExplanations(player, 'masterActions');
  const transferExplanations = readPlayerExplanations(player, 'transfers');
  const discardExplanations = readPlayerExplanations(player, 'discardActions');

  const segments: PlayerHeadlineSegment[] = [
    { key: 'name', label: readPlayerName(player), tooltip: null, hasExplanations: false },
    { key: 'pool', label: t('table.pool', { pool }), tooltip: null, hasExplanations: false },
    {
      key: 'hand',
      label:
        handSize !== null
          ? t('table.handWithSize', { count: player.handCount, size: handSize })
          : t('table.hand', { count: player.handCount }),
      tooltip: formatHeadlineTooltip(
        handSize !== null
          ? t('table.tooltips.handWithSize', { count: player.handCount, size: handSize })
          : t('table.tooltips.hand', { count: player.handCount }),
        handExplanations,
      ),
      hasExplanations: handExplanations.length > 0,
    },
    {
      key: 'masterActions',
      label: t('table.masterActions', { count: masterActions }),
      tooltip: formatHeadlineTooltip(
        t('table.tooltips.masterActions', { count: masterActions }),
        masterExplanations,
      ),
      hasExplanations: masterExplanations.length > 0,
    },
  ];

  if (
    normalizedPhase === 'INFLUENCE' &&
    (isActive || (transfers !== undefined && Number(transfers) > 0))
  ) {
    const trCount = transfers ?? '0';
    segments.push({
      key: 'transfers',
      label: t('table.transfers', { transfers: trCount }),
      tooltip: formatHeadlineTooltip(
        t('table.tooltips.transfers', { transfers: trCount }),
        transferExplanations,
      ),
      hasExplanations: transferExplanations.length > 0,
    });
  }

  if (
    normalizedPhase === 'DISCARD' &&
    (isActive || (discardActions !== undefined && Number(discardActions) > 0))
  ) {
    const discCount = discardActions ?? '0';
    segments.push({
      key: 'discardActions',
      label: t('table.discardActions', { count: discCount }),
      tooltip: formatHeadlineTooltip(
        t('table.tooltips.discardActions', { count: discCount }),
        discardExplanations,
      ),
      hasExplanations: discardExplanations.length > 0,
    });
  }

  if (vp && vp !== '0') {
    segments.push({
      key: 'vp',
      label: t('table.vp', { vp }),
      tooltip: null,
      hasExplanations: false,
    });
  }

  if (statusBadges) {
    segments.push({
      key: 'status',
      label: statusBadges,
      tooltip: null,
      hasExplanations: false,
    });
  }

  return segments;
}

/**
 * Convenience projection returning only the display labels from {@link buildPlayerHeadlineSegments}.
 */
export function buildPlayerHeadlineParts(params: PlayerHeadlineParams): string[] {
  return buildPlayerHeadlineSegments(params).map((seg) => seg.label);
}
