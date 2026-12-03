export function LoadingBanner({ message = 'Cargando datos del servidor...' }) {
  return <div className="banner banner-info">{message}</div>;
}

export function ErrorBanner({ message, onRetry }) {
  return (
    <div className="banner banner-error" role="alert">
      <span>{message}</span>
      {onRetry && (
        <button type="button" className="btn-secondary" onClick={onRetry}>
          Reintentar
        </button>
      )}
    </div>
  );
}

export function SuccessBanner({ message, onClose }) {
  return (
    <div className="banner banner-success" role="status">
      <span>{message}</span>
      {onClose && (
        <button type="button" className="btn-secondary" onClick={onClose}>
          Cerrar
        </button>
      )}
    </div>
  );
}

export function EmptyState({ message, actionLabel, onAction }) {
  return (
    <div className="empty-state">
      <p style={{ marginBottom: actionLabel ? '12px' : 0 }}>{message}</p>
      {actionLabel && onAction && (
        <button type="button" className="btn-secondary" onClick={onAction}>
          {actionLabel}
        </button>
      )}
    </div>
  );
}
