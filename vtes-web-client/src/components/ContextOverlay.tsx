import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

import {
  translateActionState,
  translateGameActionState,
  translateReferendumState,
  translateRegion,
} from '../i18n';
import { useAppDispatch, useAppSelector } from '../store';
import { resolveEntityCardImageUrl } from '../store/cardsSlice';
import { selectEntity } from '../store/gameSlice';
import { sendGameMessage } from '../store/wsMiddleware';
import type {
  ClientActionEffect,
  ClientChooseAction,
  ClientCombatEffect,
  ClientEntity,
  ClientGameAction,
  ClientPlayer,
  ClientReferendum,
  KrcgCard,
} from '../types/protocol';
import {
  buildActionMenuChoiceDisplay,
  packDuplicateHandCardActions,
  partitionActionOverlayActions,
  type PackedActionChoice,
} from './cardInteractionUtils';
import { CardTextDisplay } from './CardTextDisplay';
import { CombatOverlay } from './CombatOverlay';
import { PlayModeBadge } from './PlayModeBadge';
import {
  buildReferendumTally,
  computeReferendumOutcomeStatus,
  type ReferendumVoterLine,
} from './referendumOverlayUtils';
import { resolveActionLogCardTypeIcons } from './vtesIcons';

export interface ContextOverlayProps {
  asIsPlayed: ClientEntity[];
  onHoverEntity: (entityId: string | null) => void;
}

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

function resolveEntityCard(
  entityId: string | null | undefined,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): { entity: ClientEntity | null; card: KrcgCard | null; label: string | null } {
  if (!entityId) {
    return { entity: null, card: null, label: null };
  }
  const entity = entitiesById[entityId] ?? null;
  const card = entity?.cardId ? (cardsById[entity.cardId] ?? null) : null;
  const label = card?.name ?? entity?.cardId ?? entity?.type ?? null;
  return { entity, card, label };
}

function resolveEffectLabel(
  effect: ClientActionEffect | ClientCombatEffect,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): { card: KrcgCard | null; entity: ClientEntity | null; label: string } {
  const sourceEntity = effect.sourceCardId ? (entitiesById[effect.sourceCardId] ?? null) : null;
  const cardId = effect.cardId ?? sourceEntity?.cardId ?? null;
  const card = cardId ? (cardsById[cardId] ?? null) : null;
  const fallbackId =
    'actionEffectDefinitionId' in effect ? effect.actionEffectDefinitionId : effect.definitionId;
  const label = card?.name ?? cardId ?? fallbackId;
  return { card, entity: sourceEntity, label };
}

function resolveStackItemCard(
  ga: ClientGameAction,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
): { entity: ClientEntity | null; card: KrcgCard | null; title: string } {
  const provider = resolveEntityCard(ga.providerId, entitiesById, cardsById);
  if (provider.card || provider.entity?.type === 'CARD') {
    return {
      entity: provider.entity,
      card: provider.card,
      title: provider.label ?? ga.gameActionId,
    };
  }
  const subject = resolveEntityCard(ga.subjectId, entitiesById, cardsById);
  if (subject.card || subject.entity) {
    return {
      entity: subject.entity,
      card: subject.card,
      title: `${subject.label ?? ga.gameActionId} (${ga.gameActionId})`,
    };
  }
  const directCard = cardsById[ga.gameActionId] ?? null;
  return {
    entity: null,
    card: directCard,
    title: directCard?.name ?? ga.gameActionId,
  };
}

function renderCardThumb(
  entity: ClientEntity | null,
  card: KrcgCard | null,
  alt: string,
  selectedEntityId: string | null,
  onSelect: (id: string) => void,
  onHover: (id: string | null) => void,
) {
  const url = resolveEntityCardImageUrl(entity, card) ?? card?.url ?? null;
  const entityId = entity?.id ?? null;
  const selected = entityId !== null && selectedEntityId === entityId;

  if (!url) {
    return null;
  }

  return (
    <button
      type="button"
      className={`overlay-card-thumb${selected ? ' is-selected' : ''}`}
      onClick={() => {
        if (entityId) {
          onSelect(entityId);
        }
      }}
      onMouseEnter={() => {
        if (entityId) {
          onHover(entityId);
        }
      }}
      onMouseLeave={() => {
        if (entityId) {
          onHover(null);
        }
      }}
      title={alt}
    >
      <img src={url} alt={alt} />
    </button>
  );
}

export function ContextOverlay({ asIsPlayed, onHoverEntity }: ContextOverlayProps) {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const game = useAppSelector((state) => state.game.game);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const gameAction = useAppSelector((state) => state.game.gameAction);
  const gameActionStack = useAppSelector((state) => state.game.gameActionStack);
  const action = useAppSelector((state) => state.game.action);
  const referendum = useAppSelector((state) => state.game.referendum);
  const combat = useAppSelector((state) => state.game.combat);
  const actionPrompt = useAppSelector((state) => state.game.prompts?.actionPrompt);
  const combatPrompt = useAppSelector((state) => state.game.prompts?.combatPrompt);
  const argumentPrompt = useAppSelector((state) => state.game.prompts?.argumentPrompt);
  const payCostPrompt = useAppSelector((state) => state.game.prompts?.payCost);
  const cardsById = useAppSelector((state) => state.cards.cardsById);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);

  const gameId = game?.id ?? null;
  const viewer = viewerPlayerId ? (playersById[viewerPlayerId] ?? null) : null;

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

  const [collapsed, setCollapsed] = useState(false);
  const [failedIconUrls, setFailedIconUrls] = useState<Record<string, boolean>>({});
  const markIconFailed = (url: string) => {
    setFailedIconUrls((prev) => (prev[url] ? prev : { ...prev, [url]: true }));
  };

  const activeContextKey = `${gameAction?.id ?? ''}|${action?.id ?? ''}|${referendum?.id ?? ''}|${combat?.id ?? ''}`;
  useEffect(() => {
    setCollapsed(false);
  }, [activeContextKey]);

  const effectiveStack: ClientGameAction[] =
    gameActionStack.length > 0 ? gameActionStack : gameAction ? [gameAction] : [];

  const showStackSection =
    effectiveStack.length > 0 || (asIsPlayed.length > 0 && !action && !combat && !referendum);
  const showActionSection = action !== null && !combat;
  const showStandaloneReferendum = referendum !== null && !action && !combat;
  const showCombatSection = combat !== null;

  if (!showStackSection && !showActionSection && !showStandaloneReferendum && !showCombatSection) {
    return null;
  }

  const impulsePlayerId =
    game?.impulsePlayerId ??
    combat?.impulsePlayerId ??
    referendum?.impulsePlayerId ??
    action?.impulsePlayerId ??
    null;
  const impulsePlayerName = resolvePlayerName(impulsePlayerId, playersById);

  const handleSelectEntity = (id: string) => {
    dispatch(selectEntity(id));
  };

  const renderVoterLine = (voter: ReferendumVoterLine) => {
    const labelText = voter.playerName ? `${voter.label} (${voter.playerName})` : voter.label;
    const forcedTooltip = voter.forcedReason
      ? t('contextOverlay.referendum.forcedTooltip', { reason: voter.forcedReason })
      : undefined;
    const content = (
      <>
        <span className="overlay-referendum-voter-name">
          {labelText}
          {voter.forcedReason && (
            <span className="overlay-forced-badge" title={forcedTooltip}>
              {t('contextOverlay.referendum.forcedBadge')}
            </span>
          )}
        </span>
        <span className="overlay-referendum-voter-amount">{voter.amountLabel}</span>
      </>
    );

    if (voter.entityId) {
      const entityId = voter.entityId;
      return (
        <button
          key={voter.key}
          type="button"
          className="overlay-referendum-voter is-interactive"
          title={forcedTooltip}
          onClick={() => handleSelectEntity(entityId)}
          onMouseEnter={() => onHoverEntity(entityId)}
          onMouseLeave={() => onHoverEntity(null)}
        >
          {content}
        </button>
      );
    }
    return (
      <div key={voter.key} className="overlay-referendum-voter" title={forcedTooltip}>
        {content}
      </div>
    );
  };

  const renderReferendumPanel = (activeRef: ClientReferendum) => {
    const tally = buildReferendumTally(activeRef, playersById, entitiesById, cardsById, t);
    const standing = computeReferendumOutcomeStatus(
      activeRef.effectiveVotesFor,
      activeRef.effectiveVotesAgainst,
    );
    const standingLabel =
      standing.status === 'PASSING'
        ? t('contextOverlay.referendum.passingBy', { margin: standing.margin })
        : standing.status === 'FAILING'
          ? t('contextOverlay.referendum.failingBy', { margin: standing.margin })
          : t('contextOverlay.referendum.draw');
    return (
      <div className="overlay-referendum-panel" aria-label={t('contextOverlay.referendum.ariaLabel')}>
        <div className="overlay-referendum-header">
          <span className="overlay-side-title">{t('contextOverlay.referendum.votesTitle')}</span>
          <span className={`overlay-referendum-result is-${standing.status.toLowerCase()}`}>
            {standingLabel}
          </span>
          <span className="entity-stat-pill">{activeRef.state}</span>
          {activeRef.outcome && <span className="entity-stat-pill">{activeRef.outcome}</span>}
        </div>
        <div className="overlay-referendum-columns">
          <div className="overlay-referendum-col is-for">
            <div className="overlay-referendum-col-label">{t('contextOverlay.referendum.inFavor')}</div>
            <div className="overlay-referendum-count">{tally.inFavor.total}</div>
            <div className="overlay-referendum-voters">
              {tally.inFavor.voters.length > 0 ? (
                tally.inFavor.voters.map(renderVoterLine)
              ) : (
                <div className="muted">{t('contextOverlay.referendum.noVotes')}</div>
              )}
            </div>
          </div>
          <div className="overlay-referendum-col is-against">
            <div className="overlay-referendum-col-label">{t('contextOverlay.referendum.opposed')}</div>
            <div className="overlay-referendum-count">{tally.against.total}</div>
            <div className="overlay-referendum-voters">
              {tally.against.voters.length > 0 ? (
                tally.against.voters.map(renderVoterLine)
              ) : (
                <div className="muted">{t('contextOverlay.referendum.noVotes')}</div>
              )}
            </div>
          </div>
          <div className="overlay-referendum-col is-abstain">
            <div className="overlay-referendum-col-label">{t('contextOverlay.referendum.abstain')}</div>
            <div className="overlay-referendum-count">{tally.abstain.total}</div>
            <div className="overlay-referendum-voters">
              {tally.abstain.voters.length > 0 ? (
                tally.abstain.voters.map(renderVoterLine)
              ) : (
                <div className="muted">{t('contextOverlay.referendum.noAbstentions')}</div>
              )}
            </div>
          </div>
        </div>
      </div>
    );
  };

  // Top-to-bottom resolution order (newest / cancel card on top, root card below)
  const topToBottomStack = [...effectiveStack].reverse();
  const isCancelWindow =
    game?.attributes?.window === 'CANCEL_WINDOW' ||
    gameAction?.state === 'CANCEL_WINDOW' ||
    topToBottomStack.some((ga) => ga.state === 'CANCEL_WINDOW');
  const cancelPriorityPlayerId = isCancelWindow
    ? (game?.attributes?.priorityPlayer ?? game?.impulsePlayerId ?? null)
    : null;
  const cancelPriorityPlayerName = resolvePlayerName(cancelPriorityPlayerId, playersById);
  const viewerHasCancelPriority = Boolean(
    isCancelWindow && viewerPlayerId && cancelPriorityPlayerId === viewerPlayerId,
  );
  const passCancelChoice = viewerHasCancelPriority
    ? (viewer?.possibleGameActions?.find((c) => c.actionId === 'standard_pass_cancel_priority') ??
      null)
    : null;
  const topStackItem = topToBottomStack.length > 0 ? topToBottomStack[0] : gameAction;
  const topStackResolved = topStackItem
    ? resolveStackItemCard(topStackItem, entitiesById, cardsById)
    : null;
  const singleAsIsPlayedCard =
    !topStackResolved && asIsPlayed.length === 1
      ? resolveEntityCard(asIsPlayed[0].id, entitiesById, cardsById)
      : null;

  const stackWaitingPlayerId = (() => {
    if (!showStackSection) {
      return null;
    }
    if (isCancelWindow) {
      return cancelPriorityPlayerId;
    }
    if (
      topStackItem &&
      (topStackItem.state === 'GATHERING_ARGUMENTS' || topStackItem.state === 'PAY_COST')
    ) {
      if (argumentPrompt || payCostPrompt) {
        return viewerPlayerId;
      }
      return game?.attributes?.argumentPromptPlayer ?? topStackItem.controllerId ?? impulsePlayerId;
    }
    return impulsePlayerId;
  })();
  const stackWaitingPlayerName =
    stackWaitingPlayerId && stackWaitingPlayerId !== viewerPlayerId
      ? resolvePlayerName(stackWaitingPlayerId, playersById)
      : null;

  const actionWaitingPlayerId =
    !showStackSection && showActionSection && action
      ? (referendum?.impulsePlayerId ?? action.impulsePlayerId ?? game?.impulsePlayerId ?? null)
      : null;
  const actionWaitingPlayerName =
    actionWaitingPlayerId && actionWaitingPlayerId !== viewerPlayerId
      ? resolvePlayerName(actionWaitingPlayerId, playersById)
      : null;

  const referendumWaitingPlayerId =
    !showStackSection && showStandaloneReferendum && referendum
      ? (referendum.impulsePlayerId ?? game?.impulsePlayerId ?? null)
      : null;
  const referendumWaitingPlayerName =
    referendumWaitingPlayerId && referendumWaitingPlayerId !== viewerPlayerId
      ? resolvePlayerName(referendumWaitingPlayerId, playersById)
      : null;

  const combatWaitingPlayerId =
    !showStackSection && showCombatSection && combat
      ? (combat.impulsePlayerId ?? game?.impulsePlayerId ?? null)
      : null;
  const combatWaitingPlayerName =
    combatWaitingPlayerId && combatWaitingPlayerId !== viewerPlayerId
      ? resolvePlayerName(combatWaitingPlayerId, playersById)
      : null;

  const renderWaitingFooter = (waitingName: string | null) =>
    waitingName ? (
      <div className="overlay-waiting-footer" role="status" aria-live="polite">
        <span className="overlay-waiting-spinner" aria-hidden="true" />
        <span>{t('contextOverlay.waitingForPlayer', { name: waitingName })}</span>
      </div>
    ) : null;

  const renderCardTypeIcons = (
    cardTypes?: readonly string[] | null,
    actionType?: string | null,
    showFallbackPill = false,
  ) => {
    const typeIcons = resolveActionLogCardTypeIcons(cardTypes, actionType).filter(
      (icon) => !failedIconUrls[icon.url],
    );
    if (typeIcons.length > 0) {
      const title =
        cardTypes && cardTypes.length > 0
          ? cardTypes.join(' / ')
          : actionType
            ? t(`actionLog.badges.${actionType}`, { defaultValue: actionType })
            : '';
      return (
        <span className="overlay-card-type-badge" title={title}>
          {typeIcons.map((icon) => (
            <img
              key={icon.url}
              className="overlay-card-type-icon"
              src={icon.url}
              alt={icon.label}
              onError={() => markIconFailed(icon.url)}
            />
          ))}
        </span>
      );
    }
    if (showFallbackPill && actionType) {
      return (
        <span className="entity-stat-pill">
          {t(`actionLog.badges.${actionType}`, { defaultValue: actionType })}
        </span>
      );
    }
    return null;
  };

  return (
    <div className="context-overlay" aria-label={t('contextOverlay.ariaLabel')}>
      {showStackSection && (
        <div
          className={`context-overlay-section${isCancelWindow ? ' is-cancel-window' : ''}${
            viewerHasCancelPriority ? ' is-viewer-priority' : ''
          }`}
        >
          <div className="context-overlay-header">
            <div className="context-overlay-title-group">
              {isCancelWindow ? (
                <span className="entity-stat-pill is-cancel-state">
                  {t('contextOverlay.stack.cancelWindowBadge')}
                </span>
              ) : (
                topStackItem && (
                  <span className="entity-stat-pill is-action-state">
                    {translateGameActionState(t, topStackItem.state)}
                  </span>
                )
              )}
              {topStackItem &&
                renderCardTypeIcons(topStackResolved?.card?.types, topStackItem.actionType)}
              <strong>
                {topStackResolved
                  ? t('contextOverlay.stack.playingCard', { card: topStackResolved.title })
                  : singleAsIsPlayedCard?.label
                    ? t('contextOverlay.stack.playingCard', { card: singleAsIsPlayedCard.label })
                    : t('contextOverlay.stack.cardsInResolution')}
              </strong>
              {topStackItem && (
                <PlayModeBadge
                  effectLevel={topStackItem.effectLevel}
                  disciplines={topStackItem.disciplines}
                  fallbackCardDisciplines={topStackResolved?.card?.disciplines}
                  failedIconUrls={failedIconUrls}
                  onIconError={markIconFailed}
                />
              )}
              {topToBottomStack.length > 1 && (
                <span className="entity-stat-pill">
                  {t('contextOverlay.stack.stackCount', { count: topToBottomStack.length })}
                </span>
              )}
              {isCancelWindow ? (
                <span
                  className={`overlay-priority-pill${viewerHasCancelPriority ? ' is-mine' : ''}`}
                >
                  {viewerHasCancelPriority
                    ? t('contextOverlay.stack.yourCancelDecision')
                    : cancelPriorityPlayerName
                      ? t('contextOverlay.stack.waitingCancelDecision', {
                          name: cancelPriorityPlayerName,
                        })
                      : t('contextOverlay.stack.cancelWindowOpen')}
                </span>
              ) : (
                impulsePlayerName && (
                  <span className="overlay-impulse-pill">
                    {t('contextOverlay.impulse', { name: impulsePlayerName })}
                  </span>
                )
              )}
              {passCancelChoice && (
                <button
                  type="button"
                  className="combat-pass-btn is-accent"
                  onClick={() => dispatchChooseAction(passCancelChoice)}
                >
                  {t('standardActions.standard_pass_cancel_priority')}
                </button>
              )}
            </div>
            <button
              type="button"
              className="context-overlay-toggle"
              onClick={() => setCollapsed((prev) => !prev)}
            >
              {collapsed ? t('contextOverlay.expand') : t('contextOverlay.minimize')}
            </button>
          </div>

          {!collapsed && (
            <div className="overlay-stack">
              {topToBottomStack.length > 0
                ? topToBottomStack.map((ga, idx) => {
                    const resolved = resolveStackItemCard(ga, entitiesById, cardsById);
                    const subjectInfo =
                      ga.subjectId && ga.subjectId !== resolved.entity?.id
                        ? resolveEntityCard(ga.subjectId, entitiesById, cardsById)
                        : null;
                    const controllerName = resolvePlayerName(ga.controllerId, playersById);
                    const isTop = idx === 0;
                    const isEntryCancelWindow =
                      ga.state === 'CANCEL_WINDOW' || (isTop && isCancelWindow);
                    return (
                      <div key={ga.id} className="overlay-stack-entry">
                        <div className={`overlay-stack-item${isTop ? ' is-top' : ''}`}>
                          {renderCardThumb(
                            resolved.entity,
                            resolved.card,
                            resolved.title,
                            selectedEntityId,
                            handleSelectEntity,
                            onHoverEntity,
                          )}
                          <div className="overlay-card-info">
                            <div className="overlay-card-title-row">
                              <span
                                className={`entity-stat-pill${
                                  isEntryCancelWindow ? ' is-cancel-state' : ' is-action-state'
                                }`}
                              >
                                {isEntryCancelWindow
                                  ? t('contextOverlay.stack.cancelWindowBadge')
                                  : translateGameActionState(t, ga.state)}
                              </span>
                              {renderCardTypeIcons(resolved.card?.types, ga.actionType, true)}
                              <strong>{resolved.title}</strong>
                              <PlayModeBadge
                                effectLevel={ga.effectLevel}
                                disciplines={ga.disciplines}
                                fallbackCardDisciplines={resolved.card?.disciplines}
                                failedIconUrls={failedIconUrls}
                                onIconError={markIconFailed}
                              />
                            </div>
                            <div className="overlay-card-meta">
                              {subjectInfo?.label
                                ? t('contextOverlay.stack.playedByMinion', {
                                    name: controllerName ?? ga.controllerId,
                                    minion: subjectInfo.label,
                                  })
                                : t('contextOverlay.stack.playedBy', {
                                    name: controllerName ?? ga.controllerId,
                                  })}
                              {resolved.card?.types && resolved.card.types.length > 0
                                ? ` · ${resolved.card.types.join(' / ')}`
                                : ''}
                            </div>
                            {topToBottomStack.length === 1 && resolved.card?.cardText && (
                              <CardTextDisplay
                                cardText={resolved.card.cardText}
                                effectLevel={ga.effectLevel}
                                className="overlay-card-text"
                                failedIconUrls={failedIconUrls}
                                onIconError={markIconFailed}
                              />
                            )}
                          </div>
                        </div>
                        {idx < topToBottomStack.length - 1 && (
                          <div className="overlay-stack-connector">
                            {t('contextOverlay.stack.evaluatesBefore')}
                          </div>
                        )}
                      </div>
                    );
                  })
                : asIsPlayed.map((entity) => {
                    const card = entity.cardId ? (cardsById[entity.cardId] ?? null) : null;
                    const controllerName = resolvePlayerName(entity.controllerId, playersById);
                    const title = card?.name ?? entity.cardId ?? entity.type;
                    return (
                      <div key={entity.id} className="overlay-stack-item is-top">
                        {renderCardThumb(
                          entity,
                          card,
                          title,
                          selectedEntityId,
                          handleSelectEntity,
                          onHoverEntity,
                        )}
                        <div className="overlay-card-info">
                          <div className="overlay-card-title-row">
                            <strong>{title}</strong>
                            <span className="entity-stat-pill">{translateRegion(t, 'AS_IS_PLAYED')}</span>
                          </div>
                          {controllerName && (
                            <div className="overlay-card-meta">
                              {t('contextOverlay.stack.controller', { name: controllerName })}
                            </div>
                          )}
                          {card?.cardText && (
                            <CardTextDisplay
                              cardText={card.cardText}
                              className="overlay-card-text"
                              failedIconUrls={failedIconUrls}
                              onIconError={markIconFailed}
                            />
                          )}
                        </div>
                      </div>
                    );
                  })}
            </div>
          )}
          {renderWaitingFooter(stackWaitingPlayerName)}
        </div>
      )}

      {showActionSection && action && (() => {
        const actingPlayerName = resolvePlayerName(action.actingPlayerId, playersById);
        const actingMinion = resolveEntityCard(action.actingMinionId, entitiesById, cardsById);
        const actionCardEntity = resolveEntityCard(
          action.sourceCardId ?? null,
          entitiesById,
          cardsById,
        );
        const actionCardStatic = action.cardId ? (cardsById[action.cardId] ?? null) : null;
        const actionTitle =
          actionCardEntity.label ?? actionCardStatic?.name ?? action.actionKind;

        const blockingMinion = resolveEntityCard(action.blockingMinionId, entitiesById, cardsById);
        const blockingPlayerName = resolvePlayerName(
          blockingMinion.entity?.controllerId ?? action.currentBlockingPlayerId,
          playersById,
        );
        const targetPlayerName = resolvePlayerName(action.targetPlayerId, playersById);

        const modifiers = action.effects.filter((e) => e.effectKind === 'MODIFIER');
        const reactions = action.effects.filter((e) => e.effectKind === 'REACTION');
        const temporaryEffects = action.effects.filter(
          (e) => e.effectKind !== 'MODIFIER' && e.effectKind !== 'REACTION',
        );
        const formatStatExplanations = (label: string, explanations?: string[] | null) =>
          (explanations ?? []).map((exp) => `${label}: ${exp}`);
        const actingMinionExplanations = [
          ...formatStatExplanations(
            t('actionDesc.action.bleed'),
            actingMinion.entity?.evaluatedAttributes?.bleedAmount?.explanations,
          ),
          ...formatStatExplanations(
            t('contextOverlay.action.stealthLabel'),
            actingMinion.entity?.evaluatedAttributes?.stealth?.explanations,
          ),
          ...formatStatExplanations(
            t('actionDesc.action.hunt'),
            actingMinion.entity?.evaluatedAttributes?.huntAmount?.explanations,
          ),
        ];
        const blockingMinionExplanations = [
          ...formatStatExplanations(
            t('contextOverlay.action.interceptLabel'),
            blockingMinion.entity?.evaluatedAttributes?.intercept?.explanations,
          ),
        ];
        const declinedNames = action.declinedBlockPlayerIds
          .map((pid) => resolvePlayerName(pid, playersById) ?? pid.slice(0, 8));
        const attemptedBlockerNames = action.attemptedBlockerIds
          .map((mid) => resolveEntityCard(mid, entitiesById, cardsById).label ?? mid.slice(0, 8));
        const { actingActions, blockingActions } = partitionActionOverlayActions(
          action,
          actionPrompt,
          viewer,
          entitiesById,
        );
        const packedActingActions = packDuplicateHandCardActions(actingActions, entitiesById);
        const packedBlockingActions = packDuplicateHandCardActions(blockingActions, entitiesById);
        const eligibleBlockerIds = actionPrompt?.eligibleBlockerIds ?? [];

        const renderUsableActionButton = (
          packed: PackedActionChoice,
          idx: number,
          prefixKey: string,
          hideSubjectId?: string | null,
        ) => {
          const { choice, count } = packed;
          const display = buildActionMenuChoiceDisplay(choice, {
            entitiesById,
            cardsById,
            hideSubjectId,
            viewerPlayerId,
            t,
          });
          const title = display.subjectPrefix
            ? `${display.subjectPrefix}: ${display.title}`
            : display.title;
          const hoverId = choice.providerId ?? choice.subjectId ?? null;
          return (
            <button
              key={`${prefixKey}-${choice.actionId}-${choice.subjectId ?? ''}-${choice.providerId ?? ''}-${idx}`}
              type="button"
              className="combat-action-btn is-usable"
              onClick={() => dispatchChooseAction(choice)}
              onMouseEnter={() => {
                if (hoverId && entitiesById[hoverId]) {
                  onHoverEntity(hoverId);
                }
              }}
              onMouseLeave={() => onHoverEntity(null)}
            >
              <span className="combat-action-header">
                <PlayModeBadge
                  effectLevel={display.effectLevel}
                  disciplines={display.disciplines}
                  fallbackCardDisciplines={display.fallbackCardDisciplines}
                  failedIconUrls={failedIconUrls}
                  onIconError={markIconFailed}
                />
                <span className="combat-action-title">{title}</span>
                {count > 1 && <span className="combat-action-count">×{count}</span>}
              </span>
              {display.summary && <span className="combat-action-detail">{display.summary}</span>}
            </button>
          );
        };

        const renderEffectBadge = (eff: ClientActionEffect) => {
          const info = resolveEffectLabel(eff, entitiesById, cardsById);
          const argPairs = eff.arguments ? Object.entries(eff.arguments) : [];
          return (
            <div key={eff.id} className="overlay-effect-card">
              {renderCardThumb(
                info.entity,
                info.card,
                info.label,
                selectedEntityId,
                handleSelectEntity,
                onHoverEntity,
              )}
              <div className="overlay-effect-body">
                <div className="overlay-card-title-row">
                  <span className="overlay-effect-name">{info.label}</span>
                  <PlayModeBadge
                    effectLevel={eff.effectLevel}
                    disciplines={eff.disciplines}
                    fallbackCardDisciplines={info.card?.disciplines}
                    failedIconUrls={failedIconUrls}
                    onIconError={markIconFailed}
                  />
                </div>
                {eff.limitedBleed && (
                  <span className="entity-stat-pill">
                    {t('contextOverlay.action.limitedBleed')}
                  </span>
                )}
                {argPairs.length > 0 && (
                  <span className="overlay-effect-args">
                    {argPairs.map(([k, v]) => `${k}: ${v}`).join(', ')}
                  </span>
                )}
              </div>
            </div>
          );
        };

        const actionCardDisciplines = (actionCardEntity.card ?? actionCardStatic)?.disciplines;

        return (
          <div className="context-overlay-section">
            <div className="context-overlay-header">
              <div className="context-overlay-title-group">
                <span className="entity-stat-pill is-action-state">
                  {translateActionState(t, action.state)}
                </span>
                <strong>{t('contextOverlay.action.title', { title: actionTitle })}</strong>
                <PlayModeBadge
                  effectLevel={action.effectLevel}
                  disciplines={action.disciplines}
                  fallbackCardDisciplines={actionCardDisciplines}
                  failedIconUrls={failedIconUrls}
                  onIconError={markIconFailed}
                />
                <span className="entity-stat-pill">
                  {t(`actionTypes.${action.actionKind}`, { defaultValue: action.actionKind })}
                </span>
                <span className="entity-stat-pill">
                  {action.directed
                    ? t('contextOverlay.action.directed')
                    : t('contextOverlay.action.undirected')}
                </span>
                {collapsed && (
                  <span className="entity-stat-pill">
                    {t('contextOverlay.action.stealthVsIntercept', {
                      stealth: action.stealth,
                      intercept: action.intercept,
                    })}
                  </span>
                )}
                {action.actionKind === 'BLEED' && (
                  <span className="entity-stat-pill">
                    {t('contextOverlay.action.bleed', { amount: action.bleedAmount })}
                    {targetPlayerName ? ` → ${targetPlayerName}` : ''}
                  </span>
                )}
                {action.actionKind === 'HUNT' && (
                  <span className="entity-stat-pill">
                    {t('contextOverlay.action.hunt', { amount: action.huntAmount })}
                  </span>
                )}
                {referendum && (
                  <span className="entity-stat-pill">
                    {t('contextOverlay.action.referendumState', {
                      state: translateReferendumState(t, referendum.state),
                    })}
                  </span>
                )}
                {impulsePlayerName && (
                  <span className="overlay-impulse-pill">
                    {t('contextOverlay.impulse', { name: impulsePlayerName })}
                  </span>
                )}
                {actionPrompt && gameId && viewerPlayerId && (
                  <div className="overlay-action-controls">
                    {actionPrompt.canPassImpulse && (
                      <button
                        type="button"
                        className="combat-pass-btn"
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
                        {t('actionPanel.actionWindow.passImpulse')}
                      </button>
                    )}
                    {actionPrompt.canDeclineBlocks && (
                      <button
                        type="button"
                        className="combat-pass-btn"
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
                        {t('actionPanel.actionWindow.declineBlocks')}
                      </button>
                    )}
                    {actionPrompt.canCeaseBlock && (
                      <button
                        type="button"
                        className="combat-pass-btn"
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
                        {t('actionPanel.actionWindow.ceaseBlock')}
                      </button>
                    )}
                    {actionPrompt.canDeclareBlocked && (
                      <button
                        type="button"
                        className="combat-pass-btn is-accent"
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
                        {t('actionPanel.actionWindow.declareBlocked')}
                      </button>
                    )}
                  </div>
                )}
              </div>
              {!showStackSection && (
                <button
                  type="button"
                  className="context-overlay-toggle"
                  onClick={() => setCollapsed((prev) => !prev)}
                >
                  {collapsed ? t('contextOverlay.expand') : t('contextOverlay.minimize')}
                </button>
              )}
            </div>

            {!collapsed && (
              <div className="overlay-split">
                <div className="overlay-side">
                  <div className="overlay-side-title">
                    {t('contextOverlay.action.actingSide', {
                      player: actingPlayerName ?? t('contextOverlay.unknown'),
                    })}
                  </div>
                  <div
                    className={`overlay-action-metric is-stealth${
                      action.stealth > action.intercept ? ' is-leading' : ''
                    }`}
                  >
                    <span className="overlay-action-metric-label">
                      {t('contextOverlay.action.stealthLabel')}
                    </span>
                    <span className="overlay-action-metric-value">{action.stealth}</span>
                  </div>
                  <div className="overlay-card-row">
                    {renderCardThumb(
                      actingMinion.entity,
                      actingMinion.card,
                      actingMinion.label ?? t('contextOverlay.action.actingMinion'),
                      selectedEntityId,
                      handleSelectEntity,
                      onHoverEntity,
                    )}
                    {(actionCardEntity.card || actionCardStatic) &&
                      renderCardThumb(
                        actionCardEntity.entity,
                        actionCardEntity.card ?? actionCardStatic,
                        actionTitle,
                        selectedEntityId,
                        handleSelectEntity,
                        onHoverEntity,
                      )}
                    <div className="overlay-card-info">
                      <div>
                        <strong>{actingMinion.label ?? t('contextOverlay.action.actingMinion')}</strong>
                      </div>
                      {(actionCardEntity.label || actionCardStatic) && (
                        <div className="overlay-card-title-row">
                          <span className="overlay-card-meta">
                            {t('contextOverlay.action.card', {
                              card: actionCardEntity.label ?? actionCardStatic?.name,
                            })}
                          </span>
                          <PlayModeBadge
                            effectLevel={action.effectLevel}
                            disciplines={action.disciplines}
                            fallbackCardDisciplines={actionCardDisciplines}
                            failedIconUrls={failedIconUrls}
                            onIconError={markIconFailed}
                          />
                        </div>
                      )}
                    </div>
                  </div>
                  <div className="overlay-side-subtitle">{t('contextOverlay.action.modifiersTitle')}</div>
                  <div className="overlay-effect-list">
                    {modifiers.length > 0 ? (
                      modifiers.map(renderEffectBadge)
                    ) : (
                      <span className="muted">{t('contextOverlay.action.noModifiers')}</span>
                    )}
                  </div>
                  {packedActingActions.length > 0 && (
                    <div className="overlay-usable-actions">
                      <div className="overlay-side-subtitle">
                        {t('contextOverlay.action.availableModifiersTitle')}
                      </div>
                      <div className="combat-action-list">
                        {packedActingActions.map((packed, idx) =>
                          renderUsableActionButton(packed, idx, 'act', action.actingMinionId),
                        )}
                      </div>
                    </div>
                  )}
                  {(temporaryEffects.length > 0 || actingMinionExplanations.length > 0) && (
                    <div className="overlay-action-factors">
                      <div className="overlay-side-subtitle">
                        {t('contextOverlay.action.temporaryEffectsTitle')}
                      </div>
                      {temporaryEffects.length > 0 && (
                        <div className="overlay-effect-list">
                          {temporaryEffects.map(renderEffectBadge)}
                        </div>
                      )}
                      {actingMinionExplanations.length > 0 && (
                        <div className="overlay-chip-list">
                          {actingMinionExplanations.map((exp, idx) => (
                            <span key={`act-exp-${idx}`} className="overlay-chip">
                              {exp}
                            </span>
                          ))}
                        </div>
                      )}
                    </div>
                  )}
                </div>

                <div className="overlay-side">
                  <div className="overlay-side-title">
                    {blockingPlayerName
                      ? t('contextOverlay.action.blockingSideWithPlayer', {
                          player: blockingPlayerName,
                        })
                      : t('contextOverlay.action.blockingSide')}
                  </div>
                  <div
                    className={`overlay-action-metric is-intercept${
                      blockingMinion.entity && action.intercept >= action.stealth
                        ? ' is-leading'
                        : ''
                    }`}
                  >
                    <span className="overlay-action-metric-label">
                      {t('contextOverlay.action.interceptLabel')}
                    </span>
                    <span className="overlay-action-metric-value">{action.intercept}</span>
                  </div>
                  {blockingMinion.entity ? (
                    <div className="overlay-card-row">
                      {renderCardThumb(
                        blockingMinion.entity,
                        blockingMinion.card,
                        blockingMinion.label ?? t('contextOverlay.action.blockingMinion'),
                        selectedEntityId,
                        handleSelectEntity,
                        onHoverEntity,
                      )}
                      <div className="overlay-card-info">
                        <div>
                          <strong>
                            {blockingMinion.label ?? t('contextOverlay.action.blockingMinion')}
                          </strong>
                        </div>
                        <div className="overlay-card-meta">
                          {t('contextOverlay.action.attempt', { attempt: action.blockAttempt })}
                        </div>
                      </div>
                    </div>
                  ) : (
                    <div className="muted">{t('contextOverlay.action.noBlocker')}</div>
                  )}
                  <div className="overlay-side-subtitle">{t('contextOverlay.action.reactionsTitle')}</div>
                  <div className="overlay-effect-list">
                    {reactions.length > 0 ? (
                      reactions.map(renderEffectBadge)
                    ) : (
                      <span className="muted">{t('contextOverlay.action.noReactions')}</span>
                    )}
                  </div>
                  {(eligibleBlockerIds.length > 0 || packedBlockingActions.length > 0) &&
                    gameId &&
                    viewerPlayerId && (
                      <div className="overlay-usable-actions">
                        <div className="overlay-side-subtitle">
                          {t('contextOverlay.action.availableReactionsTitle')}
                        </div>
                        <div className="combat-action-list">
                          {eligibleBlockerIds.map((minionId) => {
                            const blockerInfo = resolveEntityCard(minionId, entitiesById, cardsById);
                            const blockerLabel = blockerInfo.label ?? minionId.slice(0, 8);
                            return (
                              <button
                                key={`overlay-block-${minionId}`}
                                type="button"
                                className="combat-action-btn is-usable is-block"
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
                                onMouseEnter={() => onHoverEntity(minionId)}
                                onMouseLeave={() => onHoverEntity(null)}
                              >
                                <span>
                                  {t('actionPanel.actionWindow.block', { blocker: blockerLabel })}
                                </span>
                              </button>
                            );
                          })}
                          {packedBlockingActions.map((packed, idx) =>
                            renderUsableActionButton(packed, idx, 'blk', action.blockingMinionId),
                          )}
                        </div>
                      </div>
                    )}
                  {(declinedNames.length > 0 ||
                    attemptedBlockerNames.length > 0 ||
                    blockingMinionExplanations.length > 0) && (
                    <div className="overlay-action-factors">
                      <div className="overlay-side-subtitle">
                        {t('contextOverlay.action.factorsTitle')}
                      </div>
                      <div className="overlay-chip-list">
                        {declinedNames.length > 0 && (
                          <span className="overlay-chip">
                            {t('contextOverlay.action.declinedBlocks', {
                              players: declinedNames.join(', '),
                            })}
                          </span>
                        )}
                        {attemptedBlockerNames.length > 0 && (
                          <span className="overlay-chip">
                            {t('contextOverlay.action.attemptedBlockers', {
                              blockers: attemptedBlockerNames.join(', '),
                            })}
                          </span>
                        )}
                        {blockingMinionExplanations.map((exp, idx) => (
                          <span key={`blk-exp-${idx}`} className="overlay-chip">
                            {exp}
                          </span>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              </div>
            )}

            {!collapsed && referendum && renderReferendumPanel(referendum)}
            {renderWaitingFooter(actionWaitingPlayerName)}
          </div>
        );
      })()}

      {showStandaloneReferendum && referendum && (() => {
        const callingPlayerName = resolvePlayerName(referendum.callingPlayerId, playersById);
        const refCard = referendum.cardId ? (cardsById[referendum.cardId] ?? null) : null;
        const refTitle = refCard?.name ?? referendum.referendumDefinitionId;
        return (
          <div className="context-overlay-section">
            <div className="context-overlay-header">
              <div className="context-overlay-title-group">
                <span className="entity-stat-pill is-action-state">
                  {translateReferendumState(t, referendum.state)}
                </span>
                <strong>{t('contextOverlay.referendum.title', { title: refTitle })}</strong>
                {callingPlayerName && (
                  <span className="entity-stat-pill">
                    {t('contextOverlay.referendum.calledBy', { player: callingPlayerName })}
                  </span>
                )}
                {impulsePlayerName && (
                  <span className="overlay-impulse-pill">
                    {t('contextOverlay.impulse', { name: impulsePlayerName })}
                  </span>
                )}
              </div>
              {!showStackSection && (
                <button
                  type="button"
                  className="context-overlay-toggle"
                  onClick={() => setCollapsed((prev) => !prev)}
                >
                  {collapsed ? t('contextOverlay.expand') : t('contextOverlay.minimize')}
                </button>
              )}
            </div>
            {!collapsed && renderReferendumPanel(referendum)}
            {renderWaitingFooter(referendumWaitingPlayerName)}
          </div>
        );
      })()}

      {showCombatSection && combat && (
        <CombatOverlay
          combat={combat}
          combatPrompt={combatPrompt}
          impulsePlayerName={impulsePlayerName}
          waitingForPlayerName={combatWaitingPlayerName}
          showCollapseToggle={!showStackSection}
          collapsed={collapsed}
          onToggleCollapse={() => setCollapsed((prev) => !prev)}
          onHoverEntity={onHoverEntity}
        />
      )}
    </div>
  );
}
