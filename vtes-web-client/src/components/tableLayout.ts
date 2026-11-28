import type { ClientEntity, ClientPlayer } from '../types/protocol';

export interface PlayerSeatGroup {
  player: ClientPlayer;
  inPlay: ClientEntity[];
  uncontrolled: ClientEntity[];
  ashHeap: ClientEntity[];
  ashHeapCount: number;
}

export interface TableProjection {
  seats: PlayerSeatGroup[];
  viewerHand: ClientEntity[];
  asIsPlayed: ClientEntity[];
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
  const step = Math.max(20, Math.floor((availableWidth - cardWidth) / (count - 1)));
  return Array.from({ length: count }, (_, idx) => idx * step);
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

/**
 * Groups normalized Redux entity maps into per-player tabletop zones plus the viewer's face-up
 * hand and shared {@code AS_IS_PLAYED} cards.
 */
export function groupTableByPlayer(
  playerOrder: string[],
  playersById: Record<string, ClientPlayer>,
  entitiesById: Record<string, ClientEntity>,
  viewerPlayerId: string | null,
): TableProjection {
  const seatsById: Record<string, PlayerSeatGroup> = {};
  const orderedIds = playerOrder.length > 0 ? playerOrder : Object.keys(playersById);

  const seats: PlayerSeatGroup[] = [];
  for (const playerId of orderedIds) {
    const player = playersById[playerId];
    if (!player) {
      continue;
    }
    const group: PlayerSeatGroup = {
      player,
      inPlay: [],
      uncontrolled: [],
      ashHeap: [],
      ashHeapCount: 0,
    };
    seatsById[playerId] = group;
    seats.push(group);
  }

  const viewerHand: ClientEntity[] = [];
  const asIsPlayed: ClientEntity[] = [];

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

    if (
      entity.region === 'READY' ||
      entity.region === 'TORPOR' ||
      entity.region === 'INCAPACITATED' ||
      entity.region === 'IN_PLAY' ||
      entity.region === 'CONTESTED'
    ) {
      group.inPlay.push(entity);
    } else if (entity.region === 'UNCONTROLLED') {
      group.uncontrolled.push(entity);
    } else if (entity.region === 'ASH_HEAP') {
      group.ashHeap.push(entity);
      group.ashHeapCount += 1;
    }
  }

  for (const group of seats) {
    group.inPlay.sort(compareByIndex);
    group.uncontrolled.sort(compareByIndex);
    group.ashHeap.sort(compareByIndex);
  }
  viewerHand.sort(compareByIndex);
  asIsPlayed.sort(compareByIndex);

  return { seats, viewerHand, asIsPlayed };
}
