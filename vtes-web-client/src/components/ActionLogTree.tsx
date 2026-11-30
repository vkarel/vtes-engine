import type { ClientActionLogEntry, GameActionType } from '../types/protocol';

export interface ActionLogTreeNode {
  entry: ClientActionLogEntry;
  children: ActionLogTreeNode[];
}

const ACTION_TYPE_BADGES: Record<GameActionType, string> = {
  MASTER: 'MASTER',
  ACTION: 'ACTION',
  MODIFIER: 'MOD',
  REACTION: 'REACT',
  EVENT: 'EVENT',
  COMBAT: 'COMBAT',
  REFERENDUM: 'VOTE',
  PAY_COST: 'COST',
  USE: 'USE',
};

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

function ActionLogBranch({
  node,
  depth,
}: {
  node: ActionLogTreeNode;
  depth: number;
}) {
  const { entry, children } = node;
  const actorText = entry.minionName
    ? `${entry.playerName} (${entry.minionName})`
    : entry.playerName;

  return (
    <li className={depth === 0 ? 'action-log-root' : 'action-log-child'}>
      <div className={`action-log-row${entry.cancelled ? ' action-log-cancelled' : ''}`}>
        <span className={`action-log-badge badge-${entry.actionType.toLowerCase()}`}>
          {ACTION_TYPE_BADGES[entry.actionType] ?? entry.actionType}
        </span>
        {depth === 0 && (
          <span className="action-log-phase">
            R{entry.round}·{entry.phase.slice(0, 3)}
          </span>
        )}
        <span className="action-log-actor">{actorText}</span>
        <span className="action-log-sep">—</span>
        <span className="action-log-label">{entry.label}</span>
        {entry.detail && <span className="action-log-detail">[{entry.detail}]</span>}
        {entry.cancelled && <span className="action-log-cancelled-tag">Cancelled</span>}
      </div>
      {children.length > 0 && (
        <ul className="action-log-children">
          {children.map((child) => (
            <ActionLogBranch key={child.entry.id} node={child} depth={depth + 1} />
          ))}
        </ul>
      )}
    </li>
  );
}

export function ActionLogTree({ entries }: { entries: ClientActionLogEntry[] }) {
  if (entries.length === 0) {
    return <div className="muted">No game actions recorded yet.</div>;
  }
  const roots = buildActionLogTree(entries);
  return (
    <ul className="action-log-tree">
      {roots.map((root) => (
        <ActionLogBranch key={root.entry.id} node={root} depth={0} />
      ))}
    </ul>
  );
}
