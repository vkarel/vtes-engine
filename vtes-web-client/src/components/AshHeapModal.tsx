import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';

import type { ClientEntity, KrcgCard } from '../types/protocol';
import { condenseAshHeapCards } from './ashHeapUtils';
import { Modal } from './Modal';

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

  const entries = useMemo(() => condenseAshHeapCards(ashHeap, cardsById), [ashHeap, cardsById]);
  const modalTitle = t('ashHeapModal.title', { playerName, count: ashHeap.length });

  return (
    <Modal
      title={modalTitle}
      closeAriaLabel={t('ashHeapModal.closeAria')}
      onClose={onClose}
      backdropClassName="ash-heap-modal-backdrop"
      dialogClassName="ash-heap-modal"
      headerClassName="ash-heap-modal-header"
      titleClassName="ash-heap-modal-title"
      closeButtonClassName="ash-heap-modal-close"
    >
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
    </Modal>
  );
}
