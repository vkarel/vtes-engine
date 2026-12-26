import { useEffect, useMemo, useRef, useState } from 'react';
import type { TFunction } from 'i18next';
import { useTranslation } from 'react-i18next';

import { translatePhase } from '../i18n';
import type { ClientActionLogEntry, KrcgCard } from '../types/protocol';
import {
  extractDisciplineCodeIcons,
  resolveActionLogCardTypeIcons,
  type EntityDisciplineIcon,
} from './vtesIcons';

export interface ActionLogTreeNode {
  entry: ClientActionLogEntry;
  children: ActionLogTreeNode[];
}

export interface ActionLogPhaseGroup {
  id: string;
  round: number;
  phase: string;
  actions: ActionLogTreeNode[];
}

export interface ActionLogRoundGroup {
  id: string;
  round: number;
  phases: ActionLogPhaseGroup[];
}

export type ActionLogDetailKind = 'discipline' | 'delta' | 'target' | 'outcome' | 'default';

export interface ActionLogDetailSegment {
  text: string;
  kind: ActionLogDetailKind;
}

const DISCIPLINE_SEGMENT_RE = /^(?:(\[[a-zA-Z]{3}\])+|inferior|superior)$/i;
const DELTA_SEGMENT_RE =
  /^(?:[+-]\d+\s+(?:stealth|intercept|bleed|hunt|votes?|blood|pool|life|strength)\b|intercept\s+\d+\s+vs\s+stealth\s+\d+|declares block\b)/i;
const TARGET_SEGMENT_RE = /^(?:target:|redirected to\b|clan:|sect:|vote:)/i;
const OUTCOME_SEGMENT_RE =
  /^(?:Referendum\b|action ended\b|recruited\b|moved\b)|\b(?:lost \d+ pool|gained \d+ blood|rescued to ready|diablerized\b|entered ready region|equipped\b|employed\b)/i;

/**
 * Splits a server-formatted {@code detail} string ({@code " · "}-delimited) into
 * typed visual chips for disciplines, numeric deltas, targets, and outcomes.
 */
export function parseActionLogDetailSegments(detail?: string | null): ActionLogDetailSegment[] {
  if (!detail || !detail.trim()) {
    return [];
  }
  const segments: ActionLogDetailSegment[] = [];
  for (const raw of detail.split(' · ')) {
    const text = raw.trim();
    if (!text) {
      continue;
    }
    let kind: ActionLogDetailKind = 'default';
    if (DISCIPLINE_SEGMENT_RE.test(text)) {
      kind = 'discipline';
    } else if (DELTA_SEGMENT_RE.test(text)) {
      kind = 'delta';
    } else if (TARGET_SEGMENT_RE.test(text)) {
      kind = 'target';
    } else if (OUTCOME_SEGMENT_RE.test(text)) {
      kind = 'outcome';
    }
    segments.push({ text, kind });
  }
  return segments;
}

/**
 * Counts all descendant entries beneath a tree node (used for collapsed summary counts).
 */
export function countActionLogDescendants(node: ActionLogTreeNode): number {
  let total = 0;
  for (const child of node.children) {
    total += 1 + countActionLogDescendants(child);
  }
  return total;
}

/**
 * Counts all log entries inside a phase group (root actions plus nested descendants).
 */
export function countPhaseGroupEntries(phase: ActionLogPhaseGroup): number {
  let total = 0;
  for (const action of phase.actions) {
    total += 1 + countActionLogDescendants(action);
  }
  return total;
}

/**
 * Counts all log entries inside a round group across all of its phases.
 */
export function countRoundGroupEntries(round: ActionLogRoundGroup): number {
  let total = 0;
  for (const phase of round.phases) {
    total += countPhaseGroupEntries(phase);
  }
  return total;
}

export interface ActionLogLabelParts {
  text: string;
  disciplines: EntityDisciplineIcon[];
}

/**
 * Separates inline bracketed discipline tokens (e.g. {@code "[DOM]"}, {@code "[dom][for]"})
 * from an action-log label so they can be rendered as official VTES discipline icons alongside
 * the clean card/action name.
 */
export function splitLabelDisciplineTokens(label: string): ActionLogLabelParts {
  const disciplines = extractDisciplineCodeIcons(label);
  if (disciplines.length === 0) {
    return { text: label, disciplines: [] };
  }
  const stripped = label
    .replace(/\s*(?:\[[a-zA-Z]{3}\])+/g, '')
    .replace(/\s{2,}/g, ' ')
    .trim();
  return {
    text: stripped || label,
    disciplines,
  };
}

/**
 * Organizes flat {@link ClientActionLogEntry} records into a sequence-ordered tree keyed by
 * {@code parentId}. Any entry whose parent is absent falls back to a root node.
 */
export function buildActionLogTree(entries: ClientActionLogEntry[]): ActionLogTreeNode[] {
  const sorted = [...entries].sort((a, b) => a.sequence - b.sequence);
  const nodesById = new Map<string, ActionLogTreeNode>();
  for (const entry of sorted) {
    nodesById.set(entry.id, { entry, children: [] });
  }
  const roots: ActionLogTreeNode[] = [];
  for (const entry of sorted) {
    const node = nodesById.get(entry.id)!;
    const parent = entry.parentId ? nodesById.get(entry.parentId) : undefined;
    if (parent) {
      parent.children.push(node);
    } else {
      roots.push(node);
    }
  }
  return roots;
}

/**
 * Organizes flat {@link ClientActionLogEntry} records into a hierarchical
 * {@code Round -> Phase -> Action -> Effect} tree preserving chronological sequence order.
 */
export function buildActionLogHierarchy(entries: ClientActionLogEntry[]): ActionLogRoundGroup[] {
  const roots = buildActionLogTree(entries);
  const rounds: ActionLogRoundGroup[] = [];
  const roundsByNumber = new Map<number, ActionLogRoundGroup>();
  const phaseOccurrencesByRound = new Map<number, Map<string, number>>();

  for (const root of roots) {
    const roundNumber = root.entry.round;
    const phaseName = root.entry.phase || 'UNKNOWN';

    let roundGroup = roundsByNumber.get(roundNumber);
    if (!roundGroup) {
      roundGroup = {
        id: `round:${roundNumber}`,
        round: roundNumber,
        phases: [],
      };
      roundsByNumber.set(roundNumber, roundGroup);
      rounds.push(roundGroup);
    }

    const lastPhase = roundGroup.phases[roundGroup.phases.length - 1];
    if (lastPhase && lastPhase.phase === phaseName) {
      lastPhase.actions.push(root);
    } else {
      let occMap = phaseOccurrencesByRound.get(roundNumber);
      if (!occMap) {
        occMap = new Map<string, number>();
        phaseOccurrencesByRound.set(roundNumber, occMap);
      }
      const occurrence = occMap.get(phaseName) ?? 0;
      occMap.set(phaseName, occurrence + 1);
      roundGroup.phases.push({
        id: `round:${roundNumber}:phase:${phaseName}:${occurrence}`,
        round: roundNumber,
        phase: phaseName,
        actions: [root],
      });
    }
  }

  return rounds;
}

/**
 * Collects the ID of {@code node} and every descendant branch that has nested children.
 */
export function collectCollapsibleNodeIds(node: ActionLogTreeNode): string[] {
  const ids: string[] = [];
  const visit = (current: ActionLogTreeNode) => {
    if (current.children.length > 0) {
      ids.push(current.entry.id);
      for (const child of current.children) {
        visit(child);
      }
    }
  };
  visit(node);
  return ids;
}

export interface ActionLogCollapseState {
  collapsedIds: ReadonlySet<string>;
  seenNodeIds: ReadonlySet<string>;
  previousActiveNodeIds: ReadonlySet<string>;
}

export const EMPTY_ACTION_LOG_COLLAPSE_STATE: ActionLogCollapseState = {
  collapsedIds: new Set(),
  seenNodeIds: new Set(),
  previousActiveNodeIds: new Set(),
};

/**
 * Reconciles collapsed node IDs across all three levels of the log hierarchy
 * ({@code Round -> Phase -> Action}):
 * <ul>
 *   <li>Active rounds, active phases, and active actions remain expanded while in progress.</li>
 *   <li>As soon as an action, phase, or round completes (or appears already completed on
 *       load/resync), it closes itself automatically (along with nested collapsible details).</li>
 *   <li>Manual user expand/collapse toggles on already-completed nodes are preserved across
 *       subsequent game updates.</li>
 * </ul>
 */
export function reconcileActionLogCollapseState(
  prev: ActionLogCollapseState,
  roundGroups: readonly ActionLogRoundGroup[],
  activeLogIds?: ReadonlySet<string>,
  currentRound?: number | null,
  currentPhase?: string | null,
): ActionLogCollapseState {
  if (roundGroups.length === 0) {
    return prev.collapsedIds.size === 0 &&
      prev.seenNodeIds.size === 0 &&
      prev.previousActiveNodeIds.size === 0
      ? prev
      : EMPTY_ACTION_LOG_COLLAPSE_STATE;
  }

  const activeActions = activeLogIds ?? new Set<string>();
  const normalizedCurrentPhase = currentPhase ? currentPhase.toUpperCase() : null;
  const collapsedIds = new Set(prev.collapsedIds);
  const seenNodeIds = new Set(prev.seenNodeIds);
  const nextActiveNodeIds = new Set<string>();

  const handleLifecycle = (id: string, isActive: boolean, idsToCollapseOnComplete: () => string[]) => {
    if (isActive) {
      nextActiveNodeIds.add(id);
      seenNodeIds.add(id);
      return;
    }
    const wasActive = prev.previousActiveNodeIds.has(id);
    const isNewConcluded = !seenNodeIds.has(id);
    if (wasActive || isNewConcluded) {
      for (const collapseId of idsToCollapseOnComplete()) {
        collapsedIds.add(collapseId);
      }
      seenNodeIds.add(id);
    }
  };

  for (const roundGroup of roundGroups) {
    const hasActiveActionInRound = roundGroup.phases.some((p) =>
      p.actions.some((a) => activeActions.has(a.entry.id)),
    );
    const isRoundActive =
      hasActiveActionInRound ||
      (currentRound !== null && currentRound !== undefined && roundGroup.round === currentRound);

    handleLifecycle(roundGroup.id, isRoundActive, () => {
      const ids = [roundGroup.id];
      for (const phaseGroup of roundGroup.phases) {
        ids.push(phaseGroup.id);
        for (const action of phaseGroup.actions) {
          ids.push(...collectCollapsibleNodeIds(action));
        }
      }
      return ids;
    });

    const latestPhaseIdx = roundGroup.phases.length - 1;
    for (let pIdx = 0; pIdx < roundGroup.phases.length; pIdx += 1) {
      const phaseGroup = roundGroup.phases[pIdx];
      const hasActiveActionInPhase = phaseGroup.actions.some((a) => activeActions.has(a.entry.id));
      const isLatestPhaseInCurrentRound =
        pIdx === latestPhaseIdx &&
        currentRound !== null &&
        currentRound !== undefined &&
        roundGroup.round === currentRound &&
        normalizedCurrentPhase !== null &&
        phaseGroup.phase.toUpperCase() === normalizedCurrentPhase;
      const isPhaseActive = hasActiveActionInPhase || isLatestPhaseInCurrentRound;

      handleLifecycle(phaseGroup.id, isPhaseActive, () => {
        const ids = [phaseGroup.id];
        for (const action of phaseGroup.actions) {
          ids.push(...collectCollapsibleNodeIds(action));
        }
        return ids;
      });

      for (const action of phaseGroup.actions) {
        const actionId = action.entry.id;
        const isActionActive = activeActions.has(actionId);
        handleLifecycle(actionId, isActionActive, () => collectCollapsibleNodeIds(action));
      }
    }
  }

  return {
    collapsedIds,
    seenNodeIds,
    previousActiveNodeIds: nextActiveNodeIds,
  };
}

const BLOCK_STATUS_IDS = new Set([
  'block_declared',
  'blocks_declined',
  'block_ceased',
  'block_succeeded',
  'block_failed',
]);

function ActionLogBranch({
  node,
  collapsedIds,
  onToggleCollapse,
  cardsById,
  failedIconUrls,
  onIconError,
  t,
}: {
  node: ActionLogTreeNode;
  collapsedIds: ReadonlySet<string>;
  onToggleCollapse: (id: string) => void;
  cardsById: Record<string, KrcgCard>;
  failedIconUrls: Record<string, boolean>;
  onIconError: (url: string) => void;
  t: TFunction;
}) {
  const { entry, children } = node;
  const hasChildren = children.length > 0;
  const isCollapsed = hasChildren && collapsedIds.has(entry.id);
  const actorText = entry.minionName
    ? `${entry.playerName} (${entry.minionName})`
    : entry.playerName;
  const isBlockStatus = BLOCK_STATUS_IDS.has(entry.gameActionId);
  const statusClass = isBlockStatus ? ` action-log-status-${entry.gameActionId.replace('_', '-')}` : '';
  const detailSegments = parseActionLogDetailSegments(entry.detail);
  const card = entry.cardId ? (cardsById[entry.cardId] ?? null) : null;
  const actionTypeKey = entry.actionType ?? 'USE';
  const actionTypeClass = actionTypeKey.toLowerCase();
  const typeIcons = resolveActionLogCardTypeIcons(card?.types, actionTypeKey);
  const usableTypeIcons = typeIcons.filter((icon) => !failedIconUrls[icon.url]);
  const badgeFallbackLabel = t(`actionLog.badges.${actionTypeKey}`, {
    defaultValue: actionTypeKey,
  });
  const rawLabel = isBlockStatus
    ? t(`actionLog.blockStatuses.${entry.gameActionId}`, { defaultValue: entry.label })
    : entry.label;
  const labelParts = splitLabelDisciplineTokens(rawLabel);
  const usableLabelDiscIcons = labelParts.disciplines.filter((d) => !failedIconUrls[d.url]);
  const cardThumbUrl = card?.url && !failedIconUrls[card.url] ? card.url : null;

  const renderDiscIcon = (disc: EntityDisciplineIcon, key: string) => (
    <span
      key={key}
      className="action-log-disc-chip"
      title={`${disc.name} (${disc.level === 'SUPERIOR' ? 'Superior' : 'Inferior'})`}
    >
      <img
        className="action-log-disc-icon"
        src={disc.url}
        alt={disc.level === 'SUPERIOR' ? disc.code.toUpperCase() : disc.code}
        onError={() => onIconError(disc.url)}
      />
    </span>
  );

  return (
    <li className="action-log-child">
      <div className={`action-log-row${entry.cancelled ? ' action-log-cancelled' : ''}${statusClass}`}>
        {hasChildren && (
          <button
            type="button"
            className="action-log-toggle"
            aria-expanded={!isCollapsed}
            aria-label={
              isCollapsed ? t('actionLog.expandGroup') : t('actionLog.collapseGroup')
            }
            onClick={() => onToggleCollapse(entry.id)}
          >
            {isCollapsed ? '▸' : '▾'}
          </button>
        )}
        {usableTypeIcons.length > 0 ? (
          <span
            className={`action-log-type-badge badge-${actionTypeClass}`}
            title={
              card?.types && card.types.length > 0
                ? card.types.join(' / ')
                : badgeFallbackLabel
            }
          >
            {usableTypeIcons.map((icon) => (
              <img
                key={icon.url}
                className="action-log-type-icon"
                src={icon.url}
                alt={icon.label}
                onError={() => onIconError(icon.url)}
              />
            ))}
          </span>
        ) : (
          <span className={`action-log-badge badge-${actionTypeClass}`}>
            {badgeFallbackLabel}
          </span>
        )}
        <span className="action-log-actor">{actorText}</span>
        <span className="action-log-sep">—</span>
        {cardThumbUrl && (
          <img
            className="action-log-card-thumb"
            src={cardThumbUrl}
            alt={card?.name ?? labelParts.text}
            title={card?.name ?? labelParts.text}
            onError={() => onIconError(cardThumbUrl)}
          />
        )}
        <span className="action-log-label">
          {usableLabelDiscIcons.length > 0 ? labelParts.text : rawLabel}
        </span>
        {usableLabelDiscIcons.length > 0 && (
          <span className="action-log-disc-group">
            {usableLabelDiscIcons.map((disc, idx) =>
              renderDiscIcon(disc, `${entry.id}-ldisc-${disc.code}-${idx}`),
            )}
          </span>
        )}
        {detailSegments.length > 0 && (
          <span className="action-log-details">
            {detailSegments.map((seg, idx) => {
              if (seg.kind === 'discipline') {
                const segDiscIcons = extractDisciplineCodeIcons(seg.text);
                const allIconsLoaded =
                  segDiscIcons.length > 0 &&
                  segDiscIcons.every((d) => !failedIconUrls[d.url]);
                if (allIconsLoaded) {
                  return (
                    <span
                      key={`${entry.id}-seg-${idx}`}
                      className="action-log-disc-group"
                    >
                      {segDiscIcons.map((disc, dIdx) =>
                        renderDiscIcon(disc, `${entry.id}-seg-${idx}-d-${dIdx}`),
                      )}
                    </span>
                  );
                }
              }
              return (
                <span key={`${entry.id}-seg-${idx}`} className={`action-log-chip chip-${seg.kind}`}>
                  {seg.text}
                </span>
              );
            })}
          </span>
        )}
        {entry.cancelled && (
          <span className="action-log-cancelled-tag">{t('actionLog.cancelled')}</span>
        )}
        {isCollapsed && (
          <span className="action-log-collapsed-count">+{countActionLogDescendants(node)}</span>
        )}
      </div>
      {hasChildren && !isCollapsed && (
        <ul className="action-log-children">
          {children.map((child) => (
            <ActionLogBranch
              key={child.entry.id}
              node={child}
              collapsedIds={collapsedIds}
              onToggleCollapse={onToggleCollapse}
              cardsById={cardsById}
              failedIconUrls={failedIconUrls}
              onIconError={onIconError}
              t={t}
            />
          ))}
        </ul>
      )}
    </li>
  );
}

export function ActionLogTree({
  entries,
  cardsById = {},
  activeLogIds,
  currentRound = null,
  currentPhase = null,
}: {
  entries: ClientActionLogEntry[];
  cardsById?: Record<string, KrcgCard>;
  /** Root action-log entry IDs whose actions are currently in progress (kept expanded until concluded). */
  activeLogIds?: ReadonlySet<string>;
  /** Current active round number (kept expanded until the round completes). */
  currentRound?: number | null;
  /** Current active phase code (kept expanded until the phase completes). */
  currentPhase?: string | null;
}) {
  const { t } = useTranslation();
  const [collapseState, setCollapseState] = useState<ActionLogCollapseState>(
    EMPTY_ACTION_LOG_COLLAPSE_STATE,
  );
  const [failedIconUrls, setFailedIconUrls] = useState<Record<string, boolean>>({});
  const listRef = useRef<HTMLUListElement | null>(null);
  const roundGroups = useMemo(() => buildActionLogHierarchy(entries), [entries]);

  useEffect(() => {
    setCollapseState((prev) =>
      reconcileActionLogCollapseState(prev, roundGroups, activeLogIds, currentRound, currentPhase),
    );
  }, [roundGroups, activeLogIds, currentRound, currentPhase]);

  useEffect(() => {
    const el = listRef.current;
    if (el) {
      el.scrollTop = el.scrollHeight;
    }
  }, [entries, collapseState.collapsedIds]);

  const handleToggleCollapse = (id: string) => {
    setCollapseState((prev) => {
      const nextCollapsed = new Set(prev.collapsedIds);
      if (nextCollapsed.has(id)) {
        nextCollapsed.delete(id);
      } else {
        nextCollapsed.add(id);
      }
      return {
        ...prev,
        collapsedIds: nextCollapsed,
      };
    });
  };

  const handleIconError = (url: string) => {
    setFailedIconUrls((prev) => (prev[url] ? prev : { ...prev, [url]: true }));
  };

  if (entries.length === 0) {
    return <div className="muted">{t('actionLog.empty')}</div>;
  }
  return (
    <ul ref={listRef} className="action-log-tree">
      {roundGroups.map((roundGroup) => {
        const isRoundCollapsed = collapseState.collapsedIds.has(roundGroup.id);
        return (
          <li key={roundGroup.id} className="action-log-round">
            <div className="action-log-row action-log-round-row">
              <button
                type="button"
                className="action-log-toggle"
                aria-expanded={!isRoundCollapsed}
                aria-label={
                  isRoundCollapsed ? t('actionLog.expandGroup') : t('actionLog.collapseGroup')
                }
                onClick={() => handleToggleCollapse(roundGroup.id)}
              >
                {isRoundCollapsed ? '▸' : '▾'}
              </button>
              <span className="action-log-round-label">
                {t('actionLog.roundLabel', { round: roundGroup.round })}
              </span>
              {isRoundCollapsed && (
                <span className="action-log-collapsed-count">
                  +{countRoundGroupEntries(roundGroup)}
                </span>
              )}
            </div>
            {!isRoundCollapsed && (
              <ul className="action-log-children action-log-round-children">
                {roundGroup.phases.map((phaseGroup) => {
                  const isPhaseCollapsed = collapseState.collapsedIds.has(phaseGroup.id);
                  return (
                    <li key={phaseGroup.id} className="action-log-phase-group">
                      <div className="action-log-row action-log-phase-row">
                        <button
                          type="button"
                          className="action-log-toggle"
                          aria-expanded={!isPhaseCollapsed}
                          aria-label={
                            isPhaseCollapsed
                              ? t('actionLog.expandGroup')
                              : t('actionLog.collapseGroup')
                          }
                          onClick={() => handleToggleCollapse(phaseGroup.id)}
                        >
                          {isPhaseCollapsed ? '▸' : '▾'}
                        </button>
                        <span className="action-log-phase-label">
                          {translatePhase(t, phaseGroup.phase)}
                        </span>
                        {isPhaseCollapsed && (
                          <span className="action-log-collapsed-count">
                            +{countPhaseGroupEntries(phaseGroup)}
                          </span>
                        )}
                      </div>
                      {!isPhaseCollapsed && (
                        <ul className="action-log-children">
                          {phaseGroup.actions.map((actionNode) => (
                            <ActionLogBranch
                              key={actionNode.entry.id}
                              node={actionNode}
                              collapsedIds={collapseState.collapsedIds}
                              onToggleCollapse={handleToggleCollapse}
                              cardsById={cardsById}
                              failedIconUrls={failedIconUrls}
                              onIconError={handleIconError}
                              t={t}
                            />
                          ))}
                        </ul>
                      )}
                    </li>
                  );
                })}
              </ul>
            )}
          </li>
        );
      })}
    </ul>
  );
}
