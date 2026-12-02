import type { TFunction } from 'i18next';
import { useEffect, useMemo, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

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

function formatGameMode(mode: GameMode, t: TFunction): string {
  return mode === 'TWO_PLAYER' ? t('lobby.gameModeTwoPlayer') : t('lobby.gameModeNormal');
}

function formatDeckValidator(validator: DeckValidatorType, t: TFunction): string {
  switch (validator) {
    case 'TEACHING':
      return t('lobby.validatorTeachingBadge');
    case 'TWO_PLAYER':
      return t('lobby.validatorTwoPlayerBadge');
    case 'STANDARD':
    default:
      return t('lobby.validatorStandardBadge');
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
  const { t } = useTranslation();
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

  const mySeat = activeLobby?.seats.find(
    (s) => Boolean(playerExternalId) && s.playerExternalId === playerExternalId,
  );
  const isHost = Boolean(
    activeLobby && playerExternalId && playerExternalId === activeLobby.hostExternalId,
  );
  const startHint = !activeLobby
    ? ''
    : activeLobby.seats.length < 2
      ? t('lobby.startHintMinPlayers')
      : !activeLobby.canStart
        ? t('lobby.startHintWaitingDecks')
        : t('lobby.startHintReady');

  return (
    <main className="lobby-shell">
      <div className="lobby-card identity-bar">
        <h3>{t('lobby.playerIdentity')}</h3>
        <div className="field-row">
          <div className="field-group">
            <label htmlFor="lobby-player-name">{t('lobby.displayName')}</label>
            <input
              id="lobby-player-name"
              type="text"
              value={playerName}
              onChange={(e) => dispatch(setLobbyIdentity({ playerName: e.target.value }))}
              placeholder={t('lobby.displayNamePlaceholder')}
            />
          </div>
          <div className="field-group field-grow">
            <label htmlFor="lobby-player-uuid">{t('lobby.playerUuid')}</label>
            <input
              id="lobby-player-uuid"
              type="text"
              value={playerExternalId}
              onChange={(e) => dispatch(setLobbyIdentity({ playerExternalId: e.target.value }))}
              placeholder={t('lobby.playerUuid')}
            />
          </div>
          <button
            type="button"
            className="secondary-btn"
            onClick={() =>
              dispatch(setLobbyIdentity({ playerExternalId: globalThis.crypto.randomUUID() }))
            }
          >
            {t('lobby.newUuid')}
          </button>
        </div>
      </div>

      {error && (
        <div className="error-banner" role="alert">
          <span>{error}</span>
          <button type="button" className="secondary-btn" onClick={() => dispatch(clearLobbyError())}>
            {t('lobby.dismiss')}
          </button>
        </div>
      )}

      {!activeLobby ? (
        <div className="lobby-grid">
          <form className="lobby-card" onSubmit={handleCreateLobby}>
            <h3>{t('lobby.createTitle')}</h3>
            <div className="field-group">
              <label htmlFor="create-game-mode">{t('lobby.gameMode')}</label>
              <select
                id="create-game-mode"
                value={gameMode}
                onChange={(e) => setGameMode(e.target.value as GameMode)}
              >
                <option value="NORMAL">{t('lobby.gameModeNormalOption')}</option>
                <option value="TWO_PLAYER">{t('lobby.gameModeTwoPlayerOption')}</option>
              </select>
            </div>
            {gameMode === 'NORMAL' ? (
              <div className="field-group">
                <label htmlFor="create-deck-validator">{t('lobby.deckValidator')}</label>
                <select
                  id="create-deck-validator"
                  value={deckValidator}
                  onChange={(e) => setDeckValidator(e.target.value as 'STANDARD' | 'TEACHING')}
                >
                  <option value="STANDARD">{t('lobby.validatorStandardOption')}</option>
                  <option value="TEACHING">{t('lobby.validatorTeachingOption')}</option>
                </select>
              </div>
            ) : (
              <div className="muted">{t('lobby.validatorTwoPlayerHint')}</div>
            )}
            <div className="field-group">
              <label htmlFor="create-precon-select">{t('lobby.preconOptional')}</label>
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
                    ? t('lobby.loadingPrecons')
                    : t('lobby.selectPreconPlaceholder')}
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
              <label htmlFor="create-deck-url">{t('lobby.initialDeckUrl')}</label>
              <input
                id="create-deck-url"
                type="text"
                value={createDeckUrl}
                onChange={(e) => setCreateDeckUrl(e.target.value)}
                placeholder="https://vdb.im/decks/11906"
              />
            </div>
            <button type="submit" disabled={busy || !playerName.trim() || !playerExternalId.trim()}>
              {busy ? t('lobby.creating') : t('lobby.createLobby')}
            </button>
          </form>

          <div className="lobby-card">
            <div className="lobby-header">
              <h3>{t('lobby.waitingGames')}</h3>
              <button
                type="button"
                className="secondary-btn"
                disabled={loadingLobbies}
                onClick={() => void dispatch(fetchOpenLobbies())}
              >
                {loadingLobbies ? t('lobby.refreshing') : t('lobby.refresh')}
              </button>
            </div>
            <div className="field-group">
              <label htmlFor="join-deck-url">{t('lobby.initialDeckUrl')}</label>
              <input
                id="join-deck-url"
                type="text"
                value={joinDeckUrl}
                onChange={(e) => setJoinDeckUrl(e.target.value)}
                placeholder="https://vdb.im/decks/V5:Ventrue"
              />
            </div>

            {openLobbies.length === 0 ? (
              <p className="muted">{t('lobby.noOpenGames')}</p>
            ) : (
              <div className="seat-list">
                {openLobbies.map((lobby) => {
                  const hostSeat = lobby.seats.find((s) => s.host) ?? lobby.seats[0];
                  const isFull = lobby.seats.length >= lobby.maxPlayers;
                  return (
                    <div key={lobby.gameId} className="seat-row">
                      <div>
                        <div className="seat-title">
                          <strong>
                            {t('lobby.hostTable', {
                              host: hostSeat?.name ?? t('lobby.hostFallback'),
                            })}
                          </strong>
                          <span className="pill pill-connecting">
                            {formatGameMode(lobby.gameMode, t)}
                          </span>
                          <span className="pill pill-waiting">
                            {formatDeckValidator(lobby.deckValidator, t)}
                          </span>
                        </div>
                        <div className="seat-meta">
                          {t('lobby.playersCount', {
                            count: lobby.seats.length,
                            max: lobby.maxPlayers,
                          })}{' '}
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
                        {isFull ? t('lobby.full') : t('lobby.join')}
                      </button>
                    </div>
                  );
                })}
              </div>
            )}

            <form className="deck-form" onSubmit={handleJoinLobby}>
              <div className="field-row">
                <div className="field-group field-grow">
                  <label htmlFor="join-game-id">{t('lobby.orJoinByUuid')}</label>
                  <input
                    id="join-game-id"
                    type="text"
                    value={joinGameId}
                    onChange={(e) => setJoinGameId(e.target.value)}
                    placeholder={t('lobby.pasteGameUuid')}
                  />
                </div>
                <button
                  type="submit"
                  className="secondary-btn"
                  disabled={
                    busy || !joinGameId.trim() || !playerName.trim() || !playerExternalId.trim()
                  }
                >
                  {t('lobby.joinById')}
                </button>
              </div>
            </form>
          </div>
        </div>
      ) : (
        <div className="lobby-card">
          <div className="lobby-header">
            <div>
              <h3>{t('lobby.tableLobby')}</h3>
              <div className="meta">
                {t('lobby.gameIdSeats', {
                  gameId: activeLobby.gameId,
                  count: activeLobby.seats.length,
                  max: activeLobby.maxPlayers,
                })}
              </div>
            </div>
            <div className="prompt-row">
              <span className="pill pill-connecting">{formatGameMode(activeLobby.gameMode, t)}</span>
              <span className="pill pill-waiting">
                {formatDeckValidator(activeLobby.deckValidator, t)}
              </span>
              <span className={`pill ${activeLobby.status === 'OPEN' ? 'pill-waiting' : 'pill-ready'}`}>
                {activeLobby.status}
              </span>
              <button type="button" className="secondary-btn" onClick={() => void handleCopyId()}>
                {copied ? t('lobby.copied') : t('lobby.copyId')}
              </button>
              <button
                type="button"
                className="secondary-btn"
                onClick={() => void dispatch(refreshLobby({ gameId: activeLobby.gameId }))}
              >
                {t('lobby.refresh')}
              </button>
              <button
                type="button"
                className="danger-btn"
                onClick={() => {
                  autoJoinedGameRef.current = null;
                  dispatch(leaveLobby());
                }}
              >
                {t('lobby.leaveLobby')}
              </button>
            </div>
          </div>

          {activeLobby.status === 'OPEN' && mySeat && (
            <form className="deck-form" onSubmit={handleSelectDeck}>
              <div className="field-group">
                <label htmlFor="lobby-precon-select">{t('lobby.preconLabel')}</label>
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
                      ? t('lobby.loadingPrecons')
                      : t('lobby.selectPreconPlaceholder')}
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
                  <label htmlFor="lobby-vdb-url">{t('lobby.yourDeckUrl')}</label>
                  <input
                    id="lobby-vdb-url"
                    type="text"
                    value={selectedDeckUrl}
                    onChange={(e) => setSelectedDeckUrl(e.target.value)}
                    placeholder="https://vdb.im/decks/11906 or https://vdb.im/decks/V5:Ventrue"
                  />
                </div>
                <button type="submit" disabled={busy || !selectedDeckUrl.trim()}>
                  {busy ? t('lobby.validating') : t('lobby.importAndValidate')}
                </button>
              </div>
            </form>
          )}

          <div className="seat-list">
            {activeLobby.seats.map((seat, idx) => {
              const isMe = Boolean(playerExternalId && seat.playerExternalId === playerExternalId);
              return (
                <div key={seat.playerExternalId ?? `${seat.name}-${idx}`} className="seat-row">
                  <div>
                    <div className="seat-title">
                      <strong>{seat.name}</strong>
                      {isMe && <span className="pill pill-connecting">{t('lobby.badgeYou')}</span>}
                      {seat.host && <span className="pill pill-host">{t('lobby.badgeHost')}</span>}
                      <span className={`pill ${seat.ready ? 'pill-ready' : 'pill-waiting'}`}>
                        {seat.ready ? t('lobby.badgeReady') : t('lobby.badgeWaiting')}
                      </span>
                    </div>
                    <div className="seat-meta">
                      {seat.ready ? (
                        <>
                          {t('lobby.deckLabel')}{' '}
                          <strong>{seat.deckName ?? t('lobby.deckFallback')}</strong>
                          {seat.deckAuthor
                            ? ` ${t('lobby.byAuthor', { author: seat.deckAuthor })}`
                            : ''}{' '}
                          | {t('lobby.cryptCount', { count: seat.cryptCount })} |{' '}
                          {t('lobby.libraryCount', { count: seat.libraryCount })}{' '}
                          {seat.deckUrl && (
                            <a href={seat.deckUrl} target="_blank" rel="noreferrer">
                              {t('lobby.openOnVdb')}
                            </a>
                          )}
                        </>
                      ) : (
                        t('lobby.noDeckYet')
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
                {busy ? t('lobby.starting') : t('lobby.startMatch')}
              </button>
            </div>
          )}

          {activeLobby.status === 'STARTED' && (
            <div className="lobby-footer">
              <span className="muted">{t('lobby.matchStarted')}</span>
              <button type="button" onClick={() => dispatch(setViewMode('table'))}>
                {t('lobby.goToTable')}
              </button>
            </div>
          )}
        </div>
      )}
    </main>
  );
}
