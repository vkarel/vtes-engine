import { useTranslation } from 'react-i18next';

export interface OverlayWaitingFooterProps {
  waitingForPlayerName: string | null | undefined;
}

/**
 * Shared overlay footer displaying a spinning indicator and the name of the player being awaited.
 */
export function OverlayWaitingFooter({ waitingForPlayerName }: OverlayWaitingFooterProps) {
  const { t } = useTranslation();
  if (!waitingForPlayerName) {
    return null;
  }
  return (
    <div className="overlay-waiting-footer" role="status" aria-live="polite">
      <span className="overlay-waiting-spinner" aria-hidden="true" />
      <span>{t('contextOverlay.waitingForPlayer', { name: waitingForPlayerName })}</span>
    </div>
  );
}
