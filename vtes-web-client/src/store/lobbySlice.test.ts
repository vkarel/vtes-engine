import { afterEach, describe, expect, it, vi } from 'vitest';

import { resolveScenarioSeatForPlayer } from '../components/ConnectionBar';
import { createAppStore } from './index';
import {
  createLobby,
  createScenario,
  fetchMyActiveGames,
  fetchOpenLobbies,
  fetchPreconstructedDecks,
  joinLobby,
  refreshLobby,
  selectLobbyDeck,
  startLobby,
} from './lobbySlice';
import { resolveWsBaseUrl } from './wsMiddleware';
import type { LobbyState, PreconstructedDeckSummary } from '../types/protocol';

afterEach(() => {
  vi.restoreAllMocks();
  vi.unstubAllGlobals();
});

function jsonResponse(body: unknown, status = 200): Response {
  return {
    ok: status >= 200 && status < 300,
    status,
    json: async () => body,
  } as Response;
}

describe('lobbySlice & ws URL resolution', () => {
  it('coordinates create, join, VDB deck selection, refresh, and start with X-Correlation-Id', async () => {
    const gameId = '00000000-0000-0000-0000-000000000055';
    const hostId = '00000000-0000-0000-0000-000000000011';
    const guestId = '00000000-0000-0000-0000-000000000022';

    const openState: LobbyState = {
      gameId,
      gameName: 'Friday Night VTES',
      status: 'OPEN',
      hostExternalId: hostId,
      gameMode: 'NORMAL',
      deckValidator: 'STANDARD',
      maxPlayers: 5,
      backendInstanceId: 'backend-1',
      backendBaseUrl: 'http://backend-1:8082',
      leaseEpoch: 1,
      seats: [
        {
          playerExternalId: hostId,
          name: 'Alice',
          host: true,
          cryptCount: 0,
          libraryCount: 0,
          ready: false,
        },
      ],
      canStart: false,
    };

    const joinedState: LobbyState = {
      ...openState,
      seats: [
        ...openState.seats,
        {
          playerExternalId: guestId,
          name: 'Bob',
          host: false,
          deckUrl: 'https://vdb.im/decks/V5:Ventrue',
          deckName: 'Ventrue V5 Precon',
          deckAuthor: 'VTES Team',
          cryptCount: 12,
          libraryCount: 60,
          ready: true,
        },
      ],
      canStart: false,
    };

    const readyState: LobbyState = {
      ...joinedState,
      seats: [
        {
          playerExternalId: hostId,
          name: 'Alice',
          host: true,
          deckUrl: 'https://vdb.im/decks/11906',
          deckName: 'Flipmode is the greatest!',
          deckAuthor: 'Milos Krstic',
          cryptCount: 12,
          libraryCount: 60,
          ready: true,
        },
        joinedState.seats[1],
      ],
      canStart: true,
    };

    const startedState: LobbyState = {
      ...readyState,
      status: 'STARTED',
      canStart: false,
    };

    const fetchSpy = vi
      .spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce(jsonResponse(openState, 201))
      .mockResolvedValueOnce(jsonResponse(joinedState))
      .mockResolvedValueOnce(jsonResponse(readyState))
      .mockResolvedValueOnce(jsonResponse(readyState))
      .mockResolvedValueOnce(jsonResponse(startedState));

    const store = createAppStore();

    await store.dispatch(
      createLobby({
        apiBaseUrl: 'http://localhost:8080',
        gameName: '  Friday Night VTES  ',
        hostExternalId: hostId,
        hostName: 'Alice',
        gameMode: 'NORMAL',
        deckValidator: 'STANDARD',
      }),
    );
    expect(store.getState().lobby.activeLobby?.gameId).toBe(gameId);
    expect(store.getState().lobby.activeLobby?.gameName).toBe('Friday Night VTES');
    expect(store.getState().lobby.activeLobby?.canStart).toBe(false);
    expect(JSON.parse(String(fetchSpy.mock.calls[0]?.[1]?.body))).toMatchObject({
      gameName: 'Friday Night VTES',
      hostExternalId: hostId,
      hostName: 'Alice',
    });

    await store.dispatch(
      joinLobby({
        apiBaseUrl: 'http://localhost:8080',
        gameId,
        playerExternalId: guestId,
        name: 'Bob',
        deckUrl: 'https://vdb.im/decks/V5:Ventrue',
      }),
    );
    expect(store.getState().lobby.activeLobby?.seats).toHaveLength(2);

    await store.dispatch(
      selectLobbyDeck({
        apiBaseUrl: 'http://localhost:8080',
        gameId,
        playerExternalId: hostId,
        deckUrl: 'https://vdb.im/decks/11906',
      }),
    );
    expect(store.getState().lobby.activeLobby?.canStart).toBe(true);

    await store.dispatch(refreshLobby({ apiBaseUrl: 'http://localhost:8080', gameId }));
    await store.dispatch(
      startLobby({ apiBaseUrl: 'http://localhost:8080', gameId, hostExternalId: hostId }),
    );
    expect(store.getState().lobby.activeLobby?.status).toBe('STARTED');

    expect(fetchSpy).toHaveBeenCalledTimes(5);
    expect(fetchSpy.mock.calls[0]?.[0]).toBe('http://localhost:8080/api/v1/frontend/lobbies');
    expect(fetchSpy.mock.calls[2]?.[0]).toBe(
      `http://localhost:8080/api/v1/frontend/lobbies/${gameId}/deck`,
    );
    const headers = fetchSpy.mock.calls[0]?.[1]?.headers as Record<string, string>;
    expect(headers['X-Correlation-Id']).toMatch(/^[0-9a-f]{32}$/);
  });

  it('surfaces structured backend VDB deck validation errors in lobby state', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValueOnce(
      jsonResponse(
        {
          code: 'INVALID_LOBBY_REQUEST',
          message: 'Deck must contain at least 12 crypt cards (found 8)',
        },
        400,
      ),
    );

    const store = createAppStore();
    await store.dispatch(
      selectLobbyDeck({
        apiBaseUrl: 'http://localhost:8080',
        gameId: '00000000-0000-0000-0000-000000000055',
        playerExternalId: '00000000-0000-0000-0000-000000000011',
        deckUrl: 'https://vdb.im/decks/shortcrypt',
      }),
    );

    expect(store.getState().lobby.busy).toBe(false);
    expect(store.getState().lobby.error).toContain('INVALID_LOBBY_REQUEST');
    expect(store.getState().lobby.error).toContain('12 crypt cards');
  });

  it('fetches waiting open lobbies list into store', async () => {
    const waitingLobby: LobbyState = {
      gameId: '00000000-0000-0000-0000-000000000077',
      status: 'OPEN',
      hostExternalId: '00000000-0000-0000-0000-000000000011',
      gameMode: 'TWO_PLAYER',
      deckValidator: 'TWO_PLAYER',
      maxPlayers: 2,
      backendInstanceId: 'backend-1',
      backendBaseUrl: 'http://backend-1:8082',
      leaseEpoch: 1,
      seats: [
        {
          playerExternalId: '00000000-0000-0000-0000-000000000011',
          name: 'Alice',
          host: true,
          cryptCount: 8,
          libraryCount: 40,
          ready: true,
        },
      ],
      canStart: false,
    };

    const fetchSpy = vi
      .spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce(jsonResponse([waitingLobby]));

    const store = createAppStore();
    await store.dispatch(fetchOpenLobbies({ apiBaseUrl: 'http://localhost:8080' }));

    expect(fetchSpy).toHaveBeenCalledWith(
      'http://localhost:8080/api/v1/frontend/lobbies',
      expect.objectContaining({ method: 'GET' }),
    );
    expect(store.getState().lobby.loadingLobbies).toBe(false);
    expect(store.getState().lobby.openLobbies).toEqual([waitingLobby]);

    const activeGame = {
      gameId: '00000000-0000-0000-0000-000000000088',
      gameName: 'Friday Night VTES',
      status: 'ACTIVE',
      round: 3,
      phase: 'MINION',
      updatedAtEpochMs: 1_700_000_000_000,
      participants: [
        { playerId: 'p1', playerName: 'Alice', seatIndex: 0, ousted: false },
        { playerId: 'p2', playerName: 'Bob', seatIndex: 1, ousted: false },
      ],
    };
    fetchSpy.mockResolvedValueOnce(jsonResponse([activeGame]));
    await store.dispatch(fetchMyActiveGames({ apiBaseUrl: 'http://localhost:8080' }));
    expect(store.getState().lobby.myActiveGames).toEqual([activeGame]);
  });

  it('fetches preconstructed decks filtered by validator format', async () => {
    const precons: PreconstructedDeckSummary[] = [
      {
        id: '2P:BH',
        setCode: '2P',
        setName: 'Two Players',
        name: 'Banu Haqim',
        vdbUrl: 'https://vdb.im/decks/2P:BH',
        cryptCount: 12,
        libraryCount: 42,
      },
    ];

    const fetchSpy = vi
      .spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce(jsonResponse(precons));

    const store = createAppStore();
    await store.dispatch(
      fetchPreconstructedDecks({
        apiBaseUrl: 'http://localhost:8080',
        validator: 'TWO_PLAYER',
      }),
    );

    expect(fetchSpy).toHaveBeenCalledWith(
      'http://localhost:8080/api/v1/frontend/precons?validator=TWO_PLAYER',
      expect.objectContaining({ method: 'GET' }),
    );
    expect(store.getState().lobby.loadingPrecons).toBe(false);
    expect(store.getState().lobby.preconsByValidator.TWO_PLAYER).toEqual(precons);
  });

  it('preserves absolute ws URLs and expands relative /ws paths against browser location', () => {
    expect(resolveWsBaseUrl('ws://localhost:8080/ws/')).toBe('ws://localhost:8080/ws');
    expect(resolveWsBaseUrl('wss://example.com/ws')).toBe('wss://example.com/ws');

    vi.stubGlobal('location', { protocol: 'http:', host: 'localhost:5173' });
    expect(resolveWsBaseUrl('/ws')).toBe('ws://localhost:5173/ws');

    vi.stubGlobal('location', { protocol: 'https:', host: 'play.example.org' });
    expect(resolveWsBaseUrl('/ws')).toBe('wss://play.example.org/ws');
  });

  it('creates a scenario, stores seats, and switches control to active player', async () => {
    const fetchSpy = vi.spyOn(globalThis, 'fetch').mockResolvedValueOnce(
      jsonResponse(
        {
          gameId: 'scenario-game-1',
          backendInstanceId: 'backend-1',
          backendBaseUrl: 'http://localhost:8082',
          leaseEpoch: 1,
        },
        201,
      ),
    );

    const store = createAppStore();
    await store.dispatch(
      createScenario({
        apiBaseUrl: 'http://localhost:8080',
        phase: 'MINION',
        activePlayerIndex: 1,
        round: 2,
        players: [
          {
            playerExternalId: 'ext-alice',
            name: 'Alice',
            attributes: { pool: '30', transfers: '4' },
            cards: [],
          },
          {
            playerExternalId: 'ext-bob',
            name: 'Bob',
            attributes: { pool: '25', transfers: '4' },
            cards: [
              { cardId: '200016', region: 'READY', attributes: { blood: '3' }, clientId: 'vamp-1' },
              {
                cardId: '100001',
                region: 'IN_PLAY',
                attributes: { effectLevel: 'superior' },
                clientId: 'equip-1',
                attachedToClientId: 'vamp-1',
              },
            ],
          },
        ],
      }),
    );

    expect(fetchSpy).toHaveBeenCalledWith(
      'http://localhost:8080/api/v1/frontend/scenarios',
      expect.objectContaining({ method: 'POST' }),
    );
    const lobbyState = store.getState().lobby;
    expect(lobbyState.scenarioGameId).toBe('scenario-game-1');
    expect(lobbyState.scenarioSeats).toEqual([
      { name: 'Alice', playerExternalId: 'ext-alice' },
      { name: 'Bob', playerExternalId: 'ext-bob' },
    ]);
    expect(lobbyState.playerExternalId).toBe('ext-bob');
    expect(lobbyState.viewMode).toBe('table');
  });

  it('resolves the scenario seat matching the player holding impulse', () => {
    const seats = [
      { name: 'Alice', playerExternalId: 'ext-alice' },
      { name: 'Bob', playerExternalId: 'ext-bob' },
    ];
    const playersById = {
      'p-1': {
        id: 'p-1',
        attributes: { name: 'Alice', playerExternalId: 'ext-alice' },
        cryptCount: 0,
        libraryCount: 0,
        handCount: 0,
      },
      'p-2': {
        id: 'p-2',
        attributes: { name: 'Bob' },
        cryptCount: 0,
        libraryCount: 0,
        handCount: 0,
      },
    };
    expect(resolveScenarioSeatForPlayer('p-1', playersById, ['p-1', 'p-2'], seats)).toEqual(
      seats[0],
    );
    expect(resolveScenarioSeatForPlayer('p-2', playersById, ['p-1', 'p-2'], seats)).toEqual(
      seats[1],
    );
    expect(resolveScenarioSeatForPlayer('p-2', {}, ['p-1', 'p-2'], seats)).toEqual(seats[1]);
    expect(resolveScenarioSeatForPlayer(null, playersById, ['p-1', 'p-2'], seats)).toBeUndefined();
  });
});
