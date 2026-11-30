import type { ClientEntity, KrcgCard } from '../types/protocol';

export interface CondensedAshHeapEntry {
  key: string;
  cardId: string | null;
  name: string;
  imageUrl: string | null;
  count: number;
  entityIds: string[];
  latestEntityId: string;
}

/**
 * Returns the most recently added card in a player's index-sorted ash heap,
 * or {@code null} when the ash heap is empty.
 */
export function getTopAshHeapCard(ashHeap: ClientEntity[]): ClientEntity | null {
  return ashHeap.length > 0 ? ashHeap[ashHeap.length - 1] : null;
}

/**
 * Condenses an index-sorted ash heap into distinct card entries with copy counts,
 * ordered with the most recently placed card first.
 */
export function condenseAshHeapCards(
  ashHeap: ClientEntity[],
  cardsById: Record<string, KrcgCard>,
): CondensedAshHeapEntry[] {
  const entriesByKey = new Map<string, CondensedAshHeapEntry>();
  const ordered: CondensedAshHeapEntry[] = [];

  for (let i = ashHeap.length - 1; i >= 0; i -= 1) {
    const entity = ashHeap[i];
    const key = entity.cardId ?? entity.id;
    const existing = entriesByKey.get(key);
    if (existing) {
      existing.count += 1;
      existing.entityIds.push(entity.id);
    } else {
      const krcg = entity.cardId ? cardsById[entity.cardId] : undefined;
      const entry: CondensedAshHeapEntry = {
        key,
        cardId: entity.cardId ?? null,
        name: krcg?.name ?? entity.cardId ?? 'Unknown card',
        imageUrl: krcg?.url ?? null,
        count: 1,
        entityIds: [entity.id],
        latestEntityId: entity.id,
      };
      entriesByKey.set(key, entry);
      ordered.push(entry);
    }
  }

  return ordered;
}
