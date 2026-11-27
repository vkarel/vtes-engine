import { useState, type FormEvent } from 'react';

import { useAppDispatch, useAppSelector } from '../store';
import { selectCardById } from '../store/cardsSlice';
import { clearError } from '../store/gameSlice';
import { sendGameMessage } from '../store/wsMiddleware';
import type { ClientChooseAction } from '../types/protocol';

export function ActionPanel() {
  const dispatch = useAppDispatch();
  const game = useAppSelector((state) => state.game.game);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);
  const prompts = useAppSelector((state) => state.game.prompts);
  const lastError = useAppSelector((state) => state.game.lastError);
  const eventLog = useAppSelector((state) => state.game.eventLog);

  const selectedEntity = selectedEntityId ? entitiesById[selectedEntityId] ?? null : null;
  const krcgCard = useAppSelector((state) =>
    selectCardById(state, selectedEntity?.cardId),
  );

  const [argumentInput, setArgumentInput] = useState('');

  const viewer = viewerPlayerId ? playersById[viewerPlayerId] ?? null : null;
  const gameId = game?.id ?? null;

  const dispatchChooseAction = (choice: ClientChooseAction) => {
    if (!gameId || !viewerPlayerId) {
      return;
    }
    dispatch(
      sendGameMessage({
        type: 'CHOOSE_GAME_ACTION',
        gameId,
        playerId: viewerPlayerId,
        actionId: choice.actionId,
        subjectId: choice.subjectId ?? null,
        providerId: choice.providerId ?? null,
      }),
    );
  };

  const handleArgumentSubmit = (event: FormEvent) => {
    event.preventDefault();
    if (!gameId || !viewerPlayerId || !prompts?.argumentPrompt || !argumentInput.trim()) {
      return;
    }
    dispatch(
      sendGameMessage({
        type: 'PROVIDE_GAME_ACTION_ARGUMENT',
        gameId,
        playerId: viewerPlayerId,
        gameActionId: prompts.argumentPrompt.gameActionId,
        argumentName: prompts.argumentPrompt.argumentName,
        value: argumentInput.trim(),
      }),
    );
    setArgumentInput('');
  };

  return (
    <aside className="action-panel">
      {lastError && (
        <div className="error-banner" role="alert">
          <div>
            <strong>{lastError.code}</strong>: {lastError.message}
          </div>
          <button
            type="button"
            className="secondary-btn"
            onClick={() => dispatch(clearError())}
          >
            Dismiss
          </button>
        </div>
      )}

      <section className="panel-section">
        <h3>Card / Entity Inspector</h3>
        {selectedEntity ? (
          <div className="inspector">
            {krcgCard?.url && (
              <img
                src={krcgCard.url}
                alt={krcgCard.name}
                className="card-preview"
              />
            )}
            <div className="inspector-meta">
              <div className="card-name">{krcgCard?.name ?? selectedEntity.type}</div>
              <div className="muted">
                Region: {selectedEntity.region}
                {selectedEntity.cardId ? ` | ID ${selectedEntity.cardId}` : ''}
              </div>
              {krcgCard?.cardText && <p className="card-text">{krcgCard.cardText}</p>}
            </div>
            {selectedEntity.usableGameActions && selectedEntity.usableGameActions.length > 0 && (
              <div className="button-list">
                {selectedEntity.usableGameActions.map((choice, idx) => (
                  <button
                    key={`${choice.actionId}-${idx}`}
                    type="button"
                    onClick={() => dispatchChooseAction(choice)}
                  >
                    {choice.actionId}
                  </button>
                ))}
              </div>
            )}
          </div>
        ) : (
          <div className="muted">Click any card or minion on the table to inspect details.</div>
        )}
      </section>

      <section className="panel-section">
        <h3>Available Actions & Prompts</h3>
        {viewer?.possibleGameActions && viewer.possibleGameActions.length > 0 && (
          <div className="button-list">
            {viewer.possibleGameActions.map((choice, idx) => (
              <button
                key={`${choice.actionId}-${idx}`}
                type="button"
                onClick={() => dispatchChooseAction(choice)}
              >
                {choice.actionId}
              </button>
            ))}
          </div>
        )}

        {prompts?.argumentPrompt && (
          <form className="prompt-card" onSubmit={handleArgumentSubmit}>
            <div className="prompt-title">
              Argument: {prompts.argumentPrompt.argumentName} (
              {prompts.argumentPrompt.gameActionDefinitionId})
            </div>
            <div className="prompt-row">
              <input
                type="text"
                value={argumentInput}
                onChange={(e) => setArgumentInput(e.target.value)}
                placeholder={
                  selectedEntity
                    ? `Value (selected ${selectedEntity.id})`
                    : 'Enter argument value / entity UUID'
                }
              />
              {selectedEntity && (
                <button
                  type="button"
                  className="secondary-btn"
                  onClick={() => setArgumentInput(selectedEntity.id)}
                >
                  Use Selected
                </button>
              )}
              <button type="submit">Submit</button>
            </div>
          </form>
        )}

        {prompts?.actionPrompt && gameId && viewerPlayerId && (
          <div className="prompt-card">
            <div className="prompt-title">Action Window ({prompts.actionPrompt.state})</div>
            <div className="button-list">
              {prompts.actionPrompt.canPassImpulse && (
                <button
                  type="button"
                  onClick={() =>
                    dispatch(
                      sendGameMessage({
                        type: 'PASS_ACTION_IMPULSE',
                        gameId,
                        playerId: viewerPlayerId,
                      }),
                    )
                  }
                >
                  Pass Impulse
                </button>
              )}
              {prompts.actionPrompt.canDeclineBlocks && (
                <button
                  type="button"
                  onClick={() =>
                    dispatch(
                      sendGameMessage({
                        type: 'DECLINE_BLOCKS',
                        gameId,
                        playerId: viewerPlayerId,
                      }),
                    )
                  }
                >
                  Decline Blocks
                </button>
              )}
              {prompts.actionPrompt.canCeaseBlock && (
                <button
                  type="button"
                  onClick={() =>
                    dispatch(
                      sendGameMessage({
                        type: 'CEASE_BLOCK',
                        gameId,
                        playerId: viewerPlayerId,
                      }),
                    )
                  }
                >
                  Cease Block
                </button>
              )}
              {prompts.actionPrompt.canDeclareBlocked && (
                <button
                  type="button"
                  onClick={() =>
                    dispatch(
                      sendGameMessage({
                        type: 'DECLARE_BLOCKED',
                        gameId,
                        playerId: viewerPlayerId,
                      }),
                    )
                  }
                >
                  Declare Blocked
                </button>
              )}
              {prompts.actionPrompt.eligibleBlockerIds.map((minionId) => (
                <button
                  key={minionId}
                  type="button"
                  onClick={() =>
                    dispatch(
                      sendGameMessage({
                        type: 'DECLARE_BLOCK',
                        gameId,
                        playerId: viewerPlayerId,
                        minionId,
                      }),
                    )
                  }
                >
                  Block ({minionId.slice(0, 8)})
                </button>
              ))}
            </div>
          </div>
        )}

        {prompts?.referendumPrompt?.canPassImpulse && gameId && viewerPlayerId && (
          <div className="prompt-card">
            <div className="prompt-title">Referendum ({prompts.referendumPrompt.state})</div>
            <button
              type="button"
              onClick={() =>
                dispatch(
                  sendGameMessage({
                    type: 'PASS_REFERENDUM_IMPULSE',
                    gameId,
                    playerId: viewerPlayerId,
                  }),
                )
              }
            >
              Pass Referendum Impulse
            </button>
          </div>
        )}

        {prompts?.combatPrompt?.canPassImpulse && gameId && viewerPlayerId && (
          <div className="prompt-card">
            <div className="prompt-title">Combat ({prompts.combatPrompt.step})</div>
            <button
              type="button"
              onClick={() =>
                dispatch(
                  sendGameMessage({
                    type: 'PASS_COMBAT_IMPULSE',
                    gameId,
                    playerId: viewerPlayerId,
                  }),
                )
              }
            >
              Pass Combat Impulse
            </button>
          </div>
        )}
      </section>

      <section className="panel-section log-section">
        <h3>Client Event Log</h3>
        <ul className="event-log">
          {eventLog.map((entry, idx) => (
            <li key={idx}>{entry}</li>
          ))}
        </ul>
      </section>
    </aside>
  );
}
