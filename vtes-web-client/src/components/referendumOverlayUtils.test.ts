import { describe, expect, it } from 'vitest';

import type {
  ClientEntity,
  ClientPlayer,
  ClientReferendum,
  KrcgCard,
} from '../types/protocol';
import { buildReferendumTally } from './referendumOverlayUtils';

const PLAYERS: Record<string, ClientPlayer> = {
  p1: {
    id: 'p1',
    attributes: { name: 'Alice' },
    cryptCount: 8,
    libraryCount: 40,
    handCount: 7,
  },
  p2: {
    id: 'p2',
    attributes: { name: 'Bob' },
    cryptCount: 8,
    libraryCount: 40,
    handCount: 7,
  },
};

const ENTITIES: Record<string, ClientEntity> = {
  v1: {
    id: 'v1',
    type: 'CARD',
    cardId: '200001',
    region: 'READY',
    controllerId: 'p1',
    attributes: {},
  },
  v2: {
    id: 'v2',
    type: 'CARD',
    cardId: '200002',
    region: 'READY',
    controllerId: 'p2',
    attributes: {},
  },
};

const CARDS: Record<string, KrcgCard> = {
  '200001': {
    id: '200001',
    name: 'Anson',
    types: ['Vampire'],
    url: 'https://static.krcg.org/card/anson.jpg',
  },
  '200002': {
    id: '200002',
    name: 'Victoria Ash',
    types: ['Vampire'],
    url: 'https://static.krcg.org/card/victoriaash.jpg',
  },
};

function baseReferendum(overrides: Partial<ClientReferendum> = {}): ClientReferendum {
  return {
    id: 'ref-1',
    referendumDefinitionId: 'kine_resources_contested',
    state: 'POLLING',
    callingPlayerId: 'p1',
    consecutivePasses: 0,
    castVotesFor: 0,
    castVotesAgainst: 0,
    priscusVotesFor: 0,
    priscusVotesAgainst: 0,
    effectiveVotesFor: 0,
    effectiveVotesAgainst: 0,
    ballotsFor: 0,
    ballotsAgainst: 0,
    passedBy: 0,
    edgeBurned: false,
    castVotes: [],
    castBallots: [],
    ...overrides,
  };
}

describe('referendumOverlayUtils', () => {
  it('returns zero totals and empty voter lists when no votes have been cast', () => {
    const tally = buildReferendumTally(baseReferendum(), PLAYERS, ENTITIES, CARDS);
    expect(tally).toEqual({
      inFavor: { total: 0, voters: [] },
      against: { total: 0, voters: [] },
    });
  });

  it('aggregates minion, player, edge, priscus block, and ballot voters by side', () => {
    const tally = buildReferendumTally(
      baseReferendum({
        effectiveVotesFor: 6,
        effectiveVotesAgainst: 3,
        priscusVotesFor: 3,
        edgeBurned: true,
        castVotes: [
          { kind: 'MINION', sourceId: 'v1', playerId: 'p1', side: 'FOR', amount: 2 },
          { kind: 'EDGE', sourceId: 'p1', playerId: 'p1', side: 'FOR', amount: 1 },
          { kind: 'MINION', sourceId: 'v2', playerId: 'p2', side: 'AGAINST', amount: 2 },
          { kind: 'PLAYER', sourceId: 'p2', playerId: 'p2', side: 'AGAINST', amount: 1 },
        ],
        castBallots: [{ minionId: 'v1', playerId: 'p1', side: 'FOR' }],
      }),
      PLAYERS,
      ENTITIES,
      CARDS,
    );

    expect(tally.inFavor.total).toBe(6);
    expect(tally.inFavor.voters).toEqual([
      {
        key: 'vote-0-MINION-v1-FOR',
        label: 'Anson',
        playerName: 'Alice',
        amountLabel: '+2',
        entityId: 'v1',
      },
      {
        key: 'vote-1-EDGE-p1-FOR',
        label: 'The Edge',
        playerName: 'Alice',
        amountLabel: '+1',
        entityId: null,
      },
      {
        key: 'priscus-block-for',
        label: 'Priscus Block',
        playerName: null,
        amountLabel: '+3',
        entityId: null,
      },
      {
        key: 'ballot-0-v1-FOR',
        label: 'Anson',
        playerName: 'Alice',
        amountLabel: 'Ballot',
        entityId: 'v1',
      },
    ]);

    expect(tally.against.total).toBe(3);
    expect(tally.against.voters).toEqual([
      {
        key: 'vote-2-MINION-v2-AGAINST',
        label: 'Victoria Ash',
        playerName: 'Bob',
        amountLabel: '+2',
        entityId: 'v2',
      },
      {
        key: 'vote-3-PLAYER-p2-AGAINST',
        label: 'Bob',
        playerName: null,
        amountLabel: '+1',
        entityId: null,
      },
    ]);
  });
});
