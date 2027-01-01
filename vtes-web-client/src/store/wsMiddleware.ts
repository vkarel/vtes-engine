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
  wsReconnecting,
  wsSubscriptionRequested,
  wsSuperseded,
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

export interface WsMiddlewareOptions {
  pingIntervalMs?: number;
  pongTimeoutMs?: number;
  reconnectBaseDelayMs?: number;
  reconnectMaxDelayMs?: number;
  jitterRatio?: number;
}

const WS_READY_OPEN = 1;
export const WS_CLOSE_NORMAL = 1000;
export const WS_CLOSE_SUPERSEDED = 4001;
const DEFAULT_PING_INTERVAL_MS = 25_000;
const DEFAULT_PONG_TIMEOUT_MS = 10_000;
const DEFAULT_RECONNECT_BASE_DELAY_MS = 1_000;
const DEFAULT_RECONNECT_MAX_DELAY_MS = 15_000;
const DEFAULT_JITTER_RATIO = 0.2;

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
 * Redux middleware bridging client WebSocket communication with {@code vtes-frontend}, supporting
 * exponential-backoff auto-reconnection on unexpected drops, dead-socket PING/PONG timeouts,
 * superseded-session suppression ({@code 4001}), and automatic game re-subscription.
 */
export function createWsMiddleware(
  wsFactory: WebSocketFactory = defaultWebSocketFactory,
  options: WsMiddlewareOptions = {},
): Middleware<object, { game: GameUiState }> {
  const pingIntervalMs = options.pingIntervalMs ?? DEFAULT_PING_INTERVAL_MS;
  const pongTimeoutMs = options.pongTimeoutMs ?? DEFAULT_PONG_TIMEOUT_MS;
  const reconnectBaseDelayMs = options.reconnectBaseDelayMs ?? DEFAULT_RECONNECT_BASE_DELAY_MS;
  const reconnectMaxDelayMs = options.reconnectMaxDelayMs ?? DEFAULT_RECONNECT_MAX_DELAY_MS;
  const jitterRatio = options.jitterRatio ?? DEFAULT_JITTER_RATIO;

  let socket: WebSocketLike | null = null;
  let pingTimer: ReturnType<typeof globalThis.setInterval> | null = null;
  let pongTimer: ReturnType<typeof globalThis.setTimeout> | null = null;
  let reconnectTimer: ReturnType<typeof globalThis.setTimeout> | null = null;
  let reconnectAttempt = 0;
  let intentionalDisconnect = false;
  let lastConnectConfig: {
    wsUrl: string;
    playerExternalId: string;
    gameId?: string;
    asSpectator?: boolean;
  } | null = null;
  let onlineListenerBound = false;

  const stopPing = (): void => {
    if (pingTimer !== null) {
      globalThis.clearInterval(pingTimer);
      pingTimer = null;
    }
    if (pongTimer !== null) {
      globalThis.clearTimeout(pongTimer);
      pongTimer = null;
    }
  };

  const stopReconnect = (): void => {
    if (reconnectTimer !== null) {
      globalThis.clearTimeout(reconnectTimer);
      reconnectTimer = null;
    }
  };

  const computeBackoffDelay = (attempt: number): number => {
    const exp = Math.min(reconnectMaxDelayMs, reconnectBaseDelayMs * 2 ** Math.max(0, attempt - 1));
    if (jitterRatio <= 0) {
      return exp;
    }
    const spread = exp * jitterRatio;
    return Math.max(50, Math.round(exp + (Math.random() * 2 - 1) * spread));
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

  return (storeApi) => (next) => {
    const openConnection = (
      config: {
        wsUrl: string;
        playerExternalId: string;
        gameId?: string;
        asSpectator?: boolean;
      },
      dispatchConnecting: boolean,
    ): void => {
      stopPing();
      stopReconnect();
      if (socket) {
        socket.onopen = null;
        socket.onmessage = null;
        socket.onerror = null;
        socket.onclose = null;
        socket.close(WS_CLOSE_NORMAL, 'Reconnecting');
        socket = null;
      }

      if (dispatchConnecting) {
        next(wsConnecting(config));
      } else {
        storeApi.dispatch(wsConnecting(config));
      }

      const targetUrl = buildWsUrl(config.wsUrl, config.playerExternalId);
      const currentSocket = wsFactory(targetUrl);
      socket = currentSocket;

      currentSocket.onopen = () => {
        if (socket !== currentSocket) {
          return;
        }
        reconnectAttempt = 0;
        storeApi.dispatch(wsConnected());
        const targetGameId = config.gameId ?? storeApi.getState().game.subscribedGameId ?? undefined;
        const targetSpectator = config.asSpectator ?? storeApi.getState().game.asSpectator;
        if (targetGameId) {
          storeApi.dispatch(
            subscribeGame({
              gameId: targetGameId,
              asSpectator: targetSpectator,
            }),
          );
        }
        stopPing();
        pingTimer = globalThis.setInterval(() => {
          if (socket !== currentSocket) {
            return;
          }
          if (sendFrame({ type: WsFrameTypes.PING, timestamp: Date.now() })) {
            if (pongTimer !== null) {
              globalThis.clearTimeout(pongTimer);
            }
            pongTimer = globalThis.setTimeout(() => {
              if (socket === currentSocket) {
                currentSocket.close(4000, 'Ping timeout');
              }
            }, pongTimeoutMs);
          }
        }, pingIntervalMs);
      };

      currentSocket.onmessage = (event) => {
        if (socket !== currentSocket) {
          return;
        }
        if (pongTimer !== null) {
          globalThis.clearTimeout(pongTimer);
          pongTimer = null;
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

        const code = closeEvent?.code;
        if (code === WS_CLOSE_SUPERSEDED) {
          stopReconnect();
          storeApi.dispatch(wsSuperseded({ reason: closeEvent?.reason }));
          return;
        }
        if (intentionalDisconnect || code === WS_CLOSE_NORMAL || !lastConnectConfig) {
          stopReconnect();
          storeApi.dispatch(wsDisconnected({ reason: closeEvent?.reason }));
          return;
        }

        reconnectAttempt += 1;
        const delayMs = computeBackoffDelay(reconnectAttempt);
        storeApi.dispatch(wsReconnecting({ attempt: reconnectAttempt, delayMs }));
        const cfgToRetry = {
          ...lastConnectConfig,
          gameId: storeApi.getState().game.subscribedGameId ?? lastConnectConfig.gameId,
          asSpectator: storeApi.getState().game.asSpectator,
        };
        stopReconnect();
        reconnectTimer = globalThis.setTimeout(() => {
          reconnectTimer = null;
          if (!intentionalDisconnect && lastConnectConfig) {
            openConnection(cfgToRetry, false);
          }
        }, delayMs);
      };
    };

    if (!onlineListenerBound && typeof window !== 'undefined' && typeof window.addEventListener === 'function') {
      onlineListenerBound = true;
      window.addEventListener('online', () => {
        if (!intentionalDisconnect && !socket && lastConnectConfig && reconnectTimer !== null) {
          reconnectAttempt = 0;
          const cfgToRetry = {
            ...lastConnectConfig,
            gameId: storeApi.getState().game.subscribedGameId ?? lastConnectConfig.gameId,
            asSpectator: storeApi.getState().game.asSpectator,
          };
          openConnection(cfgToRetry, false);
        }
      });
    }

    return (action) => {
      if (connectWs.match(action)) {
        intentionalDisconnect = false;
        reconnectAttempt = 0;
        lastConnectConfig = { ...action.payload };
        openConnection(action.payload, true);
        return action;
      }

      if (disconnectWs.match(action)) {
        intentionalDisconnect = true;
        lastConnectConfig = null;
        reconnectAttempt = 0;
        stopPing();
        stopReconnect();
        if (socket) {
          const closing = socket;
          socket = null;
          closing.close(WS_CLOSE_NORMAL, 'Client disconnected');
        }
        storeApi.dispatch(wsDisconnected({ reason: 'Client disconnected' }));
        return action;
      }

      if (subscribeGame.match(action)) {
        if (lastConnectConfig) {
          lastConnectConfig = {
            ...lastConnectConfig,
            gameId: action.payload.gameId,
            asSpectator: action.payload.asSpectator,
          };
        }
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
        if (lastConnectConfig && lastConnectConfig.gameId === action.payload.gameId) {
          lastConnectConfig = { ...lastConnectConfig, gameId: undefined };
        }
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
  };
}
