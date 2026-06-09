export interface LoadingStateProps {
  message?: string;
}

export function LoadingState({ message = "Carregando…" }: LoadingStateProps) {
  return (
    <p className="ui-status ui-loading" role="status" aria-live="polite">
      {message}
    </p>
  );
}
