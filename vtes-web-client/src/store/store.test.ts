import { afterEach, describe, expect, it, vi } from 'vitest';

import {
  DEFAULT_KRCG_DATA_URL,
  loadKrcgCards,
  normalizeKrcgCatalog,
  selectCardById,
  selectCardImageUrl,
} from './cardsSlice';
import { applyGameState, selectEntity } from './gameSlice';
import { createAppStore } from './index';
import { connectWs, sendGameMessage, type WebSocketLike } from './wsMiddleware';
import type { GameStateMessage } from '../types/protocol';

afterEach(() => {
  vi.restoreAllMocks();
});

class FakeWebSocket implements WebSocketLike {
  readonly url: string;
  readyState = 0;
  sent: string[] = [];
  closed = false;
  onopen: ((event: unknown) => void) | null = null;
  onmessage: ((event: { data: string }) => void) | null = null;
  onerror: ((event: unknown) => void) | null = null;
  onclose: ((event: { code?: number; reason?: string }) => void) | null = null;

  constructor(url: string) {
    this.url = url;
  }

  send(data: string): void {
    this.sent.push(data);
  }

  close(_code?: number, reason?: string): void {
    this.closed = true;
    this.readyState = 3;
    this.onclose?.({ code: 1000, reason });
  }

  simulateOpen(): void {
    this.readyState = 1;
    this.onopen?.({});
  }

  simulateMessage(payload: unknown): void {
    this.onmessage?.({ data: JSON.stringify(payload) });
  }
}

describe('cardsSlice (KRCG database)', () => {
  it('normalizes KRCG cards by string cardId and resolves image URLs', async () => {
    const normalized = normalizeKrcgCatalog([
      {
        id: 201557,
        name: 'Aching Beauty',
        url: 'https://static.krcg.org/card/achingbeauty.jpg',
        types: ['Vampire'],
        clans: ['Toreador'],
        capacity: 7,
        disciplines: ['AUS', 'CEL', 'PRE'],
      },
      {
        id: 100845,
        name: 'Govern the Unaligned',
        url: 'https://static.krcg.org/card/governtheunaligned.jpg',
        types: ['Action'],
      },
    ]);

    expect(normalized['201557']?.name).toBe('Aching Beauty');
    expect(normalized['100845']?.url).toBe('https://static.krcg.org/card/governtheunaligned.jpg');

    const fetchSpy = vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      json: async () => [
        {
          id: 201557,
          name: 'Aching Beauty',
          url: 'https://static.krcg.org/card/achingbeauty.jpg',
          types: ['Vampire'],
        },
      ],
    } as Response);

    const store = createAppStore();
    await store.dispatch(loadKrcgCards(undefined));

    expect(fetchSpy).toHaveBeenCalledWith(DEFAULT_KRCG_DATA_URL);
    expect(store.getState().cards.status).toBe('loaded');
    expect(store.getState().cards.count).toBe(1);
    expect(selectCardById(store.getState(), '201557')?.name).toBe('Aching Beauty');
    expect(selectCardImageUrl(store.getState(), '201557')).toBe(
      'https://static.krcg.org/card/achingbeauty.jpg',
    );
  });

  it('captures fetch error state cleanly when KRCG catalog request fails', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: false,
      status: 503,
    } as Response);

    const store = createAppStore();
    await store.dispatch(loadKrcgCards('https://example.test/vtes.json'));

    expect(store.getState().cards.status).toBe('failed');
    expect(store.getState().cards.error).toContain('HTTP 503');
  });
});

describe('gameSlice & wsMiddleware', () => {
  it('hydrates ALL state, merges DIRTY deltas, and clears removed entities', () => {
    const store = createAppStore();
    const gameId = '00000000-0000-0000-0000-000000000001';
    const aliceId = '00000000-0000-0000-0000-000000000010';
    const cardEntityId = '00000000-0000-0000-0000-000000000100';

    const allMessage: GameStateMessage = {
      type: 'GAME_STATE',
      gameId,
      playerId: aliceId,
      sequence: 0,
      state: {
        mode: 'ALL',
        game: {
          id: gameId,
          activePlayerId: aliceId,
          impulsePlayerId: aliceId,
          attributes: { round: '1', phase: 'MINION' },
        },
        players: [
          {
            id: aliceId,
            attributes: { playerName: 'Alice', pool: '30' },
            cryptCount: 12,
            libraryCount: 60,
            handCount: 7,
            possibleGameActions: [{ actionId: 'end_phase', subjectId: aliceId }],
          },
        ],
        entities: [
          {
            id: cardEntityId,
            type: 'CARD',
            region: 'HAND',
            controllerId: aliceId,
            cardId: '100845',
          },
        ],
      },
    };

    store.dispatch(applyGameState(allMessage));
    store.dispatch(selectEntity(cardEntityId));

    expect(store.getState().game.lastSequence).toBe(0);
    expect(store.getState().game.game?.activePlayerId).toBe(aliceId);
    expect(store.getState().game.entitiesById[cardEntityId]?.cardId).toBe('100845');
    expect(store.getState().game.selectedEntityId).toBe(cardEntityId);

    // Outdated duplicate DIRTY update should be ignored
    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 0,
        state: {
          mode: 'DIRTY',
          removedEntityIds: [cardEntityId],
        },
      }),
    );
    expect(store.getState().game.entitiesById[cardEntityId]).toBeDefined();

    // Valid DIRTY delta increments sequence and removes entity
    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 1,
        state: {
          mode: 'DIRTY',
          removedEntityIds: [cardEntityId],
        },
      }),
    );
    expect(store.getState().game.lastSequence).toBe(1);
    expect(store.getState().game.entitiesById[cardEntityId]).toBeUndefined();
    expect(store.getState().game.selectedEntityId).toBeNull();
  });

  it('connects WebSocket with playerId, tags correlationId, and auto-resyncs on sequence gap', () => {
    const sockets: FakeWebSocket[] = [];
    const store = createAppStore((url) => {
      const ws = new FakeWebSocket(url);
      sockets.push(ws);
      return ws;
    });

    const gameId = '00000000-0000-0000-0000-000000000001';
    const playerExternalId = '00000000-0000-0000-0000-000000000099';
    const playerEntityId = '00000000-0000-0000-0000-000000000010';

    store.dispatch(
      connectWs({
        wsUrl: 'ws://localhost:8080/ws',
        playerExternalId,
        gameId,
      }),
    );

    expect(sockets).toHaveLength(1);
    expect(sockets[0].url).toBe(`ws://localhost:8080/ws?playerId=${playerExternalId}`);

    sockets[0].simulateOpen();
    expect(store.getState().game.connectionStatus).toBe('connected');
    expect(sockets[0].sent).toHaveLength(1);

    const subFrame = JSON.parse(sockets[0].sent[0]) as Record<string, unknown>;
    expect(subFrame.type).toBe('SUBSCRIBE_GAME');
    expect(subFrame.gameId).toBe(gameId);
    expect(subFrame.correlationId).toMatch(/^[0-9a-f]{32}$/);

    // Initial ALL snapshot (seq 0)
    sockets[0].simulateMessage({
      type: 'GAME_STATE',
      gameId,
      playerId: playerEntityId,
      sequence: 0,
      state: { mode: 'ALL', players: [], entities: [] },
    });
    expect(store.getState().game.needsResync).toBe(false);

    // Skipped sequence (0 -> 2) triggers automatic SUBSCRIBE_GAME resync
    sockets[0].simulateMessage({
      type: 'GAME_STATE',
      gameId,
      playerId: playerEntityId,
      sequence: 2,
      state: { mode: 'DIRTY', players: [], entities: [] },
    });
    expect(sockets[0].sent).toHaveLength(2);
    const resyncFrame = JSON.parse(sockets[0].sent[1]) as Record<string, unknown>;
    expect(resyncFrame.type).toBe('SUBSCRIBE_GAME');

    // Outbound command carries 32-char hex correlationId
    store.dispatch(
      sendGameMessage({
        type: 'PASS_ACTION_IMPULSE',
        gameId,
        playerId: playerEntityId,
      }),
    );
    expect(sockets[0].sent).toHaveLength(3);
    const cmdFrame = JSON.parse(sockets[0].sent[2]) as Record<string, unknown>;
    expect(cmdFrame.type).toBe('PASS_ACTION_IMPULSE');
    expect(cmdFrame.correlationId).toMatch(/^[0-9a-f]{32}$/);

    // Server ERROR frame stored on Redux state
    sockets[0].simulateMessage({
      type: 'ERROR',
      code: 'INVALID_MESSAGE',
      message: 'Not impulse holder',
      gameId,
    });
    expect(store.getState().game.lastError?.code).toBe('INVALID_MESSAGE');
  });
});
