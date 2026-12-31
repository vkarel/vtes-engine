import { describe, expect, it } from 'vitest';

import type { ClientActionEffect, ClientEntity, ClientPlayer, KrcgCard } from '../types/protocol';
import {
  buildChooseGameActionCommand,
  resolveEffectLabel,
  resolveEntityCard,
  resolveEntityName,
  resolvePlayerName,
} from './entityLookupUtils';

describe('entityLookupUtils', () => {
  const playersById: Record<string, ClientPlayer> = {
    '11111111-1111-1111-1111-111111111111': {
      id: '11111111-1111-1111-1111-111111111111',
      attributes: { name: 'Alice' },
      cryptCount: 12,
      libraryCount: 60,
      handCount: 7,
    },
    '22222222-2222-2222-2222-222222222222': {
      id: '22222222-2222-2222-2222-222222222222',
      attributes: { playerName: 'Bob' },
      cryptCount: 12,
      libraryCount: 60,
      handCount: 7,
    },
  };

  const cardsById: Record<string, KrcgCard> = {
    '100845': {
      id: '100845',
      name: 'Govern the Unaligned',
      types: ['Action'],
      url: 'https://static.krcg.org/card/governtheunaligned.jpg',
    },
  };

  const entitiesById: Record<string, ClientEntity> = {
    ent1: {
      id: 'ent1',
      type: 'CARD',
      region: 'HAND',
      cardId: '100845',
    },
    ent2: {
      id: 'ent2',
      type: 'MINION',
      region: 'READY',
    },
  };

  it('resolves player names from name, playerName, or UUID prefix', () => {
    expect(resolvePlayerName(null, playersById)).toBeNull();
    expect(resolvePlayerName('11111111-1111-1111-1111-111111111111', playersById)).toBe('Alice');
    expect(resolvePlayerName('22222222-2222-2222-2222-222222222222', playersById)).toBe('Bob');
    expect(resolvePlayerName('abcdef12-3456-7890-abcd-ef1234567890', playersById)).toBe('abcdef12');
  });

  it('resolves entity cards, names, and effect labels', () => {
    expect(resolveEntityCard(null, entitiesById, cardsById)).toEqual({
      entity: null,
      card: null,
      label: null,
    });
    expect(resolveEntityName('ent1', entitiesById, cardsById)).toBe('Govern the Unaligned');
    expect(resolveEntityName('ent2', entitiesById, cardsById)).toBe('MINION');

    const effect: ClientActionEffect = {
      id: 'eff1',
      actionEffectDefinitionId: '100845_eff',
      effectKind: 'MODIFIER',
      sourceCardId: 'ent1',
      index: 0,
      blockAttempt: 0,
      limitedBleed: false,
    };
    const resolved = resolveEffectLabel(effect, entitiesById, cardsById);
    expect(resolved.label).toBe('Govern the Unaligned');
    expect(resolved.entity?.id).toBe('ent1');
  });

  it('builds CHOOSE_GAME_ACTION commands omitting empty optional IDs', () => {
    expect(
      buildChooseGameActionCommand('g1', 'p1', {
        actionId: 'standard_bleed',
        subjectId: 'm1',
        providerId: null,
      }),
    ).toEqual({
      type: 'CHOOSE_GAME_ACTION',
      gameId: 'g1',
      playerId: 'p1',
      actionId: 'standard_bleed',
      subjectId: 'm1',
    });

    expect(
      buildChooseGameActionCommand('g1', 'p1', {
        actionId: '100845',
        subjectId: 'm1',
        providerId: 'c1',
      }),
    ).toEqual({
      type: 'CHOOSE_GAME_ACTION',
      gameId: 'g1',
      playerId: 'p1',
      actionId: '100845',
      subjectId: 'm1',
      providerId: 'c1',
    });
  });
});
