import type { ClientEntity, ClientPlayer } from '../types/protocol';

export interface PlayerSeatGroup {
  player: ClientPlayer;
  inPlay: ClientEntity[];
  uncontrolled: ClientEntity[];
  ashHeapCount: number;
}

export interface TableProjection {
  seats: PlayerSeatGroup[];
  viewerHand: ClientEntity[];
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
  const raw = player.attributes.playerName;
  return raw && raw.trim().length > 0 ? raw : player.id.slice(0, 8);
}

export function isEntityLocked(entity: ClientEntity): boolean {
  return readEntityAttr(entity, 'locked') === 'true';
}

function compareByIndex(a: ClientEntity, b: ClientEntity): number {
  const idxA = Number.parseInt(readEntityAttr(a, 'index') ?? '0', 10);
  const idxB = Number.parseInt(readEntityAttr(b, 'index') ?? '0', 10);
  if (Number.isNaN(idxA) || Number.isNaN(idxB)) {
    return a.id.localeCompare(b.id);
  }
  return idxA - idxB;
}

/**
 * Groups normalized Redux entity maps into per-player tabletop zones plus the viewer's face-up hand.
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
      ashHeapCount: 0,
    };
    seatsById[playerId] = group;
    seats.push(group);
  }

  const viewerHand: ClientEntity[] = [];

  for (const entity of Object.values(entitiesById)) {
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

    if (entity.region === 'READY' || entity.region === 'TORPOR') {
      group.inPlay.push(entity);
    } else if (entity.region === 'UNCONTROLLED') {
      group.uncontrolled.push(entity);
    } else if (entity.region === 'ASH_HEAP') {
      group.ashHeapCount += 1;
    }
  }

  for (const group of seats) {
    group.inPlay.sort(compareByIndex);
    group.uncontrolled.sort(compareByIndex);
  }
  viewerHand.sort(compareByIndex);

  return { seats, viewerHand };
}
