import type { TFunction } from 'i18next';
import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';

import i18n, { translateRegion } from '../i18n';
import { useAppDispatch, useAppSelector } from '../store';
import { resolveEntityCardImageUrl } from '../store/cardsSlice';
import { selectEntity } from '../store/gameSlice';
import type {
  ClientActionEffect,
  ClientCombatEffect,
  ClientDamagePacket,
  ClientDeclaredStrike,
  ClientEntity,
  ClientGameAction,
  ClientPlayer,
  ClientReferendum,
  KrcgCard,
} from '../types/protocol';
import { formatStrikeOptionLabel } from './combatPromptUtils';
import { buildReferendumTally, type ReferendumVoterLine } from './referendumOverlayUtils';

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

function formatDeclaredStrike(
  strike: ClientDeclaredStrike | null | undefined,
  strength: number,
  entitiesById: Record<string, ClientEntity>,
  cardsById: Record<string, KrcgCard>,
  t: TFunction = i18n.t,
): string | null {
  if (!strike) {
    return null;
  }
  return formatStrikeOptionLabel(
    {
      kind: strike.kind,
      strikeDefinitionId: strike.strikeDefinitionId,
      weaponCardId: strike.weaponCardId,
      sourceCardId: strike.sourceCardId,
      firstStrike: strike.firstStrike,
      allowedRanges: [],
    },
    strength,
    (id) => resolveEntityCard(id, entitiesById, cardsById).label,
    t,
  );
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
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const gameAction = useAppSelector((state) => state.game.gameAction);
  const gameActionStack = useAppSelector((state) => state.game.gameActionStack);
  const action = useAppSelector((state) => state.game.action);
  const referendum = useAppSelector((state) => state.game.referendum);
  const combat = useAppSelector((state) => state.game.combat);
  const cardsById = useAppSelector((state) => state.cards.cardsById);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);

  const [collapsed, setCollapsed] = useState(false);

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
    if (voter.entityId) {
      const entityId = voter.entityId;
      return (
        <button
          key={voter.key}
          type="button"
          className="overlay-referendum-voter is-interactive"
          onClick={() => handleSelectEntity(entityId)}
          onMouseEnter={() => onHoverEntity(entityId)}
          onMouseLeave={() => onHoverEntity(null)}
        >
          <span className="overlay-referendum-voter-name">{labelText}</span>
          <span className="overlay-referendum-voter-amount">{voter.amountLabel}</span>
        </button>
      );
    }
    return (
      <div key={voter.key} className="overlay-referendum-voter">
        <span className="overlay-referendum-voter-name">{labelText}</span>
        <span className="overlay-referendum-voter-amount">{voter.amountLabel}</span>
      </div>
    );
  };

  const renderReferendumPanel = (activeRef: ClientReferendum) => {
    const tally = buildReferendumTally(activeRef, playersById, entitiesById, cardsById, t);
    return (
      <div className="overlay-referendum-panel" aria-label={t('contextOverlay.referendum.ariaLabel')}>
        <div className="overlay-referendum-header">
          <span className="overlay-side-title">{t('contextOverlay.referendum.votesTitle')}</span>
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
            <div className="overlay-referendum-col-label">{t('contextOverlay.referendum.against')}</div>
            <div className="overlay-referendum-count">{tally.against.total}</div>
            <div className="overlay-referendum-voters">
              {tally.against.voters.length > 0 ? (
                tally.against.voters.map(renderVoterLine)
              ) : (
                <div className="muted">{t('contextOverlay.referendum.noVotes')}</div>
              )}
            </div>
          </div>
        </div>
      </div>
    );
  };

  // Top-to-bottom resolution order (newest / cancel card on top, root card below)
  const topToBottomStack = [...effectiveStack].reverse();

  return (
    <div className="context-overlay" aria-label={t('contextOverlay.ariaLabel')}>
      {showStackSection && (
        <div className="context-overlay-section">
          <div className="context-overlay-header">
            <div className="context-overlay-title-group">
              <strong>
                {topToBottomStack.length > 1
                  ? t('contextOverlay.stack.cancelStack', { count: topToBottomStack.length })
                  : effectiveStack.length === 1
                    ? t('contextOverlay.stack.cardBeingPlayed')
                    : t('contextOverlay.stack.cardsInResolution')}
              </strong>
              {gameAction && <span className="entity-stat-pill">{gameAction.state}</span>}
              {impulsePlayerName && (
                <span className="overlay-impulse-pill">
                  {t('contextOverlay.impulse', { name: impulsePlayerName })}
                </span>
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
                    const controllerName = resolvePlayerName(ga.controllerId, playersById);
                    const isTop = idx === 0;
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
                              <strong>{resolved.title}</strong>
                              <span className="entity-stat-pill">{ga.actionType}</span>
                              <span className="entity-stat-pill">{ga.state}</span>
                            </div>
                            <div className="overlay-card-meta">
                              {t('contextOverlay.stack.playedBy', {
                                name: controllerName ?? ga.controllerId,
                              })}
                              {resolved.card?.types && resolved.card.types.length > 0
                                ? ` · ${resolved.card.types.join(' / ')}`
                                : ''}
                            </div>
                            {topToBottomStack.length === 1 && resolved.card?.cardText && (
                              <div className="overlay-card-text">{resolved.card.cardText}</div>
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
                            <div className="overlay-card-text">{card.cardText}</div>
                          )}
                        </div>
                      </div>
                    );
                  })}
            </div>
          )}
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

        return (
          <div className="context-overlay-section">
            <div className="context-overlay-header">
              <div className="context-overlay-title-group">
                <strong>{t('contextOverlay.action.title', { title: actionTitle })}</strong>
                <span className="entity-stat-pill">{action.state}</span>
                <span className="entity-stat-pill">
                  {t('contextOverlay.action.stealthVsIntercept', {
                    stealth: action.stealth,
                    intercept: action.intercept,
                  })}
                </span>
                {action.actionKind === 'BLEED' && (
                  <span className="entity-stat-pill">
                    {t('contextOverlay.action.bleed', { amount: action.bleedAmount })}
                    {targetPlayerName ? ` → ${targetPlayerName}` : ''}
                  </span>
                )}
                {referendum && (
                  <span className="entity-stat-pill">
                    {t('contextOverlay.action.referendumState', { state: referendum.state })}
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

            {!collapsed && (
              <div className="overlay-split">
                <div className="overlay-side">
                  <div className="overlay-side-title">
                    {t('contextOverlay.action.actingSide', {
                      player: actingPlayerName ?? t('contextOverlay.unknown'),
                    })}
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
                        <div className="overlay-card-meta">
                          {t('contextOverlay.action.card', {
                            card: actionCardEntity.label ?? actionCardStatic?.name,
                          })}
                          {action.effectLevel ? ` (${action.effectLevel})` : ''}
                        </div>
                      )}
                    </div>
                  </div>
                  <div className="overlay-chip-list">
                    {modifiers.length > 0 ? (
                      modifiers.map((mod) => {
                        const info = resolveEffectLabel(mod, entitiesById, cardsById);
                        return (
                          <span key={mod.id} className="overlay-chip">
                            {info.label}
                            {mod.effectLevel ? ` (${mod.effectLevel})` : ''}
                          </span>
                        );
                      })
                    ) : (
                      <span className="muted">{t('contextOverlay.action.noModifiers')}</span>
                    )}
                  </div>
                </div>

                <div className="overlay-side">
                  <div className="overlay-side-title">
                    {blockingPlayerName
                      ? t('contextOverlay.action.blockingSideWithPlayer', {
                          player: blockingPlayerName,
                        })
                      : t('contextOverlay.action.blockingSide')}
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
                  <div className="overlay-chip-list">
                    {reactions.length > 0 ? (
                      reactions.map((react) => {
                        const info = resolveEffectLabel(react, entitiesById, cardsById);
                        return (
                          <span key={react.id} className="overlay-chip">
                            {info.label}
                            {react.effectLevel ? ` (${react.effectLevel})` : ''}
                          </span>
                        );
                      })
                    ) : (
                      <span className="muted">{t('contextOverlay.action.noReactions')}</span>
                    )}
                  </div>
                </div>
              </div>
            )}

            {!collapsed && referendum && renderReferendumPanel(referendum)}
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
          </div>
        );
      })()}

      {showCombatSection && combat && (() => {
        const actingPlayerName = resolvePlayerName(combat.actingPlayerId, playersById);
        const defendingPlayerName = resolvePlayerName(combat.defendingPlayerId, playersById);
        const actingMinion = resolveEntityCard(combat.actingMinionId, entitiesById, cardsById);
        const defendingMinion = resolveEntityCard(
          combat.defendingMinionId,
          entitiesById,
          cardsById,
        );

        const actingStrike = formatDeclaredStrike(
          combat.actingDeclaredStrike,
          combat.actingStrength,
          entitiesById,
          cardsById,
          t,
        );
        const defendingStrike = formatDeclaredStrike(
          combat.defendingDeclaredStrike,
          combat.defendingStrength,
          entitiesById,
          cardsById,
          t,
        );

        const effects = combat.effects ?? [];
        const actingEffects = effects.filter(
          (e) => !e.subjectId || e.subjectId === combat.actingMinionId,
        );
        const defendingEffects = effects.filter(
          (e) => !e.subjectId || e.subjectId === combat.defendingMinionId,
        );

        const packets: ClientDamagePacket[] = combat.pendingDamagePackets ?? [];
        const actingPackets = packets.filter((p) => p.targetMinionId === combat.actingMinionId);
        const defendingPackets = packets.filter(
          (p) => p.targetMinionId === combat.defendingMinionId,
        );

        return (
          <div className="context-overlay-section">
            <div className="context-overlay-header">
              <div className="context-overlay-title-group">
                <strong>{t('contextOverlay.combat.title', { round: combat.round })}</strong>
                <span className="entity-stat-pill">{combat.step}</span>
                <span className="entity-stat-pill">{combat.range}</span>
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

            {!collapsed && (
              <div className="overlay-split">
                <div className="overlay-side">
                  <div className="overlay-side-title">
                    {t('contextOverlay.combat.actingSide', {
                      player: actingPlayerName ?? t('contextOverlay.unknown'),
                    })}
                  </div>
                  <div className="overlay-card-row">
                    {renderCardThumb(
                      actingMinion.entity,
                      actingMinion.card,
                      actingMinion.label ?? t('contextOverlay.combat.actingCombatant'),
                      selectedEntityId,
                      handleSelectEntity,
                      onHoverEntity,
                    )}
                    <div className="overlay-card-info">
                      <div>
                        <strong>
                          {actingMinion.label ?? t('contextOverlay.combat.actingCombatant')}
                        </strong>
                      </div>
                      <div className="overlay-card-meta">
                        {t('contextOverlay.combat.strength', { strength: combat.actingStrength })}
                        {combat.actingAdditionalStrikes > 0
                          ? t('contextOverlay.combat.additionalStrikes', {
                              count: combat.actingAdditionalStrikes,
                            })
                          : ''}
                      </div>
                      {actingStrike && (
                        <div className="overlay-strike-badge">
                          {t('contextOverlay.combat.strike', { strike: actingStrike })}
                        </div>
                      )}
                    </div>
                  </div>
                  {actingEffects.length > 0 && (
                    <div className="overlay-chip-list">
                      {actingEffects.map((eff) => {
                        const info = resolveEffectLabel(eff, entitiesById, cardsById);
                        return (
                          <span key={eff.id} className="overlay-chip">
                            {info.label}
                            {eff.effectLevel ? ` (${eff.effectLevel})` : ''}
                          </span>
                        );
                      })}
                    </div>
                  )}
                  {actingPackets.length > 0 && (
                    <div className="overlay-chip-list">
                      {actingPackets.map((pkt) => (
                        <span key={pkt.packetId} className="overlay-chip is-damage">
                          {t('contextOverlay.combat.incomingDamage', {
                            packetId: pkt.packetId,
                            remaining: pkt.remaining,
                            initial: pkt.initialAmount,
                            damageType: pkt.damageType,
                          })}
                        </span>
                      ))}
                    </div>
                  )}
                </div>

                <div className="overlay-side">
                  <div className="overlay-side-title">
                    {t('contextOverlay.combat.defendingSide', {
                      player: defendingPlayerName ?? t('contextOverlay.unknown'),
                    })}
                  </div>
                  <div className="overlay-card-row">
                    {renderCardThumb(
                      defendingMinion.entity,
                      defendingMinion.card,
                      defendingMinion.label ?? t('contextOverlay.combat.defendingCombatant'),
                      selectedEntityId,
                      handleSelectEntity,
                      onHoverEntity,
                    )}
                    <div className="overlay-card-info">
                      <div>
                        <strong>
                          {defendingMinion.label ?? t('contextOverlay.combat.defendingCombatant')}
                        </strong>
                      </div>
                      <div className="overlay-card-meta">
                        {t('contextOverlay.combat.strength', { strength: combat.defendingStrength })}
                        {combat.defendingAdditionalStrikes > 0
                          ? t('contextOverlay.combat.additionalStrikes', {
                              count: combat.defendingAdditionalStrikes,
                            })
                          : ''}
                      </div>
                      {defendingStrike && (
                        <div className="overlay-strike-badge">
                          {t('contextOverlay.combat.strike', { strike: defendingStrike })}
                        </div>
                      )}
                    </div>
                  </div>
                  {defendingEffects.length > 0 && (
                    <div className="overlay-chip-list">
                      {defendingEffects.map((eff) => {
                        const info = resolveEffectLabel(eff, entitiesById, cardsById);
                        return (
                          <span key={eff.id} className="overlay-chip">
                            {info.label}
                            {eff.effectLevel ? ` (${eff.effectLevel})` : ''}
                          </span>
                        );
                      })}
                    </div>
                  )}
                  {defendingPackets.length > 0 && (
                    <div className="overlay-chip-list">
                      {defendingPackets.map((pkt) => (
                        <span key={pkt.packetId} className="overlay-chip is-damage">
                          {t('contextOverlay.combat.incomingDamage', {
                            packetId: pkt.packetId,
                            remaining: pkt.remaining,
                            initial: pkt.initialAmount,
                            damageType: pkt.damageType,
                          })}
                        </span>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            )}
          </div>
        );
      })()}
    </div>
  );
}
