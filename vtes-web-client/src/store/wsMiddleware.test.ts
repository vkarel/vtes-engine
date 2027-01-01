import { configureStore } from '@reduxjs/toolkit';
import { afterEach, describe, expect, it, vi } from 'vitest';

import gameReducer from './gameSlice';
import {
  connectWs,
  createWsMiddleware,
  disconnectWs,
  WS_CLOSE_SUPERSEDED,
  type WebSocketLike,
} from './wsMiddleware';

class FakeSocket implements WebSocketLike {
  readyState = 0;
  sent: string[] = [];
  closedWith: { code?: number; reason?: string } | null = null;
  onopen: ((event: unknown) => void) | null = null;
  onmessage: ((event: { data: string }) => void) | null = null;
  onerror: ((event: unknown) => void) | null = null;
  onclose: ((event: { code?: number; reason?: string }) => void) | null = null;

  send(data: string): void {
    this.sent.push(data);
  }

  close(code?: number, reason?: string): void {
    this.readyState = 3;
    this.closedWith = { code, reason };
    this.onclose?.({ code, reason });
  }

  simulateOpen(): void {
    this.readyState = 1;
    this.onopen?.({});
  }

  simulateUnexpectedClose(code = 1006, reason = 'Network dropped'): void {
    this.readyState = 3;
    this.onclose?.({ code, reason });
  }
}

afterEach(() => {
  vi.useRealTimers();
});

function createTestStore(sockets: FakeSocket[]) {
  const middleware = createWsMiddleware(
    () => {
      const sock = new FakeSocket();
      sockets.push(sock);
      return sock;
    },
    {
      pingIntervalMs: 1_000,
      pongTimeoutMs: 500,
      reconnectBaseDelayMs: 200,
      reconnectMaxDelayMs: 1_000,
      jitterRatio: 0,
    },
  );
  return configureStore({
    reducer: { game: gameReducer },
    middleware: (getDefault) => getDefault().concat(middleware),
  });
}

describe('wsMiddleware auto-reconnect & liveness', () => {
  it('reconnects with exponential backoff on unexpected close and re-subscribes to game', () => {
    vi.useFakeTimers();
    const sockets: FakeSocket[] = [];
    const store = createTestStore(sockets);

    store.dispatch(
      connectWs({
        wsUrl: 'ws://localhost:8080/ws',
        playerExternalId: 'player-1',
        gameId: 'game-42',
      }),
    );
    expect(sockets).toHaveLength(1);
    sockets[0].simulateOpen();
    expect(store.getState().game.connectionStatus).toBe('connected');
    expect(sockets[0].sent.some((s) => s.includes('"SUBSCRIBE_GAME"') && s.includes('game-42'))).toBe(
      true,
    );

    // Unexpected network drop -> enters reconnecting state and retries after 200ms
    sockets[0].simulateUnexpectedClose(1006, 'Connection lost');
    expect(store.getState().game.reconnecting).toBe(true);
    expect(store.getState().game.reconnectAttempt).toBe(1);

    vi.advanceTimersByTime(200);
    expect(sockets).toHaveLength(2);
    expect(store.getState().game.connectionStatus).toBe('connecting');

    sockets[1].simulateOpen();
    expect(store.getState().game.connectionStatus).toBe('connected');
    expect(store.getState().game.reconnecting).toBe(false);
    expect(store.getState().game.reconnectAttempt).toBe(0);
    expect(sockets[1].sent.some((s) => s.includes('"SUBSCRIBE_GAME"') && s.includes('game-42'))).toBe(
      true,
    );
  });

  it('does not auto-reconnect when superseded (4001) or explicitly disconnected', () => {
    vi.useFakeTimers();
    const sockets: FakeSocket[] = [];
    const store = createTestStore(sockets);

    store.dispatch(
      connectWs({
        wsUrl: 'ws://localhost:8080/ws',
        playerExternalId: 'player-1',
        gameId: 'game-42',
      }),
    );
    sockets[0].simulateOpen();

    sockets[0].simulateUnexpectedClose(WS_CLOSE_SUPERSEDED, 'Superseded by newer connection');
    expect(store.getState().game.superseded).toBe(true);
    expect(store.getState().game.reconnecting).toBe(false);

    vi.advanceTimersByTime(5_000);
    expect(sockets).toHaveLength(1);

    // Reconnect manually, then explicit disconnectWs must also stay disconnected
    store.dispatch(
      connectWs({
        wsUrl: 'ws://localhost:8080/ws',
        playerExternalId: 'player-1',
        gameId: 'game-42',
      }),
    );
    expect(sockets).toHaveLength(2);
    sockets[1].simulateOpen();
    store.dispatch(disconnectWs());
    vi.advanceTimersByTime(5_000);
    expect(sockets).toHaveLength(2);
  });

  it('closes dead socket on PING timeout and triggers auto-reconnect', () => {
    vi.useFakeTimers();
    const sockets: FakeSocket[] = [];
    const store = createTestStore(sockets);

    store.dispatch(
      connectWs({
        wsUrl: 'ws://localhost:8080/ws',
        playerExternalId: 'player-1',
        gameId: 'game-42',
      }),
    );
    sockets[0].simulateOpen();

    // After 1000ms PING is sent; after 500ms without PONG socket closes and schedules reconnect
    vi.advanceTimersByTime(1_500);
    expect(sockets[0].closedWith?.code).toBe(4000);
    expect(store.getState().game.reconnecting).toBe(true);

    vi.advanceTimersByTime(200);
    expect(sockets).toHaveLength(2);
  });
});
