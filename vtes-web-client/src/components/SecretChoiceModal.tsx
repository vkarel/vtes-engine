import { useState } from 'react';

import { useAppDispatch, useAppSelector } from '../store';
import { sendGameMessage } from '../store/wsMiddleware';

/**
 * Concurrent modal for simultaneous secret-number choices and reveal (e.g. Game of Malkav).
 */
export function SecretChoiceModal() {
  const dispatch = useAppDispatch();
  const game = useAppSelector((state) => state.game.game);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);
  const prompts = useAppSelector((state) => state.game.prompts);
  const [dismissedChoiceId, setDismissedChoiceId] = useState<string | null>(null);

  const secretChoice = prompts?.secretChoice;
  if (!secretChoice || !game) {
    return null;
  }
  if (secretChoice.revealed && dismissedChoiceId === secretChoice.choiceId) {
    return null;
  }

  const viewerStatus = viewerPlayerId
    ? secretChoice.players.find((p) => p.playerId === viewerPlayerId)
    : undefined;
  const canChoose =
    !secretChoice.revealed &&
    Boolean(viewerPlayerId) &&
    Boolean(viewerStatus) &&
    secretChoice.myChoice == null &&
    Boolean(secretChoice.gameActionId);

  const choices: number[] = [];
  for (let n = secretChoice.min; n <= secretChoice.max; n += 1) {
    choices.push(n);
  }

  const submitChoice = (n: number) => {
    if (!viewerPlayerId || !secretChoice.gameActionId) {
      return;
    }
    dispatch(
      sendGameMessage({
        type: 'PROVIDE_GAME_ACTION_ARGUMENT',
        gameId: game.id,
        playerId: viewerPlayerId,
        gameActionId: secretChoice.gameActionId,
        argumentName: 'amount',
        value: String(n),
      }),
    );
  };

  return (
    <div
      style={{
        position: 'fixed',
        inset: 0,
        backgroundColor: 'rgba(0, 0, 0, 0.72)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 1000,
      }}
      role="dialog"
      aria-modal="true"
      aria-label={secretChoice.title}
    >
      <div
        style={{
          backgroundColor: '#1b1d24',
          border: '1px solid #444a5a',
          borderRadius: 10,
          padding: 20,
          minWidth: 360,
          maxWidth: 480,
          color: '#f2f4f8',
          boxShadow: '0 12px 36px rgba(0, 0, 0, 0.55)',
        }}
      >
        <h3 style={{ margin: '0 0 12px 0', fontSize: 18 }}>{secretChoice.title}</h3>

        <div style={{ display: 'flex', flexDirection: 'column', gap: 8, marginBottom: 16 }}>
          {secretChoice.players.map((player) => (
            <div
              key={player.playerId}
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                padding: '6px 10px',
                borderRadius: 6,
                backgroundColor: '#252834',
              }}
            >
              <span>
                {player.playerName}
                {player.playerId === viewerPlayerId ? ' (You)' : ''}
              </span>
              {secretChoice.revealed ? (
                <span>
                  Chose <strong>{player.revealedChoice}</strong>{' '}
                  <span
                    style={{
                      marginLeft: 8,
                      fontWeight: 600,
                      color: (player.poolDelta ?? 0) >= 0 ? '#5ce08a' : '#ff6b6b',
                    }}
                  >
                    {(player.poolDelta ?? 0) >= 0
                      ? `+${player.poolDelta} pool`
                      : `${player.poolDelta} pool`}
                  </span>
                </span>
              ) : (
                <span
                  style={{
                    fontSize: 13,
                    fontWeight: 600,
                    color: player.ready ? '#5ce08a' : '#f0b94a',
                  }}
                >
                  {player.ready ? 'Ready' : 'Choosing...'}
                </span>
              )}
            </div>
          ))}
        </div>

        {!secretChoice.revealed && canChoose && (
          <div>
            <div style={{ fontSize: 13, marginBottom: 8, color: '#c4c9d4' }}>
              Secretly choose a number ({secretChoice.min}–{secretChoice.max}):
            </div>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
              {choices.map((n) => (
                <button
                  key={n}
                  type="button"
                  onClick={() => submitChoice(n)}
                  style={{
                    padding: '8px 14px',
                    borderRadius: 6,
                    border: '1px solid #5c657a',
                    backgroundColor: '#2e3344',
                    color: '#fff',
                    cursor: 'pointer',
                    fontWeight: 600,
                  }}
                >
                  {n}
                </button>
              ))}
            </div>
          </div>
        )}

        {!secretChoice.revealed && secretChoice.myChoice != null && (
          <div style={{ fontSize: 14, color: '#c4c9d4' }}>
            You secretly chose <strong>{secretChoice.myChoice}</strong>. Waiting for other Methuselahs...
          </div>
        )}

        {secretChoice.revealed && (
          <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <button
              type="button"
              onClick={() => setDismissedChoiceId(secretChoice.choiceId)}
              style={{
                padding: '8px 16px',
                borderRadius: 6,
                border: '1px solid #5c657a',
                backgroundColor: '#365880',
                color: '#fff',
                cursor: 'pointer',
                fontWeight: 600,
              }}
            >
              Close
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
