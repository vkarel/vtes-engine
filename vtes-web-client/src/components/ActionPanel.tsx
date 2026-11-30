import { useEffect, useRef, useState } from 'react';

import { useAppDispatch, useAppSelector } from '../store';
import { resolveEntityCardImageUrl, selectCardById } from '../store/cardsSlice';
import { clearError, selectEntity } from '../store/gameSlice';
import { sendGameMessage } from '../store/wsMiddleware';
import type {
  ClientAction,
  ClientChooseAction,
  ClientEntity,
  ClientGameAction,
  ClientPlayer,
  KrcgCard,
} from '../types/protocol';
import { ActionLogTree } from './ActionLogTree';
import { ArgumentPromptForm } from './ArgumentPromptForm';
import { resolveAutoPassCommand } from './autoPassUtils';
import {
  buildChooseStrikeCommand,
  computePreventionAmount,
  formatStrikeOptionLabel,
  getCombatantStrength,
} from './combatPromptUtils';
import { isEntityLocked, readEntityAttr } from './tableLayout';
import {
  extractEntityDisciplines,
  resolveClanIconUrl,
} from './vtesIcons';

const STANDARD_ACTION_LABELS: Record<string, string> = {
  standard_bleed: 'Bleed',
  standard_hunt: 'Hunt',
  standard_influence_to: 'Influence (+Blood)',
  standard_influence_from: 'Influence (-Blood)',
  standard_influence_out: 'Influence Out',
  standard_influence_draw_crypt: 'Draw Crypt Card (4 Tr, 1 Pool)',
  standard_discard_card: 'Discard Card',
  standard_unlock_edge: 'Unlock (The Edge)',
  standard_leave_torpor: 'Leave Torpor',
  standard_rescue_from_torpor: 'Rescue from Torpor',
  standard_pass_cancel_priority: 'Pass Cancel Priority',
  standard_cast_votes: 'Cast Votes',
  standard_cast_ballot: 'Cast Ballot',
  payRemainingCost: 'Pay Remaining Cost',
};

function resolvePlayerName(
  playerId: string | null | undefined,
  playersById: Record<string, ClientPlayer>,
): string | null {
  if (!playerId) {
    return null;
  }
  const player = playersById[playerId];
  return player?.attributes?.name ?? playerId.slice(0, 8);
}

function resolveEntityName(
  entityId: string | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): string | null {
  if (!entityId) {
    return null;
  }
  const entity = entitiesById[entityId];
  if (!entity) {
    return null;
  }
  if (entity.cardId && cardsById[entity.cardId]) {
    return cardsById[entity.cardId].name;
  }
  return entity.cardId ?? entity.type;
}

function resolveReferenceLabel(
  rawValue: string,
  playersById: Record<string, ClientPlayer>,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): string {
  const playerName = playersById[rawValue]?.attributes?.name;
  if (playerName) {
    return playerName;
  }
  const entityName = resolveEntityName(rawValue, entitiesById, cardsById);
  if (entityName) {
    return entityName;
  }
  return rawValue;
}

function formatActionTitle(
  action: ClientAction,
  cardsById: Record<string, KrcgCard>,
): string {
  if (action.cardId && cardsById[action.cardId]) {
    return cardsById[action.cardId].name;
  }
  const defId = action.actionDefinitionId;
  if (STANDARD_ACTION_LABELS[defId]) {
    return STANDARD_ACTION_LABELS[defId];
  }
  const colonIdx = defId.indexOf(':');
  if (colonIdx > 0 && cardsById[defId.slice(0, colonIdx)]) {
    return `${cardsById[defId.slice(0, colonIdx)].name} (${defId.slice(colonIdx + 1)})`;
  }
  if (cardsById[defId]) {
    return cardsById[defId].name;
  }
  return defId;
}

function formatGameActionTitle(
  gameAction: ClientGameAction,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): string {
  return formatActionChoiceLabel(
    {
      actionId: gameAction.gameActionId,
      subjectId: gameAction.subjectId,
      providerId: gameAction.providerId,
    },
    undefined,
    entitiesById,
    cardsById,
  );
}

function formatEndPhaseLabel(phase: string | undefined): string {
  switch (phase) {
    case 'UNLOCK':
      return 'End Unlock Phase';
    case 'MASTER':
      return 'End Master Phase';
    case 'MINION':
      return 'End Minion Phase';
    case 'INFLUENCE':
      return 'End Influence Phase';
    case 'DISCARD':
      return 'End Turn';
    default:
      return 'End Phase';
  }
}

/**
 * Formats player and entity game action buttons using human-readable standard names and resolved
 * KRCG card names instead of raw definition or numeric card IDs.
 */
export function formatActionChoiceLabel(
  choice: ClientChooseAction,
  phase: string | undefined,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): string {
  if (choice.actionId === 'standard_end_phase') {
    return formatEndPhaseLabel(phase);
  }
  const standardLabel = STANDARD_ACTION_LABELS[choice.actionId];
  if (standardLabel) {
    return standardLabel;
  }
  const directCard = cardsById[choice.actionId];
  if (directCard) {
    return directCard.name;
  }
  const colonIdx = choice.actionId.indexOf(':');
  if (colonIdx > 0) {
    const prefixCard = cardsById[choice.actionId.slice(0, colonIdx)];
    if (prefixCard) {
      return `${prefixCard.name} (${choice.actionId.slice(colonIdx + 1)})`;
    }
  }
  const providerEntity = choice.providerId ? entitiesById[choice.providerId] : undefined;
  const providerCard = providerEntity?.cardId ? cardsById[providerEntity.cardId] : undefined;
  if (providerCard) {
    return `${providerCard.name} (${choice.actionId})`;
  }
  return choice.actionId;
}

function buildKrcgMetaLine(krcgCard: KrcgCard): string {
  const parts: string[] = [];
  if (krcgCard.types.length > 0) {
    parts.push(krcgCard.types.join(' / '));
  }
  if (krcgCard.clans && krcgCard.clans.length > 0) {
    parts.push(krcgCard.clans.join(' / '));
  }
  if (krcgCard.capacity !== undefined) {
    parts.push(`Cap ${krcgCard.capacity}`);
  }
  if (krcgCard.group) {
    parts.push(krcgCard.group);
  }
  if (krcgCard.disciplines && krcgCard.disciplines.length > 0) {
    parts.push(krcgCard.disciplines.join(' '));
  }
  if (krcgCard.cost) {
    parts.push(`Cost ${krcgCard.cost}`);
  }
  return parts.join(' · ');
}

function buildEntityStats(entity: ClientEntity): string[] {
  const stats: string[] = [];
  const blood = readEntityAttr(entity, 'blood');
  if (blood !== null) {
    stats.push(`Blood ${blood}`);
  }
  const capacity = readEntityAttr(entity, 'capacity');
  if (capacity !== null) {
    stats.push(`Cap ${capacity}`);
  }
  const life = readEntityAttr(entity, 'life');
  if (life !== null) {
    stats.push(`Life ${life}`);
  }
  const bleed = readEntityAttr(entity, 'bleedAmount');
  if (bleed !== null) {
    stats.push(`Bleed ${bleed}`);
  }
  const stealth = readEntityAttr(entity, 'stealth');
  if (stealth !== null && stealth !== '0') {
    stats.push(`Stealth ${stealth}`);
  }
  const intercept = readEntityAttr(entity, 'intercept');
  if (intercept !== null && intercept !== '0') {
    stats.push(`Intercept ${intercept}`);
  }
  const strength = readEntityAttr(entity, 'strength');
  if (strength !== null && strength !== '1') {
    stats.push(`Strength ${strength}`);
  }
  const title = readEntityAttr(entity, 'title');
  if (title) {
    const city = readEntityAttr(entity, 'city');
    const titleText = city ? `${title} (${city})` : title;
    const contestedTitle = readEntityAttr(entity, 'contestedTitle') === 'true';
    stats.push(contestedTitle ? `Contested Title: ${titleText}` : titleText);
  }
  if (isEntityLocked(entity)) {
    stats.push('Locked');
  }
  return stats;
}

export function ActionPanel() {
  const dispatch = useAppDispatch();
  const connectionStatus = useAppSelector((state) => state.game.connectionStatus);
  const game = useAppSelector((state) => state.game.game);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);
  const isSpectator = useAppSelector((state) => state.game.isSpectator);
  const lastSequence = useAppSelector((state) => state.game.lastSequence);
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);
  const currentAction = useAppSelector((state) => state.game.action);
  const currentGameAction = useAppSelector((state) => state.game.gameAction);
  const referendum = useAppSelector((state) => state.game.referendum);
  const combat = useAppSelector((state) => state.game.combat);
  const actionLog = useAppSelector((state) => state.game.actionLog);
  const prompts = useAppSelector((state) => state.game.prompts);
  const lastError = useAppSelector((state) => state.game.lastError);
  const eventLog = useAppSelector((state) => state.game.eventLog);
  const cardsById = useAppSelector((state) => state.cards.cardsById);
  const autoPassOnlyOption = useAppSelector((state) => state.settings.autoPassOnlyOption);

  const lastAutoPassKeyRef = useRef<string | null>(null);

  const selectedEntity = selectedEntityId ? entitiesById[selectedEntityId] ?? null : null;
  const krcgCard = useAppSelector((state) =>
    selectCardById(state, selectedEntity?.cardId),
  );
  const previewImageUrl =
    selectedEntity?.region === 'CONTESTED' && krcgCard?.url
      ? krcgCard.url
      : resolveEntityCardImageUrl(selectedEntity, krcgCard);
  const [failedImageUrl, setFailedImageUrl] = useState<string | null>(null);
  const [failedIconUrls, setFailedIconUrls] = useState<Record<string, boolean>>({});

  useEffect(() => {
    setFailedImageUrl(null);
    setFailedIconUrls({});
  }, [previewImageUrl, selectedEntityId]);

  const viewer = viewerPlayerId ? playersById[viewerPlayerId] ?? null : null;
  const gameId = game?.id ?? null;
  const phase = game?.attributes?.phase;

  useEffect(() => {
    if (
      !autoPassOnlyOption ||
      connectionStatus !== 'connected' ||
      lastError ||
      lastSequence === null
    ) {
      return;
    }
    const cmd = resolveAutoPassCommand({
      gameId,
      viewerPlayerId,
      isSpectator,
      viewer,
      entitiesById,
      prompts,
    });
    if (!cmd) {
      return;
    }
    const dedupeKey = `${gameId}:${viewerPlayerId}:${lastSequence}:${cmd.type}`;
    if (lastAutoPassKeyRef.current === dedupeKey) {
      return;
    }
    const timer = globalThis.setTimeout(() => {
      lastAutoPassKeyRef.current = dedupeKey;
      dispatch(sendGameMessage(cmd));
    }, 150);
    return () => {
      globalThis.clearTimeout(timer);
    };
  }, [
    autoPassOnlyOption,
    connectionStatus,
    dispatch,
    entitiesById,
    gameId,
    isSpectator,
    lastError,
    lastSequence,
    prompts,
    viewer,
    viewerPlayerId,
  ]);

  const dispatchChooseAction = (choice: ClientChooseAction) => {
    if (!gameId || !viewerPlayerId) {
      return;
    }
    dispatch(selectEntity(null));
    dispatch(
      sendGameMessage({
        type: 'CHOOSE_GAME_ACTION',
        gameId,
        playerId: viewerPlayerId,
        actionId: choice.actionId,
        ...(choice.subjectId ? { subjectId: choice.subjectId } : {}),
        ...(choice.providerId ? { providerId: choice.providerId } : {}),
      }),
    );
  };

  const krcgMetaLine = krcgCard ? buildKrcgMetaLine(krcgCard) : '';
  const entityStats = selectedEntity ? buildEntityStats(selectedEntity) : [];
  const selectedClan = selectedEntity ? readEntityAttr(selectedEntity, 'clan') : null;
  const selectedClanIconUrl = resolveClanIconUrl(selectedClan);
  const selectedDisciplines = selectedEntity ? extractEntityDisciplines(selectedEntity) : [];

  const actingPlayerName = currentAction
    ? resolvePlayerName(currentAction.actingPlayerId, playersById)
    : null;
  const actingMinionName = currentAction
    ? resolveEntityName(currentAction.actingMinionId, entitiesById, cardsById)
    : null;
  const targetPlayerName = currentAction
    ? resolvePlayerName(currentAction.targetPlayerId, playersById)
    : null;
  const targetMinionName = currentAction
    ? resolveEntityName(currentAction.targetMinionId, entitiesById, cardsById)
    : null;
  const targetCardName = currentAction
    ? resolveEntityName(currentAction.targetCardId, entitiesById, cardsById)
    : null;
  const blockerEntity = currentAction?.blockingMinionId
    ? entitiesById[currentAction.blockingMinionId]
    : undefined;
  const blockingMinionName = currentAction
    ? resolveEntityName(currentAction.blockingMinionId, entitiesById, cardsById)
    : null;
  const blockingPlayerName = currentAction
    ? resolvePlayerName(
        blockerEntity?.controllerId ?? currentAction.currentBlockingPlayerId,
        playersById,
      )
    : null;
  const actionArgs = currentAction?.arguments ? Object.entries(currentAction.arguments) : [];
  const gameActionArgs = currentGameAction?.arguments
    ? Object.entries(currentGameAction.arguments)
    : [];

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
            {previewImageUrl && failedImageUrl !== previewImageUrl && (
              <img
                src={previewImageUrl}
                alt={
                  krcgCard?.name ??
                  (selectedEntity.region === 'UNCONTROLLED'
                    ? 'Uncontrolled Crypt Card'
                    : selectedEntity.type)
                }
                className="card-preview"
                onError={() => setFailedImageUrl(previewImageUrl)}
              />
            )}
            <div className="inspector-meta">
              <div className="card-name">
                {krcgCard?.name ??
                  (selectedEntity.cardId
                    ? `Card ${selectedEntity.cardId}`
                    : selectedEntity.region === 'UNCONTROLLED'
                      ? 'Uncontrolled Crypt Card'
                      : selectedEntity.type)}
              </div>
              {krcgMetaLine && <div className="card-meta-line">{krcgMetaLine}</div>}
              <div className="muted">
                Region: {selectedEntity.region}
                {selectedEntity.cardId ? ` | ID ${selectedEntity.cardId}` : ''}
              </div>
              {(selectedClan || selectedDisciplines.length > 0) && (
                <div className="entity-vampire-icons">
                  {selectedClan &&
                    (selectedClanIconUrl && !failedIconUrls[selectedClanIconUrl] ? (
                      <span className="vtes-icon-chip" title={`Clan: ${selectedClan}`}>
                        <img
                          className="vtes-clan-icon"
                          src={selectedClanIconUrl}
                          alt={selectedClan}
                          onError={() =>
                            setFailedIconUrls((prev) => ({ ...prev, [selectedClanIconUrl]: true }))
                          }
                        />
                      </span>
                    ) : (
                      <span className="entity-stat-pill">{selectedClan}</span>
                    ))}
                  {selectedDisciplines.map((disc) =>
                    !failedIconUrls[disc.url] ? (
                      <span
                        key={`${disc.code}-${disc.level}`}
                        className="vtes-icon-chip"
                        title={`${disc.name} (${disc.level})`}
                      >
                        <img
                          className="vtes-disc-icon"
                          src={disc.url}
                          alt={`${disc.name} (${disc.level})`}
                          onError={() =>
                            setFailedIconUrls((prev) => ({ ...prev, [disc.url]: true }))
                          }
                        />
                      </span>
                    ) : (
                      <span key={`${disc.code}-${disc.level}`} className="entity-stat-pill">
                        {disc.level === 'SUPERIOR'
                          ? disc.code.toUpperCase()
                          : disc.code.toLowerCase()}
                      </span>
                    ),
                  )}
                </div>
              )}
              {entityStats.length > 0 && (
                <div className="entity-stats">
                  {entityStats.map((stat) => (
                    <span key={stat} className="entity-stat-pill">
                      {stat}
                    </span>
                  ))}
                </div>
              )}
              {krcgCard?.cardText && <p className="card-text">{krcgCard.cardText}</p>}
            </div>
            {selectedEntity.usableGameActions && selectedEntity.usableGameActions.length > 0 && (
              <div className="button-list">
                {selectedEntity.usableGameActions.map((choice, idx) => (
                  <button
                    key={`${choice.actionId}-${choice.providerId ?? ''}-${idx}`}
                    type="button"
                    onClick={() => dispatchChooseAction(choice)}
                  >
                    {formatActionChoiceLabel(choice, phase, entitiesById, cardsById)}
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
                key={`${choice.actionId}-${choice.providerId ?? ''}-${idx}`}
                type="button"
                onClick={() => dispatchChooseAction(choice)}
              >
                {formatActionChoiceLabel(choice, phase, entitiesById, cardsById)}
              </button>
            ))}
          </div>
        )}

        {prompts?.payCost && gameId && viewerPlayerId && (
          <div className="prompt-card">
            <div className="prompt-title">
              Pay Card Cost{prompts.payCost.sourceCardName ? `: ${prompts.payCost.sourceCardName}` : ''}
            </div>
            <div className="muted" style={{ marginBottom: 8 }}>
              Remaining: {prompts.payCost.remainingBlood} blood, {prompts.payCost.remainingPool} pool
            </div>
            {prompts.payCost.canPayRemaining && (
              <div className="button-list">
                <button
                  type="button"
                  onClick={() =>
                    dispatchChooseAction({
                      actionId: 'payRemainingCost',
                      subjectId: viewerPlayerId,
                      providerId: null,
                    })
                  }
                >
                  Pay Remaining Cost
                </button>
              </div>
            )}
          </div>
        )}

        {prompts?.argumentPrompt && gameId && viewerPlayerId && (
          <ArgumentPromptForm
            gameId={gameId}
            playerId={viewerPlayerId}
            prompt={prompts.argumentPrompt}
          />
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
              {prompts.actionPrompt.eligibleBlockerIds.map((minionId) => {
                const blockerEntity = entitiesById[minionId];
                const blockerCard = blockerEntity?.cardId ? cardsById[blockerEntity.cardId] : null;
                const blockerLabel = blockerCard?.name ?? minionId.slice(0, 8);
                return (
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
                    Block ({blockerLabel})
                  </button>
                );
              })}
            </div>
          </div>
        )}

        {prompts?.referendumPrompt && gameId && viewerPlayerId && (() => {
          const refPrompt = prompts.referendumPrompt;
          const votesFor =
            typeof referendum?.effectiveVotesFor === 'number'
              ? referendum.effectiveVotesFor
              : null;
          const votesAgainst =
            typeof referendum?.effectiveVotesAgainst === 'number'
              ? referendum.effectiveVotesAgainst
              : null;
          return (
            <div className="prompt-card">
              <div className="prompt-title">
                Referendum ({refPrompt.state})
                {votesFor !== null && votesAgainst !== null && (
                  <span className="entity-stat-pill">
                    {' '}
                    For: {votesFor} · Against: {votesAgainst}
                  </span>
                )}
              </div>

              {refPrompt.state === 'POLLING' && (
                <div className="button-list">
                  {refPrompt.availableMinionVotes.flatMap((entry) => {
                    const minionName =
                      resolveEntityName(entry.sourceId, entitiesById, cardsById) ?? 'Minion';
                    return (
                      ['FOR', 'AGAINST'] as const
                    ).map((side) => (
                      <button
                        key={`vote-${entry.sourceId}-${side}`}
                        type="button"
                        onClick={() =>
                          dispatch(
                            sendGameMessage({
                              type: 'CAST_VOTES',
                              gameId,
                              playerId: viewerPlayerId,
                              sourceId: entry.sourceId,
                              side,
                              amount: entry.availableVotes,
                              burnEdge: false,
                            }),
                          )
                        }
                      >
                        Vote {side === 'FOR' ? 'For' : 'Against'} ({minionName},{' '}
                        {entry.availableVotes})
                      </button>
                    ));
                  })}

                  {refPrompt.availablePlayerVotes > 0 &&
                    (['FOR', 'AGAINST'] as const).map((side) => (
                      <button
                        key={`player-vote-${side}`}
                        type="button"
                        onClick={() =>
                          dispatch(
                            sendGameMessage({
                              type: 'CAST_VOTES',
                              gameId,
                              playerId: viewerPlayerId,
                              sourceId: viewerPlayerId,
                              side,
                              amount: refPrompt.availablePlayerVotes,
                              burnEdge: false,
                            }),
                          )
                        }
                      >
                        Vote {side === 'FOR' ? 'For' : 'Against'} (Player,{' '}
                        {refPrompt.availablePlayerVotes})
                      </button>
                    ))}

                  {refPrompt.canBurnEdge &&
                    (['FOR', 'AGAINST'] as const).map((side) => (
                      <button
                        key={`edge-vote-${side}`}
                        type="button"
                        onClick={() =>
                          dispatch(
                            sendGameMessage({
                              type: 'CAST_VOTES',
                              gameId,
                              playerId: viewerPlayerId,
                              sourceId: viewerPlayerId,
                              side,
                              amount: 1,
                              burnEdge: true,
                            }),
                          )
                        }
                      >
                        Burn Edge: Vote {side === 'FOR' ? 'For' : 'Against'}
                      </button>
                    ))}

                  {refPrompt.availableBallotMinionIds.flatMap((minionId) => {
                    const minionName =
                      resolveEntityName(minionId, entitiesById, cardsById) ?? 'Priscus';
                    return (['FOR', 'AGAINST'] as const).map((side) => (
                      <button
                        key={`ballot-${minionId}-${side}`}
                        type="button"
                        onClick={() =>
                          dispatch(
                            sendGameMessage({
                              type: 'CAST_BALLOT',
                              gameId,
                              playerId: viewerPlayerId,
                              minionId,
                              side,
                            }),
                          )
                        }
                      >
                        Priscus Ballot {side === 'FOR' ? 'For' : 'Against'} ({minionName})
                      </button>
                    ));
                  })}
                </div>
              )}

              {refPrompt.canPassImpulse && (
                <div className="button-list">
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
            </div>
          );
        })()}

        {prompts?.combatPrompt && gameId && viewerPlayerId && (() => {
          const combatPrompt = prompts.combatPrompt;
          const combatantName = resolveEntityName(combatPrompt.minionId, entitiesById, cardsById);
          const combatantStrength = getCombatantStrength(combat, combatPrompt.minionId);
          return (
            <div className="prompt-card">
              <div className="prompt-title">
                Combat{combat ? ` — Round ${combat.round}` : ''} ({combatPrompt.step})
                {combat && <span className="entity-stat-pill"> {combat.range}</span>}
              </div>
              {combatantName && (
                <div className="muted">
                  {combatantName}
                  {combatantStrength !== null ? ` (Strength ${combatantStrength})` : ''}
                </div>
              )}

              {combatPrompt.maneuverOptions.length > 0 && (
                <div className="button-list">
                  {combatPrompt.maneuverOptions.map((option, idx) => {
                    const sourceName =
                      resolveEntityName(option.sourceId, entitiesById, cardsById) ?? 'Maneuver';
                    return (
                      <button
                        key={`${option.sourceId}-${option.grantId}-${option.targetRange}-${idx}`}
                        type="button"
                        onClick={() =>
                          dispatch(
                            sendGameMessage({
                              type: 'DECLARE_MANEUVER',
                              gameId,
                              playerId: viewerPlayerId,
                              sourceId: option.sourceId,
                              grantId: option.grantId,
                              targetRange: option.targetRange,
                            }),
                          )
                        }
                      >
                        {sourceName} → {option.targetRange}
                        {option.mandatory ? ' (Mandatory)' : ''}
                      </button>
                    );
                  })}
                </div>
              )}

              {combatPrompt.strikeOptions.length > 0 && (
                <div className="button-list">
                  {combatPrompt.strikeOptions.map((option, idx) => (
                    <button
                      key={`${option.kind}-${option.weaponCardId ?? ''}-${option.sourceCardId ?? ''}-${option.strikeDefinitionId ?? ''}-${idx}`}
                      type="button"
                      onClick={() =>
                        dispatch(
                          sendGameMessage(
                            buildChooseStrikeCommand(gameId, viewerPlayerId, option),
                          ),
                        )
                      }
                    >
                      {formatStrikeOptionLabel(option, combatantStrength, (id) =>
                        resolveEntityName(id, entitiesById, cardsById),
                      )}
                    </button>
                  ))}
                </div>
              )}

              {combatPrompt.preventionOptions.length > 0 && (
                <div className="button-list">
                  {combatPrompt.preventionOptions.flatMap((option, idx) => {
                    const sourceName =
                      resolveEntityName(option.sourceId, entitiesById, cardsById) ?? 'Prevent';
                    return option.targetPacketIds.map((packetId) => {
                      const amount = computePreventionAmount(option, packetId, combat);
                      return (
                        <button
                          key={`${option.sourceId}-${option.grantId}-${packetId}-${idx}`}
                          type="button"
                          onClick={() =>
                            dispatch(
                              sendGameMessage({
                                type: 'PREVENT_DAMAGE',
                                gameId,
                                playerId: viewerPlayerId,
                                sourceId: option.sourceId,
                                grantId: option.grantId,
                                packetId,
                                amount,
                              }),
                            )
                          }
                        >
                          {sourceName}: Prevent {amount} (Packet #{packetId})
                        </button>
                      );
                    });
                  })}
                </div>
              )}

              {combatPrompt.pressOptions.length > 0 && (
                <div className="button-list">
                  {combatPrompt.pressOptions.flatMap((option, idx) => {
                    const sourceName =
                      resolveEntityName(option.sourceId, entitiesById, cardsById) ?? 'Press';
                    const directions: Array<'CONTINUE' | 'END'> =
                      option.direction === 'EITHER'
                        ? ['CONTINUE', 'END']
                        : [option.direction === 'END' ? 'END' : 'CONTINUE'];
                    return directions.map((direction) => (
                      <button
                        key={`${option.sourceId}-${option.grantId}-${direction}-${idx}`}
                        type="button"
                        onClick={() =>
                          dispatch(
                            sendGameMessage({
                              type: 'DECLARE_PRESS',
                              gameId,
                              playerId: viewerPlayerId,
                              sourceId: option.sourceId,
                              grantId: option.grantId,
                              direction,
                            }),
                          )
                        }
                      >
                        {sourceName}: Press to {direction === 'CONTINUE' ? 'Continue' : 'End'}
                        {option.mandatory ? ' (Mandatory)' : ''}
                      </button>
                    ));
                  })}
                </div>
              )}

              {combatPrompt.canPassImpulse && (
                <div className="button-list">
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
            </div>
          );
        })()}
      </section>

      {currentAction && (
        <section className="panel-section">
          <h3>Current Action</h3>
          <div className="current-action-card">
            <div className="current-action-header">
              <strong>{formatActionTitle(currentAction, cardsById)}</strong>
              <span className="entity-stat-pill">{currentAction.state}</span>
            </div>
            <div className="current-action-grid">
              <div>
                <span className="muted">Actor:</span>{' '}
                {actingPlayerName}
                {actingMinionName ? ` — ${actingMinionName}` : ''}
              </div>
              {currentAction.actionKind === 'BLEED' && (
                <div>
                  <span className="muted">Bleed:</span> {currentAction.bleedAmount}
                  {targetPlayerName ? ` → ${targetPlayerName}` : ''}
                </div>
              )}
              {currentAction.actionKind !== 'BLEED' &&
                (targetPlayerName || targetMinionName || targetCardName) && (
                  <div>
                    <span className="muted">Target:</span>{' '}
                    {[targetPlayerName, targetMinionName, targetCardName]
                      .filter(Boolean)
                      .join(' / ')}
                  </div>
                )}
              <div>
                <span className="muted">Stealth:</span> {currentAction.stealth}
              </div>
              <div>
                <span className="muted">Blocking:</span>{' '}
                {blockingMinionName
                  ? `${blockingMinionName}${blockingPlayerName ? ` (${blockingPlayerName})` : ''} · Intercept ${currentAction.intercept}`
                  : blockingPlayerName
                    ? `Awaiting ${blockingPlayerName} · Intercept ${currentAction.intercept}`
                    : `None · Intercept ${currentAction.intercept}`}
              </div>
              {currentAction.effectLevel && (
                <div>
                  <span className="muted">Level:</span> {currentAction.effectLevel}
                </div>
              )}
              {actionArgs.length > 0 && (
                <div className="current-action-args">
                  <span className="muted">Arguments:</span>
                  <ul>
                    {actionArgs.map(([key, val]) => (
                      <li key={key}>
                        <code>{key}</code>:{' '}
                        {resolveReferenceLabel(val, playersById, entitiesById, cardsById)}
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          </div>
        </section>
      )}

      {!currentAction && currentGameAction && gameActionArgs.length > 0 && (
        <section className="panel-section">
          <h3>Pending Game Action</h3>
          <div className="current-action-card">
            <div className="current-action-header">
              <strong>{formatGameActionTitle(currentGameAction, entitiesById, cardsById)}</strong>
              <span className="entity-stat-pill">{currentGameAction.state}</span>
            </div>
            <div className="current-action-args">
              <span className="muted">Arguments:</span>
              <ul>
                {gameActionArgs.map(([key, val]) => (
                  <li key={key}>
                    <code>{key}</code>:{' '}
                    {resolveReferenceLabel(val, playersById, entitiesById, cardsById)}
                  </li>
                ))}
              </ul>
            </div>
          </div>
        </section>
      )}

      <section className="panel-section">
        <h3>Game Action Log</h3>
        <ActionLogTree entries={actionLog} />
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
