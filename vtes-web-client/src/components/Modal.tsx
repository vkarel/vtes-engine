import type { ReactNode } from 'react';

import { useEscapeKey } from '../hooks/useEscapeKey';

export interface ModalProps {
  open?: boolean;
  title: string;
  ariaLabel?: string;
  closeAriaLabel: string;
  onClose: () => void;
  backdropClassName: string;
  dialogClassName: string;
  headerClassName: string;
  titleClassName: string;
  closeButtonClassName: string;
  children: ReactNode;
}

/**
 * Shared accessible modal dialog shell handling backdrop dismissal, Escape key dismissal,
 * click-propagation isolation, and header close chrome.
 */
export function Modal({
  open = true,
  title,
  ariaLabel,
  closeAriaLabel,
  onClose,
  backdropClassName,
  dialogClassName,
  headerClassName,
  titleClassName,
  closeButtonClassName,
  children,
}: ModalProps) {
  useEscapeKey(open, onClose);

  if (!open) {
    return null;
  }

  return (
    <div
      className={backdropClassName}
      role="dialog"
      aria-modal="true"
      aria-label={ariaLabel ?? title}
      onClick={onClose}
    >
      <div className={dialogClassName} onClick={(event) => event.stopPropagation()}>
        <div className={headerClassName}>
          <h3 className={titleClassName}>{title}</h3>
          <button
            type="button"
            className={closeButtonClassName}
            onClick={onClose}
            aria-label={closeAriaLabel}
          >
            ×
          </button>
        </div>
        {children}
      </div>
    </div>
  );
}
