import { useEffect, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import {
  DEFAULT_WS_URL,
  FRONTEND_VERSION,
  KRCG_DATA_URL as DEFAULT_KRCG_URL,
} from '../config';
import { useClientUpdateCheck } from '../hooks/useClientUpdateCheck';
import { useServerVersions } from '../hooks/useServerVersions';
import { translatePhase } from '../i18n';
import { useAppDispatch, useAppSelector } from '../store';
import { fetchAuthProviders, fetchCurrentUser, logoutAccount } from '../store/authSlice';
import { loadKrcgCards, selectCardsError } from '../store/cardsSlice';
import { setLobbyIdentity, setViewMode } from '../store/lobbySlice';
import { connectWs, disconnectWs, subscribeGame } from '../store/wsMiddleware';
import type { ClientPlayer, ScenarioSeatIdentity } from '../types/protocol';
import { SettingsModal } from './SettingsModal';
import { readPlayerName } from './tableLayout';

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
  const reconnecting = useAppSelector((state) => state.game.reconnecting);
  const reconnectAttempt = useAppSelector((state) => state.game.reconnectAttempt);
  const superseded = useAppSelector((state) => state.game.superseded);
  const subscribedGameId = useAppSelector((state) => state.game.subscribedGameId);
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
  const authUser = useAppSelector((state) => state.auth.user);
  const scenarioGameId = useAppSelector((state) => state.lobby.scenarioGameId);
  const scenarioSeats = useAppSelector((state) => state.lobby.scenarioSeats);

  useEffect(() => {
    void dispatch(fetchAuthProviders());
    void dispatch(fetchCurrentUser());
  }, [dispatch]);

  const [gameId, setGameId] = useState('');
  const [asSpectator, setAsSpectator] = useState(false);
  const [showSettings, setShowSettings] = useState(false);
  const [autoFollowImpulse, setAutoFollowImpulse] = useState(true);
  const lastAutoSwitchKeyRef = useRef<string | null>(null);
  const serverVersions = useServerVersions(connectionStatus);
  const clientUpdate = useClientUpdateCheck(FRONTEND_VERSION);

  const effectivePlayerId = authUser?.playerId || lobbyPlayerId.trim();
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
    setGameId('');
    dispatch(setLobbyIdentity({ playerExternalId: impulseSeat.playerExternalId }));
    dispatch(
      connectWs({
        wsUrl: DEFAULT_WS_URL,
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
  ]);

  const handleConnect = (event: FormEvent) => {
    event.preventDefault();
    if (!effectivePlayerId) {
      return;
    }
    dispatch(setViewMode('table'));
    dispatch(
      connectWs({
        wsUrl: DEFAULT_WS_URL,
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
  const activeGameName =
    game?.attributes.gameName?.trim() ||
    game?.attributes.GAME_NAME?.trim() ||
    activeLobby?.gameName?.trim() ||
    '';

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
          <button type="submit" disabled={!effectivePlayerId}>
            {t('connectionBar.connect')}
          </button>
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
        {activeGameName && <span className="meta"><strong>{activeGameName}</strong></span>}
        <span
          className={`phase-indicator${
            game?.attributes.phase ? ` is-phase-${game.attributes.phase.toLowerCase()}` : ''
          }`}
        >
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
        <span
          className="meta version-badge"
          title={t('connectionBar.versionTooltip', {
            webClient: FRONTEND_VERSION,
            frontend: serverVersions.gateway ?? t('connectionBar.versionUnavailable'),
            backend: serverVersions.backend ?? t('connectionBar.versionUnavailable'),
          })}
        >
          {t('connectionBar.versionBadge', {
            version: FRONTEND_VERSION,
          })}
        </span>
        {clientUpdate.availableVersion && clientUpdate.isDismissed && (
          <button
            type="button"
            className="update-pill-btn"
            title={t('updateBanner.badgeTitle', { version: clientUpdate.availableVersion })}
            onClick={clientUpdate.applyUpdate}
          >
            {t('updateBanner.updateNow')}
          </button>
        )}
        {authUser && (
          <>
            <span className="meta" title={authUser.username ? `@${authUser.username}` : authUser.displayName}>
              {t('auth.signedInAs', { name: authUser.displayName })}
            </span>
            <button
              type="button"
              className="secondary-btn"
              onClick={() => void dispatch(logoutAccount())}
            >
              {t('auth.signOut')}
            </button>
          </>
        )}
        <button
          type="button"
          className={showSettings ? '' : 'secondary-btn'}
          onClick={() => setShowSettings((prev) => !prev)}
        >
          {t('connectionBar.settings')}
        </button>
      </div>

      <SettingsModal open={showSettings} onClose={() => setShowSettings(false)} />

      {clientUpdate.availableVersion && !clientUpdate.isDismissed && (
        <div className="update-banner" role="status" aria-live="polite">
          <span>
            {t('updateBanner.available', { version: clientUpdate.availableVersion })}
          </span>
          <div className="update-banner-actions">
            <button type="button" onClick={clientUpdate.applyUpdate}>
              {t('updateBanner.updateNow')}
            </button>
            <button type="button" className="secondary-btn" onClick={clientUpdate.dismiss}>
              {t('updateBanner.later')}
            </button>
          </div>
        </div>
      )}

      {reconnecting && (
        <div className="update-banner" role="status" aria-live="polite">
          <span>{t('connectionBar.reconnectingBanner', { attempt: reconnectAttempt })}</span>
          <div className="update-banner-actions">
            <button
              type="button"
              onClick={() => {
                if (effectivePlayerId) {
                  dispatch(
                    connectWs({
                      wsUrl: DEFAULT_WS_URL,
                      playerExternalId: effectivePlayerId,
                      gameId: subscribedGameId || effectiveGameId || undefined,
                      asSpectator,
                    }),
                  );
                }
              }}
            >
              {t('connectionBar.reconnectNow')}
            </button>
          </div>
        </div>
      )}

      {superseded && (
        <div className="update-banner" role="status" aria-live="polite">
          <span>{t('connectionBar.supersededBanner')}</span>
          <div className="update-banner-actions">
            <button
              type="button"
              disabled={!effectivePlayerId}
              onClick={() => {
                if (effectivePlayerId) {
                  dispatch(
                    connectWs({
                      wsUrl: DEFAULT_WS_URL,
                      playerExternalId: effectivePlayerId,
                      gameId: subscribedGameId || effectiveGameId || undefined,
                      asSpectator,
                    }),
                  );
                }
              }}
            >
              {t('connectionBar.takeOverHere')}
            </button>
          </div>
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
                  setGameId('');
                  dispatch(setLobbyIdentity({ playerExternalId: seat.playerExternalId }));
                  dispatch(setViewMode('table'));
                  dispatch(
                    connectWs({
                      wsUrl: DEFAULT_WS_URL,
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
