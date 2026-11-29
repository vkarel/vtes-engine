import { useEffect, useMemo, useRef, useState, type FormEvent } from 'react';

import { useAppDispatch, useAppSelector } from '../store';
import {
  clearLobbyError,
  createLobby,
  fetchOpenLobbies,
  fetchPreconstructedDecks,
  joinLobby,
  leaveLobby,
  refreshLobby,
  selectLobbyDeck,
  setLobbyIdentity,
  setViewMode,
  startLobby,
} from '../store/lobbySlice';
import { connectWs } from '../store/wsMiddleware';
import type { DeckValidatorType, GameMode, PreconstructedDeckSummary } from '../types/protocol';

const DEFAULT_WS_URL = import.meta.env.VITE_WS_URL ?? 'ws://localhost:8080/ws';

function formatGameMode(mode: GameMode): string {
  return mode === 'TWO_PLAYER' ? '2-Player' : 'Normal';
}

function formatDeckValidator(validator: DeckValidatorType): string {
  switch (validator) {
    case 'TEACHING':
      return 'Teaching (6+ crypt, 40–90 lib)';
    case 'TWO_PLAYER':
      return '2-Player (8+ crypt, 40–60 lib)';
    case 'STANDARD':
    default:
      return 'Standard (12+ crypt, 60–90 lib)';
  }
}

function groupPreconsBySet(
  precons: PreconstructedDeckSummary[] | undefined,
): Array<[string, PreconstructedDeckSummary[]]> {
  if (!precons || precons.length === 0) {
    return [];
  }
  const grouped = new Map<string, PreconstructedDeckSummary[]>();
  for (const precon of precons) {
    const list = grouped.get(precon.setName);
    if (list) {
      list.push(precon);
    } else {
      grouped.set(precon.setName, [precon]);
    }
  }
  return Array.from(grouped.entries());
}

export function LobbyPanel() {
  const dispatch = useAppDispatch();
  const {
    activeLobby,
    openLobbies,
    loadingLobbies,
    preconsByValidator,
    loadingPrecons,
    playerExternalId,
    playerName,
    busy,
    error,
  } = useAppSelector((state) => state.lobby);

  const [gameMode, setGameMode] = useState<GameMode>('NORMAL');
  const [deckValidator, setDeckValidator] = useState<'STANDARD' | 'TEACHING'>('STANDARD');
  const [createDeckUrl, setCreateDeckUrl] = useState('');
  const [joinGameId, setJoinGameId] = useState('');
  const [joinDeckUrl, setJoinDeckUrl] = useState('');
  const [selectedDeckUrl, setSelectedDeckUrl] = useState('');
  const [copied, setCopied] = useState(false);
  const autoJoinedGameRef = useRef<string | null>(null);

  const createValidator: DeckValidatorType =
    gameMode === 'TWO_PLAYER' ? 'TWO_PLAYER' : deckValidator;
  const activeValidator: DeckValidatorType | null = activeLobby ? activeLobby.deckValidator : null;

  const createPreconGroups = useMemo(
    () => groupPreconsBySet(preconsByValidator[createValidator]),
    [preconsByValidator, createValidator],
  );
  const activePreconGroups = useMemo(
    () => groupPreconsBySet(activeValidator ? preconsByValidator[activeValidator] : undefined),
    [preconsByValidator, activeValidator],
  );

  useEffect(() => {
    if (!preconsByValidator[createValidator]) {
      void dispatch(fetchPreconstructedDecks({ validator: createValidator }));
    }
  }, [createValidator, preconsByValidator, dispatch]);

  useEffect(() => {
    if (activeValidator && !preconsByValidator[activeValidator]) {
      void dispatch(fetchPreconstructedDecks({ validator: activeValidator }));
    }
  }, [activeValidator, preconsByValidator, dispatch]);

  useEffect(() => {
    if (!playerExternalId) {
      dispatch(setLobbyIdentity({ playerExternalId: globalThis.crypto.randomUUID() }));
    }
  }, [dispatch, playerExternalId]);

  useEffect(() => {
    if (activeLobby) {
      return;
    }
    void dispatch(fetchOpenLobbies());
    const timer = globalThis.setInterval(() => {
      void dispatch(fetchOpenLobbies());
    }, 5000);
    return () => globalThis.clearInterval(timer);
  }, [activeLobby, dispatch]);

  useEffect(() => {
    if (!activeLobby || activeLobby.status !== 'OPEN') {
      return;
    }
    const timer = globalThis.setInterval(() => {
      void dispatch(refreshLobby({ gameId: activeLobby.gameId }));
    }, 3000);
    return () => globalThis.clearInterval(timer);
  }, [activeLobby, dispatch]);

  useEffect(() => {
    if (
      activeLobby &&
      activeLobby.status === 'STARTED' &&
      playerExternalId &&
      autoJoinedGameRef.current !== activeLobby.gameId
    ) {
      autoJoinedGameRef.current = activeLobby.gameId;
      dispatch(
        connectWs({
          wsUrl: DEFAULT_WS_URL,
          playerExternalId,
          gameId: activeLobby.gameId,
          asSpectator: false,
        }),
      );
      dispatch(setViewMode('table'));
    }
  }, [activeLobby, dispatch, playerExternalId]);

  const handleCreateLobby = (event: FormEvent) => {
    event.preventDefault();
    if (!playerExternalId.trim() || !playerName.trim()) {
      return;
    }
    void dispatch(
      createLobby({
        hostExternalId: playerExternalId.trim(),
        hostName: playerName.trim(),
        hostDeckUrl: createDeckUrl.trim() || undefined,
        gameMode,
        deckValidator: gameMode === 'TWO_PLAYER' ? 'TWO_PLAYER' : deckValidator,
      }),
    );
  };

  const handleJoinLobbyById = (gameId: string) => {
    if (!gameId.trim() || !playerExternalId.trim() || !playerName.trim()) {
      return;
    }
    void dispatch(
      joinLobby({
        gameId: gameId.trim(),
        playerExternalId: playerExternalId.trim(),
        name: playerName.trim(),
        deckUrl: joinDeckUrl.trim() || undefined,
      }),
    );
  };

  const handleJoinLobby = (event: FormEvent) => {
    event.preventDefault();
    handleJoinLobbyById(joinGameId);
  };

  const handleSelectDeck = (event: FormEvent) => {
    event.preventDefault();
    if (!activeLobby || !playerExternalId.trim() || !selectedDeckUrl.trim()) {
      return;
    }
    void dispatch(
      selectLobbyDeck({
        gameId: activeLobby.gameId,
        playerExternalId: playerExternalId.trim(),
        deckUrl: selectedDeckUrl.trim(),
      }),
    );
  };

  const handleCopyId = async () => {
    if (!activeLobby) {
      return;
    }
    try {
      await globalThis.navigator?.clipboard?.writeText(activeLobby.gameId);
      setCopied(true);
      globalThis.setTimeout(() => setCopied(false), 1500);
    } catch {
      // Clipboard may be unavailable outside secure context
    }
  };

  const mySeat = activeLobby?.seats.find((s) => s.playerExternalId === playerExternalId);
  const isHost = Boolean(activeLobby && playerExternalId === activeLobby.hostExternalId);
  const startHint = !activeLobby
    ? ''
    : activeLobby.seats.length < 2
      ? 'Need at least 2 seated players before starting.'
      : !activeLobby.canStart
        ? 'Waiting for every seated player to validate a vdb.im deck.'
        : 'All seats ready.';

  return (
    <main className="lobby-shell">
      <div className="lobby-card identity-bar">
        <h3>Player Identity</h3>
        <div className="field-row">
          <div className="field-group">
            <label htmlFor="lobby-player-name">Display Name</label>
            <input
              id="lobby-player-name"
              type="text"
              value={playerName}
              onChange={(e) => dispatch(setLobbyIdentity({ playerName: e.target.value }))}
              placeholder="e.g. Alice"
            />
          </div>
          <div className="field-group field-grow">
            <label htmlFor="lobby-player-uuid">Player External UUID</label>
            <input
              id="lobby-player-uuid"
              type="text"
              value={playerExternalId}
              onChange={(e) => dispatch(setLobbyIdentity({ playerExternalId: e.target.value }))}
              placeholder="Player External UUID"
            />
          </div>
          <button
            type="button"
            className="secondary-btn"
            onClick={() =>
              dispatch(setLobbyIdentity({ playerExternalId: globalThis.crypto.randomUUID() }))
            }
          >
            New UUID
          </button>
        </div>
      </div>

      {error && (
        <div className="error-banner" role="alert">
          <span>{error}</span>
          <button type="button" className="secondary-btn" onClick={() => dispatch(clearLobbyError())}>
            Dismiss
          </button>
        </div>
      )}

      {!activeLobby ? (
        <div className="lobby-grid">
          <form className="lobby-card" onSubmit={handleCreateLobby}>
            <h3>Create Game Lobby</h3>
            <div className="field-group">
              <label htmlFor="create-game-mode">Game Mode</label>
              <select
                id="create-game-mode"
                value={gameMode}
                onChange={(e) => setGameMode(e.target.value as GameMode)}
              >
                <option value="NORMAL">Normal (up to 5 players, host starts when ready)</option>
                <option value="TWO_PLAYER">2-Player Game (2 players, 3→4 opening transfers)</option>
              </select>
            </div>
            {gameMode === 'NORMAL' ? (
              <div className="field-group">
                <label htmlFor="create-deck-validator">Deck Validator</label>
                <select
                  id="create-deck-validator"
                  value={deckValidator}
                  onChange={(e) => setDeckValidator(e.target.value as 'STANDARD' | 'TEACHING')}
                >
                  <option value="STANDARD">Standard (12+ crypt, 60–90 library)</option>
                  <option value="TEACHING">Teaching / New Blood (6+ crypt, 40–90 library)</option>
                </select>
              </div>
            ) : (
              <div className="muted">
                2-Player validator: 8+ crypt, 40–60 library, 3→4 opening transfers.
              </div>
            )}
            <div className="field-group">
              <label htmlFor="create-precon-select">Preconstructed Deck (optional)</label>
              <select
                id="create-precon-select"
                value={
                  preconsByValidator[createValidator]?.some((p) => p.vdbUrl === createDeckUrl)
                    ? createDeckUrl
                    : ''
                }
                disabled={loadingPrecons && createPreconGroups.length === 0}
                onChange={(e) => {
                  if (e.target.value) {
                    setCreateDeckUrl(e.target.value);
                  }
                }}
              >
                <option value="">
                  {loadingPrecons && createPreconGroups.length === 0
                    ? 'Loading preconstructed decks...'
                    : '— Select a preconstructed deck or paste URL below —'}
                </option>
                {createPreconGroups.map(([setName, precons]) => (
                  <optgroup key={setName} label={setName}>
                    {precons.map((p) => (
                      <option key={p.id} value={p.vdbUrl}>
                        {p.name} ({p.cryptCount}C / {p.libraryCount}L)
                      </option>
                    ))}
                  </optgroup>
                ))}
              </select>
            </div>
            <div className="field-group">
              <label htmlFor="create-deck-url">Initial VDB Deck URL (optional)</label>
              <input
                id="create-deck-url"
                type="text"
                value={createDeckUrl}
                onChange={(e) => setCreateDeckUrl(e.target.value)}
                placeholder="https://vdb.im/decks/11906"
              />
            </div>
            <button type="submit" disabled={busy || !playerName.trim() || !playerExternalId.trim()}>
              {busy ? 'Creating...' : 'Create Lobby'}
            </button>
          </form>

          <div className="lobby-card">
            <div className="lobby-header">
              <h3>Waiting Games</h3>
              <button
                type="button"
                className="secondary-btn"
                disabled={loadingLobbies}
                onClick={() => void dispatch(fetchOpenLobbies())}
              >
                {loadingLobbies ? 'Refreshing...' : 'Refresh'}
              </button>
            </div>
            <div className="field-group">
              <label htmlFor="join-deck-url">Initial VDB Deck URL (optional)</label>
              <input
                id="join-deck-url"
                type="text"
                value={joinDeckUrl}
                onChange={(e) => setJoinDeckUrl(e.target.value)}
                placeholder="https://vdb.im/decks/V5:Ventrue"
              />
            </div>

            {openLobbies.length === 0 ? (
              <p className="muted">No open games waiting for players right now.</p>
            ) : (
              <div className="seat-list">
                {openLobbies.map((lobby) => {
                  const hostSeat = lobby.seats.find((s) => s.host) ?? lobby.seats[0];
                  const isFull = lobby.seats.length >= lobby.maxPlayers;
                  return (
                    <div key={lobby.gameId} className="seat-row">
                      <div>
                        <div className="seat-title">
                          <strong>{hostSeat?.name ?? 'Host'}&apos;s Table</strong>
                          <span className="pill pill-connecting">
                            {formatGameMode(lobby.gameMode)}
                          </span>
                          <span className="pill pill-waiting">
                            {formatDeckValidator(lobby.deckValidator)}
                          </span>
                        </div>
                        <div className="seat-meta">
                          Players: {lobby.seats.length}/{lobby.maxPlayers} | ID:{' '}
                          <code>{lobby.gameId}</code>
                        </div>
                      </div>
                      <button
                        type="button"
                        disabled={
                          busy || isFull || !playerName.trim() || !playerExternalId.trim()
                        }
                        onClick={() => handleJoinLobbyById(lobby.gameId)}
                      >
                        {isFull ? 'Full' : 'Join'}
                      </button>
                    </div>
                  );
                })}
              </div>
            )}

            <form className="deck-form" onSubmit={handleJoinLobby}>
              <div className="field-row">
                <div className="field-group field-grow">
                  <label htmlFor="join-game-id">Or Join by Game UUID</label>
                  <input
                    id="join-game-id"
                    type="text"
                    value={joinGameId}
                    onChange={(e) => setJoinGameId(e.target.value)}
                    placeholder="Paste Game UUID"
                  />
                </div>
                <button
                  type="submit"
                  className="secondary-btn"
                  disabled={
                    busy || !joinGameId.trim() || !playerName.trim() || !playerExternalId.trim()
                  }
                >
                  Join by ID
                </button>
              </div>
            </form>
          </div>
        </div>
      ) : (
        <div className="lobby-card">
          <div className="lobby-header">
            <div>
              <h3>Table Lobby</h3>
              <div className="meta">
                Game ID: <code>{activeLobby.gameId}</code> ({activeLobby.seats.length}/
                {activeLobby.maxPlayers} seats)
              </div>
            </div>
            <div className="prompt-row">
              <span className="pill pill-connecting">{formatGameMode(activeLobby.gameMode)}</span>
              <span className="pill pill-waiting">
                {formatDeckValidator(activeLobby.deckValidator)}
              </span>
              <span className={`pill ${activeLobby.status === 'OPEN' ? 'pill-waiting' : 'pill-ready'}`}>
                {activeLobby.status}
              </span>
              <button type="button" className="secondary-btn" onClick={() => void handleCopyId()}>
                {copied ? 'Copied' : 'Copy ID'}
              </button>
              <button
                type="button"
                className="secondary-btn"
                onClick={() => void dispatch(refreshLobby({ gameId: activeLobby.gameId }))}
              >
                Refresh
              </button>
              <button
                type="button"
                className="danger-btn"
                onClick={() => {
                  autoJoinedGameRef.current = null;
                  dispatch(leaveLobby());
                }}
              >
                Leave Lobby
              </button>
            </div>
          </div>

          {activeLobby.status === 'OPEN' && mySeat && (
            <form className="deck-form" onSubmit={handleSelectDeck}>
              <div className="field-group">
                <label htmlFor="lobby-precon-select">Preconstructed Deck</label>
                <select
                  id="lobby-precon-select"
                  value={
                    activeValidator &&
                    preconsByValidator[activeValidator]?.some((p) => p.vdbUrl === selectedDeckUrl)
                      ? selectedDeckUrl
                      : ''
                  }
                  disabled={loadingPrecons && activePreconGroups.length === 0}
                  onChange={(e) => {
                    if (e.target.value) {
                      setSelectedDeckUrl(e.target.value);
                    }
                  }}
                >
                  <option value="">
                    {loadingPrecons && activePreconGroups.length === 0
                      ? 'Loading preconstructed decks...'
                      : '— Select a preconstructed deck or paste URL below —'}
                  </option>
                  {activePreconGroups.map(([setName, precons]) => (
                    <optgroup key={setName} label={setName}>
                      {precons.map((p) => (
                        <option key={p.id} value={p.vdbUrl}>
                          {p.name} ({p.cryptCount}C / {p.libraryCount}L)
                        </option>
                      ))}
                    </optgroup>
                  ))}
                </select>
              </div>
              <div className="field-row">
                <div className="field-group field-grow">
                  <label htmlFor="lobby-vdb-url">Your VDB Deck URL</label>
                  <input
                    id="lobby-vdb-url"
                    type="text"
                    value={selectedDeckUrl}
                    onChange={(e) => setSelectedDeckUrl(e.target.value)}
                    placeholder="https://vdb.im/decks/11906 or https://vdb.im/decks/V5:Ventrue"
                  />
                </div>
                <button type="submit" disabled={busy || !selectedDeckUrl.trim()}>
                  {busy ? 'Validating...' : 'Import & Validate Deck'}
                </button>
              </div>
            </form>
          )}

          <div className="seat-list">
            {activeLobby.seats.map((seat) => {
              const isMe = seat.playerExternalId === playerExternalId;
              return (
                <div key={seat.playerExternalId} className="seat-row">
                  <div>
                    <div className="seat-title">
                      <strong>{seat.name}</strong>
                      {isMe && <span className="pill pill-connecting">YOU</span>}
                      {seat.host && <span className="pill pill-host">HOST</span>}
                      <span className={`pill ${seat.ready ? 'pill-ready' : 'pill-waiting'}`}>
                        {seat.ready ? 'READY' : 'WAITING'}
                      </span>
                    </div>
                    <div className="seat-meta">
                      {seat.ready ? (
                        <>
                          Deck: <strong>{seat.deckName ?? 'VDB Deck'}</strong>
                          {seat.deckAuthor ? ` by ${seat.deckAuthor}` : ''} | Crypt:{' '}
                          {seat.cryptCount} | Library: {seat.libraryCount}{' '}
                          {seat.deckUrl && (
                            <a href={seat.deckUrl} target="_blank" rel="noreferrer">
                              Open on VDB
                            </a>
                          )}
                        </>
                      ) : (
                        'No vdb.im deck selected yet'
                      )}
                    </div>
                  </div>
                </div>
              );
            })}
          </div>

          {isHost && activeLobby.status === 'OPEN' && (
            <div className="lobby-footer">
              <span className="muted">{startHint}</span>
              <button
                type="button"
                disabled={busy || !activeLobby.canStart}
                onClick={() =>
                  void dispatch(
                    startLobby({
                      gameId: activeLobby.gameId,
                      hostExternalId: playerExternalId.trim(),
                    }),
                  )
                }
              >
                {busy ? 'Starting...' : 'Start Match'}
              </button>
            </div>
          )}

          {activeLobby.status === 'STARTED' && (
            <div className="lobby-footer">
              <span className="muted">Match started! Opening WebSocket table view...</span>
              <button type="button" onClick={() => dispatch(setViewMode('table'))}>
                Go to Table
              </button>
            </div>
          )}
        </div>
      )}
    </main>
  );
}
