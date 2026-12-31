import { PlayModeBadge } from './PlayModeBadge';

export interface UsableActionButtonProps {
  title: string;
  detail?: string | null;
  copyCount?: number;
  effectLevel?: string | null;
  disciplines?: readonly string[] | null;
  fallbackCardDisciplines?: readonly string[] | null;
  failedIconUrls: Record<string, boolean>;
  onIconError: (url: string) => void;
  onClick: () => void;
  hoverEntityId?: string | null;
  hasHoverEntity?: boolean;
  onHoverEntity?: (entityId: string | null) => void;
}

/**
 * Shared usable game-action button displaying discipline/mode badge, action title,
 * optional packed copy count ({@code ×N}), optional detail line, and hover preview wiring.
 */
export function UsableActionButton({
  title,
  detail,
  copyCount,
  effectLevel,
  disciplines,
  fallbackCardDisciplines,
  failedIconUrls,
  onIconError,
  onClick,
  hoverEntityId,
  hasHoverEntity,
  onHoverEntity,
}: UsableActionButtonProps) {
  return (
    <button
      type="button"
      className="combat-action-btn is-usable"
      onClick={onClick}
      onMouseEnter={() => {
        if (onHoverEntity && hoverEntityId && hasHoverEntity) {
          onHoverEntity(hoverEntityId);
        }
      }}
      onMouseLeave={() => {
        if (onHoverEntity && hoverEntityId) {
          onHoverEntity(null);
        }
      }}
    >
      <span className="combat-action-header">
        <PlayModeBadge
          effectLevel={effectLevel}
          disciplines={disciplines}
          fallbackCardDisciplines={fallbackCardDisciplines}
          failedIconUrls={failedIconUrls}
          onIconError={onIconError}
        />
        <span className="combat-action-title">{title}</span>
        {copyCount != null && copyCount > 1 && (
          <span className="combat-action-count">×{copyCount}</span>
        )}
      </span>
      {detail && <span className="combat-action-detail">{detail}</span>}
    </button>
  );
}
