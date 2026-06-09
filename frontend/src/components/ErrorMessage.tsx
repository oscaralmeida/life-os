export interface ErrorMessageProps {
  message: string;
}

export function ErrorMessage({ message }: ErrorMessageProps) {
  return (
    <p className="ui-status ui-error" role="alert">
      {message}
    </p>
  );
}
