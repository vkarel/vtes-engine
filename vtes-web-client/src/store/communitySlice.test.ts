import { afterEach, describe, expect, it, vi } from 'vitest';

import {
  fetchCommunityState,
  sendCommunityChat,
  sendCommunityHeartbeat,
} from './communitySlice';
import { createAppStore } from './index';
import type { LobbyChatMessage, LobbyCommunityState } from '../types/protocol';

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

describe('communitySlice', () => {
  it('syncs online players and chat via heartbeat, fetch, and deduplicated send', async () => {
    const initial: LobbyCommunityState = {
      onlinePlayers: [
        {
          playerId: 'p-1',
          displayName: 'Alice',
          guest: false,
          status: 'LOBBY',
          lastSeenEpochMs: 1_700_000_000_000,
        },
      ],
      messages: [
        {
          id: 1,
          senderId: 'p-1',
          senderName: 'Alice',
          text: 'Anyone up for 5p?',
          sentAtEpochMs: 1_700_000_000_000,
        },
      ],
    };
    const posted: LobbyChatMessage = {
      id: 2,
      senderId: 'p-2',
      senderName: 'Bob',
      text: 'Count me in!',
      sentAtEpochMs: 1_700_000_005_000,
    };

    const fetchSpy = vi
      .spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce(jsonResponse(initial, 200))
      .mockResolvedValueOnce(jsonResponse(posted, 201))
      .mockResolvedValueOnce(jsonResponse({ ...initial, messages: [...initial.messages, posted] }, 200));

    const store = createAppStore();

    await store.dispatch(
      sendCommunityHeartbeat({ apiBaseUrl: 'http://localhost:8080', status: 'LOBBY' }),
    );
    expect(store.getState().community.onlinePlayers).toHaveLength(1);
    expect(store.getState().community.messages).toHaveLength(1);

    await store.dispatch(
      sendCommunityChat({ apiBaseUrl: 'http://localhost:8080', text: '  Count me in!  ' }),
    );
    expect(store.getState().community.sending).toBe(false);
    expect(store.getState().community.messages).toHaveLength(2);
    expect(store.getState().community.messages[1].text).toBe('Count me in!');
    expect(JSON.parse(String(fetchSpy.mock.calls[1]?.[1]?.body))).toEqual({
      text: 'Count me in!',
    });

    await store.dispatch(fetchCommunityState({ apiBaseUrl: 'http://localhost:8080' }));
    expect(store.getState().community.messages).toHaveLength(2);
  });

  it('surfaces errors when posting chat while unauthenticated', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValueOnce(
      jsonResponse({ code: 'UNAUTHENTICATED', message: 'Sign in or continue as guest to chat' }, 401),
    );

    const store = createAppStore();
    await store.dispatch(sendCommunityChat({ apiBaseUrl: 'http://localhost:8080', text: 'hi' }));
    expect(store.getState().community.sending).toBe(false);
    expect(store.getState().community.error).toContain('UNAUTHENTICATED');
  });
});
