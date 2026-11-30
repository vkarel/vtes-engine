import { useEffect, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import { translatePhase } from '../i18n';
import { useAppDispatch, useAppSelector } from '../store';
import { loadKrcgCards, selectCardsError } from '../store/cardsSlice';
import { setLobbyIdentity, setViewMode } from '../store/lobbySlice';
import {
  resetSettings,
  setAutoPassOnlyOption,
  setCardScale,
  setLanguage,
  setLockedAngleDeg,
  SUPPORTED_LANGUAGES,
  type SupportedLanguage,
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
  const { t } = useTranslation();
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
  const language = useAppSelector((state) => state.settings.language);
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
        <img src="/tri-snake.svg" alt={t('connectionBar.title')} className="brand-logo" />
        <span>{t('connectionBar.title')}</span>
      </div>

      <div className="nav-toggle">
        <button
          type="button"
          className={viewMode === 'lobby' ? '' : 'secondary-btn'}
          onClick={() => dispatch(setViewMode('lobby'))}
        >
          {t('connectionBar.lobby')}
        </button>
        <button
          type="button"
          className={viewMode === 'scenario' ? '' : 'secondary-btn'}
          onClick={() => dispatch(setViewMode('scenario'))}
        >
          {t('connectionBar.scenario')}
        </button>
        <button
          type="button"
          className={viewMode === 'table' ? '' : 'secondary-btn'}
          onClick={() => dispatch(setViewMode('table'))}
        >
          {t('connectionBar.table')}
        </button>
      </div>

      <form className="connection-form" onSubmit={handleConnect}>
        <input
          type="text"
          value={wsUrl}
          onChange={(e) => setWsUrl(e.target.value)}
          placeholder="ws://localhost:8080/ws"
          aria-label={t('connectionBar.wsUrlAria')}
        />
        <input
          type="text"
          value={playerExternalId || lobbyPlayerId}
          onChange={(e) => setPlayerExternalId(e.target.value)}
          placeholder={t('connectionBar.playerUuid')}
          aria-label={t('connectionBar.playerUuid')}
        />
        <button
          type="button"
          className="secondary-btn"
          onClick={() => setPlayerExternalId(globalThis.crypto.randomUUID())}
          title={t('connectionBar.generateUuidTitle')}
        >
          {t('connectionBar.generateUuid')}
        </button>
        <input
          type="text"
          value={gameId || activeLobby?.gameId || scenarioGameId || ''}
          onChange={(e) => setGameId(e.target.value)}
          placeholder={t('connectionBar.gameUuid')}
          aria-label={t('connectionBar.gameUuid')}
        />
        <label className="checkbox-label">
          <input
            type="checkbox"
            checked={asSpectator}
            onChange={(e) => setAsSpectator(e.target.checked)}
          />
          {t('connectionBar.spectator')}
        </label>
        {connectionStatus === 'disconnected' ? (
          <button type="submit">{t('connectionBar.connect')}</button>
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
              {t('connectionBar.resync')}
            </button>
            <button
              type="button"
              className="danger-btn"
              onClick={() => dispatch(disconnectWs())}
            >
              {t('connectionBar.disconnect')}
            </button>
          </>
        )}
      </form>

      <div className="status-strip">
        <span className={`pill pill-${connectionStatus}`}>
          {t(`connectionBar.status.${connectionStatus}`, {
            defaultValue: connectionStatus.toUpperCase(),
          })}
        </span>
        <span className="meta">
          {t('connectionBar.roundPhase', {
            round,
            phase: translatePhase(t, game?.attributes.phase),
          })}
        </span>
        <span className="meta">{t('connectionBar.active', { name: activeName })}</span>
        <span className="meta">{t('connectionBar.impulse', { name: impulseName })}</span>
        <span className="meta">{t('connectionBar.seq', { seq: lastSequence ?? '-' })}</span>
        {cardsStatus === 'failed' ? (
          <button
            type="button"
            className="secondary-btn"
            title={cardsError ?? undefined}
            onClick={() => dispatch(loadKrcgCards(DEFAULT_KRCG_URL))}
          >
            {t('connectionBar.retryKrcg')}
          </button>
        ) : (
          <span className="meta">
            {cardsStatus === 'loaded'
              ? t('connectionBar.krcgCards', { count: cardsCount })
              : t('connectionBar.krcgStatus', { status: cardsStatus })}
          </span>
        )}
        <button
          type="button"
          className={showSettings ? '' : 'secondary-btn'}
          onClick={() => setShowSettings((prev) => !prev)}
        >
          {t('connectionBar.settings')}
        </button>
      </div>

      {showSettings && (
        <div className="settings-strip" aria-label={t('settings.ariaLabel')}>
          <label className="settings-control">
            <span>{t('settings.language')}</span>
            <select
              aria-label={t('settings.language')}
              value={language}
              onChange={(e) => dispatch(setLanguage(e.target.value as SupportedLanguage))}
            >
              {SUPPORTED_LANGUAGES.map((lang) => (
                <option key={lang} value={lang}>
                  {t(`language.${lang}`)}
                </option>
              ))}
            </select>
          </label>
          <label className="settings-control">
            <span>{t('settings.lockedAngle', { angle: lockedAngleDeg })}</span>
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
            <span>{t('settings.cardSize', { percent: Math.round(cardScale * 100) })}</span>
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
            <span>{t('settings.autoPassOnlyOption')}</span>
          </label>
          <button
            type="button"
            className="secondary-btn"
            onClick={() => dispatch(resetSettings())}
          >
            {t('settings.reset')}
          </button>
        </div>
      )}

      {scenarioGameId && scenarioSeats.length > 0 && (
        <div className="scenario-switcher">
          <span className="meta">{t('connectionBar.controlPlayer')}</span>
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
            {t('connectionBar.autoFollowImpulse')}
          </label>
        </div>
      )}
    </header>
  );
}
