import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';

import type {
  ApiErrorResponse,
  LobbyChatMessage,
  LobbyCommunityState,
  OnlinePlayer,
  PresenceStatus,
} from '../types/protocol';
import { DEFAULT_API_BASE_URL } from './lobbySlice';
import { newCorrelationId } from './wsMiddleware';

const MAX_CLIENT_MESSAGES = 100;

export interface CommunityState {
  onlinePlayers: OnlinePlayer[];
  messages: LobbyChatMessage[];
  sending: boolean;
  error: string | null;
}

const initialState: CommunityState = {
  onlinePlayers: [],
  messages: [],
  sending: false,
  error: null,
};

function apiUrl(path: string, apiBaseUrl?: string): string {
  const base = (apiBaseUrl ?? DEFAULT_API_BASE_URL).replace(/\/+$/, '');
  return `${base}${path}`;
}

async function communityApiRequest<T>(
  url: string,
  options: { method: string; body?: unknown },
): Promise<T> {
  const headers: Record<string, string> = {
    Accept: 'application/json',
    'X-Correlation-Id': newCorrelationId(),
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

export const fetchCommunityState = createAsyncThunk<
  LobbyCommunityState,
  { apiBaseUrl?: string } | undefined
>('community/fetch', async (arg) => {
  return communityApiRequest<LobbyCommunityState>(
    apiUrl('/api/v1/frontend/community', arg?.apiBaseUrl),
    { method: 'GET' },
  );
});

export const sendCommunityHeartbeat = createAsyncThunk<
  LobbyCommunityState,
  { status: PresenceStatus; apiBaseUrl?: string }
>('community/heartbeat', async ({ status, apiBaseUrl }) => {
  return communityApiRequest<LobbyCommunityState>(
    apiUrl('/api/v1/frontend/community/heartbeat', apiBaseUrl),
    { method: 'POST', body: { status } },
  );
});

export const sendCommunityChat = createAsyncThunk<
  LobbyChatMessage,
  { text: string; apiBaseUrl?: string }
>('community/sendChat', async ({ text, apiBaseUrl }) => {
  return communityApiRequest<LobbyChatMessage>(
    apiUrl('/api/v1/frontend/community/chat', apiBaseUrl),
    { method: 'POST', body: { text: text.trim() } },
  );
});

function appendUniqueMessage(existing: LobbyChatMessage[], incoming: LobbyChatMessage): LobbyChatMessage[] {
  if (existing.some((m) => m.id === incoming.id)) {
    return existing;
  }
  const next = [...existing, incoming].sort((a, b) => a.id - b.id);
  return next.length > MAX_CLIENT_MESSAGES ? next.slice(next.length - MAX_CLIENT_MESSAGES) : next;
}

const communitySlice = createSlice({
  name: 'community',
  initialState,
  reducers: {
    clearCommunityError: (state) => {
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchCommunityState.fulfilled, (state, action) => {
        state.onlinePlayers = action.payload.onlinePlayers;
        state.messages = action.payload.messages;
      })
      .addCase(sendCommunityHeartbeat.fulfilled, (state, action) => {
        state.onlinePlayers = action.payload.onlinePlayers;
        state.messages = action.payload.messages;
      })
      .addCase(sendCommunityChat.pending, (state) => {
        state.sending = true;
        state.error = null;
      })
      .addCase(sendCommunityChat.fulfilled, (state, action) => {
        state.sending = false;
        state.error = null;
        state.messages = appendUniqueMessage(state.messages, action.payload);
      })
      .addCase(sendCommunityChat.rejected, (state, action) => {
        state.sending = false;
        state.error = action.error.message ?? 'Failed to send chat message';
      });
  },
});

export const { clearCommunityError } = communitySlice.actions;
export default communitySlice.reducer;
