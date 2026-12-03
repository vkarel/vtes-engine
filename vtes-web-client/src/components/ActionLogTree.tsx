import type { TFunction } from 'i18next';
import { useTranslation } from 'react-i18next';

import type { ClientActionLogEntry } from '../types/protocol';

export interface ActionLogTreeNode {
  entry: ClientActionLogEntry;
  children: ActionLogTreeNode[];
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
  t,
}: {
  node: ActionLogTreeNode;
  depth: number;
  t: TFunction;
}) {
  const { entry, children } = node;
  const actorText = entry.minionName
    ? `${entry.playerName} (${entry.minionName})`
    : entry.playerName;
  const isBlockStatus = BLOCK_STATUS_IDS.has(entry.gameActionId);
  const statusClass = isBlockStatus ? ` action-log-status-${entry.gameActionId.replace('_', '-')}` : '';

  return (
    <li className={depth === 0 ? 'action-log-root' : 'action-log-child'}>
      <div className={`action-log-row${entry.cancelled ? ' action-log-cancelled' : ''}${statusClass}`}>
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
        {entry.detail && <span className="action-log-detail">[{entry.detail}]</span>}
        {entry.cancelled && (
          <span className="action-log-cancelled-tag">{t('actionLog.cancelled')}</span>
        )}
      </div>
      {children.length > 0 && (
        <ul className="action-log-children">
          {children.map((child) => (
            <ActionLogBranch key={child.entry.id} node={child} depth={depth + 1} t={t} />
          ))}
        </ul>
      )}
    </li>
  );
}

export function ActionLogTree({ entries }: { entries: ClientActionLogEntry[] }) {
  const { t } = useTranslation();
  if (entries.length === 0) {
    return <div className="muted">{t('actionLog.empty')}</div>;
  }
  const roots = buildActionLogTree(entries);
  return (
    <ul className="action-log-tree">
      {roots.map((root) => (
        <ActionLogBranch key={root.entry.id} node={root} depth={0} t={t} />
      ))}
    </ul>
  );
}
