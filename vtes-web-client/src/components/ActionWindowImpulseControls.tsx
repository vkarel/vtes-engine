import { useTranslation } from 'react-i18next';

import { useAppDispatch } from '../store';
import { sendGameMessage } from '../store/wsMiddleware';
import type { ClientActionPrompt } from '../types/protocol';

export interface ActionWindowImpulseControlsProps {
  actionPrompt: ClientActionPrompt;
  gameId: string;
  playerId: string;
  buttonClassName?: string;
  declareBlockedClassName?: string;
}

/**
 * Shared impulse and block-resolution control buttons (Pass Impulse, Decline Blocks,
 * Cease Block, Declare Blocked) used in both {@link ActionPanel} and {@link ContextOverlay}.
 */
export function ActionWindowImpulseControls({
  actionPrompt,
  gameId,
  playerId,
  buttonClassName,
  declareBlockedClassName,
}: ActionWindowImpulseControlsProps) {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();

  return (
    <>
      {actionPrompt.canPassImpulse && (
        <button
          type="button"
          className={buttonClassName}
          onClick={() =>
            dispatch(
              sendGameMessage({
                type: 'PASS_ACTION_IMPULSE',
                gameId,
                playerId,
              }),
            )
          }
        >
          {t('actionPanel.actionWindow.passImpulse')}
        </button>
      )}
      {actionPrompt.canDeclineBlocks && (
        <button
          type="button"
          className={buttonClassName}
          onClick={() =>
            dispatch(
              sendGameMessage({
                type: 'DECLINE_BLOCKS',
                gameId,
                playerId,
              }),
            )
          }
        >
          {t('actionPanel.actionWindow.declineBlocks')}
        </button>
      )}
      {actionPrompt.canCeaseBlock && (
        <button
          type="button"
          className={buttonClassName}
          onClick={() =>
            dispatch(
              sendGameMessage({
                type: 'CEASE_BLOCK',
                gameId,
                playerId,
              }),
            )
          }
        >
          {t('actionPanel.actionWindow.ceaseBlock')}
        </button>
      )}
      {actionPrompt.canDeclareBlocked && (
        <button
          type="button"
          className={declareBlockedClassName ?? buttonClassName}
          onClick={() =>
            dispatch(
              sendGameMessage({
                type: 'DECLARE_BLOCKED',
                gameId,
                playerId,
              }),
            )
          }
        >
          {t('actionPanel.actionWindow.declareBlocked')}
        </button>
      )}
    </>
  );
}
