import { describe, expect, it } from 'vitest';

import type { KrcgCard } from '../types/protocol';
import { normalizeSearchText, searchCards } from './cardSearch';

function makeCard(id: string, name: string, searchAliases?: string[]): KrcgCard {
  return {
    id,
    name,
    url: `https://static.krcg.org/card/${id}.jpg`,
    types: ['Action'],
    ...(searchAliases ? { searchAliases } : {}),
  };
}

describe('cardSearch', () => {
  it('normalizes diacritics, apostrophes, and punctuation consistently', () => {
    expect(normalizeSearchText('François Villon')).toBe('francois villon');
    expect(normalizeSearchText("Bum's Rush")).toBe('bums rush');
    expect(normalizeSearchText('.44 Magnum')).toBe('44 magnum');
  });

  it('matches multi-word partial queries, diacritics, apostrophes, punctuation, and aliases', () => {
    const cards: KrcgCard[] = [
      makeCard('100845', 'Govern the Unaligned'),
      makeCard('200478', 'François Villon'),
      makeCard('100255', "Bum's Rush"),
      makeCard('100001', '.44 Magnum'),
      makeCard('101321', 'Obedience', ['Obedience [G1]', 'Old Obedience Variant']),
    ];

    expect(searchCards(cards, 'govern unaligned').matches.map((c) => c.id)).toEqual(['100845']);
    expect(searchCards(cards, 'francois').matches.map((c) => c.id)).toEqual(['200478']);
    expect(searchCards(cards, 'bums rush').matches.map((c) => c.id)).toEqual(['100255']);
    expect(searchCards(cards, '44 magnum').matches.map((c) => c.id)).toEqual(['100001']);
    expect(searchCards(cards, 'old obedience').matches.map((c) => c.id)).toEqual(['101321']);
    expect(searchCards(cards, '100845').matches.map((c) => c.id)).toEqual(['100845']);
  });

  it('ranks exact and prefix matches ahead of > 50 alphabetical substring matches', () => {
    const filler: KrcgCard[] = Array.from({ length: 60 }, (_, idx) =>
      makeCard(`9000${idx}`, `Aaron's Blood Test ${idx}`),
    );
    const exact = makeCard('100199', 'Blood Doll');
    const cards = [...filler, exact].sort((a, b) => a.name.localeCompare(b.name));

    const result = searchCards(cards, 'blood doll', 10);
    expect(result.matches[0]?.id).toBe('100199');
    expect(result.totalMatches).toBe(1);

    const prefixResult = searchCards(cards, 'blood', 10);
    expect(prefixResult.matches[0]?.id).toBe('100199');
    expect(prefixResult.totalMatches).toBe(61);
  });
});
