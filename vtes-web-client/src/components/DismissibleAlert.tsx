export interface DismissibleAlertProps {
  message: string;
  actionLabel: string;
  onAction: () => void;
}

/**
 * Shared alert banner using {@code .error-banner} with a dismiss/retry button.
 */
export function DismissibleAlert({ message, actionLabel, onAction }: DismissibleAlertProps) {
  return (
    <div className="error-banner" role="alert">
      <span>{message}</span>
      <button type="button" className="secondary-btn" onClick={onAction}>
        {actionLabel}
      </button>
    </div>
  );
}
