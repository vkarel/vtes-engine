import { createSlice, type PayloadAction } from '@reduxjs/toolkit';

import {
  computePromptKey,
  togglePromptTargetSelection,
} from '../components/argumentPromptUtils';
import type {
  ClientAction,
  ClientActionLogEntry,
  ClientCombat,
  ClientEntity,
  ClientGame,
  ClientGameAction,
  ClientPlayer,
  ClientPrompts,
  ClientReferendum,
  ErrorFrame,
  GameStateMessage,
} from '../types/protocol';

export type ConnectionStatus = 'disconnected' | 'connecting' | 'connected';

export interface GameUiState {
  connectionStatus: ConnectionStatus;
  reconnecting: boolean;
  reconnectAttempt: number;
  superseded: boolean;
  wsUrl: string | null;
  playerExternalId: string | null;
  subscribedGameId: string | null;
  asSpectator: boolean;
  viewerPlayerId: string | null;
  isSpectator: boolean;
  lastSequence: number | null;
  needsResync: boolean;
  game: ClientGame | null;
  playerOrder: string[];
  playersById: Record<string, ClientPlayer>;
  entitiesById: Record<string, ClientEntity>;
  gameAction: ClientGameAction | null;
  gameActionStack: ClientGameAction[];
  action: ClientAction | null;
  referendum: ClientReferendum | null;
  combat: ClientCombat | null;
  prompts: ClientPrompts | null;
  actionLog: ClientActionLogEntry[];
  selectedEntityId: string | null;
  entityMenuRequest: { entityId: string; requestId: number } | null;
  activePromptKey: string | null;
  promptSelectedEntityIds: string[];
  lastError: ErrorFrame | null;
  eventLog: string[];
}

const initialState: GameUiState = {
  connectionStatus: 'disconnected',
  reconnecting: false,
  reconnectAttempt: 0,
  superseded: false,
  wsUrl: null,
  playerExternalId: null,
  subscribedGameId: null,
  asSpectator: false,
  viewerPlayerId: null,
  isSpectator: false,
  lastSequence: null,
  needsResync: false,
  game: null,
  playerOrder: [],
  playersById: {},
  entitiesById: {},
  gameAction: null,
  gameActionStack: [],
  action: null,
  referendum: null,
  combat: null,
  prompts: null,
  actionLog: [],
  selectedEntityId: null,
  entityMenuRequest: null,
  activePromptKey: null,
  promptSelectedEntityIds: [],
  lastError: null,
  eventLog: [],
};

const MAX_LOG_ENTRIES = 50;

function appendLog(state: GameUiState, line: string): void {
  state.eventLog.push(line);
  if (state.eventLog.length > MAX_LOG_ENTRIES) {
    state.eventLog.splice(0, state.eventLog.length - MAX_LOG_ENTRIES);
  }
}

function syncPromptSelections(state: GameUiState): void {
  const prompt = state.prompts?.argumentPrompt ?? null;
  const nextKey = computePromptKey(prompt);
  if (nextKey !== state.activePromptKey) {
    state.activePromptKey = nextKey;
    state.promptSelectedEntityIds = [];
    return;
  }
  if (prompt?.spec?.kind === 'ENTITY_CHOICE') {
    const allowed = new Set(prompt.spec.candidateIds);
    state.promptSelectedEntityIds = state.promptSelectedEntityIds.filter((id) => allowed.has(id));
  } else if (state.promptSelectedEntityIds.length > 0) {
    state.promptSelectedEntityIds = [];
  }
}

const gameSlice = createSlice({
  name: 'game',
  initialState,
  reducers: {
    wsConnecting: (
      state,
      action: PayloadAction<{
        wsUrl: string;
        playerExternalId: string;
        gameId?: string;
        asSpectator?: boolean;
      }>,
    ) => {
      state.connectionStatus = 'connecting';
      state.superseded = false;
      state.wsUrl = action.payload.wsUrl;
      state.playerExternalId = action.payload.playerExternalId;
      state.subscribedGameId = action.payload.gameId ?? state.subscribedGameId;
      state.asSpectator = Boolean(action.payload.asSpectator);
      state.lastError = null;
      appendLog(state, `Connecting WebSocket as ${action.payload.playerExternalId}`);
    },
    wsConnected: (state) => {
      state.connectionStatus = 'connected';
      state.reconnecting = false;
      state.reconnectAttempt = 0;
      state.superseded = false;
      state.lastError = null;
      appendLog(state, 'WebSocket connected');
    },
    wsReconnecting: (state, action: PayloadAction<{ attempt: number; delayMs: number }>) => {
      state.connectionStatus = 'disconnected';
      state.reconnecting = true;
      state.reconnectAttempt = action.payload.attempt;
      state.superseded = false;
      appendLog(
        state,
        `Connection lost; reconnecting (attempt ${action.payload.attempt} in ${Math.round(action.payload.delayMs / 1000)}s)`,
      );
    },
    wsSuperseded: (state, action: PayloadAction<{ reason?: string } | undefined>) => {
      state.connectionStatus = 'disconnected';
      state.reconnecting = false;
      state.reconnectAttempt = 0;
      state.superseded = true;
      appendLog(
        state,
        `Session superseded${action.payload?.reason ? `: ${action.payload.reason}` : ''}`,
      );
    },
    wsDisconnected: (state, action: PayloadAction<{ reason?: string } | undefined>) => {
      state.connectionStatus = 'disconnected';
      state.reconnecting = false;
      state.reconnectAttempt = 0;
      appendLog(state, `WebSocket disconnected${action.payload?.reason ? `: ${action.payload.reason}` : ''}`);
    },
    wsSubscriptionRequested: (
      state,
      action: PayloadAction<{ gameId: string; asSpectator?: boolean }>,
    ) => {
      state.subscribedGameId = action.payload.gameId;
      state.asSpectator = Boolean(action.payload.asSpectator);
      state.needsResync = false;
      appendLog(state, `Subscribed to game ${action.payload.gameId}`);
    },
    wsErrorReceived: (state, action: PayloadAction<ErrorFrame>) => {
      state.lastError = action.payload;
      appendLog(state, `[ERROR ${action.payload.code}] ${action.payload.message}`);
    },
    applyGameState: (state, action: PayloadAction<GameStateMessage>) => {
      const msg = action.payload;
      const update = msg.state;

      state.subscribedGameId = msg.gameId;
      state.viewerPlayerId = msg.playerId ?? null;
      state.isSpectator = msg.playerId == null;

      if (update.mode === 'ALL') {
        state.lastSequence = msg.sequence;
        state.needsResync = false;
        state.game = update.game ?? state.game;

        const playersById: Record<string, ClientPlayer> = {};
        const playerOrder: string[] = [];
        for (const p of update.players ?? []) {
          playersById[p.id] = p;
          playerOrder.push(p.id);
        }
        state.playerOrder = playerOrder;
        state.playersById = playersById;

        const entitiesById: Record<string, ClientEntity> = {};
        for (const entity of update.entities ?? []) {
          entitiesById[entity.id] = entity;
        }
        state.entitiesById = entitiesById;

        if (state.selectedEntityId && !entitiesById[state.selectedEntityId]) {
          state.selectedEntityId = null;
        }

        state.gameAction = update.gameAction ?? null;
        state.gameActionStack =
          update.gameActionStack ?? (update.gameAction ? [update.gameAction] : []);
        state.action = update.action ?? null;
        state.referendum = update.referendum ?? null;
        state.combat = update.combat ?? null;
        state.prompts = update.prompts ?? null;
        syncPromptSelections(state);
        state.actionLog = [...(update.actionLog ?? [])].sort((a, b) => a.sequence - b.sequence);

        appendLog(state, `Applied FULL snapshot seq=${msg.sequence} (${Object.keys(entitiesById).length} entities)`);
        return;
      }

      // DIRTY incremental update handling
      if (state.lastSequence !== null && msg.sequence <= state.lastSequence) {
        return;
      }
      if (state.lastSequence !== null && msg.sequence > state.lastSequence + 1) {
        state.needsResync = true;
        appendLog(
          state,
          `Detected sequence gap (last=${state.lastSequence}, received=${msg.sequence}); resync requested`,
        );
      }
      state.lastSequence = msg.sequence;

      if (update.game !== undefined && update.game !== null) {
        state.game = update.game;
      }

      if (update.players) {
        for (const p of update.players) {
          if (!state.playersById[p.id]) {
            state.playerOrder.push(p.id);
          }
          state.playersById[p.id] = p;
        }
      }

      if (update.entities) {
        for (const entity of update.entities) {
          state.entitiesById[entity.id] = entity;
        }
      }

      if (update.removedEntityIds) {
        for (const removedId of update.removedEntityIds) {
          delete state.entitiesById[removedId];
          if (state.selectedEntityId === removedId) {
            state.selectedEntityId = null;
          }
        }
      }

      if (update.contextUpdated) {
        state.gameAction = update.gameAction ?? null;
        state.gameActionStack =
          update.gameActionStack ?? (update.gameAction ? [update.gameAction] : []);
        state.action = update.action ?? null;
        state.referendum = update.referendum ?? null;
        state.combat = update.combat ?? null;
        state.prompts = update.prompts ?? null;
      } else {
        if (update.gameAction !== undefined) {
          state.gameAction = update.gameAction;
        }
        if (update.gameActionStack !== undefined) {
          state.gameActionStack = update.gameActionStack ?? [];
        } else if (update.gameAction !== undefined) {
          state.gameActionStack = update.gameAction ? [update.gameAction] : [];
        }
        if (update.action !== undefined) {
          state.action = update.action;
        }
        if (update.referendum !== undefined) {
          state.referendum = update.referendum;
        }
        if (update.combat !== undefined) {
          state.combat = update.combat;
        }
        if (update.prompts !== undefined) {
          state.prompts = update.prompts;
        }
      }
      syncPromptSelections(state);
      const removedIds =
        update.removedEntityIds && update.removedEntityIds.length > 0
          ? new Set(update.removedEntityIds)
          : null;
      if (removedIds || (update.actionLog && update.actionLog.length > 0)) {
        const byId = new Map<string, ClientActionLogEntry>();
        for (const existing of state.actionLog) {
          if (!removedIds || !removedIds.has(existing.id)) {
            byId.set(existing.id, existing);
          }
        }
        if (update.actionLog) {
          for (const incoming of update.actionLog) {
            byId.set(incoming.id, incoming);
          }
        }
        state.actionLog = Array.from(byId.values()).sort((a, b) => a.sequence - b.sequence);
      }

      appendLog(
        state,
        `Applied DIRTY delta seq=${msg.sequence} (+${update.entities?.length ?? 0}/-${update.removedEntityIds?.length ?? 0})`,
      );
    },
    selectEntity: (state, action: PayloadAction<string | null>) => {
      state.selectedEntityId = action.payload;
    },
    requestEntityMenu: (state, action: PayloadAction<string>) => {
      state.entityMenuRequest = {
        entityId: action.payload,
        requestId: (state.entityMenuRequest?.requestId ?? 0) + 1,
      };
    },
    clearEntityMenuRequest: (state) => {
      state.entityMenuRequest = null;
    },
    togglePromptEntityTarget: (
      state,
      action: PayloadAction<{ entityId: string; maxSelections: number }>,
    ) => {
      state.promptSelectedEntityIds = togglePromptTargetSelection(
        state.promptSelectedEntityIds,
        action.payload.entityId,
        action.payload.maxSelections,
      );
    },
    setPromptSelectedEntityIds: (state, action: PayloadAction<string[]>) => {
      state.promptSelectedEntityIds = [...action.payload];
    },
    clearPromptSelectedEntityIds: (state) => {
      state.promptSelectedEntityIds = [];
    },
    clearError: (state) => {
      state.lastError = null;
    },
    resetGameState: () => initialState,
  },
});

export const {
  wsConnecting,
  wsConnected,
  wsReconnecting,
  wsSuperseded,
  wsDisconnected,
  wsSubscriptionRequested,
  wsErrorReceived,
  applyGameState,
  selectEntity,
  requestEntityMenu,
  clearEntityMenuRequest,
  togglePromptEntityTarget,
  setPromptSelectedEntityIds,
  clearPromptSelectedEntityIds,
  clearError,
  resetGameState,
} = gameSlice.actions;

export const selectGameId = (state: { game: GameUiState }): string | null =>
  state.game.game?.id ?? null;

export const selectViewerPlayer = (state: { game: GameUiState }): ClientPlayer | null =>
  state.game.viewerPlayerId ? (state.game.playersById[state.game.viewerPlayerId] ?? null) : null;

export const selectSelectedEntity = (state: { game: GameUiState }): ClientEntity | null =>
  state.game.selectedEntityId ? (state.game.entitiesById[state.game.selectedEntityId] ?? null) : null;

export default gameSlice.reducer;
