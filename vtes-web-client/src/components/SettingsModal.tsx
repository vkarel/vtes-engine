import { useEffect } from 'react';
import { useTranslation } from 'react-i18next';

import { useAppDispatch, useAppSelector } from '../store';
import {
  MAX_CARD_SCALE,
  MAX_LOCKED_ANGLE_DEG,
  MAX_TEXT_SCALE,
  MIN_CARD_SCALE,
  MIN_LOCKED_ANGLE_DEG,
  MIN_TEXT_SCALE,
  resetSettings,
  setAutoPassOnlyOption,
  setCardScale,
  setLanguage,
  setLockedAngleDeg,
  setShowClientEventLog,
  setTextScale,
  SUPPORTED_LANGUAGES,
  type SupportedLanguage,
} from '../store/settingsSlice';

export interface SettingsModalProps {
  open: boolean;
  onClose: () => void;
}

/**
 * Modal overlay presenting persisted user configuration controls (language, text size,
 * card size, locked rotation angle, and auto-pass preference).
 */
export function SettingsModal({ open, onClose }: SettingsModalProps) {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const language = useAppSelector((state) => state.settings.language);
  const textScale = useAppSelector((state) => state.settings.textScale);
  const cardScale = useAppSelector((state) => state.settings.cardScale);
  const lockedAngleDeg = useAppSelector((state) => state.settings.lockedAngleDeg);
  const autoPassOnlyOption = useAppSelector((state) => state.settings.autoPassOnlyOption);
  const showClientEventLog = useAppSelector((state) => state.settings.showClientEventLog);

  useEffect(() => {
    if (!open) {
      return;
    }
    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        onClose();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [open, onClose]);

  if (!open) {
    return null;
  }

  return (
    <div
      className="settings-modal-backdrop"
      role="dialog"
      aria-modal="true"
      aria-label={t('settings.ariaLabel')}
      onClick={onClose}
    >
      <div className="settings-modal" onClick={(event) => event.stopPropagation()}>
        <div className="settings-modal-header">
          <h3 className="settings-modal-title">{t('settings.title')}</h3>
          <button
            type="button"
            className="settings-modal-close"
            onClick={onClose}
            aria-label={t('settings.closeAria')}
          >
            ×
          </button>
        </div>

        <div className="settings-modal-body">
          <label className="settings-row">
            <span className="settings-row-label">{t('settings.language')}</span>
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

          <label className="settings-row">
            <span className="settings-row-label">
              {t('settings.textSize', { percent: Math.round(textScale * 100) })}
            </span>
            <input
              type="range"
              min={Math.round(MIN_TEXT_SCALE * 100)}
              max={Math.round(MAX_TEXT_SCALE * 100)}
              step={5}
              value={Math.round(textScale * 100)}
              onChange={(e) => dispatch(setTextScale(Number(e.target.value) / 100))}
            />
          </label>

          <label className="settings-row">
            <span className="settings-row-label">
              {t('settings.cardSize', { percent: Math.round(cardScale * 100) })}
            </span>
            <input
              type="range"
              min={Math.round(MIN_CARD_SCALE * 100)}
              max={Math.round(MAX_CARD_SCALE * 100)}
              step={10}
              value={Math.round(cardScale * 100)}
              onChange={(e) => dispatch(setCardScale(Number(e.target.value) / 100))}
            />
          </label>

          <label className="settings-row">
            <span className="settings-row-label">
              {t('settings.lockedAngle', { angle: lockedAngleDeg })}
            </span>
            <input
              type="range"
              min={MIN_LOCKED_ANGLE_DEG}
              max={MAX_LOCKED_ANGLE_DEG}
              step={5}
              value={lockedAngleDeg}
              onChange={(e) => dispatch(setLockedAngleDeg(Number(e.target.value)))}
            />
          </label>

          <label className="settings-row settings-row-checkbox">
            <input
              type="checkbox"
              checked={autoPassOnlyOption}
              onChange={(e) => dispatch(setAutoPassOnlyOption(e.target.checked))}
            />
            <span>{t('settings.autoPassOnlyOption')}</span>
          </label>

          <label className="settings-row settings-row-checkbox">
            <input
              type="checkbox"
              checked={showClientEventLog}
              onChange={(e) => dispatch(setShowClientEventLog(e.target.checked))}
            />
            <span>{t('settings.showClientEventLog')}</span>
          </label>
        </div>

        <div className="settings-modal-footer">
          <button
            type="button"
            className="secondary-btn"
            onClick={() => dispatch(resetSettings())}
          >
            {t('settings.reset')}
          </button>
          <button type="button" onClick={onClose}>
            {t('settings.close')}
          </button>
        </div>
      </div>
    </div>
  );
}
