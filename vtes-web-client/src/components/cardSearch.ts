import type { KrcgCard } from '../types/protocol';

/**
 * Normalizes a card name or search query by stripping diacritics, lowercasing,
 * removing apostrophes, and collapsing punctuation/whitespace into single spaces.
 */
export function normalizeSearchText(text: string): string {
  return text
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .replace(/['’`]/g, '')
    .replace(/[^a-z0-9]+/g, ' ')
    .trim();
}

function scoreCandidate(
  normCandidate: string,
  normQuery: string,
  tokens: string[],
): number | null {
  if (!normCandidate || !normQuery) {
    return null;
  }
  if (normCandidate === normQuery) {
    return 0;
  }
  if (normCandidate.startsWith(normQuery)) {
    return 1;
  }
  const words = normCandidate.split(' ');
  if (
    tokens.length > 0 &&
    tokens.every((tok) => words.some((word) => word.startsWith(tok)))
  ) {
    return 2;
  }
  if (normCandidate.includes(normQuery)) {
    return 3;
  }
  if (
    tokens.length > 0 &&
    tokens.every((tok) => normCandidate.includes(tok))
  ) {
    return 4;
  }
  return null;
}

/**
 * Searches and relevance-ranks KRCG cards by name, printed name, aliases, or card ID.
 */
export function searchCards(
  allCards: KrcgCard[],
  rawQuery: string,
  limit = 50,
): { matches: KrcgCard[]; totalMatches: number } {
  const trimmed = rawQuery.trim();
  if (!trimmed) {
    return {
      matches: allCards.slice(0, limit),
      totalMatches: allCards.length,
    };
  }

  const rawLower = trimmed.toLowerCase();
  const normQuery = normalizeSearchText(trimmed);
  const tokens = normQuery ? normQuery.split(' ') : [];

  const scored: Array<{ card: KrcgCard; tier: number }> = [];

  for (const card of allCards) {
    let bestTier: number | null = null;

    if (card.id.toLowerCase() === rawLower) {
      bestTier = 0;
    } else if (card.id.toLowerCase().includes(rawLower)) {
      bestTier = 4;
    }

    if (normQuery) {
      const candidates: Array<string | undefined> = [
        card.name,
        card.printedName,
        ...(card.searchAliases ?? []),
        ...(card.i18n ? Object.values(card.i18n).map((entry) => entry.name) : []),
      ];
      for (const candidate of candidates) {
        if (!candidate) {
          continue;
        }
        const normCandidate = normalizeSearchText(candidate);
        const tier = scoreCandidate(normCandidate, normQuery, tokens);
        if (tier !== null && (bestTier === null || tier < bestTier)) {
          bestTier = tier;
          if (bestTier === 0) {
            break;
          }
        }
      }
    }

    if (bestTier !== null) {
      scored.push({ card, tier: bestTier });
    }
  }

  scored.sort((a, b) => {
    if (a.tier !== b.tier) {
      return a.tier - b.tier;
    }
    if (a.card.name.length !== b.card.name.length) {
      return a.card.name.length - b.card.name.length;
    }
    return a.card.name.localeCompare(b.card.name);
  });

  return {
    matches: scored.slice(0, limit).map((item) => item.card),
    totalMatches: scored.length,
  };
}
