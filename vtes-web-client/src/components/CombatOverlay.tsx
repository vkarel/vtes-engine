import { useState } from 'react';
import { useTranslation } from 'react-i18next';

import { translateCombatRange, translateCombatStep } from '../i18n';
import { useAppDispatch, useAppSelector } from '../store';
import { resolveEntityCardImageUrl } from '../store/cardsSlice';
import { selectEntity } from '../store/gameSlice';
import { sendGameMessage } from '../store/wsMiddleware';
import type {
  ClientCombat,
  ClientCombatPrompt,
  ClientDamagePacket,
  ClientDeclaredStrike,
  ClientEntity,
  ClientPlayer,
  KrcgCard,
} from '../types/protocol';
import { splitLabelDisciplineTokens } from './ActionLogTree';
import { resolveCommittedCombatCommand } from './autoPassUtils';
import {
  buildCombatantActions,
  buildCombatantEffects,
  buildDamagePacketGroups,
  buildPreventionSummaries,
  collectSideDamagePackets,
  resolveCombatantVitals,
  resolveCombatLogSide,
  type CombatantEffectEntry,
} from './combatOverlayUtils';
import { formatStrikeOptionLabel, resolveCombatSourceName } from './combatPromptUtils';
import { PlayModeBadge } from './PlayModeBadge';

export interface CombatOverlayProps {
  combat: ClientCombat;
  combatPrompt: ClientCombatPrompt | null | undefined;
  impulsePlayerName: string | null;
  waitingForPlayerName?: string | null;
  showCollapseToggle: boolean;
  collapsed: boolean;
  onToggleCollapse: () => void;
  onHoverEntity: (entityId: string | null) => void;
}

function resolvePlayerName(
  playerId: string | null | undefined,
  playersById: Record<string, ClientPlayer>,
): string | null {
  if (!playerId) {
    return null;
  }
  return playersById[playerId]?.attributes?.name ?? playerId.slice(0, 8);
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

/**
 * Dedicated combat detail overlay displaying the acting minion on the left, defending minion on
 * the right, clickable highlighted usable effects/actions under each card image, and the
 * chronological combat log in the center.
 */
export function CombatOverlay({
  combat,
  combatPrompt,
  impulsePlayerName,
  waitingForPlayerName,
  showCollapseToggle,
  collapsed,
  onToggleCollapse,
  onHoverEntity,
}: CombatOverlayProps) {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const game = useAppSelector((state) => state.game.game);
  const viewerPlayerId = useAppSelector((state) => state.game.viewerPlayerId);
  const isSpectator = useAppSelector((state) => state.game.isSpectator);
  const prompts = useAppSelector((state) => state.game.prompts);
  const playersById = useAppSelector((state) => state.game.playersById);
  const entitiesById = useAppSelector((state) => state.game.entitiesById);
  const cardsById = useAppSelector((state) => state.cards.cardsById);
  const selectedEntityId = useAppSelector((state) => state.game.selectedEntityId);
  const [failedIconUrls, setFailedIconUrls] = useState<Record<string, boolean>>({});
  const [selectedPreventionKey, setSelectedPreventionKey] = useState<string | null>(null);

  const markIconFailed = (url: string) => {
    setFailedIconUrls((prev) => (prev[url] ? prev : { ...prev, [url]: true }));
  };

  const gameId = game?.id ?? null;
  const viewer = viewerPlayerId ? (playersById[viewerPlayerId] ?? null) : null;
  const suppressCommittedPrompt = Boolean(
    resolveCommittedCombatCommand({
      gameId,
      viewerPlayerId,
      isSpectator,
      viewer,
      entitiesById,
      combat,
      prompts,
    }),
  );
  const visibleCombatPrompt = suppressCommittedPrompt ? null : combatPrompt;
  const actingPlayerName = resolvePlayerName(combat.actingPlayerId, playersById);
  const defendingPlayerName = resolvePlayerName(combat.defendingPlayerId, playersById);
  const actingMinion = resolveEntityCard(combat.actingMinionId, entitiesById, cardsById);
  const defendingMinion = resolveEntityCard(combat.defendingMinionId, entitiesById, cardsById);

  const formatStrike = (strike: ClientDeclaredStrike | null | undefined, strength: number) =>
    strike
      ? formatStrikeOptionLabel(
          {
            kind: strike.kind,
            strikeDefinitionId: strike.strikeDefinitionId,
            weaponCardId: strike.weaponCardId,
            sourceCardId: strike.sourceCardId,
            firstStrike: strike.firstStrike,
            allowedRanges: [],
          },
          strength,
          (id) => resolveCombatSourceName(id, combat, entitiesById, cardsById),
          t,
        )
      : null;

  const actingStrike = formatStrike(combat.actingDeclaredStrike, combat.actingStrength);
  const defendingStrike = formatStrike(combat.defendingDeclaredStrike, combat.defendingStrength);

  const actingPackets = collectSideDamagePackets(combat.actingMinionId, combat, entitiesById);
  const defendingPackets = collectSideDamagePackets(combat.defendingMinionId, combat, entitiesById);

  const actingActions = buildCombatantActions({
    minionId: combat.actingMinionId,
    gameId,
    viewerPlayerId,
    combat,
    combatPrompt: visibleCombatPrompt,
    entitiesById,
    cardsById,
    t,
  }).filter((item) => item.usable);
  const defendingActions = buildCombatantActions({
    minionId: combat.defendingMinionId,
    gameId,
    viewerPlayerId,
    combat,
    combatPrompt: visibleCombatPrompt,
    entitiesById,
    cardsById,
    t,
  }).filter((item) => item.usable);
  const actingEffects = buildCombatantEffects(
    combat.actingMinionId,
    combat,
    entitiesById,
    cardsById,
  );
  const defendingEffects = buildCombatantEffects(
    combat.defendingMinionId,
    combat,
    entitiesById,
    cardsById,
  );

  const renderCombatantColumn = (params: {
    side: 'acting' | 'defending';
    sideLabel: string;
    minionId: string;
    resolved: { entity: ClientEntity | null; card: KrcgCard | null; label: string | null };
    strength: number;
    additionalStrikes: number;
    strikeLabel: string | null;
    sidePackets: ClientDamagePacket[];
    actions: ReturnType<typeof buildCombatantActions>;
    effects: CombatantEffectEntry[];
  }) => {
    const {
      side,
      sideLabel,
      minionId,
      resolved,
      strength,
      additionalStrikes,
      strikeLabel,
      sidePackets,
      actions,
      effects,
    } = params;
    const url = resolveEntityCardImageUrl(resolved.entity, resolved.card) ?? resolved.card?.url ?? null;
    const selected = selectedEntityId === minionId;
    const vitals = resolveCombatantVitals(resolved.entity);
    const preventionSummaries = buildPreventionSummaries({
      minionId,
      combat,
      combatPrompt,
      entitiesById,
      cardsById,
      t,
    });
    const activePrevention =
      preventionSummaries.find((item) => item.key === selectedPreventionKey) ??
      preventionSummaries[0] ??
      null;
    const damageGroups = buildDamagePacketGroups({
      minionId,
      packets: sidePackets,
      gameId,
      viewerPlayerId,
      combat,
      activePrevention,
      entitiesById,
      cardsById,
      t,
    });

    return (
      <div className={`combat-side-column is-${side}`}>
        <div className="overlay-side-title">{sideLabel}</div>
        <div className="combat-card-stage">
          {url && (
            <button
              type="button"
              className={`combat-card-portrait${selected ? ' is-selected' : ''}`}
              onClick={() => dispatch(selectEntity(minionId))}
              onMouseEnter={() => onHoverEntity(minionId)}
              onMouseLeave={() => onHoverEntity(null)}
              title={resolved.label ?? sideLabel}
            >
              <img src={url} alt={resolved.label ?? sideLabel} />
            </button>
          )}
          <div className="combat-card-meta">
            <strong>{resolved.label ?? minionId.slice(0, 8)}</strong>
            {vitals && (
              <div className={`combat-vitals-badge is-${vitals.kind}`}>
                {vitals.kind === 'blood'
                  ? vitals.capacity
                    ? t('contextOverlay.combat.bloodWithCapacity', {
                        current: vitals.current,
                        capacity: vitals.capacity,
                      })
                    : t('contextOverlay.combat.blood', { current: vitals.current })
                  : t('contextOverlay.combat.life', { current: vitals.current })}
              </div>
            )}
            <div className="overlay-card-meta">
              {t('contextOverlay.combat.strength', { strength })}
              {additionalStrikes > 0
                ? t('contextOverlay.combat.additionalStrikes', { count: additionalStrikes })
                : ''}
            </div>
            {strikeLabel && (
              <div className="overlay-strike-badge">
                {t('contextOverlay.combat.strike', { strike: strikeLabel })}
              </div>
            )}
          </div>
        </div>

        {preventionSummaries.length > 0 && (
          <div className="combat-prevention-banner">
            <div className="combat-prevention-header">
              <span>{t('contextOverlay.combat.preventionBannerTitle')}</span>
              <span className="combat-prevention-hint">
                {t('contextOverlay.combat.preventionClickHint')}
              </span>
            </div>
            <div className="combat-prevention-sources">
              {preventionSummaries.map((item) => {
                const isSelected = activePrevention?.key === item.key;
                return (
                  <button
                    key={item.key}
                    type="button"
                    className={`combat-prevention-source-btn${isSelected ? ' is-selected' : ''}`}
                    onClick={() => setSelectedPreventionKey(item.key)}
                    title={item.detail ? `${item.sourceName} (${item.detail})` : item.sourceName}
                  >
                    <span className="combat-prevention-source-name">{item.sourceName}</span>
                    <span className="combat-prevention-remaining">{item.remainingLabel}</span>
                    {item.detail && (
                      <span className="combat-prevention-detail">{item.detail}</span>
                    )}
                  </button>
                );
              })}
            </div>
          </div>
        )}

        {damageGroups.length > 0 && (
          <div className="combat-damage-section">
            <div className="combat-effects-title">{t('contextOverlay.combat.incomingDamageTitle')}</div>
            <div className="combat-damage-packet-list">
              {damageGroups.map((group) => (
                <div
                  key={group.packetId}
                  className="combat-damage-packet-group"
                  title={`${group.sourceLabel} (${group.sourceKindLabel})`}
                >
                  <div className="combat-damage-squares">
                    {group.squares.map((sq) =>
                      sq.preventable && sq.preventCommand ? (
                        <button
                          key={sq.key}
                          type="button"
                          className={`combat-damage-square is-${sq.kind} is-preventable`}
                          title={sq.tooltip}
                          aria-label={sq.tooltip}
                          onClick={() => dispatch(sendGameMessage(sq.preventCommand!))}
                        />
                      ) : (
                        <span
                          key={sq.key}
                          className={`combat-damage-square is-${sq.kind}`}
                          title={sq.tooltip}
                          aria-label={sq.tooltip}
                        />
                      ),
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        <div className="combat-effects-section">
          <div className="combat-effects-title">{t('contextOverlay.combat.activeEffects')}</div>
          {effects.length > 0 ? (
            <div className="combat-effect-list">
              {effects.map((eff) => {
                const thumbUrl = eff.card?.url && !failedIconUrls[eff.card.url] ? eff.card.url : null;
                const statusLabel =
                  eff.status === 'ongoing'
                    ? t('contextOverlay.combat.statusOngoing')
                    : eff.status === 'used'
                      ? t('contextOverlay.combat.statusUsed')
                      : t('contextOverlay.combat.usesLeft', { count: eff.usesRemaining });
                return (
                  <div
                    key={eff.id}
                    className={`combat-effect-card is-${eff.status}`}
                    onMouseEnter={() => {
                      if (eff.sourceEntityId) {
                        onHoverEntity(eff.sourceEntityId);
                      }
                    }}
                    onMouseLeave={() => {
                      if (eff.sourceEntityId) {
                        onHoverEntity(null);
                      }
                    }}
                  >
                    {thumbUrl && (
                      <img
                        className="action-log-card-thumb"
                        src={thumbUrl}
                        alt={eff.label}
                        onError={() => markIconFailed(thumbUrl)}
                      />
                    )}
                    <div className="combat-effect-body">
                      <div className="overlay-card-title-row">
                        <span className="combat-effect-name">{eff.label}</span>
                        <PlayModeBadge
                          effectLevel={eff.effectLevel}
                          disciplines={eff.disciplines}
                          fallbackCardDisciplines={eff.card?.disciplines}
                          failedIconUrls={failedIconUrls}
                          onIconError={markIconFailed}
                        />
                      </div>
                      <div className="combat-effect-meta">
                        <span>{eff.duration}</span>
                        <span className={`combat-effect-status is-${eff.status}`}>
                          {statusLabel}
                        </span>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          ) : (
            <div className="muted">{t('contextOverlay.combat.noActiveEffects')}</div>
          )}
        </div>

        <div className="combat-effects-section">
          <div className="combat-effects-title">{t('contextOverlay.combat.availableActions')}</div>
          {actions.length > 0 ? (
            <div className="combat-action-list">
              {actions.map((item) => (
                <button
                  key={item.key}
                  type="button"
                  className="combat-action-btn is-usable"
                  onClick={() => {
                    if (item.command) {
                      dispatch(sendGameMessage(item.command));
                    }
                  }}
                  onMouseEnter={() => {
                    if (item.hoverEntityId && entitiesById[item.hoverEntityId]) {
                      onHoverEntity(item.hoverEntityId);
                    }
                  }}
                  onMouseLeave={() => {
                    if (item.hoverEntityId) {
                      onHoverEntity(null);
                    }
                  }}
                >
                  <span className="combat-action-header">
                    <PlayModeBadge
                      effectLevel={item.effectLevel}
                      disciplines={item.disciplines}
                      fallbackCardDisciplines={item.fallbackCardDisciplines}
                      failedIconUrls={failedIconUrls}
                      onIconError={markIconFailed}
                    />
                    <span className="combat-action-title">{item.label}</span>
                    {item.copyCount && item.copyCount > 1 && (
                      <span className="combat-action-count">×{item.copyCount}</span>
                    )}
                  </span>
                  {item.detail && <span className="combat-action-detail">{item.detail}</span>}
                </button>
              ))}
            </div>
          ) : (
            <div className="muted">{t('contextOverlay.combat.noAvailableActions')}</div>
          )}
        </div>
      </div>
    );
  };

  const logEntries = (combat.combatLog ?? []).filter(
    (entry) => Boolean(entry && (entry.kind || entry.message)),
  );

  return (
    <div className="context-overlay-section">
      <div className="context-overlay-header">
        <div className="context-overlay-title-group">
          <span className="entity-stat-pill is-action-state">
            {translateCombatStep(t, combat.step)}
          </span>
          <strong>{t('contextOverlay.combat.title', { round: combat.round })}</strong>
          <span className="entity-stat-pill">{translateCombatRange(t, combat.range)}</span>
          {impulsePlayerName && (
            <span className="overlay-impulse-pill">
              {t('contextOverlay.impulse', { name: impulsePlayerName })}
            </span>
          )}
          {visibleCombatPrompt?.canPassImpulse && gameId && viewerPlayerId && (
            <button
              type="button"
              className="combat-pass-btn"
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
          )}
        </div>
        {showCollapseToggle && (
          <button type="button" className="context-overlay-toggle" onClick={onToggleCollapse}>
            {collapsed ? t('contextOverlay.expand') : t('contextOverlay.minimize')}
          </button>
        )}
      </div>

      {!collapsed && (
        <div className="combat-overlay-grid">
          {renderCombatantColumn({
            side: 'acting',
            sideLabel: t('contextOverlay.combat.actingSide', {
              player: actingPlayerName ?? t('contextOverlay.unknown'),
            }),
            minionId: combat.actingMinionId,
            resolved: actingMinion,
            strength: combat.actingStrength,
            additionalStrikes: combat.actingAdditionalStrikes,
            strikeLabel: actingStrike,
            sidePackets: actingPackets,
            actions: actingActions,
            effects: actingEffects,
          })}

          <div className="combat-log-column">
            <div className="overlay-side-title">{t('contextOverlay.combat.logTitle')}</div>
            {logEntries.length > 0 ? (
              <ul className="combat-log-list">
                {logEntries.map((entry, idx) => {
                  const side = resolveCombatLogSide(entry, combat);
                  const actorLabel =
                    side === 'acting'
                      ? (actingMinion.label ?? t('contextOverlay.combat.actingCombatant'))
                      : side === 'defending'
                        ? (defendingMinion.label ?? t('contextOverlay.combat.defendingCombatant'))
                        : entry.actorMinionId
                          ? resolveEntityCard(entry.actorMinionId, entitiesById, cardsById).label
                          : null;
                  const entryKind = entry.kind ?? 'EVENT';
                  const entryMessage = entry.message ?? '';
                  const msgParts = splitLabelDisciplineTokens(entryMessage);
                  const usableDiscIcons = msgParts.disciplines.filter(
                    (d) => !failedIconUrls[d.url],
                  );
                  return (
                    <li
                      key={`${entry.round ?? 0}-${entryKind}-${idx}`}
                      className={`combat-log-item is-${side}`}
                    >
                      <div className="combat-log-item-header">
                        <span className={`combat-log-badge kind-${entryKind.toLowerCase()}`}>
                          R{entry.round ?? combat.round} · {entryKind}
                        </span>
                        {actorLabel && <span className="combat-log-actor">{actorLabel}</span>}
                      </div>
                      <div className="combat-log-message-row">
                        <span className="combat-log-message">
                          {usableDiscIcons.length > 0 ? msgParts.text : entryMessage}
                        </span>
                        {usableDiscIcons.length > 0 && (
                          <span className="action-log-disc-group">
                            {usableDiscIcons.map((disc, dIdx) => (
                              <span
                                key={`${idx}-d-${disc.code}-${dIdx}`}
                                className="action-log-disc-chip"
                                title={`${disc.name} (${disc.level === 'SUPERIOR' ? 'Superior' : 'Inferior'})`}
                              >
                                <img
                                  className="action-log-disc-icon"
                                  src={disc.url}
                                  alt={
                                    disc.level === 'SUPERIOR'
                                      ? disc.code.toUpperCase()
                                      : disc.code
                                  }
                                  onError={() => markIconFailed(disc.url)}
                                />
                              </span>
                            ))}
                          </span>
                        )}
                      </div>
                    </li>
                  );
                })}
              </ul>
            ) : (
              <div className="muted">{t('contextOverlay.combat.noLogEntries')}</div>
            )}
          </div>

          {renderCombatantColumn({
            side: 'defending',
            sideLabel: t('contextOverlay.combat.defendingSide', {
              player: defendingPlayerName ?? t('contextOverlay.unknown'),
            }),
            minionId: combat.defendingMinionId,
            resolved: defendingMinion,
            strength: combat.defendingStrength,
            additionalStrikes: combat.defendingAdditionalStrikes,
            strikeLabel: defendingStrike,
            sidePackets: defendingPackets,
            actions: defendingActions,
            effects: defendingEffects,
          })}
        </div>
      )}
      {waitingForPlayerName && (
        <div className="overlay-waiting-footer" role="status" aria-live="polite">
          <span className="overlay-waiting-spinner" aria-hidden="true" />
          <span>{t('contextOverlay.waitingForPlayer', { name: waitingForPlayerName })}</span>
        </div>
      )}
    </div>
  );
}
