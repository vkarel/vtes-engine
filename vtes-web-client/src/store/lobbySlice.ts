import { createAsyncThunk, createSlice, type PayloadAction } from '@reduxjs/toolkit';

import type {
  ActiveGameSummary,
  ApiErrorResponse,
  CreateGameResponse,
  CreateLobbyPayload,
  CreateScenarioPayload,
  JoinLobbyPayload,
  LobbyState,
  PreconCatalogFilter,
  PreconstructedDeckSummary,
  ScenarioSeatIdentity,
  SelectLobbyDeckPayload,
  StartLobbyPayload,
} from '../types/protocol';
import { newCorrelationId } from './wsMiddleware';

export const DEFAULT_API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/+$/, '');

export interface LobbyUiState {
  activeLobby: LobbyState | null;
  openLobbies: LobbyState[];
  loadingLobbies: boolean;
  myActiveGames: ActiveGameSummary[];
  loadingActiveGames: boolean;
  preconsByValidator: Partial<Record<PreconCatalogFilter, PreconstructedDeckSummary[]>>;
  loadingPrecons: boolean;
  playerExternalId: string;
  playerName: string;
  viewMode: 'lobby' | 'scenario' | 'table';
  scenarioGameId: string | null;
  scenarioSeats: ScenarioSeatIdentity[];
  busy: boolean;
  error: string | null;
}

const initialState: LobbyUiState = {
  activeLobby: null,
  openLobbies: [],
  loadingLobbies: false,
  myActiveGames: [],
  loadingActiveGames: false,
  preconsByValidator: {},
  loadingPrecons: false,
  playerExternalId: '',
  playerName: '',
  viewMode: 'lobby',
  scenarioGameId: null,
  scenarioSeats: [],
  busy: false,
  error: null,
};

function apiUrl(path: string, apiBaseUrl?: string): string {
  const base = (apiBaseUrl ?? DEFAULT_API_BASE_URL).replace(/\/+$/, '');
  return `${base}${path}`;
}

async function lobbyApiRequest<T>(
  url: string,
  options: { method: string; body?: unknown; headers?: Record<string, string> },
): Promise<T> {
  const headers: Record<string, string> = {
    Accept: 'application/json',
    'X-Correlation-Id': newCorrelationId(),
    ...options.headers,
  };
  if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(url, {
    method: options.method,
    headers,
    credentials: 'include',
    body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
  });

  if (!response.ok) {
    let detail = `HTTP ${response.status}`;
    try {
      const err = (await response.json()) as Partial<ApiErrorResponse>;
      if (err.code && err.message) {
        detail = `${err.code}: ${err.message}`;
      } else if (err.message) {
        detail = err.message;
      }
    } catch {
      // ignore unparseable error payloads
    }
    throw new Error(detail);
  }

  return (await response.json()) as T;
}

export const fetchPreconstructedDecks = createAsyncThunk<
  { validator: PreconCatalogFilter; precons: PreconstructedDeckSummary[] },
  { validator: PreconCatalogFilter; apiBaseUrl?: string }
>('lobby/fetchPrecons', async ({ validator, apiBaseUrl }) => {
  const precons = await lobbyApiRequest<PreconstructedDeckSummary[]>(
    apiUrl(`/api/v1/frontend/precons?validator=${encodeURIComponent(validator)}`, apiBaseUrl),
    { method: 'GET' },
  );
  return { validator, precons };
});

export const fetchOpenLobbies = createAsyncThunk<
  LobbyState[],
  { apiBaseUrl?: string } | undefined
>('lobby/fetchOpen', async (arg) => {
  return lobbyApiRequest<LobbyState[]>(apiUrl('/api/v1/frontend/lobbies', arg?.apiBaseUrl), {
    method: 'GET',
  });
});

export const fetchMyActiveGames = createAsyncThunk<
  ActiveGameSummary[],
  { apiBaseUrl?: string } | undefined
>('lobby/fetchMyActiveGames', async (arg) => {
  return lobbyApiRequest<ActiveGameSummary[]>(
    apiUrl('/api/v1/frontend/games/mine', arg?.apiBaseUrl),
    { method: 'GET' },
  );
});

export const createLobby = createAsyncThunk<
  LobbyState,
  CreateLobbyPayload & { apiBaseUrl?: string }
>('lobby/create', async ({ apiBaseUrl, ...payload }) => {
  const body: CreateLobbyPayload = {
    hostExternalId: payload.hostExternalId,
    hostName: payload.hostName,
    ...(payload.gameName?.trim() ? { gameName: payload.gameName.trim() } : {}),
    ...(payload.gameMode ? { gameMode: payload.gameMode } : {}),
    ...(payload.deckValidator ? { deckValidator: payload.deckValidator } : {}),
    ...(payload.gameId?.trim() ? { gameId: payload.gameId.trim() } : {}),
    ...(payload.hostDeckUrl?.trim() ? { hostDeckUrl: payload.hostDeckUrl.trim() } : {}),
  };
  return lobbyApiRequest<LobbyState>(apiUrl('/api/v1/frontend/lobbies', apiBaseUrl), {
    method: 'POST',
    body,
  });
});

export const refreshLobby = createAsyncThunk<
  LobbyState,
  { gameId: string; apiBaseUrl?: string },
  { state: { lobby: LobbyUiState } }
>('lobby/refresh', async ({ gameId, apiBaseUrl }, thunkApi) => {
  const playerExternalId = thunkApi.getState().lobby.playerExternalId.trim();
  return lobbyApiRequest<LobbyState>(
    apiUrl(`/api/v1/frontend/lobbies/${encodeURIComponent(gameId)}`, apiBaseUrl),
    {
      method: 'GET',
      ...(playerExternalId ? { headers: { 'X-Player-Id': playerExternalId } } : {}),
    },
  );
});

export const joinLobby = createAsyncThunk<
  LobbyState,
  JoinLobbyPayload & { apiBaseUrl?: string }
>('lobby/join', async ({ gameId, apiBaseUrl, ...payload }) => {
  const body = {
    playerExternalId: payload.playerExternalId,
    name: payload.name,
    ...(payload.deckUrl?.trim() ? { deckUrl: payload.deckUrl.trim() } : {}),
  };
  return lobbyApiRequest<LobbyState>(
    apiUrl(`/api/v1/frontend/lobbies/${encodeURIComponent(gameId)}/join`, apiBaseUrl),
    { method: 'POST', body },
  );
});

export const selectLobbyDeck = createAsyncThunk<
  LobbyState,
  SelectLobbyDeckPayload & { apiBaseUrl?: string }
>('lobby/selectDeck', async ({ gameId, apiBaseUrl, ...payload }) => {
  return lobbyApiRequest<LobbyState>(
    apiUrl(`/api/v1/frontend/lobbies/${encodeURIComponent(gameId)}/deck`, apiBaseUrl),
    { method: 'PUT', body: payload },
  );
});

export const startLobby = createAsyncThunk<
  LobbyState,
  StartLobbyPayload & { apiBaseUrl?: string }
>('lobby/start', async ({ gameId, apiBaseUrl, hostExternalId }) => {
  return lobbyApiRequest<LobbyState>(
    apiUrl(`/api/v1/frontend/lobbies/${encodeURIComponent(gameId)}/start`, apiBaseUrl),
    { method: 'POST', body: { hostExternalId } },
  );
});

export const createScenario = createAsyncThunk<
  {
    created: CreateGameResponse;
    seats: ScenarioSeatIdentity[];
    activePlayerExternalId: string;
  },
  CreateScenarioPayload & { apiBaseUrl?: string }
>('lobby/createScenario', async ({ apiBaseUrl, ...payload }) => {
  const created = await lobbyApiRequest<CreateGameResponse>(
    apiUrl('/api/v1/frontend/scenarios', apiBaseUrl),
    { method: 'POST', body: payload },
  );
  const seats = payload.players.map((p) => ({
    name: p.name,
    playerExternalId: p.playerExternalId,
  }));
  const activeSeat = seats[payload.activePlayerIndex] ?? seats[0];
  return {
    created,
    seats,
    activePlayerExternalId: activeSeat.playerExternalId,
  };
});

const lobbySlice = createSlice({
  name: 'lobby',
  initialState,
  reducers: {
    setLobbyIdentity: (
      state,
      action: PayloadAction<{ playerExternalId?: string; playerName?: string }>,
    ) => {
      if (action.payload.playerExternalId !== undefined) {
        state.playerExternalId = action.payload.playerExternalId;
      }
      if (action.payload.playerName !== undefined) {
        state.playerName = action.payload.playerName;
      }
    },
    setViewMode: (state, action: PayloadAction<'lobby' | 'scenario' | 'table'>) => {
      state.viewMode = action.payload;
    },
    leaveLobby: (state) => {
      state.activeLobby = null;
      state.error = null;
      state.busy = false;
    },
    clearScenarioSession: (state) => {
      state.scenarioGameId = null;
      state.scenarioSeats = [];
    },
    clearLobbyError: (state) => {
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    const mutatingThunks = [createLobby, joinLobby, selectLobbyDeck, startLobby] as const;
    for (const thunk of mutatingThunks) {
      builder
        .addCase(thunk.pending, (state) => {
          state.busy = true;
          state.error = null;
        })
        .addCase(thunk.fulfilled, (state, action) => {
          state.busy = false;
          state.activeLobby = action.payload;
          state.error = null;
        })
        .addCase(thunk.rejected, (state, action) => {
          state.busy = false;
          state.error = action.error.message ?? 'Game request failed';
        });
    }

    builder
      .addCase(refreshLobby.fulfilled, (state, action) => {
        state.activeLobby = action.payload;
        state.error = null;
      })
      .addCase(refreshLobby.rejected, (state, action) => {
        state.error = action.error.message ?? 'Failed to refresh game';
      })
      .addCase(fetchOpenLobbies.pending, (state) => {
        state.loadingLobbies = true;
      })
      .addCase(fetchOpenLobbies.fulfilled, (state, action) => {
        state.loadingLobbies = false;
        state.openLobbies = action.payload;
      })
      .addCase(fetchOpenLobbies.rejected, (state) => {
        state.loadingLobbies = false;
      })
      .addCase(fetchMyActiveGames.pending, (state) => {
        state.loadingActiveGames = true;
      })
      .addCase(fetchMyActiveGames.fulfilled, (state, action) => {
        state.loadingActiveGames = false;
        state.myActiveGames = action.payload;
      })
      .addCase(fetchMyActiveGames.rejected, (state) => {
        state.loadingActiveGames = false;
        state.myActiveGames = [];
      })
      .addCase(fetchPreconstructedDecks.pending, (state) => {
        state.loadingPrecons = true;
      })
      .addCase(fetchPreconstructedDecks.fulfilled, (state, action) => {
        state.loadingPrecons = false;
        state.preconsByValidator[action.payload.validator] = action.payload.precons;
      })
      .addCase(fetchPreconstructedDecks.rejected, (state) => {
        state.loadingPrecons = false;
      })
      .addCase(createScenario.pending, (state) => {
        state.busy = true;
        state.error = null;
      })
      .addCase(createScenario.fulfilled, (state, action) => {
        state.busy = false;
        state.error = null;
        state.activeLobby = null;
        state.scenarioGameId = action.payload.created.gameId;
        state.scenarioSeats = action.payload.seats;
        state.playerExternalId = action.payload.activePlayerExternalId;
        state.viewMode = 'table';
      })
      .addCase(createScenario.rejected, (state, action) => {
        state.busy = false;
        state.error = action.error.message ?? 'Scenario creation failed';
      });
  },
});

export const {
  setLobbyIdentity,
  setViewMode,
  leaveLobby,
  clearScenarioSession,
  clearLobbyError,
} = lobbySlice.actions;
export default lobbySlice.reducer;
