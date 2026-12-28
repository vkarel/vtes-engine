import { afterEach, describe, expect, it, vi } from 'vitest';

import { buildActionLogTree } from '../components/ActionLogTree';
import {
  CRYPT_CARD_BACK_URL,
  DEFAULT_KRCG_DATA_URL,
  LIBRARY_CARD_BACK_URL,
  loadKrcgCards,
  normalizeKrcgCatalog,
  resolveEntityCardImageUrl,
  selectCardById,
  selectCardImageUrl,
} from './cardsSlice';
import {
  applyGameState,
  clearEntityMenuRequest,
  clearPromptSelectedEntityIds,
  requestEntityMenu,
  selectEntity,
  togglePromptEntityTarget,
} from './gameSlice';
import { createAppStore } from './index';
import {
  DEFAULT_AUTO_PASS_ONLY_OPTION,
  DEFAULT_CARD_SCALE,
  DEFAULT_LANGUAGE,
  DEFAULT_LOCKED_ANGLE_DEG,
  DEFAULT_SHOW_CLIENT_EVENT_LOG,
  DEFAULT_SIDEBAR_WIDTH_PX,
  DEFAULT_TEXT_SCALE,
  loadPersistedSettings,
  MAX_SIDEBAR_WIDTH_PX,
  MIN_SIDEBAR_WIDTH_PX,
  resetSettings,
  setAutoPassOnlyOption,
  setCardScale,
  setLanguage,
  setLockedAngleDeg,
  setShowClientEventLog,
  setSidebarWidthPx,
  setTextScale,
  SETTINGS_STORAGE_KEY,
} from './settingsSlice';
import { connectWs, sendGameMessage, type WebSocketLike } from './wsMiddleware';
import type { GameStateMessage } from '../types/protocol';

afterEach(() => {
  vi.restoreAllMocks();
});

class FakeWebSocket implements WebSocketLike {
  readonly url: string;
  readyState = 0;
  sent: string[] = [];
  closed = false;
  onopen: ((event: unknown) => void) | null = null;
  onmessage: ((event: { data: string }) => void) | null = null;
  onerror: ((event: unknown) => void) | null = null;
  onclose: ((event: { code?: number; reason?: string }) => void) | null = null;

  constructor(url: string) {
    this.url = url;
  }

  send(data: string): void {
    this.sent.push(data);
  }

  close(_code?: number, reason?: string): void {
    this.closed = true;
    this.readyState = 3;
    this.onclose?.({ code: 1000, reason });
  }

  simulateOpen(): void {
    this.readyState = 1;
    this.onopen?.({});
  }

  simulateMessage(payload: unknown): void {
    this.onmessage?.({ data: JSON.stringify(payload) });
  }
}

describe('cardsSlice (KRCG database)', () => {
  it('normalizes KRCG v5 and legacy v4 cards, resolves prints fallback, and defaults blank URLs', async () => {
    const normalized = normalizeKrcgCatalog([
      {
        id: 201557,
        printed_name: 'Madison',
        suffix: 'G6',
        kind: 'Crypt',
        url: 'https://static.krcg.org/card/madisong6.jpg',
        types: ['Vampire'],
        clan: 'Ventrue',
        capacity: 6,
        group: 'G6',
        disciplines: ['DOM', 'FOR', 'PRE'],
        text: 'Camarilla.',
      },
      {
        id: 100845,
        printed_name: 'Govern the Unaligned',
        suffix: '',
        kind: 'Library',
        url: 'https://static.krcg.org/card/governtheunaligned.jpg',
        types: ['Action'],
        discipline_requirement: 'dom',
        text: '[dom] Bleed with +2 bleed.',
      },
      {
        id: 101792,
        printed_name: 'Skin of Steel',
        kind: 'Library',
        url: 'https://static.krcg.org/card/skinofsteel.jpg',
        types: ['Combat'],
        discipline_requirement: { type: 'Mono', disciplines: ['for'] },
        text: '[for] Prevent 2 damage.',
      },
      {
        id: 100597,
        printed_name: 'Dust Up',
        kind: 'Library',
        url: 'https://static.krcg.org/card/dustup.jpg',
        types: ['Combat'],
        discipline_requirement: { type: 'Choice', disciplines: ['ani', 'cel', 'pot'] },
      },
      {
        id: 100001,
        printed_name: '.44 Magnum',
        prints: [{ url: 'https://static.krcg.org/card/set/jyhad/44magnum.jpg' }],
        types: ['Equipment'],
        cost: '2 pool',
      },
      {
        id: 100018,
        name: 'Aching Beauty',
        url: 'https://static.krcg.org/card/achingbeauty.jpg',
        types: ['Master'],
        clans: ['Toreador'],
        card_text: 'Put this card on a Toreador.',
      },
    ]);

    expect(normalized['201557']?.name).toBe('Madison (G6)');
    expect(normalized['201557']?.printedName).toBe('Madison');
    expect(normalized['201557']?.suffix).toBe('G6');
    expect(normalized['201557']?.kind).toBe('Crypt');
    expect(normalized['201557']?.clans).toEqual(['Ventrue']);
    expect(normalized['201557']?.disciplines).toEqual(['DOM', 'FOR', 'PRE']);
    expect(normalized['201557']?.cardText).toBe('Camarilla.');

    expect(normalized['100845']?.name).toBe('Govern the Unaligned');
    expect(normalized['100845']?.url).toBe('https://static.krcg.org/card/governtheunaligned.jpg');
    expect(normalized['100845']?.disciplines).toEqual(['dom']);
    expect(normalized['101792']?.disciplines).toEqual(['for']);
    expect(normalized['100597']?.disciplines).toEqual(['ani', 'cel', 'pot']);

    expect(normalized['100001']?.url).toBe(
      'https://static.krcg.org/card/set/jyhad/44magnum.jpg',
    );
    expect(normalized['100001']?.cost).toBe('2 pool');

    expect(normalized['100018']?.name).toBe('Aching Beauty');
    expect(normalized['100018']?.clans).toEqual(['Toreador']);
    expect(normalized['100018']?.cardText).toBe('Put this card on a Toreador.');

    const fetchSpy = vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      json: async () => [
        {
          id: 201557,
          printed_name: 'Madison',
          suffix: 'G6',
          url: 'https://static.krcg.org/card/madisong6.jpg',
          types: ['Vampire'],
        },
      ],
    } as Response);

    const store = createAppStore();
    await store.dispatch(loadKrcgCards(''));

    expect(fetchSpy).toHaveBeenCalledWith(
      DEFAULT_KRCG_DATA_URL,
      expect.objectContaining({ signal: expect.any(AbortSignal) }),
    );
    expect(store.getState().cards.status).toBe('loaded');
    expect(store.getState().cards.count).toBe(1);
    expect(selectCardById(store.getState(), '201557')?.name).toBe('Madison (G6)');
    expect(selectCardImageUrl(store.getState(), '201557')).toBe(
      'https://static.krcg.org/card/madisong6.jpg',
    );
  });

  it('captures fetch error state cleanly when KRCG catalog request fails', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: false,
      status: 503,
    } as Response);

    const store = createAppStore();
    await store.dispatch(loadKrcgCards('https://example.test/vtes.json'));

    expect(store.getState().cards.status).toBe('failed');
    expect(store.getState().cards.error).toContain('HTTP 503');
  });

  it('falls back to backend /api/v1/frontend/cards without image URLs when KRCG fails', async () => {
    const fetchSpy = vi
      .spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce({
        ok: false,
        status: 504,
      } as Response)
      .mockResolvedValueOnce({
        ok: true,
        json: async () => [
          {
            id: '100845',
            name: 'Govern the Unaligned',
            types: ['Action'],
          },
        ],
      } as Response);

    const store = createAppStore();
    await store.dispatch(loadKrcgCards('https://example.test/vtes.json'));

    expect(fetchSpy).toHaveBeenCalledTimes(2);
    expect(store.getState().cards.status).toBe('loaded');
    expect(selectCardById(store.getState(), '100845')?.name).toBe('Govern the Unaligned');
    expect(
      resolveEntityCardImageUrl(
        { region: 'READY', cardId: '100845' },
        selectCardById(store.getState(), '100845'),
      ),
    ).toBeNull();
  });

  it('merges implemented flags from backend /api/v1/frontend/cards onto KRCG cards', async () => {
    vi.spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        json: async () => [
          {
            id: '100845',
            name: 'Govern the Unaligned',
            url: 'https://static.krcg.org/card/governtheunaligned.jpg',
            types: ['Action'],
          },
          {
            id: '100256',
            name: 'Brother in Arms',
            url: 'https://static.krcg.org/card/brotherinarms.jpg',
            types: ['Action'],
          },
        ],
      } as Response)
      .mockResolvedValueOnce({
        ok: true,
        json: async () => [
          { id: '100845', name: 'Govern the Unaligned', implemented: true },
          { id: '100256', name: 'Brother in Arms', implemented: false },
        ],
      } as Response);

    const store = createAppStore();
    await store.dispatch(loadKrcgCards(''));

    expect(store.getState().cards.status).toBe('loaded');
    expect(selectCardById(store.getState(), '100845')?.implemented).toBe(true);
    expect(selectCardById(store.getState(), '100256')?.implemented).toBe(false);
  });

  it('uses KRCG crypt card back only for face-down uncontrolled crypt cards', () => {
    expect(CRYPT_CARD_BACK_URL).toBe('https://static.krcg.org/card/cardbackcrypt.jpg');
    expect(
      resolveEntityCardImageUrl({ region: 'UNCONTROLLED', cardId: null }, null),
    ).toBe(CRYPT_CARD_BACK_URL);
    expect(
      resolveEntityCardImageUrl(
        { region: 'UNCONTROLLED', cardId: '201557' },
        { url: 'https://static.krcg.org/card/madisong6.jpg' },
      ),
    ).toBe('https://static.krcg.org/card/madisong6.jpg');
    expect(
      resolveEntityCardImageUrl(
        { region: 'UNCONTROLLED', cardId: '100014' },
        { url: 'https://static.krcg.org/card/abyssalhunter.jpg' },
      ),
    ).toBe('https://static.krcg.org/card/abyssalhunter.jpg');
    expect(
      resolveEntityCardImageUrl(
        { region: 'READY', cardId: '201557' },
        { url: 'https://static.krcg.org/card/madisong6.jpg' },
      ),
    ).toBe('https://static.krcg.org/card/madisong6.jpg');
    expect(resolveEntityCardImageUrl({ region: 'READY', cardId: null }, null)).toBeNull();
  });

  it('uses KRCG crypt and library card backs for contested out-of-play cards', () => {
    expect(LIBRARY_CARD_BACK_URL).toBe('https://static.krcg.org/card/cardbacklibrary.jpg');
    expect(
      resolveEntityCardImageUrl(
        { region: 'CONTESTED', cardId: '200427' },
        { url: 'https://static.krcg.org/card/epikastarigatos.jpg', types: ['Vampire'], group: '4' },
      ),
    ).toBe(CRYPT_CARD_BACK_URL);
    expect(
      resolveEntityCardImageUrl(
        { region: 'CONTESTED', cardId: '100845' },
        { url: 'https://static.krcg.org/card/havenuncovered.jpg', types: ['Master'] },
      ),
    ).toBe(LIBRARY_CARD_BACK_URL);
    expect(
      resolveEntityCardImageUrl(
        { region: 'READY', cardId: '200427' },
        { url: 'https://static.krcg.org/card/epikastarigatos.jpg', types: ['Vampire'], group: '4' },
      ),
    ).toBe('https://static.krcg.org/card/epikastarigatos.jpg');
  });
});

describe('gameSlice & wsMiddleware', () => {
  it('hydrates ALL state, merges DIRTY deltas, and clears removed entities', () => {
    const store = createAppStore();
    const gameId = '00000000-0000-0000-0000-000000000001';
    const aliceId = '00000000-0000-0000-0000-000000000010';
    const cardEntityId = '00000000-0000-0000-0000-000000000100';

    const allMessage: GameStateMessage = {
      type: 'GAME_STATE',
      gameId,
      playerId: aliceId,
      sequence: 0,
      state: {
        mode: 'ALL',
        game: {
          id: gameId,
          activePlayerId: aliceId,
          impulsePlayerId: aliceId,
          attributes: { round: '1', phase: 'MINION' },
        },
        players: [
          {
            id: aliceId,
            attributes: { playerName: 'Alice', pool: '30' },
            cryptCount: 12,
            libraryCount: 60,
            handCount: 7,
            possibleGameActions: [{ actionId: 'end_phase', subjectId: aliceId }],
          },
        ],
        entities: [
          {
            id: cardEntityId,
            type: 'CARD',
            region: 'HAND',
            controllerId: aliceId,
            cardId: '100845',
          },
        ],
      },
    };

    store.dispatch(applyGameState(allMessage));
    store.dispatch(selectEntity(cardEntityId));

    expect(store.getState().game.lastSequence).toBe(0);
    expect(store.getState().game.game?.activePlayerId).toBe(aliceId);
    expect(store.getState().game.entitiesById[cardEntityId]?.cardId).toBe('100845');
    expect(store.getState().game.selectedEntityId).toBe(cardEntityId);

    // Outdated duplicate DIRTY update should be ignored
    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 0,
        state: {
          mode: 'DIRTY',
          removedEntityIds: [cardEntityId],
        },
      }),
    );
    expect(store.getState().game.entitiesById[cardEntityId]).toBeDefined();

    // Valid DIRTY delta increments sequence and removes entity
    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 1,
        state: {
          mode: 'DIRTY',
          removedEntityIds: [cardEntityId],
        },
      }),
    );
    expect(store.getState().game.lastSequence).toBe(1);
    expect(store.getState().game.entitiesById[cardEntityId]).toBeUndefined();
    expect(store.getState().game.selectedEntityId).toBeNull();
  });

  it('connects WebSocket with playerId, tags correlationId, and auto-resyncs on sequence gap', () => {
    const sockets: FakeWebSocket[] = [];
    const store = createAppStore((url) => {
      const ws = new FakeWebSocket(url);
      sockets.push(ws);
      return ws;
    });

    const gameId = '00000000-0000-0000-0000-000000000001';
    const playerExternalId = '00000000-0000-0000-0000-000000000099';
    const playerEntityId = '00000000-0000-0000-0000-000000000010';

    store.dispatch(
      connectWs({
        wsUrl: 'ws://localhost:8080/ws',
        playerExternalId,
        gameId,
      }),
    );

    expect(sockets).toHaveLength(1);
    expect(sockets[0].url).toBe(`ws://localhost:8080/ws?playerId=${playerExternalId}`);

    sockets[0].simulateOpen();
    expect(store.getState().game.connectionStatus).toBe('connected');
    expect(sockets[0].sent).toHaveLength(1);

    const subFrame = JSON.parse(sockets[0].sent[0]) as Record<string, unknown>;
    expect(subFrame.type).toBe('SUBSCRIBE_GAME');
    expect(subFrame.gameId).toBe(gameId);
    expect(subFrame.correlationId).toMatch(/^[0-9a-f]{32}$/);

    // Initial ALL snapshot (seq 0)
    sockets[0].simulateMessage({
      type: 'GAME_STATE',
      gameId,
      playerId: playerEntityId,
      sequence: 0,
      state: { mode: 'ALL', players: [], entities: [] },
    });
    expect(store.getState().game.needsResync).toBe(false);

    // Skipped sequence (0 -> 2) triggers automatic SUBSCRIBE_GAME resync
    sockets[0].simulateMessage({
      type: 'GAME_STATE',
      gameId,
      playerId: playerEntityId,
      sequence: 2,
      state: { mode: 'DIRTY', players: [], entities: [] },
    });
    expect(sockets[0].sent).toHaveLength(2);
    const resyncFrame = JSON.parse(sockets[0].sent[1]) as Record<string, unknown>;
    expect(resyncFrame.type).toBe('SUBSCRIBE_GAME');

    // Outbound command carries 32-char hex correlationId
    store.dispatch(
      sendGameMessage({
        type: 'PASS_ACTION_IMPULSE',
        gameId,
        playerId: playerEntityId,
      }),
    );
    expect(sockets[0].sent).toHaveLength(3);
    const cmdFrame = JSON.parse(sockets[0].sent[2]) as Record<string, unknown>;
    expect(cmdFrame.type).toBe('PASS_ACTION_IMPULSE');
    expect(cmdFrame.correlationId).toMatch(/^[0-9a-f]{32}$/);

    // Server ERROR frame stored on Redux state
    sockets[0].simulateMessage({
      type: 'ERROR',
      code: 'INVALID_MESSAGE',
      message: 'Not impulse holder',
      gameId,
    });
    expect(store.getState().game.lastError?.code).toBe('INVALID_MESSAGE');
  });

  it('upserts actionLog entries across ALL and DIRTY updates and builds nested trees', () => {
    const store = createAppStore();
    const gameId = '00000000-0000-0000-0000-000000000001';
    const aliceId = '00000000-0000-0000-0000-000000000010';
    const bobId = '00000000-0000-0000-0000-000000000020';

    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 0,
        state: {
          mode: 'ALL',
          actionLog: [
            {
              id: 'log-1',
              parentId: null,
              sequence: 1,
              round: 1,
              phase: 'MASTER',
              actionType: 'MASTER',
              gameActionId: '100845',
              label: 'Golconda: Inner Peace',
              cardId: '100845',
              playerId: aliceId,
              playerName: 'Alice',
              cancelled: false,
            },
          ],
        },
      }),
    );

    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 1,
        state: {
          mode: 'DIRTY',
          actionLog: [
            {
              id: 'log-1',
              parentId: null,
              sequence: 1,
              round: 1,
              phase: 'MASTER',
              actionType: 'MASTER',
              gameActionId: '100845',
              label: 'Golconda: Inner Peace',
              cardId: '100845',
              playerId: aliceId,
              playerName: 'Alice',
              cancelled: true,
            },
            {
              id: 'log-2',
              parentId: 'log-1',
              sequence: 2,
              round: 1,
              phase: 'MASTER',
              actionType: 'MASTER',
              gameActionId: '101894',
              label: 'Sudden Reversal',
              cardId: '101894',
              playerId: bobId,
              playerName: 'Bob',
              cancelled: false,
            },
          ],
        },
      }),
    );

    const entries = store.getState().game.actionLog;
    expect(entries).toHaveLength(2);
    expect(entries[0]?.cancelled).toBe(true);

    const tree = buildActionLogTree(entries);
    expect(tree).toHaveLength(1);
    expect(tree[0]?.entry.id).toBe('log-1');
    expect(tree[0]?.children).toHaveLength(1);
    expect(tree[0]?.children[0]?.entry.id).toBe('log-2');
    expect(tree[0]?.children[0]?.entry.playerName).toBe('Bob');

    // DIRTY update with removedEntityIds prunes cancelled-during-arguments actionLog entries
    // and updates enriched detail on surviving entries
    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 2,
        state: {
          mode: 'DIRTY',
          removedEntityIds: ['log-2'],
          actionLog: [
            {
              id: 'log-1',
              parentId: null,
              sequence: 1,
              round: 1,
              phase: 'MASTER',
              actionType: 'MASTER',
              gameActionId: '100845',
              label: 'Golconda: Inner Peace',
              cardId: '100845',
              playerId: aliceId,
              playerName: 'Alice',
              detail: 'target: Andreas',
              cancelled: true,
            },
          ],
        },
      }),
    );

    const afterPrune = store.getState().game.actionLog;
    expect(afterPrune).toHaveLength(1);
    expect(afterPrune[0]?.id).toBe('log-1');
    expect(afterPrune[0]?.detail).toBe('target: Andreas');
  });

  it('manages user settings with defaults, clamping, reset, and localStorage persistence', () => {
    const storageMap = new Map<string, string>();
    vi.stubGlobal('localStorage', {
      getItem: (key: string) => storageMap.get(key) ?? null,
      setItem: (key: string, value: string) => {
        storageMap.set(key, value);
      },
      removeItem: (key: string) => {
        storageMap.delete(key);
      },
    });

    const store = createAppStore();
    expect(store.getState().settings).toEqual({
      language: DEFAULT_LANGUAGE,
      lockedAngleDeg: DEFAULT_LOCKED_ANGLE_DEG,
      cardScale: DEFAULT_CARD_SCALE,
      textScale: DEFAULT_TEXT_SCALE,
      autoPassOnlyOption: DEFAULT_AUTO_PASS_ONLY_OPTION,
      showClientEventLog: DEFAULT_SHOW_CLIENT_EVENT_LOG,
      sidebarWidthPx: DEFAULT_SIDEBAR_WIDTH_PX,
    });
    expect(DEFAULT_LANGUAGE).toBe('en');
    expect(DEFAULT_LOCKED_ANGLE_DEG).toBe(45);
    expect(DEFAULT_TEXT_SCALE).toBe(1);
    expect(DEFAULT_AUTO_PASS_ONLY_OPTION).toBe(false);
    expect(DEFAULT_SHOW_CLIENT_EVENT_LOG).toBe(false);
    expect(DEFAULT_SIDEBAR_WIDTH_PX).toBe(380);

    store.dispatch(setLanguage('cs'));
    store.dispatch(setLockedAngleDeg(120));
    store.dispatch(setCardScale(1.4));
    store.dispatch(setTextScale(2));
    store.dispatch(setAutoPassOnlyOption(true));
    store.dispatch(setShowClientEventLog(true));
    store.dispatch(setSidebarWidthPx(900));
    expect(store.getState().settings).toEqual({
      language: 'cs',
      lockedAngleDeg: 90,
      cardScale: 1.4,
      textScale: 1.5,
      autoPassOnlyOption: true,
      showClientEventLog: true,
      sidebarWidthPx: MAX_SIDEBAR_WIDTH_PX,
    });
    expect(loadPersistedSettings()).toEqual({
      language: 'cs',
      lockedAngleDeg: 90,
      cardScale: 1.4,
      textScale: 1.5,
      autoPassOnlyOption: true,
      showClientEventLog: true,
      sidebarWidthPx: MAX_SIDEBAR_WIDTH_PX,
    });
    expect(storageMap.get(SETTINGS_STORAGE_KEY)).toContain('"language":"cs"');
    expect(storageMap.get(SETTINGS_STORAGE_KEY)).toContain('"lockedAngleDeg":90');
    expect(storageMap.get(SETTINGS_STORAGE_KEY)).toContain('"textScale":1.5');
    expect(storageMap.get(SETTINGS_STORAGE_KEY)).toContain('"autoPassOnlyOption":true');
    expect(storageMap.get(SETTINGS_STORAGE_KEY)).toContain('"showClientEventLog":true');
    expect(storageMap.get(SETTINGS_STORAGE_KEY)).toContain(`"sidebarWidthPx":${MAX_SIDEBAR_WIDTH_PX}`);

    store.dispatch(setTextScale(0.2));
    expect(store.getState().settings.textScale).toBe(0.8);

    store.dispatch(setSidebarWidthPx(120));
    expect(store.getState().settings.sidebarWidthPx).toBe(MIN_SIDEBAR_WIDTH_PX);

    store.dispatch(setSidebarWidthPx(Number.NaN));
    expect(store.getState().settings.sidebarWidthPx).toBe(DEFAULT_SIDEBAR_WIDTH_PX);

    store.dispatch(setSidebarWidthPx(512.4));
    expect(store.getState().settings.sidebarWidthPx).toBe(512);

    store.dispatch(resetSettings());
    expect(store.getState().settings).toEqual({
      language: 'en',
      lockedAngleDeg: 45,
      cardScale: 1,
      textScale: 1,
      autoPassOnlyOption: false,
      showClientEventLog: false,
      sidebarWidthPx: DEFAULT_SIDEBAR_WIDTH_PX,
    });
  });

  it('tracks gameActionStack and clears stale contexts when DIRTY update sets contextUpdated', () => {
    const store = createAppStore();
    const gameId = '00000000-0000-0000-0000-000000000001';
    const aliceId = '00000000-0000-0000-0000-000000000010';
    const bobId = '00000000-0000-0000-0000-000000000020';

    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 0,
        state: {
          mode: 'ALL',
          game: {
            id: gameId,
            activePlayerId: aliceId,
            impulsePlayerId: bobId,
            attributes: { round: '1', phase: 'MASTER' },
          },
          players: [],
          entities: [],
          gameAction: {
            id: 'ga-cancel',
            gameActionId: '101896',
            actionType: 'MASTER',
            state: 'CANCEL_WINDOW',
            controllerId: bobId,
            parentId: 'ga-root',
          },
          gameActionStack: [
            {
              id: 'ga-root',
              gameActionId: '100114',
              actionType: 'MASTER',
              state: 'CANCEL_WINDOW',
              controllerId: aliceId,
            },
            {
              id: 'ga-cancel',
              gameActionId: '101896',
              actionType: 'MASTER',
              state: 'CANCEL_WINDOW',
              controllerId: bobId,
              parentId: 'ga-root',
            },
          ],
          prompts: {
            actionPrompt: {
              actionId: 'ga-cancel',
              state: 'CANCEL_WINDOW',
              canPassImpulse: true,
              canDeclineBlocks: false,
              canCeaseBlock: false,
              canDeclareBlocked: false,
              eligibleBlockerIds: [],
            },
          },
        },
      }),
    );

    expect(store.getState().game.gameActionStack).toHaveLength(2);
    expect(store.getState().game.gameActionStack.map((g) => g.id)).toEqual([
      'ga-root',
      'ga-cancel',
    ]);
    expect(store.getState().game.prompts?.actionPrompt?.actionId).toBe('ga-cancel');

    // DIRTY update with contextUpdated: true and omitted gameAction/prompts clears stale state
    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 1,
        state: {
          mode: 'DIRTY',
          contextUpdated: true,
        },
      }),
    );

    expect(store.getState().game.gameAction).toBeNull();
    expect(store.getState().game.gameActionStack).toEqual([]);
    expect(store.getState().game.action).toBeNull();
    expect(store.getState().game.combat).toBeNull();
    expect(store.getState().game.prompts).toBeNull();
  });

  it('tracks multi-target prompt selections across picks and resets when the prompt changes or clears', () => {
    const store = createAppStore();
    const gameId = 'g-multi';
    const aliceId = 'p-alice';
    const v1 = 'vamp-1';
    const v2 = 'vamp-2';
    const v3 = 'vamp-3';

    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 1,
        state: {
          mode: 'ALL',
          game: { id: gameId, attributes: { round: '1', phase: 'UNLOCK' } },
          players: [{ id: aliceId, attributes: { name: 'Alice' }, cryptCount: 0, libraryCount: 0, handCount: 0 }],
          entities: [
            { id: v1, type: 'MINION', region: 'READY', controllerId: 'p-bob', cardId: '200016' },
            { id: v2, type: 'MINION', region: 'READY', controllerId: 'p-bob', cardId: '200017' },
            { id: v3, type: 'MINION', region: 'READY', controllerId: 'p-bob', cardId: '200018' },
          ],
          prompts: {
            argumentPrompt: {
              gameActionId: 'ga-at',
              gameActionDefinitionId: '100058:lock_vampires',
              actionName: 'Anarch Troublemaker',
              argumentName: 'targetMinion',
              remainingArgumentNames: ['targetMinion'],
              spec: {
                kind: 'ENTITY_CHOICE',
                entityTypes: ['MINION'],
                candidateIds: [v1, v2, v3],
                minSelections: 0,
                maxSelections: 2,
              },
            },
          },
        },
      }),
    );

    // Pick first target -> remains stored while choosing second target
    store.dispatch(togglePromptEntityTarget({ entityId: v1, maxSelections: 2 }));
    expect(store.getState().game.promptSelectedEntityIds).toEqual([v1]);

    // Pick second target -> both stored; third ignored beyond maxSelections
    store.dispatch(togglePromptEntityTarget({ entityId: v2, maxSelections: 2 }));
    store.dispatch(togglePromptEntityTarget({ entityId: v3, maxSelections: 2 }));
    expect(store.getState().game.promptSelectedEntityIds).toEqual([v1, v2]);

    // Toggling first target removes it cleanly
    store.dispatch(togglePromptEntityTarget({ entityId: v1, maxSelections: 2 }));
    expect(store.getState().game.promptSelectedEntityIds).toEqual([v2]);

    // Unrelated DIRTY update for the same prompt keeps selection intact
    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 2,
        state: {
          mode: 'DIRTY',
        },
      }),
    );
    expect(store.getState().game.promptSelectedEntityIds).toEqual([v2]);

    // Prompt clearing resets selection automatically
    store.dispatch(
      applyGameState({
        type: 'GAME_STATE',
        gameId,
        playerId: aliceId,
        sequence: 3,
        state: {
          mode: 'DIRTY',
          contextUpdated: true,
        },
      }),
    );
    expect(store.getState().game.promptSelectedEntityIds).toEqual([]);

    // Explicit clear action works as well
    store.dispatch(togglePromptEntityTarget({ entityId: v1, maxSelections: 2 }));
    store.dispatch(clearPromptSelectedEntityIds());
    expect(store.getState().game.promptSelectedEntityIds).toEqual([]);
  });

  it('tracks and clears entityMenuRequest dispatches from ActionPanel to PixiTableCanvas', () => {
    const store = createAppStore();
    expect(store.getState().game.entityMenuRequest).toBeNull();

    store.dispatch(requestEntityMenu('minion-1'));
    expect(store.getState().game.entityMenuRequest).toEqual({
      entityId: 'minion-1',
      requestId: 1,
    });

    store.dispatch(requestEntityMenu('minion-1'));
    expect(store.getState().game.entityMenuRequest).toEqual({
      entityId: 'minion-1',
      requestId: 2,
    });

    store.dispatch(clearEntityMenuRequest());
    expect(store.getState().game.entityMenuRequest).toBeNull();
  });
});
