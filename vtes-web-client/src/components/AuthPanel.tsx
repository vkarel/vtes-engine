import { useEffect, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import { useAppDispatch, useAppSelector } from '../store';
import {
  clearAuthError,
  loginAccount,
  logoutAccount,
  oauthStartUrl,
  registerAccount,
  setAuthError,
} from '../store/authSlice';
import { setLobbyIdentity } from '../store/lobbySlice';
import { DismissibleAlert } from './DismissibleAlert';

export function AuthPanel() {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const { providers, user, busy, error } = useAppSelector((state) => state.auth);
  const { playerExternalId, playerName } = useAppSelector((state) => state.lobby);

  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [email, setEmail] = useState('');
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

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    if (!username.trim() || !password) {
      return;
    }
    if (mode === 'register') {
      void dispatch(
        registerAccount({
          username: username.trim(),
          password,
          displayName: displayName.trim() || undefined,
          email: email.trim() || undefined,
        }),
      );
    } else {
      void dispatch(
        loginAccount({
          username: username.trim(),
          password,
        }),
      );
    }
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

  return (
    <div className="lobby-card identity-bar">
      <div className="lobby-header">
        <h3>{t('auth.signInOrRegister')}</h3>
        <div className="prompt-row">
          {providers.passwordEnabled && (
            <>
              <button
                type="button"
                className={mode === 'login' ? '' : 'secondary-btn'}
                onClick={() => setMode('login')}
              >
                {t('auth.signIn')}
              </button>
              <button
                type="button"
                className={mode === 'register' ? '' : 'secondary-btn'}
                onClick={() => setMode('register')}
              >
                {t('auth.createAccount')}
              </button>
            </>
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

      {error && (
        <DismissibleAlert
          message={error}
          actionLabel={t('lobby.dismiss')}
          onAction={() => dispatch(clearAuthError())}
        />
      )}

      {providers.passwordEnabled && (
        <form onSubmit={handleSubmit}>
          <div className="field-row">
            <div className="field-group">
              <label htmlFor="auth-username">{t('auth.username')}</label>
              <input
                id="auth-username"
                type="text"
                autoComplete="username"
                minLength={3}
                maxLength={32}
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                placeholder={t('auth.usernamePlaceholder')}
              />
            </div>
            <div className="field-group">
              <label htmlFor="auth-password">{t('auth.password')}</label>
              <input
                id="auth-password"
                type="password"
                autoComplete={mode === 'register' ? 'new-password' : 'current-password'}
                minLength={mode === 'register' ? 8 : 1}
                maxLength={128}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder={t('auth.passwordPlaceholder')}
              />
            </div>
            {mode === 'register' && (
              <>
                <div className="field-group">
                  <label htmlFor="auth-display-name">{t('auth.displayNameOptional')}</label>
                  <input
                    id="auth-display-name"
                    type="text"
                    maxLength={64}
                    value={displayName}
                    onChange={(e) => setDisplayName(e.target.value)}
                    placeholder={t('lobby.displayNamePlaceholder')}
                  />
                </div>
                <div className="field-group">
                  <label htmlFor="auth-email">{t('auth.emailOptional')}</label>
                  <input
                    id="auth-email"
                    type="email"
                    autoComplete="email"
                    maxLength={255}
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder={t('auth.emailPlaceholder')}
                  />
                </div>
              </>
            )}
            <button
              type="submit"
              disabled={
                busy ||
                !username.trim() ||
                !password ||
                (mode === 'register' && password.length < 8)
              }
            >
              {busy
                ? t('auth.submitting')
                : mode === 'register'
                  ? t('auth.createAccount')
                  : t('auth.signIn')}
            </button>
          </div>
        </form>
      )}

      {providers.oauthProviders.length > 0 && (
        <div className="prompt-row">
          <span className="muted">{t('auth.orContinueWith')}</span>
          {providers.oauthProviders.map((provider) => (
            <a
              key={provider}
              href={oauthStartUrl(provider)}
              className="secondary-btn"
              style={{ textDecoration: 'none', display: 'inline-block' }}
            >
              {t(`auth.continueWith.${provider}`, { defaultValue: provider })}
            </a>
          ))}
        </div>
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

      {!providers.guestDevEnabled && (
        <div className="muted">{t('auth.signInRequiredHint')}</div>
      )}
    </div>
  );
}
