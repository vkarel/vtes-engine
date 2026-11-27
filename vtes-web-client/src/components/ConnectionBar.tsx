import { useState, type FormEvent } from 'react';

import { useAppDispatch, useAppSelector } from '../store';
import { loadKrcgCards } from '../store/cardsSlice';
import { connectWs, disconnectWs, subscribeGame } from '../store/wsMiddleware';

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

  const [wsUrl, setWsUrl] = useState(DEFAULT_WS_URL);
  const [playerExternalId, setPlayerExternalId] = useState('');
  const [gameId, setGameId] = useState('');
  const [asSpectator, setAsSpectator] = useState(false);

  const handleConnect = (event: FormEvent) => {
    event.preventDefault();
    if (!wsUrl.trim() || !playerExternalId.trim()) {
      return;
    }
    dispatch(
      connectWs({
        wsUrl: wsUrl.trim(),
        playerExternalId: playerExternalId.trim(),
        gameId: gameId.trim() || undefined,
        asSpectator,
      }),
    );
  };

  const activeName = game?.activePlayerId
    ? (playersById[game.activePlayerId]?.attributes.playerName ?? game.activePlayerId.slice(0, 8))
    : '-';
  const impulseName = game?.impulsePlayerId
    ? (playersById[game.impulsePlayerId]?.attributes.playerName ?? game.impulsePlayerId.slice(0, 8))
    : '-';

  return (
    <header className="connection-bar">
      <div className="brand">VTES Table</div>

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
          value={playerExternalId}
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
          value={gameId}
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
              disabled={!gameId.trim()}
              onClick={() =>
                dispatch(subscribeGame({ gameId: gameId.trim(), asSpectator }))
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
          Round {game?.attributes.round ?? '-'} | Phase {game?.attributes.phase ?? '-'}
        </span>
        <span className="meta">Active: {activeName}</span>
        <span className="meta">Impulse: {impulseName}</span>
        <span className="meta">Seq: {lastSequence ?? '-'}</span>
        {cardsStatus === 'failed' ? (
          <button
            type="button"
            className="secondary-btn"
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
    </header>
  );
}
