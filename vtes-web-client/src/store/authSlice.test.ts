import { afterEach, describe, expect, it, vi } from 'vitest';

import {
  fetchAuthProviders,
  fetchCurrentUser,
  loginAccount,
  loginAsGuest,
  logoutAccount,
  oauthStartUrl,
  registerAccount,
} from './authSlice';
import { createAppStore } from './index';
import type { AuthProvidersResponse, PlayerProfile } from '../types/protocol';

afterEach(() => {
  vi.restoreAllMocks();
});

function jsonResponse(body: unknown, status = 200): Response {
  return {
    ok: status >= 200 && status < 300,
    status,
    json: async () => body,
  } as Response;
}

describe('authSlice', () => {
  it('loads enabled providers, handles register/login/me/logout with credentials include', async () => {
    const providers: AuthProvidersResponse = {
      passwordEnabled: true,
      guestPlayEnabled: true,
      guestDevEnabled: false,
      oauthProviders: ['google', 'discord'],
    };
    const profile: PlayerProfile = {
      playerId: '00000000-0000-0000-0000-000000000111',
      username: 'alice_vtes',
      displayName: 'Alice',
      email: 'alice@example.org',
      linkedProviders: [],
    };

    const fetchSpy = vi
      .spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce(jsonResponse(providers, 200))
      .mockResolvedValueOnce(jsonResponse({ code: 'UNAUTHENTICATED' }, 401))
      .mockResolvedValueOnce(jsonResponse(profile, 201))
      .mockResolvedValueOnce(jsonResponse(profile, 200))
      .mockResolvedValueOnce({ ok: true, status: 204 } as Response);

    const store = createAppStore();

    await store.dispatch(fetchAuthProviders({ apiBaseUrl: 'http://localhost:8080' }));
    expect(store.getState().auth.providers).toEqual(providers);
    expect(store.getState().auth.providersLoaded).toBe(true);

    // 401 on /me leaves user null without setting an error
    await store.dispatch(fetchCurrentUser({ apiBaseUrl: 'http://localhost:8080' }));
    expect(store.getState().auth.user).toBeNull();
    expect(store.getState().auth.sessionChecked).toBe(true);
    expect(store.getState().auth.error).toBeNull();

    await store.dispatch(
      registerAccount({
        apiBaseUrl: 'http://localhost:8080',
        username: '  alice_vtes ',
        password: 'secret1234',
        displayName: 'Alice',
        email: '  alice@example.org ',
      }),
    );
    expect(store.getState().auth.user).toEqual(profile);
    expect(fetchSpy.mock.calls[2]?.[1]).toMatchObject({
      method: 'POST',
      credentials: 'include',
    });
    expect(JSON.parse(String(fetchSpy.mock.calls[2]?.[1]?.body))).toEqual({
      username: 'alice_vtes',
      password: 'secret1234',
      displayName: 'Alice',
      email: 'alice@example.org',
    });

    await store.dispatch(
      loginAccount({
        apiBaseUrl: 'http://localhost:8080',
        username: 'alice_vtes',
        password: 'secret1234',
      }),
    );
    expect(store.getState().auth.user).toEqual(profile);

    await store.dispatch(logoutAccount({ apiBaseUrl: 'http://localhost:8080' }));
    expect(store.getState().auth.user).toBeNull();
    expect(oauthStartUrl('google', 'http://localhost:8080')).toBe(
      'http://localhost:8080/api/v1/frontend/auth/oauth/google/start',
    );

    const guestProfile: PlayerProfile = {
      playerId: '00000000-0000-0000-0000-000000000222',
      displayName: 'Guest Bob',
      linkedProviders: [],
      guest: true,
    };
    fetchSpy.mockResolvedValueOnce(jsonResponse(guestProfile, 201));
    await store.dispatch(
      loginAsGuest({ apiBaseUrl: 'http://localhost:8080', displayName: '  Guest Bob  ' }),
    );
    expect(store.getState().auth.user).toEqual(guestProfile);
  });

  it('surfaces backend error details on failed login', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValueOnce(
      jsonResponse({ code: 'INVALID_CREDENTIALS', message: 'Invalid username or password' }, 401),
    );

    const store = createAppStore();
    await store.dispatch(
      loginAccount({
        apiBaseUrl: 'http://localhost:8080',
        username: 'alice',
        password: 'wrong',
      }),
    );

    expect(store.getState().auth.busy).toBe(false);
    expect(store.getState().auth.user).toBeNull();
    expect(store.getState().auth.error).toContain('INVALID_CREDENTIALS');
  });
});
