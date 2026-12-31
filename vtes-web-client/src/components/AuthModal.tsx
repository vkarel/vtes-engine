import { useEffect, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import { useAppDispatch, useAppSelector } from '../store';
import {
  clearAuthError,
  loginAccount,
  oauthStartUrl,
  registerAccount,
} from '../store/authSlice';
import { DismissibleAlert } from './DismissibleAlert';
import { Modal } from './Modal';

export type AuthModalMode = 'login' | 'register';

export interface AuthModalProps {
  open: boolean;
  initialMode: AuthModalMode;
  onClose: () => void;
}

function SsoProviderIcon({ provider }: { provider: string }) {
  if (provider === 'google') {
    return (
      <svg
        className="auth-sso-icon"
        viewBox="0 0 24 24"
        width="18"
        height="18"
        aria-hidden="true"
      >
        <path
          fill="#4285F4"
          d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"
        />
        <path
          fill="#34A853"
          d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"
        />
        <path
          fill="#FBBC05"
          d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"
        />
        <path
          fill="#EA4335"
          d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"
        />
      </svg>
    );
  }
  if (provider === 'discord') {
    return (
      <svg
        className="auth-sso-icon"
        viewBox="0 0 24 24"
        width="18"
        height="18"
        aria-hidden="true"
      >
        <path
          fill="currentColor"
          d="M20.317 4.37a19.791 19.791 0 0 0-4.885-1.515.074.074 0 0 0-.079.037c-.21.375-.444.864-.608 1.25a18.27 18.27 0 0 0-5.487 0 12.64 12.64 0 0 0-.617-1.25.077.077 0 0 0-.079-.037A19.736 19.736 0 0 0 3.677 4.37a.07.07 0 0 0-.032.027C.533 9.046-.32 13.58.099 18.057a.082.082 0 0 0 .031.057 19.9 19.9 0 0 0 5.993 3.03.078.078 0 0 0 .084-.028c.462-.63.874-1.295 1.226-1.994.021-.041.001-.09-.041-.106a13.107 13.107 0 0 1-1.872-.892.077.077 0 0 1-.008-.128 10.2 10.2 0 0 0 .372-.292.074.074 0 0 1 .077-.01c3.928 1.793 8.18 1.793 12.062 0a.074.074 0 0 1 .078.01c.12.098.246.198.373.292a.077.077 0 0 1-.006.127 12.299 12.299 0 0 1-1.873.892.077.077 0 0 0-.041.107c.36.698.772 1.362 1.225 1.993a.076.076 0 0 0 .084.028 19.839 19.839 0 0 0 6.002-3.03.077.077 0 0 0 .032-.054c.5-5.177-.838-9.674-3.549-13.66a.061.061 0 0 0-.031-.028zM8.02 15.33c-1.183 0-2.157-1.085-2.157-2.419 0-1.333.956-2.419 2.157-2.419 1.21 0 2.176 1.096 2.157 2.42 0 1.333-.956 2.418-2.157 2.418zm7.975 0c-1.183 0-2.157-1.085-2.157-2.419 0-1.333.955-2.419 2.157-2.419 1.21 0 2.176 1.096 2.157 2.42 0 1.333-.946 2.418-2.157 2.418z"
        />
      </svg>
    );
  }
  return null;
}

/**
 * Top-down authentication modal supporting local Sign In / Create Account and branded SSO
 * provider buttons (Google, Discord) at the bottom.
 */
export function AuthModal({ open, initialMode, onClose }: AuthModalProps) {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const { providers, user, busy, error } = useAppSelector((state) => state.auth);

  const [mode, setMode] = useState<AuthModalMode>(initialMode);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [email, setEmail] = useState('');

  useEffect(() => {
    if (open) {
      setMode(initialMode);
      dispatch(clearAuthError());
    }
  }, [dispatch, initialMode, open]);

  useEffect(() => {
    if (open && user) {
      setPassword('');
      onClose();
    }
  }, [onClose, open, user]);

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

  const title =
    providers.passwordEnabled && mode === 'register'
      ? t('auth.createAccount')
      : t('auth.signIn');

  return (
    <Modal
      open={open}
      title={title}
      ariaLabel={title}
      closeAriaLabel={t('auth.closeAria')}
      onClose={onClose}
      backdropClassName="settings-modal-backdrop"
      dialogClassName="settings-modal auth-modal"
      headerClassName="settings-modal-header"
      titleClassName="settings-modal-title"
      closeButtonClassName="settings-modal-close"
    >
      <div className="settings-modal-body auth-modal-body">
        {providers.passwordEnabled && (
          <div className="auth-modal-tabs" role="tablist">
            <button
              type="button"
              role="tab"
              aria-selected={mode === 'login'}
              className={mode === 'login' ? '' : 'secondary-btn'}
              onClick={() => {
                setMode('login');
                dispatch(clearAuthError());
              }}
            >
              {t('auth.signIn')}
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={mode === 'register'}
              className={mode === 'register' ? '' : 'secondary-btn'}
              onClick={() => {
                setMode('register');
                dispatch(clearAuthError());
              }}
            >
              {t('auth.createAccount')}
            </button>
          </div>
        )}

        {error && (
          <DismissibleAlert
            message={error}
            actionLabel={t('lobby.dismiss')}
            onAction={() => dispatch(clearAuthError())}
          />
        )}

        {providers.passwordEnabled && (
          <form className="auth-form" onSubmit={handleSubmit}>
            <div className="field-group">
              <label htmlFor="auth-username">{t('auth.username')}</label>
              <input
                id="auth-username"
                type="text"
                autoComplete="username"
                minLength={3}
                maxLength={32}
                required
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
                required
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
              className="auth-submit-btn"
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
          </form>
        )}

        {providers.oauthProviders.length > 0 && (
          <>
            {providers.passwordEnabled && (
              <div className="auth-divider">
                <span>{t('auth.orDivider')}</span>
              </div>
            )}
            <div className="auth-sso-list">
              {providers.oauthProviders.map((provider) => (
                <a
                  key={provider}
                  href={oauthStartUrl(provider)}
                  className={`auth-sso-btn is-${provider}`}
                >
                  <SsoProviderIcon provider={provider} />
                  <span>{t(`auth.continueWith.${provider}`, { defaultValue: provider })}</span>
                </a>
              ))}
            </div>
          </>
        )}
      </div>
    </Modal>
  );
}
