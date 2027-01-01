import type { TFunction } from 'i18next';
import { useEffect, useMemo, useRef, useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';

import i18n, {
  translateActionState,
  translateArgumentLabel,
  translateCombatRange,
  translateCombatStep,
  translateGameAction,
  translateGameActionState,
  translateReferendumState,
  translateRegion,
} from '../i18n';
import { useAppDispatch, useAppSelector } from '../store';
import {
  resolveEntityCardImageUrl,
  resolveLocalizedCardName,
  resolveLocalizedCardText,
  selectCardById,
} from '../store/cardsSlice';
import {
  clearError,
  requestEntityMenu,
  selectEntity,
  selectGameId,
  selectViewerPlayer,
} from '../store/gameSlice';
import { sendGameMessage } from '../store/wsMiddleware';
import type {
  ClientAction,
  ClientChooseAction,
  ClientEntity,
  ClientGameAction,
  ClientPlayer,
  KrcgCard,
} from '../types/protocol';
import { ActionLogTree, isChatLogEntry, type ActionLogFilter } from './ActionLogTree';
import { ActionWindowImpulseControls } from './ActionWindowImpulseControls';
import { ArgumentPromptForm } from './ArgumentPromptForm';
import { resolveAutoPassCommand, resolveCommittedCombatCommand } from './autoPassUtils';
import {
  collectActionWindowMinionActions,
  collectEntityInspectorActions,
  formatActionChoiceLabel,
  formatPlayModeBadge,
  getActionableInfluencePhaseEntities,
  getActionableMinionPhaseEntities,
  getEndPhaseButtonClass,
  isUncontrolledTransferPrompt,
  STANDARD_ACTION_IDS,
} from './cardInteractionUtils';
import {
  buildCombatPromptActionItems,
  getCombatantStrength,
} from './combatPromptUtils';
import {
  buildEntityStats,
  parseEntityEffectDisciplines,
} from './entityStatsUtils';
import {
  buildChooseGameActionCommand,
  resolveEntityName,
  resolvePlayerName,
} from './entityLookupUtils';
import { CardTextDisplay } from './CardTextDisplay';
import { PlayModeBadge } from './PlayModeBadge';
import { PlayersSummaryPanel } from './PlayersSummaryPanel';
import { readEntityAttr } from './tableLayout';
import {
  extractEntityDisciplines,
  resolveCardTypeIconUrl,
  resolveClanIconUrl,
  resolveDisciplineDisplayName,
} from './vtesIcons';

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
  t: TFunction = i18n.t,
): string {
  if (action.cardId && cardsById[action.cardId]) {
    return cardsById[action.cardId].name;
  }
  const defId = action.actionDefinitionId;
  if (STANDARD_ACTION_IDS.has(defId)) {
    return translateGameAction(t, defId);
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
  t: TFunction = i18n.t,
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
    t,
  );
}

function buildKrcgMetaLine(
  krcgCard: KrcgCard,
  t: TFunction = i18n.t,
  includeDisciplines = true,
  effectiveClan?: string | null,
): string {
  const parts: string[] = [];
  if (krcgCard.types.length > 0) {
    parts.push(krcgCard.types.join(' / '));
  }
  if (effectiveClan) {
    parts.push(effectiveClan);
  } else if (krcgCard.clans && krcgCard.clans.length > 0) {
    parts.push(krcgCard.clans.join(' / '));
  }
  if (krcgCard.capacity !== undefined) {
    parts.push(t('actionPanel.stats.cap', { value: krcgCard.capacity }));
  }
  if (krcgCard.group) {
    parts.push(krcgCard.group);
  }
  if (includeDisciplines && krcgCard.disciplines && krcgCard.disciplines.length > 0) {
    parts.push(krcgCard.disciplines.map(resolveDisciplineDisplayName).join(' / '));
  }
  if (krcgCard.cost) {
    parts.push(t('actionPanel.stats.cost', { value: krcgCard.cost }));
  }
  return parts.join(' · ');
}

export function ActionPanel() {
  const { t, i18n: activeI18n } = useTranslation();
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
  const showClientEventLog = useAppSelector((state) => state.settings.showClientEventLog);
  const [clientEventLogCollapsed, setClientEventLogCollapsed] = useState(false);
  const [logFilter, setLogFilter] = useState<ActionLogFilter>('all');
  const [chatDraft, setChatDraft] = useState('');

  const chatMessageCount = useMemo(
    () => actionLog.reduce((count, entry) => count + (isChatLogEntry(entry) ? 1 : 0), 0),
    [actionLog],
  );

  const lastAutoPassKeyRef = useRef<string | null>(null);
  const lastCommittedCombatKeyRef = useRef<string | null>(null);

  const selectedEntity = selectedEntityId ? entitiesById[selectedEntityId] ?? null : null;
  const currentActionLogId = game?.attributes?.currentActionLogId ?? null;
  const currentMasterLogId = game?.attributes?.currentMasterLogId ?? null;
  const activeLogIds = useMemo(() => {
    const ids = new Set<string>();
    if (currentActionLogId) {
      ids.add(currentActionLogId);
    }
    if (currentMasterLogId) {
      ids.add(currentMasterLogId);
    }
    return ids;
  }, [currentActionLogId, currentMasterLogId]);
  const krcgCard = useAppSelector((state) =>
    selectCardById(state, selectedEntity?.cardId),
  );
  const selectedMerged = selectedEntity ? readEntityAttr(selectedEntity, 'merged') === 'true' : false;
  const selectedMergedCardId = selectedEntity
    ? readEntityAttr(selectedEntity, 'mergedCardId')
    : null;
  const mergedBaseCard = useAppSelector((state) =>
    selectCardById(state, selectedMergedCardId),
  );
  const mergedIconUrl = resolveCardTypeIconUrl('merged');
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

  const viewer = useAppSelector(selectViewerPlayer);
  const gameId = useAppSelector(selectGameId);
  const phase = game?.attributes?.phase;
  const parsedRound = game?.attributes?.round ? Number.parseInt(game.attributes.round, 10) : Number.NaN;
  const currentRound = Number.isNaN(parsedRound) ? null : parsedRound;

  const committedCombatCmd = useMemo(
    () =>
      resolveCommittedCombatCommand({
        gameId,
        viewerPlayerId,
        isSpectator,
        viewer,
        entitiesById,
        combat,
        prompts,
      }),
    [combat, entitiesById, gameId, isSpectator, prompts, viewer, viewerPlayerId],
  );

  useEffect(() => {
    if (
      !committedCombatCmd ||
      connectionStatus !== 'connected' ||
      lastError ||
      lastSequence === null
    ) {
      return;
    }
    const dedupeKey = `${gameId}:${viewerPlayerId}:${lastSequence}:${committedCombatCmd.type}`;
    if (lastCommittedCombatKeyRef.current === dedupeKey) {
      return;
    }
    lastCommittedCombatKeyRef.current = dedupeKey;
    dispatch(sendGameMessage(committedCombatCmd));
  }, [
    committedCombatCmd,
    connectionStatus,
    dispatch,
    gameId,
    lastError,
    lastSequence,
    viewerPlayerId,
  ]);

  useEffect(() => {
    if (
      !autoPassOnlyOption ||
      committedCombatCmd ||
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
    committedCombatCmd,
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
    dispatch(sendGameMessage(buildChooseGameActionCommand(gameId, viewerPlayerId, choice)));
  };

  const selectedCardName = resolveLocalizedCardName(krcgCard, activeI18n.language);
  const selectedCardText = resolveLocalizedCardText(krcgCard, activeI18n.language);
  const mergedBaseCardName = resolveLocalizedCardName(mergedBaseCard, activeI18n.language);
  const mergedBaseCardText = resolveLocalizedCardText(mergedBaseCard, activeI18n.language);
  const entityStats = selectedEntity ? buildEntityStats(selectedEntity, t, playersById) : [];
  const selectedEffectLevel = selectedEntity ? readEntityAttr(selectedEntity, 'effectLevel') : null;
  const selectedEffectDisciplines = selectedEntity
    ? parseEntityEffectDisciplines(selectedEntity)
    : [];
  const selectedClan = selectedEntity ? readEntityAttr(selectedEntity, 'clan') : null;
  const selectedClanIconUrl = resolveClanIconUrl(selectedClan);

  useEffect(() => {
    if (!selectedClanIconUrl) {
      return;
    }
    setFailedIconUrls((prev) => {
      if (!prev[selectedClanIconUrl]) {
        return prev;
      }
      const next = { ...prev };
      delete next[selectedClanIconUrl];
      return next;
    });
  }, [selectedClanIconUrl]);
  const selectedDisciplines = selectedEntity ? extractEntityDisciplines(selectedEntity) : [];
  const krcgMetaLine = krcgCard
    ? buildKrcgMetaLine(krcgCard, t, selectedDisciplines.length === 0, selectedClan)
    : '';
  const selectedInspectorActions = collectEntityInspectorActions(
    selectedEntity,
    entitiesById,
    viewer,
  );
  const actionWindowMinionActions =
    prompts?.actionPrompt && !combat
      ? collectActionWindowMinionActions(
          entitiesById,
          viewerPlayerId,
          currentAction?.blockingMinionId ?? currentAction?.actingMinionId ?? null,
        )
      : [];
  const hasBlockingMinionPrompt = Boolean(
    prompts?.argumentPrompt ||
      prompts?.actionPrompt ||
      prompts?.combatPrompt ||
      prompts?.referendumPrompt ||
      prompts?.payCost,
  );
  const actionableMinionPhaseEntities = !hasBlockingMinionPrompt
    ? getActionableMinionPhaseEntities(entitiesById, viewer, phase)
    : [];
  const hasBlockingInfluencePrompt = Boolean(
    prompts?.actionPrompt ||
      prompts?.combatPrompt ||
      prompts?.referendumPrompt ||
      prompts?.payCost ||
      (prompts?.argumentPrompt && !isUncontrolledTransferPrompt(prompts.argumentPrompt)),
  );
  const actionableInfluencePhaseEntities = !hasBlockingInfluencePrompt
    ? getActionableInfluencePhaseEntities(entitiesById, viewer, phase)
    : [];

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
            {t('actionPanel.dismiss')}
          </button>
        </div>
      )}

      <section className="panel-section">
        <h3>{t('actionPanel.inspectorTitle')}</h3>
        {selectedEntity ? (
          <div className="inspector">
            {(previewImageUrl && failedImageUrl !== previewImageUrl) ||
            selectedClan ||
            selectedDisciplines.length > 0 ? (
              <div className="inspector-preview-stage">
                {(selectedClan || selectedDisciplines.length > 0) && (
                  <div className="entity-vampire-icons">
                    {selectedClan && (
                      <div className="entity-clan-slot">
                        {(() => {
                          const clanExp =
                            selectedEntity?.evaluatedAttributes?.clan?.explanations?.join('\n') ?? '';
                          const clanTitle = clanExp
                            ? `${t('actionPanel.clanTitle', { clan: selectedClan })}\n${clanExp}`
                            : t('actionPanel.clanTitle', { clan: selectedClan });
                          return selectedClanIconUrl && !failedIconUrls[selectedClanIconUrl] ? (
                            <span
                              className={`vtes-icon-chip${clanExp ? ' has-explanation' : ''}`}
                              title={clanTitle}
                            >
                              <img
                                key={selectedClanIconUrl}
                                className="vtes-clan-icon"
                                src={selectedClanIconUrl}
                                alt={selectedClan}
                                onError={() =>
                                  setFailedIconUrls((prev) => ({
                                    ...prev,
                                    [selectedClanIconUrl]: true,
                                  }))
                                }
                              />
                            </span>
                          ) : (
                            <span
                              className={`entity-stat-pill${clanExp ? ' has-explanation' : ''}`}
                              title={clanTitle}
                            >
                              {selectedClan}
                            </span>
                          );
                        })()}
                      </div>
                    )}
                    {selectedDisciplines.length > 0 && (
                      <div className="entity-disciplines-slot">
                        {selectedDisciplines.map((disc) => {
                          const discExp =
                            selectedEntity?.evaluatedAttributes?.[disc.name]?.explanations?.join(
                              '\n',
                            ) ?? '';
                          const levelLabel = disc.level === 'SUPERIOR' ? 'Superior' : 'Inferior';
                          const discTitle = discExp
                            ? `${disc.name} (${levelLabel})\n${discExp}`
                            : `${disc.name} (${levelLabel})`;
                          return !failedIconUrls[disc.url] ? (
                            <span
                              key={`${disc.code}-${disc.level}`}
                              className={`vtes-icon-chip${discExp ? ' has-explanation' : ''}`}
                              title={discTitle}
                            >
                              <img
                                className="vtes-disc-icon"
                                src={disc.url}
                                alt={`${disc.name} (${levelLabel})`}
                                onError={() =>
                                  setFailedIconUrls((prev) => ({ ...prev, [disc.url]: true }))
                                }
                              />
                            </span>
                          ) : (
                            <span
                              key={`${disc.code}-${disc.level}`}
                              className={`entity-stat-pill${discExp ? ' has-explanation' : ''}`}
                              title={discTitle}
                            >
                              {disc.level === 'SUPERIOR'
                                ? disc.code.toUpperCase()
                                : disc.code.toLowerCase()}
                            </span>
                          );
                        })}
                      </div>
                    )}
                  </div>
                )}
                {previewImageUrl && failedImageUrl !== previewImageUrl && (
                  <img
                    src={previewImageUrl}
                    alt={
                      selectedCardName ??
                      (selectedEntity.region === 'UNCONTROLLED'
                        ? t('actionPanel.uncontrolledCryptCard')
                        : selectedEntity.type)
                    }
                    className="card-preview"
                    onError={() => setFailedImageUrl(previewImageUrl)}
                  />
                )}
              </div>
            ) : null}
            <div className="inspector-meta">
              <div className="card-name-row">
                <div className="card-name">
                  {selectedCardName ??
                    (selectedEntity.cardId
                      ? t('actionPanel.cardIdFallback', { cardId: selectedEntity.cardId })
                      : selectedEntity.region === 'UNCONTROLLED'
                        ? t('actionPanel.uncontrolledCryptCard')
                        : selectedEntity.type)}
                </div>
                {selectedMerged && (
                  <span
                    className="entity-stat-pill is-merged"
                    title={t('actionPanel.stats.mergedTooltip')}
                  >
                    {mergedIconUrl && !failedIconUrls[mergedIconUrl] && (
                      <img
                        className="merged-badge-icon"
                        src={mergedIconUrl}
                        alt=""
                        aria-hidden="true"
                        onError={() =>
                          setFailedIconUrls((prev) => ({ ...prev, [mergedIconUrl]: true }))
                        }
                      />
                    )}
                    {t('actionPanel.mergedBadge')}
                  </span>
                )}
                {selectedEffectLevel && (
                  <PlayModeBadge
                    effectLevel={selectedEffectLevel}
                    disciplines={selectedEffectDisciplines}
                    fallbackCardDisciplines={krcgCard?.disciplines}
                    failedIconUrls={failedIconUrls}
                    onIconError={(url) =>
                      setFailedIconUrls((prev) => ({ ...prev, [url]: true }))
                    }
                  />
                )}
              </div>
              {krcgMetaLine && <div className="card-meta-line">{krcgMetaLine}</div>}
              <div className="muted">
                {t('actionPanel.regionLabel', { region: translateRegion(t, selectedEntity.region) })}
                {selectedEntity.cardId ? ` | ID ${selectedEntity.cardId}` : ''}
              </div>
              {entityStats.length > 0 && (
                <div className="entity-stats">
                  {entityStats.map((stat) => (
                    <span
                      key={stat.key}
                      className={`entity-stat-pill${stat.key === 'corruptionCounters' ? ' is-corruption' : ''}${stat.key === 'merged' ? ' is-merged' : ''}${stat.explanations.length > 0 ? ' has-explanation' : ''}`}
                      title={
                        stat.tooltip ??
                        (stat.explanations.length > 0 ? stat.explanations.join('\n') : undefined)
                      }
                    >
                      {stat.label}
                    </span>
                  ))}
                </div>
              )}
              {selectedCardText && (
                <CardTextDisplay
                  cardText={selectedCardText}
                  effectLevel={selectedEffectLevel}
                  failedIconUrls={failedIconUrls}
                  onIconError={(url) =>
                    setFailedIconUrls((prev) => ({ ...prev, [url]: true }))
                  }
                />
              )}
              {selectedMerged && mergedBaseCardText && (
                <div className="inspector-merged-base">
                  <div className="inspector-merged-base-title">
                    {t('actionPanel.mergedBaseTextTitle', {
                      name: mergedBaseCardName ?? selectedMergedCardId ?? '',
                    })}
                  </div>
                  <CardTextDisplay
                    cardText={mergedBaseCardText}
                    failedIconUrls={failedIconUrls}
                    onIconError={(url) =>
                      setFailedIconUrls((prev) => ({ ...prev, [url]: true }))
                    }
                  />
                </div>
              )}
            </div>
            {selectedInspectorActions.length > 0 && (
              <div className="button-list">
                {selectedInspectorActions.map((choice, idx) => {
                  const baseLabel = formatActionChoiceLabel(
                    choice,
                    phase,
                    entitiesById,
                    cardsById,
                    t,
                  );
                  const subjectName =
                    choice.subjectId && choice.subjectId !== selectedEntity.id
                      ? resolveEntityName(choice.subjectId, entitiesById, cardsById)
                      : null;
                  return (
                    <button
                      key={`${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
                      type="button"
                      onClick={() => dispatchChooseAction(choice)}
                    >
                      {subjectName ? `${subjectName}: ${baseLabel}` : baseLabel}
                    </button>
                  );
                })}
              </div>
            )}
          </div>
        ) : (
          <div className="muted">{t('actionPanel.inspectorEmpty')}</div>
        )}
      </section>

      <section className="panel-section">
        <h3>{t('actionPanel.availableActionsTitle')}</h3>
        {viewer?.possibleGameActions && viewer.possibleGameActions.length > 0 && (
          <div className="button-list">
            {viewer.possibleGameActions.map((choice, idx) => (
              <button
                key={`${choice.actionId}-${choice.providerId ?? ''}-${idx}`}
                type="button"
                className={
                  choice.actionId === 'standard_end_phase'
                    ? getEndPhaseButtonClass(phase)
                    : undefined
                }
                onClick={() => dispatchChooseAction(choice)}
              >
                {formatActionChoiceLabel(choice, phase, entitiesById, cardsById, t)}
              </button>
            ))}
          </div>
        )}

        {actionableMinionPhaseEntities.length > 0 && (
          <div className="actionable-entities-group">
            <div className="actionable-entities-label">
              {t('actionPanel.minionPhaseEntitiesTitle')}
            </div>
            <div className="button-list">
              {actionableMinionPhaseEntities.map(({ entity }) => {
                const entityCard = entity.cardId ? cardsById[entity.cardId] : undefined;
                const displayName =
                  resolveLocalizedCardName(entityCard, activeI18n.language) ??
                  entityCard?.name ??
                  entity.cardId ??
                  entity.type;
                const blood = readEntityAttr(entity, 'blood');
                const life = readEntityAttr(entity, 'life');
                const counterLabel = blood ?? life;
                return (
                  <button
                    key={`minion-actionable-${entity.id}`}
                    type="button"
                    className={`actionable-entity-btn${
                      selectedEntityId === entity.id ? ' is-selected' : ''
                    }`}
                    onClick={() => dispatch(requestEntityMenu(entity.id))}
                  >
                    <span>{displayName}</span>
                    {counterLabel !== null && (
                      <span className="actionable-entity-meta">({counterLabel})</span>
                    )}
                    {entity.region === 'TORPOR' && (
                      <span className="actionable-entity-meta">
                        [{translateRegion(t, 'TORPOR')}]
                      </span>
                    )}
                  </button>
                );
              })}
            </div>
          </div>
        )}

        {actionableInfluencePhaseEntities.length > 0 && (
          <div className="actionable-entities-group">
            <div className="actionable-entities-label">
              {t('actionPanel.influencePhaseEntitiesTitle')}
            </div>
            <div className="button-list">
              {actionableInfluencePhaseEntities.map(({ entity }) => {
                const entityCard = entity.cardId ? cardsById[entity.cardId] : undefined;
                const displayName =
                  resolveLocalizedCardName(entityCard, activeI18n.language) ??
                  entityCard?.name ??
                  (entity.cardId
                    ? t('actionPanel.cardIdFallback', { cardId: entity.cardId })
                    : t('actionPanel.uncontrolledCryptCard'));
                const blood = readEntityAttr(entity, 'blood') ?? '0';
                const cap = readEntityAttr(entity, 'capacity') ?? (entityCard?.capacity != null ? String(entityCard.capacity) : null);
                return (
                  <button
                    key={`influence-actionable-${entity.id}`}
                    type="button"
                    className={`actionable-entity-btn${
                      selectedEntityId === entity.id ? ' is-selected' : ''
                    }`}
                    onClick={() => dispatch(requestEntityMenu(entity.id))}
                  >
                    <span>{displayName}</span>
                    <span className="actionable-entity-meta">
                      ({cap !== null ? `${blood}/${cap}` : blood})
                    </span>
                  </button>
                );
              })}
            </div>
          </div>
        )}

        {prompts?.payCost && gameId && viewerPlayerId && (
          <div className="prompt-card">
            <div className="prompt-title">
              {(() => {
                const payCostCardName = prompts.payCost.sourceCardId
                  ? (cardsById[prompts.payCost.sourceCardId]?.name ?? prompts.payCost.sourceCardName)
                  : prompts.payCost.sourceCardName;
                return payCostCardName
                  ? t('actionPanel.payCost.titleWithCard', { cardName: payCostCardName })
                  : t('actionPanel.payCost.title');
              })()}
            </div>
            <div className="muted" style={{ marginBottom: 8 }}>
              {t('actionPanel.payCost.remaining', {
                blood: prompts.payCost.remainingBlood,
                pool: prompts.payCost.remainingPool,
              })}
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
                  {t('actionPanel.payCost.payRemaining')}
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
            <div className="prompt-title">
              {t('actionPanel.actionWindow.title', {
                state: translateActionState(t, prompts.actionPrompt.state),
              })}
            </div>
            <div className="button-list">
              <ActionWindowImpulseControls
                actionPrompt={prompts.actionPrompt}
                gameId={gameId}
                playerId={viewerPlayerId}
              />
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
                    {t('actionPanel.actionWindow.block', { blocker: blockerLabel })}
                  </button>
                );
              })}
              {actionWindowMinionActions.map((choice, idx) => {
                const baseLabel = formatActionChoiceLabel(
                  choice,
                  phase,
                  entitiesById,
                  cardsById,
                  t,
                );
                const subjectName = resolveEntityName(choice.subjectId, entitiesById, cardsById);
                return (
                  <button
                    key={`action-window-${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
                    type="button"
                    onClick={() => dispatchChooseAction(choice)}
                  >
                    {subjectName ? `${subjectName}: ${baseLabel}` : baseLabel}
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
                {t('actionPanel.referendum.title', {
                  state: translateReferendumState(t, refPrompt.state),
                })}
                {votesFor !== null && votesAgainst !== null && (
                  <span className="entity-stat-pill">
                    {' '}
                    {t('actionPanel.referendum.tally', {
                      forVotes: votesFor,
                      againstVotes: votesAgainst,
                    })}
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
                        {t(
                          side === 'FOR'
                            ? 'actionPanel.referendum.voteFor'
                            : 'actionPanel.referendum.voteAgainst',
                          { source: minionName, votes: entry.availableVotes },
                        )}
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
                        {t(
                          side === 'FOR'
                            ? 'actionPanel.referendum.voteFor'
                            : 'actionPanel.referendum.voteAgainst',
                          {
                            source: t('actionPanel.referendum.player'),
                            votes: refPrompt.availablePlayerVotes,
                          },
                        )}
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
                        {t(
                          side === 'FOR'
                            ? 'actionPanel.referendum.burnEdgeFor'
                            : 'actionPanel.referendum.burnEdgeAgainst',
                        )}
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
                        {t(
                          side === 'FOR'
                            ? 'actionPanel.referendum.priscusBallotFor'
                            : 'actionPanel.referendum.priscusBallotAgainst',
                          { minion: minionName },
                        )}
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
                    {t('actionPanel.referendum.passImpulse')}
                  </button>
                </div>
              )}
            </div>
          );
        })()}

        {prompts?.combatPrompt && !committedCombatCmd && gameId && viewerPlayerId && (() => {
          const combatPrompt = prompts.combatPrompt;
          const combatantName = resolveEntityName(combatPrompt.minionId, entitiesById, cardsById);
          const combatantStrength = getCombatantStrength(combat, combatPrompt.minionId);
          return (
            <div className="prompt-card">
              <div className="prompt-title">
                {combat
                  ? t('actionPanel.combat.titleWithRound', {
                      round: combat.round,
                      step: translateCombatStep(t, combatPrompt.step),
                    })
                  : t('actionPanel.combat.title', {
                      step: translateCombatStep(t, combatPrompt.step),
                    })}
                {combat && (
                  <span className="entity-stat-pill">
                    {' '}
                    {translateCombatRange(t, combat.range)}
                  </span>
                )}
              </div>
              {combatantName && (
                <div className="muted">
                  {combatantName}
                  {combatantStrength !== null
                    ? ` ${t('actionPanel.combat.strength', { strength: combatantStrength })}`
                    : ''}
                </div>
              )}

              {(() => {
                const promptItems = buildCombatPromptActionItems({
                  gameId,
                  playerId: viewerPlayerId,
                  combat,
                  combatPrompt,
                  strength: combatantStrength,
                  entitiesById,
                  cardsById,
                  t,
                });
                const groups: Array<'maneuver' | 'strike' | 'prevent' | 'press'> = [
                  'maneuver',
                  'strike',
                  'prevent',
                  'press',
                ];
                return groups.map((group) => {
                  const groupItems = promptItems.filter((item) => item.group === group);
                  if (groupItems.length === 0) {
                    return null;
                  }
                  return (
                    <div key={group} className="button-list">
                      {groupItems.map((item) => (
                        <button
                          key={item.key}
                          type="button"
                          onClick={() => dispatch(sendGameMessage(item.command))}
                        >
                          {item.label}
                        </button>
                      ))}
                    </div>
                  );
                });
              })()}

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
                    {t('actionPanel.combat.passImpulse')}
                  </button>
                </div>
              )}
            </div>
          );
        })()}
      </section>

      {currentAction && (() => {
        const currentActionCard = currentAction.cardId
          ? (cardsById[currentAction.cardId] ?? null)
          : currentAction.sourceCardId && entitiesById[currentAction.sourceCardId]?.cardId
            ? (cardsById[entitiesById[currentAction.sourceCardId].cardId!] ?? null)
            : null;
        const bleedBreakdown = currentAction.bleedAmountExplanations ?? [];
        return (
        <section className="panel-section">
          <h3>{t('actionPanel.currentActionTitle')}</h3>
          <div className="current-action-card">
            <div className="current-action-header">
              <span className="entity-stat-pill is-action-state">
                {translateActionState(t, currentAction.state)}
              </span>
              <strong>{formatActionTitle(currentAction, cardsById, t)}</strong>
              {(currentAction.effectLevel || (currentAction.disciplines?.length ?? 0) > 0) && (
                <PlayModeBadge
                  effectLevel={currentAction.effectLevel}
                  disciplines={currentAction.disciplines}
                  fallbackCardDisciplines={currentActionCard?.disciplines}
                  failedIconUrls={failedIconUrls}
                  onIconError={(url) =>
                    setFailedIconUrls((prev) => ({ ...prev, [url]: true }))
                  }
                />
              )}
              <span className="entity-stat-pill">
                {t(`actionTypes.${currentAction.actionKind}`, {
                  defaultValue: currentAction.actionKind,
                })}
              </span>
              <span className="entity-stat-pill">
                {currentAction.directed
                  ? t('contextOverlay.action.directed')
                  : t('contextOverlay.action.undirected')}
              </span>
            </div>
            <div className="current-action-grid">
              <div>
                <span className="muted">{t('actionPanel.currentAction.actor')}</span>{' '}
                {actingPlayerName}
                {actingMinionName ? ` — ${actingMinionName}` : ''}
              </div>
              {currentAction.actionKind === 'BLEED' && (
                <div>
                  <span
                    className={bleedBreakdown.length > 0 ? 'has-explanation' : undefined}
                    title={bleedBreakdown.length > 0 ? bleedBreakdown.join('\n') : undefined}
                  >
                    <span className="muted">{t('actionPanel.currentAction.bleed')}</span>{' '}
                    <strong>{currentAction.bleedAmount}</strong>
                    {targetPlayerName ? ` → ${targetPlayerName}` : ''}
                  </span>
                  {bleedBreakdown.length > 0 && (
                    <div className="current-action-bleed-breakdown">
                      {bleedBreakdown.map((line, idx) => (
                        <span key={`bleed-exp-${idx}`} className="current-action-bleed-chip">
                          {line}
                        </span>
                      ))}
                    </div>
                  )}
                </div>
              )}
              {currentAction.actionKind !== 'BLEED' &&
                (targetPlayerName || targetMinionName || targetCardName) && (
                  <div>
                    <span className="muted">{t('actionPanel.currentAction.target')}</span>{' '}
                    {[targetPlayerName, targetMinionName, targetCardName]
                      .filter(Boolean)
                      .join(' / ')}
                  </div>
                )}
              <div>
                <span className="muted">{t('actionPanel.currentAction.stealth')}</span>{' '}
                {currentAction.stealth}
              </div>
              <div>
                <span className="muted">{t('actionPanel.currentAction.blocking')}</span>{' '}
                {blockingMinionName
                  ? `${blockingMinionName}${blockingPlayerName ? ` (${blockingPlayerName})` : ''}${t('actionPanel.currentAction.interceptSuffix', { intercept: currentAction.intercept })}`
                  : blockingPlayerName
                    ? t('actionPanel.currentAction.awaiting', {
                        player: blockingPlayerName,
                        intercept: currentAction.intercept,
                      })
                    : t('actionPanel.currentAction.none', {
                        intercept: currentAction.intercept,
                      })}
              </div>
              {actionArgs.length > 0 && (
                <div className="current-action-args">
                  <span className="muted">{t('actionPanel.currentAction.arguments')}</span>
                  <ul>
                    {actionArgs.map(([key, val]) => (
                      <li key={key}>
                        <code>{translateArgumentLabel(t, currentAction.actionDefinitionId, key)}</code>:{' '}
                        {resolveReferenceLabel(val, playersById, entitiesById, cardsById)}
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          </div>
        </section>
        );
      })()}

      {currentGameAction && (() => {
        const pendingModeBadge = formatPlayModeBadge(
          currentGameAction.effectLevel,
          currentGameAction.disciplines,
        );
        const pendingProviderCardId = currentGameAction.providerId
          ? (entitiesById[currentGameAction.providerId]?.cardId ?? null)
          : null;
        const pendingCard = pendingProviderCardId
          ? (cardsById[pendingProviderCardId] ?? null)
          : null;
        const showPendingCard =
          gameActionArgs.length > 0 ||
          pendingModeBadge !== null ||
          currentGameAction.state === 'CANCEL_WINDOW';
        if (!showPendingCard) {
          return null;
        }
        return (
          <section className="panel-section">
            <h3>{t('actionPanel.pendingGameActionTitle')}</h3>
            <div className="current-action-card">
              <div className="current-action-header">
                <span
                  className={`entity-stat-pill${
                    currentGameAction.state === 'CANCEL_WINDOW'
                      ? ' is-cancel-state'
                      : ' is-action-state'
                  }`}
                >
                  {translateGameActionState(t, currentGameAction.state)}
                </span>
                <strong>{formatGameActionTitle(currentGameAction, entitiesById, cardsById, t)}</strong>
                {(currentGameAction.effectLevel || (currentGameAction.disciplines?.length ?? 0) > 0) && (
                  <PlayModeBadge
                    effectLevel={currentGameAction.effectLevel}
                    disciplines={currentGameAction.disciplines}
                    fallbackCardDisciplines={pendingCard?.disciplines}
                    failedIconUrls={failedIconUrls}
                    onIconError={(url) =>
                      setFailedIconUrls((prev) => ({ ...prev, [url]: true }))
                    }
                  />
                )}
              </div>
              {gameActionArgs.length > 0 && (
                <div className="current-action-args">
                  <span className="muted">{t('actionPanel.currentAction.arguments')}</span>
                  <ul>
                    {gameActionArgs.map(([key, val]) => (
                      <li key={key}>
                        <code>{translateArgumentLabel(t, currentGameAction.gameActionId, key)}</code>:{' '}
                        {resolveReferenceLabel(val, playersById, entitiesById, cardsById)}
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          </section>
        );
      })()}

      <PlayersSummaryPanel />

      <section className="panel-section game-log-section">
        <div className="game-log-header">
          <h3>{t('actionPanel.gameActionLogTitle')}</h3>
          <div
            className="game-log-filters"
            role="group"
            aria-label={t('actionPanel.gameActionLogTitle')}
          >
            <button
              type="button"
              className={`game-log-filter-btn${logFilter === 'all' ? ' active' : ''}`}
              aria-pressed={logFilter === 'all'}
              onClick={() => setLogFilter('all')}
            >
              {t('actionLog.filterComplete')}
            </button>
            <button
              type="button"
              className={`game-log-filter-btn${logFilter === 'chat' ? ' active' : ''}`}
              aria-pressed={logFilter === 'chat'}
              onClick={() => setLogFilter('chat')}
            >
              {t('actionLog.filterChatOnly')}
              {chatMessageCount > 0 && (
                <span className="game-log-filter-count">{chatMessageCount}</span>
              )}
            </button>
          </div>
        </div>
        <ActionLogTree
          entries={actionLog}
          cardsById={cardsById}
          entitiesById={entitiesById}
          activeLogIds={activeLogIds}
          currentRound={currentRound}
          currentPhase={phase ?? null}
          filter={logFilter}
        />
        {gameId && viewerPlayerId && !isSpectator && (
          <form
            className="game-chat-form"
            onSubmit={(event: FormEvent<HTMLFormElement>) => {
              event.preventDefault();
              if (connectionStatus !== 'connected') {
                return;
              }
              const trimmed = chatDraft.trim();
              if (!trimmed) {
                return;
              }
              dispatch(
                sendGameMessage({
                  type: 'SEND_CHAT_MESSAGE',
                  gameId,
                  playerId: viewerPlayerId,
                  message: trimmed,
                }),
              );
              setChatDraft('');
            }}
          >
            <input
              type="text"
              className="game-chat-input"
              value={chatDraft}
              onChange={(event) => setChatDraft(event.target.value)}
              placeholder={t('actionLog.chatPlaceholder')}
              maxLength={500}
              disabled={connectionStatus !== 'connected'}
              aria-label={t('actionLog.chatPlaceholder')}
            />
            <button
              type="submit"
              className="game-chat-send"
              disabled={connectionStatus !== 'connected' || !chatDraft.trim()}
            >
              {t('actionLog.sendChat')}
            </button>
          </form>
        )}
      </section>

      {showClientEventLog && (
        <section
          className={`panel-section log-section${clientEventLogCollapsed ? ' collapsed' : ''}`}
        >
          <h3>
            <button
              type="button"
              className="panel-section-toggle"
              aria-expanded={!clientEventLogCollapsed}
              onClick={() => setClientEventLogCollapsed((prev) => !prev)}
            >
              <span>{t('actionPanel.clientEventLogTitle')}</span>
              <span className="panel-section-chevron" aria-hidden="true">
                {clientEventLogCollapsed ? '▸' : '▾'}
              </span>
            </button>
          </h3>
          {!clientEventLogCollapsed && (
            <ul className="event-log">
              {eventLog.map((entry, idx) => (
                <li key={idx}>{entry}</li>
              ))}
            </ul>
          )}
        </section>
      )}
    </aside>
  );
}
