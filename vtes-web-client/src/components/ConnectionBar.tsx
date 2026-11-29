import { useEffect, useRef, useState, type FormEvent } from 'react';

import { useAppDispatch, useAppSelector } from '../store';
import { loadKrcgCards, selectCardsError } from '../store/cardsSlice';
import { setLobbyIdentity, setViewMode } from '../store/lobbySlice';
import {
  resetSettings,
  setAutoPassOnlyOption,
  setCardScale,
  setLockedAngleDeg,
} from '../store/settingsSlice';
import { connectWs, disconnectWs, subscribeGame } from '../store/wsMiddleware';
import type { ClientPlayer, ScenarioSeatIdentity } from '../types/protocol';
import { readPlayerName } from './tableLayout';

const DEFAULT_WS_URL = import.meta.env.VITE_WS_URL ?? 'ws://localhost:8080/ws';
const DEFAULT_KRCG_URL = import.meta.env.VITE_KRCG_DATA_URL;

export function resolveScenarioSeatForPlayer(
  targetPlayerId: string | null | undefined,
  playersById: Record<string, ClientPlayer>,
  playerOrder: string[],
  scenarioSeats: ScenarioSeatIdentity[],
): ScenarioSeatIdentity | undefined {
  if (!targetPlayerId || scenarioSeats.length === 0) {
    return undefined;
  }
  const player = playersById[targetPlayerId];
  if (player) {
    const extId = player.attributes.playerExternalId?.trim();
    if (extId) {
      const byExt = scenarioSeats.find((s) => s.playerExternalId === extId);
      if (byExt) {
        return byExt;
      }
    }
    const name = readPlayerName(player);
    if (name) {
      const byName = scenarioSeats.find((s) => s.name === name);
      if (byName) {
        return byName;
      }
    }
  }
  const idx = playerOrder.indexOf(targetPlayerId);
  return idx >= 0 && idx < scenarioSeats.length ? scenarioSeats[idx] : undefined;
}

export function ConnectionBar() {
  const dispatch = useAppDispatch();
  const connectionStatus = useAppSelector((state) => state.game.connectionStatus);
  const game = useAppSelector((state) => state.game.game);
  const playersById = useAppSelector((state) => state.game.playersById);
  const playerOrder = useAppSelector((state) => state.game.playerOrder);
  const lastSequence = useAppSelector((state) => state.game.lastSequence);
  const cardsStatus = useAppSelector((state) => state.cards.status);
  const cardsCount = useAppSelector((state) => state.cards.count);
  const cardsError = useAppSelector(selectCardsError);
  const viewMode = useAppSelector((state) => state.lobby.viewMode);
  const activeLobby = useAppSelector((state) => state.lobby.activeLobby);
  const lobbyPlayerId = useAppSelector((state) => state.lobby.playerExternalId);
  const scenarioGameId = useAppSelector((state) => state.lobby.scenarioGameId);
  const scenarioSeats = useAppSelector((state) => state.lobby.scenarioSeats);
  const lockedAngleDeg = useAppSelector((state) => state.settings.lockedAngleDeg);
  const cardScale = useAppSelector((state) => state.settings.cardScale);
  const autoPassOnlyOption = useAppSelector((state) => state.settings.autoPassOnlyOption);

  const [wsUrl, setWsUrl] = useState(DEFAULT_WS_URL);
  const [playerExternalId, setPlayerExternalId] = useState('');
  const [gameId, setGameId] = useState('');
  const [asSpectator, setAsSpectator] = useState(false);
  const [showSettings, setShowSettings] = useState(false);
  const [autoFollowImpulse, setAutoFollowImpulse] = useState(true);
  const lastAutoSwitchKeyRef = useRef<string | null>(null);

  const effectivePlayerId = playerExternalId.trim() || lobbyPlayerId.trim();
  const effectiveGameId = gameId.trim() || activeLobby?.gameId || scenarioGameId || '';

  const impulseTargetId = game?.impulsePlayerId || game?.activePlayerId || null;
  const impulseSeat =
    scenarioGameId && game?.id === scenarioGameId
      ? resolveScenarioSeatForPlayer(impulseTargetId, playersById, playerOrder, scenarioSeats)
      : undefined;

  useEffect(() => {
    if (
      !autoFollowImpulse ||
      !scenarioGameId ||
      scenarioSeats.length === 0 ||
      connectionStatus !== 'connected' ||
      game?.id !== scenarioGameId ||
      !impulseTargetId ||
      !impulseSeat
    ) {
      return;
    }
    if (impulseSeat.playerExternalId === effectivePlayerId) {
      lastAutoSwitchKeyRef.current = null;
      return;
    }
    const switchKey = `${scenarioGameId}:${impulseTargetId}:${impulseSeat.playerExternalId}`;
    if (lastAutoSwitchKeyRef.current === switchKey) {
      return;
    }
    lastAutoSwitchKeyRef.current = switchKey;
    setPlayerExternalId('');
    setGameId('');
    dispatch(setLobbyIdentity({ playerExternalId: impulseSeat.playerExternalId }));
    dispatch(
      connectWs({
        wsUrl: wsUrl.trim() || DEFAULT_WS_URL,
        playerExternalId: impulseSeat.playerExternalId,
        gameId: scenarioGameId,
        asSpectator: false,
      }),
    );
  }, [
    autoFollowImpulse,
    connectionStatus,
    dispatch,
    effectivePlayerId,
    game?.id,
    impulseSeat,
    impulseTargetId,
    scenarioGameId,
    scenarioSeats.length,
    wsUrl,
  ]);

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
      <div className="brand">
        <img src="/tri-snake.svg" alt="VtES Online.net logo" className="brand-logo" />
        <span>VtES Online.net</span>
      </div>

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
        <button
          type="button"
          className={showSettings ? '' : 'secondary-btn'}
          onClick={() => setShowSettings((prev) => !prev)}
        >
          Settings
        </button>
      </div>

      {showSettings && (
        <div className="settings-strip" aria-label="User configuration">
          <label className="settings-control">
            <span>Locked Angle: {lockedAngleDeg}°</span>
            <input
              type="range"
              min={0}
              max={90}
              step={5}
              value={lockedAngleDeg}
              onChange={(e) => dispatch(setLockedAngleDeg(Number(e.target.value)))}
            />
          </label>
          <label className="settings-control">
            <span>Card Size: {Math.round(cardScale * 100)}%</span>
            <input
              type="range"
              min={60}
              max={180}
              step={10}
              value={Math.round(cardScale * 100)}
              onChange={(e) => dispatch(setCardScale(Number(e.target.value) / 100))}
            />
          </label>
          <label className="settings-control">
            <input
              type="checkbox"
              checked={autoPassOnlyOption}
              onChange={(e) => dispatch(setAutoPassOnlyOption(e.target.checked))}
            />
            <span>Auto-pass when only Pass is possible</span>
          </label>
          <button
            type="button"
            className="secondary-btn"
            onClick={() => dispatch(resetSettings())}
          >
            Reset
          </button>
        </div>
      )}

      {scenarioGameId && scenarioSeats.length > 0 && (
        <div className="scenario-switcher">
          <span className="meta">Control Player:</span>
          {scenarioSeats.map((seat) => {
            const isControlled = effectivePlayerId === seat.playerExternalId;
            const hasImpulse = impulseSeat?.playerExternalId === seat.playerExternalId;
            return (
              <button
                key={seat.playerExternalId}
                type="button"
                className={isControlled ? '' : 'secondary-btn'}
                onClick={() => {
                  if (autoFollowImpulse && !hasImpulse) {
                    setAutoFollowImpulse(false);
                  }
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
                {hasImpulse ? '⚡ ' : ''}
                {seat.name}
                {isControlled ? ' ✓' : ''}
              </button>
            );
          })}
          <label className="checkbox-label">
            <input
              type="checkbox"
              checked={autoFollowImpulse}
              onChange={(e) => setAutoFollowImpulse(e.target.checked)}
            />
            Auto-follow impulse
          </label>
        </div>
      )}
    </header>
  );
}
