import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

import { useAppDispatch, useAppSelector } from '../store';
import { clearAuthError, logoutAccount, setAuthError } from '../store/authSlice';
import { AuthModal, type AuthModalMode } from './AuthModal';
import { DismissibleAlert } from './DismissibleAlert';

export function AuthPanel() {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const { providers, user, busy, error } = useAppSelector((state) => state.auth);

  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<AuthModalMode>('login');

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
              {user.guest && <span className="pill pill-waiting">{t('auth.guestBadge')}</span>}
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

  const hasSignInMethods = providers.passwordEnabled || providers.oauthProviders.length > 0;

  return (
    <div className="lobby-card identity-bar">
      <div className="lobby-header">
        <div>
          <h3>{t('auth.signInOrRegister')}</h3>
          <div className="muted">{t('auth.signInRequiredHint')}</div>
        </div>
        <div className="prompt-row">
          {hasSignInMethods && (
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
          {providers.guestPlayEnabled && (
            <button
              type="button"
              className="secondary-btn"
              onClick={() => openAuthModal('guest')}
            >
              {t('auth.playAsGuest')}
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

      <AuthModal open={modalOpen} initialMode={modalMode} onClose={() => setModalOpen(false)} />
    </div>
  );
}
