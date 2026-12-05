import { useState } from 'react';
import type { TFunction } from 'i18next';
import { useTranslation } from 'react-i18next';

import type { ClientActionLogEntry } from '../types/protocol';

export interface ActionLogTreeNode {
  entry: ClientActionLogEntry;
  children: ActionLogTreeNode[];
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

const BLOCK_STATUS_IDS = new Set([
  'block_declared',
  'blocks_declined',
  'block_ceased',
  'block_succeeded',
  'block_failed',
]);

function ActionLogBranch({
  node,
  depth,
  collapsedIds,
  onToggleCollapse,
  t,
}: {
  node: ActionLogTreeNode;
  depth: number;
  collapsedIds: ReadonlySet<string>;
  onToggleCollapse: (id: string) => void;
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

  return (
    <li className={depth === 0 ? 'action-log-root' : 'action-log-child'}>
      <div className={`action-log-row${entry.cancelled ? ' action-log-cancelled' : ''}${statusClass}`}>
        {hasChildren && (
          <button
            type="button"
            className="action-log-toggle"
            aria-expanded={!isCollapsed}
            aria-label={isCollapsed ? 'Expand nested actions' : 'Collapse nested actions'}
            onClick={() => onToggleCollapse(entry.id)}
          >
            {isCollapsed ? '▸' : '▾'}
          </button>
        )}
        <span className={`action-log-badge badge-${entry.actionType.toLowerCase()}`}>
          {t(`actionLog.badges.${entry.actionType}`, { defaultValue: entry.actionType })}
        </span>
        {depth === 0 && (
          <span className="action-log-phase">
            R{entry.round}·{entry.phase.slice(0, 3)}
          </span>
        )}
        <span className="action-log-actor">{actorText}</span>
        <span className="action-log-sep">—</span>
        <span className="action-log-label">
          {isBlockStatus
            ? t(`actionLog.blockStatuses.${entry.gameActionId}`, { defaultValue: entry.label })
            : entry.label}
        </span>
        {detailSegments.length > 0 && (
          <span className="action-log-details">
            {detailSegments.map((seg, idx) => (
              <span key={`${entry.id}-seg-${idx}`} className={`action-log-chip chip-${seg.kind}`}>
                {seg.text}
              </span>
            ))}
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
              depth={depth + 1}
              collapsedIds={collapsedIds}
              onToggleCollapse={onToggleCollapse}
              t={t}
            />
          ))}
        </ul>
      )}
    </li>
  );
}

export function ActionLogTree({ entries }: { entries: ClientActionLogEntry[] }) {
  const { t } = useTranslation();
  const [collapsedIds, setCollapsedIds] = useState<Set<string>>(() => new Set());

  const handleToggleCollapse = (id: string) => {
    setCollapsedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) {
        next.delete(id);
      } else {
        next.add(id);
      }
      return next;
    });
  };

  if (entries.length === 0) {
    return <div className="muted">{t('actionLog.empty')}</div>;
  }
  const roots = buildActionLogTree(entries);
  return (
    <ul className="action-log-tree">
      {roots.map((root) => (
        <ActionLogBranch
          key={root.entry.id}
          node={root}
          depth={0}
          collapsedIds={collapsedIds}
          onToggleCollapse={handleToggleCollapse}
          t={t}
        />
      ))}
    </ul>
  );
}
