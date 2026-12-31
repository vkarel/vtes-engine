import { createAsyncThunk, createSlice, type PayloadAction } from '@reduxjs/toolkit';

import type {
  ApiErrorResponse,
  AuthProvidersResponse,
  GuestLoginPayload,
  LoginAccountPayload,
  PlayerProfile,
  RegisterAccountPayload,
} from '../types/protocol';
import { DEFAULT_API_BASE_URL } from './lobbySlice';
import { newCorrelationId } from './wsMiddleware';

export interface AuthState {
  providers: AuthProvidersResponse;
  providersLoaded: boolean;
  user: PlayerProfile | null;
  sessionChecked: boolean;
  busy: boolean;
  error: string | null;
}

const initialState: AuthState = {
  providers: {
    passwordEnabled: true,
    guestPlayEnabled: true,
    guestDevEnabled: true,
    oauthProviders: [],
  },
  providersLoaded: false,
  user: null,
  sessionChecked: false,
  busy: false,
  error: null,
};

function apiUrl(path: string, apiBaseUrl?: string): string {
  const base = (apiBaseUrl ?? DEFAULT_API_BASE_URL).replace(/\/+$/, '');
  return `${base}${path}`;
}

export function oauthStartUrl(provider: string, apiBaseUrl?: string): string {
  return apiUrl(`/api/v1/frontend/auth/oauth/${encodeURIComponent(provider)}/start`, apiBaseUrl);
}

async function authApiRequest<T>(
  url: string,
  options: { method: string; body?: unknown; allow401Null?: boolean },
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

  if (options.allow401Null && response.status === 401) {
    return null as T;
  }

  if (response.status === 204) {
    return undefined as T;
  }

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

export const fetchAuthProviders = createAsyncThunk<
  AuthProvidersResponse,
  { apiBaseUrl?: string } | undefined
>('auth/fetchProviders', async (arg) => {
  return authApiRequest<AuthProvidersResponse>(
    apiUrl('/api/v1/frontend/auth/providers', arg?.apiBaseUrl),
    { method: 'GET' },
  );
});

export const fetchCurrentUser = createAsyncThunk<
  PlayerProfile | null,
  { apiBaseUrl?: string } | undefined
>('auth/fetchCurrentUser', async (arg) => {
  return authApiRequest<PlayerProfile | null>(
    apiUrl('/api/v1/frontend/auth/me', arg?.apiBaseUrl),
    { method: 'GET', allow401Null: true },
  );
});

export const registerAccount = createAsyncThunk<
  PlayerProfile,
  RegisterAccountPayload & { apiBaseUrl?: string }
>('auth/register', async ({ apiBaseUrl, ...payload }) => {
  const body: RegisterAccountPayload = {
    username: payload.username.trim(),
    password: payload.password,
    ...(payload.displayName?.trim() ? { displayName: payload.displayName.trim() } : {}),
    ...(payload.email?.trim() ? { email: payload.email.trim() } : {}),
  };
  return authApiRequest<PlayerProfile>(
    apiUrl('/api/v1/frontend/auth/register', apiBaseUrl),
    { method: 'POST', body },
  );
});

export const loginAccount = createAsyncThunk<
  PlayerProfile,
  LoginAccountPayload & { apiBaseUrl?: string }
>('auth/login', async ({ apiBaseUrl, ...payload }) => {
  return authApiRequest<PlayerProfile>(
    apiUrl('/api/v1/frontend/auth/login', apiBaseUrl),
    {
      method: 'POST',
      body: {
        username: payload.username.trim(),
        password: payload.password,
      },
    },
  );
});

export const loginAsGuest = createAsyncThunk<
  PlayerProfile,
  GuestLoginPayload & { apiBaseUrl?: string }
>('auth/guest', async ({ apiBaseUrl, ...payload }) => {
  return authApiRequest<PlayerProfile>(
    apiUrl('/api/v1/frontend/auth/guest', apiBaseUrl),
    {
      method: 'POST',
      body: {
        displayName: payload.displayName.trim(),
      },
    },
  );
});

export const logoutAccount = createAsyncThunk<void, { apiBaseUrl?: string } | undefined>(
  'auth/logout',
  async (arg) => {
    await authApiRequest<void>(apiUrl('/api/v1/frontend/auth/logout', arg?.apiBaseUrl), {
      method: 'POST',
    });
  },
);

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    clearAuthError: (state) => {
      state.error = null;
    },
    setAuthError: (state, action: PayloadAction<string | null>) => {
      state.error = action.payload;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchAuthProviders.fulfilled, (state, action) => {
        state.providers = action.payload;
        state.providersLoaded = true;
      })
      .addCase(fetchAuthProviders.rejected, (state) => {
        state.providersLoaded = true;
      })
      .addCase(fetchCurrentUser.fulfilled, (state, action) => {
        state.user = action.payload;
        state.sessionChecked = true;
      })
      .addCase(fetchCurrentUser.rejected, (state) => {
        state.sessionChecked = true;
      })
      .addCase(registerAccount.pending, (state) => {
        state.busy = true;
        state.error = null;
      })
      .addCase(registerAccount.fulfilled, (state, action) => {
        state.busy = false;
        state.user = action.payload;
        state.sessionChecked = true;
        state.error = null;
      })
      .addCase(registerAccount.rejected, (state, action) => {
        state.busy = false;
        state.error = action.error.message ?? 'Registration failed';
      })
      .addCase(loginAccount.pending, (state) => {
        state.busy = true;
        state.error = null;
      })
      .addCase(loginAccount.fulfilled, (state, action) => {
        state.busy = false;
        state.user = action.payload;
        state.sessionChecked = true;
        state.error = null;
      })
      .addCase(loginAccount.rejected, (state, action) => {
        state.busy = false;
        state.error = action.error.message ?? 'Sign in failed';
      })
      .addCase(loginAsGuest.pending, (state) => {
        state.busy = true;
        state.error = null;
      })
      .addCase(loginAsGuest.fulfilled, (state, action) => {
        state.busy = false;
        state.user = action.payload;
        state.sessionChecked = true;
        state.error = null;
      })
      .addCase(loginAsGuest.rejected, (state, action) => {
        state.busy = false;
        state.error = action.error.message ?? 'Guest sign in failed';
      })
      .addCase(logoutAccount.pending, (state) => {
        state.busy = true;
        state.error = null;
      })
      .addCase(logoutAccount.fulfilled, (state) => {
        state.busy = false;
        state.user = null;
        state.error = null;
      })
      .addCase(logoutAccount.rejected, (state, action) => {
        state.busy = false;
        state.user = null;
        state.error = action.error.message ?? 'Sign out failed';
      });
  },
});

export const { clearAuthError, setAuthError } = authSlice.actions;
export default authSlice.reducer;
