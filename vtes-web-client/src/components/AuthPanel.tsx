import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

import { useAppDispatch, useAppSelector } from '../store';
import { clearAuthError, logoutAccount, setAuthError } from '../store/authSlice';
import { setLobbyIdentity } from '../store/lobbySlice';
import { AuthModal, type AuthModalMode } from './AuthModal';
import { DismissibleAlert } from './DismissibleAlert';

export function AuthPanel() {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const { providers, user, busy, error } = useAppSelector((state) => state.auth);
  const { playerExternalId, playerName } = useAppSelector((state) => state.lobby);

  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<AuthModalMode>('login');
  const [showGuestDev, setShowGuestDev] = useState(false);

  // Surface any OAuth redirect error query param (/?authError=...) once and clean the URL
  useEffect(() => {
    if (typeof window === 'undefined') {
      return;
    }
    const params = new URLSearchParams(window.location.search);
    const authError = params.get('authError');
    if (authError) {
      dispatch(setAuthError(t('auth.oauthError', { code: authError })));
      params.delete('authError');
      const nextSearch = params.toString();
      const nextUrl = `${window.location.pathname}${nextSearch ? `?${nextSearch}` : ''}${window.location.hash}`;
      window.history.replaceState({}, '', nextUrl);
    }
  }, [dispatch, t]);

  const openAuthModal = (mode: AuthModalMode) => {
    setModalMode(mode);
    setModalOpen(true);
  };

  if (user) {
    return (
      <div className="lobby-card identity-bar">
        <div className="lobby-header">
          <div>
            <h3>{t('auth.accountTitle')}</h3>
            <div className="seat-title">
              <strong>{user.displayName}</strong>
              {user.username && <span className="muted">@{user.username}</span>}
              {user.linkedProviders.map((provider) => (
                <span key={provider} className="pill pill-connecting">
                  {t(`auth.provider.${provider}`, { defaultValue: provider })}
                </span>
              ))}
            </div>
          </div>
          <button
            type="button"
            className="secondary-btn"
            disabled={busy}
            onClick={() => void dispatch(logoutAccount())}
          >
            {t('auth.signOut')}
          </button>
        </div>
      </div>
    );
  }

  const hasAuthMethods = providers.passwordEnabled || providers.oauthProviders.length > 0;

  return (
    <div className="lobby-card identity-bar">
      <div className="lobby-header">
        <div>
          <h3>{t('auth.signInOrRegister')}</h3>
          {!providers.guestDevEnabled && (
            <div className="muted">{t('auth.signInRequiredHint')}</div>
          )}
        </div>
        <div className="prompt-row">
          {hasAuthMethods && (
            <button type="button" onClick={() => openAuthModal('login')}>
              {t('auth.signIn')}
            </button>
          )}
          {providers.passwordEnabled && (
            <button
              type="button"
              className="secondary-btn"
              onClick={() => openAuthModal('register')}
            >
              {t('auth.createAccount')}
            </button>
          )}
          {providers.guestDevEnabled && (
            <button
              type="button"
              className="secondary-btn"
              onClick={() => setShowGuestDev((prev) => !prev)}
            >
              {showGuestDev ? t('auth.hideGuestMode') : t('auth.guestMode')}
            </button>
          )}
        </div>
      </div>

      {!modalOpen && error && (
        <DismissibleAlert
          message={error}
          actionLabel={t('lobby.dismiss')}
          onAction={() => dispatch(clearAuthError())}
        />
      )}

      {providers.guestDevEnabled && showGuestDev && (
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
      )}

      <AuthModal open={modalOpen} initialMode={modalMode} onClose={() => setModalOpen(false)} />
    </div>
  );
}
