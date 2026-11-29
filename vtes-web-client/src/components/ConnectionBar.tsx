import { useState, type FormEvent } from 'react';

import { useAppDispatch, useAppSelector } from '../store';
import { loadKrcgCards, selectCardsError } from '../store/cardsSlice';
import { setLobbyIdentity, setViewMode } from '../store/lobbySlice';
import { connectWs, disconnectWs, subscribeGame } from '../store/wsMiddleware';
import { readPlayerName } from './tableLayout';

const DEFAULT_WS_URL = import.meta.env.VITE_WS_URL ?? 'ws://localhost:8080/ws';
const DEFAULT_KRCG_URL = import.meta.env.VITE_KRCG_DATA_URL;

export function ConnectionBar() {
  const dispatch = useAppDispatch();
  const connectionStatus = useAppSelector((state) => state.game.connectionStatus);
  const game = useAppSelector((state) => state.game.game);
  const playersById = useAppSelector((state) => state.game.playersById);
  const lastSequence = useAppSelector((state) => state.game.lastSequence);
  const cardsStatus = useAppSelector((state) => state.cards.status);
  const cardsCount = useAppSelector((state) => state.cards.count);
  const cardsError = useAppSelector(selectCardsError);
  const viewMode = useAppSelector((state) => state.lobby.viewMode);
  const activeLobby = useAppSelector((state) => state.lobby.activeLobby);
  const lobbyPlayerId = useAppSelector((state) => state.lobby.playerExternalId);
  const scenarioGameId = useAppSelector((state) => state.lobby.scenarioGameId);
  const scenarioSeats = useAppSelector((state) => state.lobby.scenarioSeats);

  const [wsUrl, setWsUrl] = useState(DEFAULT_WS_URL);
  const [playerExternalId, setPlayerExternalId] = useState('');
  const [gameId, setGameId] = useState('');
  const [asSpectator, setAsSpectator] = useState(false);

  const effectivePlayerId = playerExternalId.trim() || lobbyPlayerId.trim();
  const effectiveGameId = gameId.trim() || activeLobby?.gameId || scenarioGameId || '';

  const handleConnect = (event: FormEvent) => {
    event.preventDefault();
    if (!wsUrl.trim() || !effectivePlayerId) {
      return;
    }
    dispatch(setViewMode('table'));
    dispatch(
      connectWs({
        wsUrl: wsUrl.trim(),
        playerExternalId: effectivePlayerId,
        gameId: effectiveGameId || undefined,
        asSpectator,
      }),
    );
  };

  const activeName = game?.activePlayerId
    ? playersById[game.activePlayerId]
      ? readPlayerName(playersById[game.activePlayerId])
      : game.activePlayerId.slice(0, 8)
    : '-';
  const impulseName = game?.impulsePlayerId
    ? playersById[game.impulsePlayerId]
      ? readPlayerName(playersById[game.impulsePlayerId])
      : game.impulsePlayerId.slice(0, 8)
    : '-';
  const round = game?.attributes.ROUND ?? game?.attributes.round ?? '-';

  return (
    <header className="connection-bar">
      <div className="brand">VTES Table</div>

      <div className="nav-toggle">
        <button
          type="button"
          className={viewMode === 'lobby' ? '' : 'secondary-btn'}
          onClick={() => dispatch(setViewMode('lobby'))}
        >
          Lobby
        </button>
        <button
          type="button"
          className={viewMode === 'scenario' ? '' : 'secondary-btn'}
          onClick={() => dispatch(setViewMode('scenario'))}
        >
          Scenario
        </button>
        <button
          type="button"
          className={viewMode === 'table' ? '' : 'secondary-btn'}
          onClick={() => dispatch(setViewMode('table'))}
        >
          Table
        </button>
      </div>

      <form className="connection-form" onSubmit={handleConnect}>
        <input
          type="text"
          value={wsUrl}
          onChange={(e) => setWsUrl(e.target.value)}
          placeholder="ws://localhost:8080/ws"
          aria-label="WebSocket URL"
        />
        <input
          type="text"
          value={playerExternalId || lobbyPlayerId}
          onChange={(e) => setPlayerExternalId(e.target.value)}
          placeholder="Player External UUID"
          aria-label="Player External UUID"
        />
        <button
          type="button"
          className="secondary-btn"
          onClick={() => setPlayerExternalId(globalThis.crypto.randomUUID())}
          title="Generate random UUID"
        >
          UUID
        </button>
        <input
          type="text"
          value={gameId || activeLobby?.gameId || scenarioGameId || ''}
          onChange={(e) => setGameId(e.target.value)}
          placeholder="Game UUID"
          aria-label="Game UUID"
        />
        <label className="checkbox-label">
          <input
            type="checkbox"
            checked={asSpectator}
            onChange={(e) => setAsSpectator(e.target.checked)}
          />
          Spectator
        </label>
        {connectionStatus === 'disconnected' ? (
          <button type="submit">Connect</button>
        ) : (
          <>
            <button
              type="button"
              className="secondary-btn"
              disabled={!effectiveGameId}
              onClick={() =>
                dispatch(subscribeGame({ gameId: effectiveGameId, asSpectator }))
              }
            >
              Resync
            </button>
            <button
              type="button"
              className="danger-btn"
              onClick={() => dispatch(disconnectWs())}
            >
              Disconnect
            </button>
          </>
        )}
      </form>

      <div className="status-strip">
        <span className={`pill pill-${connectionStatus}`}>{connectionStatus.toUpperCase()}</span>
        <span className="meta">
          Round {round} | Phase {game?.attributes.phase ?? '-'}
        </span>
        <span className="meta">Active: {activeName}</span>
        <span className="meta">Impulse: {impulseName}</span>
        <span className="meta">Seq: {lastSequence ?? '-'}</span>
        {cardsStatus === 'failed' ? (
          <button
            type="button"
            className="secondary-btn"
            title={cardsError ?? undefined}
            onClick={() => dispatch(loadKrcgCards(DEFAULT_KRCG_URL))}
          >
            Retry KRCG
          </button>
        ) : (
          <span className="meta">
            KRCG: {cardsStatus === 'loaded' ? `${cardsCount} cards` : cardsStatus}
          </span>
        )}
      </div>

      {scenarioGameId && scenarioSeats.length > 0 && (
        <div className="scenario-switcher">
          <span className="meta">Control Player:</span>
          {scenarioSeats.map((seat) => {
            const isControlled = effectivePlayerId === seat.playerExternalId;
            return (
              <button
                key={seat.playerExternalId}
                type="button"
                className={isControlled ? '' : 'secondary-btn'}
                onClick={() => {
                  setPlayerExternalId('');
                  setGameId('');
                  dispatch(setLobbyIdentity({ playerExternalId: seat.playerExternalId }));
                  dispatch(setViewMode('table'));
                  dispatch(
                    connectWs({
                      wsUrl: wsUrl.trim() || DEFAULT_WS_URL,
                      playerExternalId: seat.playerExternalId,
                      gameId: scenarioGameId,
                      asSpectator: false,
                    }),
                  );
                }}
              >
                {seat.name}
                {isControlled ? ' ✓' : ''}
              </button>
            );
          })}
        </div>
      )}
    </header>
  );
}
