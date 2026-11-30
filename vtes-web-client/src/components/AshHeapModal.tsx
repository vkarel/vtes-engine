import { useEffect, useMemo } from 'react';
import { useTranslation } from 'react-i18next';

import type { ClientEntity, KrcgCard } from '../types/protocol';
import { condenseAshHeapCards } from './ashHeapUtils';

export interface AshHeapModalProps {
  playerName: string;
  ashHeap: ClientEntity[];
  cardsById: Record<string, KrcgCard>;
  onClose: () => void;
  onSelectEntity?: (entityId: string) => void;
}

/**
 * Modal displaying a player's ash heap in a condensed view where each distinct
 * card appears once with an {@code (n)x} copy-count badge.
 */
export function AshHeapModal({
  playerName,
  ashHeap,
  cardsById,
  onClose,
  onSelectEntity,
}: AshHeapModalProps) {
  const { t } = useTranslation();

  useEffect(() => {
    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        onClose();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [onClose]);

  const entries = useMemo(() => condenseAshHeapCards(ashHeap, cardsById), [ashHeap, cardsById]);

  return (
    <div
      className="ash-heap-modal-backdrop"
      role="dialog"
      aria-modal="true"
      aria-label={t('ashHeapModal.title', { playerName, count: ashHeap.length })}
      onClick={onClose}
    >
      <div className="ash-heap-modal" onClick={(event) => event.stopPropagation()}>
        <div className="ash-heap-modal-header">
          <h3 className="ash-heap-modal-title">
            {t('ashHeapModal.title', { playerName, count: ashHeap.length })}
          </h3>
          <button
            type="button"
            className="ash-heap-modal-close"
            onClick={onClose}
            aria-label={t('ashHeapModal.closeAria')}
          >
            ×
          </button>
        </div>

        {entries.length === 0 ? (
          <div className="ash-heap-modal-empty">{t('ashHeapModal.empty')}</div>
        ) : (
          <div className="ash-heap-modal-grid">
            {entries.map((entry) => (
              <button
                key={entry.key}
                type="button"
                className="ash-heap-card-item"
                onClick={() => onSelectEntity?.(entry.latestEntityId)}
                title={`${entry.name} (${entry.count})x`}
              >
                <div className="ash-heap-card-art-wrap">
                  {entry.imageUrl ? (
                    <img
                      className="ash-heap-card-art"
                      src={entry.imageUrl}
                      alt={entry.name}
                      loading="lazy"
                    />
                  ) : (
                    <div className="ash-heap-card-fallback">{entry.name}</div>
                  )}
                  <span className="ash-heap-count-badge">({entry.count})x</span>
                </div>
                <span className="ash-heap-card-name">{entry.name}</span>
              </button>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
