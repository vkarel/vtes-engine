import { createAction, type Middleware } from '@reduxjs/toolkit';

import {
  WsFrameTypes,
  type ClientWsFrame,
  type OutboundGameplayCommand,
  type ServerWsFrame,
} from '../types/protocol';
import {
  applyGameState,
  wsConnected,
  wsConnecting,
  wsDisconnected,
  wsErrorReceived,
  wsSubscriptionRequested,
  type GameUiState,
} from './gameSlice';

export interface WebSocketLike {
  readonly readyState: number;
  onopen: ((event: unknown) => void) | null;
  onmessage: ((event: { data: string }) => void) | null;
  onerror: ((event: unknown) => void) | null;
  onclose: ((event: { code?: number; reason?: string }) => void) | null;
  send(data: string): void;
  close(code?: number, reason?: string): void;
}

export type WebSocketFactory = (url: string) => WebSocketLike;

const WS_READY_OPEN = 1;
const PING_INTERVAL_MS = 25_000;

export const connectWs = createAction<{
  wsUrl: string;
  playerExternalId: string;
  gameId?: string;
  asSpectator?: boolean;
}>('ws/connect');

export const disconnectWs = createAction('ws/disconnect');

export const subscribeGame = createAction<{
  gameId: string;
  asSpectator?: boolean;
}>('ws/subscribeGame');

export const unsubscribeGame = createAction<{
  gameId: string;
}>('ws/unsubscribeGame');

export const sendGameMessage = createAction<OutboundGameplayCommand>('ws/sendGameMessage');

export function newCorrelationId(): string {
  const randomUuid = globalThis.crypto?.randomUUID?.();
  if (randomUuid) {
    return randomUuid.replaceAll('-', '');
  }
  return `${Date.now().toString(16)}${Math.random().toString(16).slice(2)}`.slice(0, 32).padEnd(32, '0');
}

export function resolveWsBaseUrl(baseUrl: string): string {
  const trimmed = baseUrl.trim().replace(/\/+$/, '');
  if (trimmed.startsWith('/') && globalThis.location?.host) {
    const scheme = globalThis.location.protocol === 'https:' ? 'wss:' : 'ws:';
    return `${scheme}//${globalThis.location.host}${trimmed}`;
  }
  return trimmed;
}

function buildWsUrl(baseUrl: string, playerExternalId: string): string {
  const resolved = resolveWsBaseUrl(baseUrl);
  const separator = resolved.includes('?') ? '&' : '?';
  return `${resolved}${separator}playerId=${encodeURIComponent(playerExternalId)}`;
}

const defaultWebSocketFactory: WebSocketFactory = (url) => {
  return new WebSocket(url) as unknown as WebSocketLike;
};

/**
 * Redux middleware bridging client WebSocket communication with {@code vtes-frontend} and keeping
 * {@code gameSlice} synchronized across initial {@code ALL} and incremental {@code DIRTY} updates.
 */
export function createWsMiddleware(
  wsFactory: WebSocketFactory = defaultWebSocketFactory,
): Middleware<object, { game: GameUiState }> {
  let socket: WebSocketLike | null = null;
  let pingTimer: ReturnType<typeof globalThis.setInterval> | null = null;

  const stopPing = (): void => {
    if (pingTimer !== null) {
      globalThis.clearInterval(pingTimer);
      pingTimer = null;
    }
  };

  const sendFrame = (frame: ClientWsFrame): boolean => {
    if (!socket || socket.readyState !== WS_READY_OPEN) {
      return false;
    }
    const tagged: ClientWsFrame = frame.correlationId
      ? frame
      : { ...frame, correlationId: newCorrelationId() };
    socket.send(JSON.stringify(tagged));
    return true;
  };

  return (storeApi) => (next) => (action) => {
    if (connectWs.match(action)) {
      stopPing();
      if (socket) {
        socket.onopen = null;
        socket.onmessage = null;
        socket.onerror = null;
        socket.onclose = null;
        socket.close(1000, 'Reconnecting');
        socket = null;
      }

      next(wsConnecting(action.payload));
      const targetUrl = buildWsUrl(action.payload.wsUrl, action.payload.playerExternalId);
      const currentSocket = wsFactory(targetUrl);
      socket = currentSocket;

      currentSocket.onopen = () => {
        if (socket !== currentSocket) {
          return;
        }
        storeApi.dispatch(wsConnected());
        if (action.payload.gameId) {
          storeApi.dispatch(
            subscribeGame({
              gameId: action.payload.gameId,
              asSpectator: action.payload.asSpectator,
            }),
          );
        }
        stopPing();
        pingTimer = globalThis.setInterval(() => {
          sendFrame({ type: WsFrameTypes.PING, timestamp: Date.now() });
        }, PING_INTERVAL_MS);
      };

      currentSocket.onmessage = (event) => {
        if (socket !== currentSocket) {
          return;
        }
        let parsed: ServerWsFrame;
        try {
          parsed = JSON.parse(event.data) as ServerWsFrame;
        } catch {
          return;
        }

        if (parsed.type === 'GAME_STATE') {
          storeApi.dispatch(applyGameState(parsed));
          const updatedState = storeApi.getState().game;
          if (updatedState.needsResync && updatedState.subscribedGameId) {
            storeApi.dispatch(
              subscribeGame({
                gameId: updatedState.subscribedGameId,
                asSpectator: updatedState.asSpectator,
              }),
            );
          }
        } else if (parsed.type === WsFrameTypes.ERROR) {
          storeApi.dispatch(wsErrorReceived(parsed));
        }
      };

      currentSocket.onerror = () => {
        if (socket !== currentSocket) {
          return;
        }
        storeApi.dispatch(
          wsErrorReceived({
            type: WsFrameTypes.ERROR,
            code: 'WS_TRANSPORT_ERROR',
            message: 'WebSocket connection error',
            gameId: storeApi.getState().game.subscribedGameId,
          }),
        );
      };

      currentSocket.onclose = (closeEvent) => {
        if (socket !== currentSocket) {
          return;
        }
        stopPing();
        socket = null;
        storeApi.dispatch(wsDisconnected({ reason: closeEvent?.reason }));
      };

      return action;
    }

    if (disconnectWs.match(action)) {
      stopPing();
      if (socket) {
        const closing = socket;
        socket = null;
        closing.close(1000, 'Client disconnected');
      }
      storeApi.dispatch(wsDisconnected({ reason: 'Client disconnected' }));
      return action;
    }

    if (subscribeGame.match(action)) {
      const sent = sendFrame({
        type: WsFrameTypes.SUBSCRIBE_GAME,
        gameId: action.payload.gameId,
        asSpectator: Boolean(action.payload.asSpectator),
      });
      if (sent) {
        storeApi.dispatch(wsSubscriptionRequested(action.payload));
      }
      return action;
    }

    if (unsubscribeGame.match(action)) {
      sendFrame({
        type: WsFrameTypes.UNSUBSCRIBE_GAME,
        gameId: action.payload.gameId,
      });
      return action;
    }

    if (sendGameMessage.match(action)) {
      const sent = sendFrame(action.payload);
      if (!sent) {
        storeApi.dispatch(
          wsErrorReceived({
            type: WsFrameTypes.ERROR,
            code: 'WS_NOT_CONNECTED',
            message: 'Cannot send command while WebSocket is disconnected',
            gameId: action.payload.gameId,
          }),
        );
      }
      return action;
    }

    return next(action);
  };
}
