import { useState, type FormEvent } from "react";

export interface GoalFormProps {
  onSubmit: (data: { title: string; description: string }) => void;
  isSubmitting?: boolean;
  serverError?: string | null;
}

export function GoalForm({ onSubmit, isSubmitting = false, serverError }: GoalFormProps) {
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [titleError, setTitleError] = useState<string | null>(null);

  function handleSubmit(event: FormEvent) {
    event.preventDefault();
    const trimmed = title.trim();
    if (!trimmed) {
      setTitleError("Título é obrigatório");
      return;
    }
    setTitleError(null);
    onSubmit({ title: trimmed, description: description.trim() });
    setTitle("");
    setDescription("");
  }

  return (
    <form className="task-form goal-form" onSubmit={handleSubmit} noValidate>
      <h3 className="task-form-title">Nova meta</h3>

      <label className="field">
        <span id="goal-title-label">Título *</span>
        <input
          type="text"
          name="title"
          aria-labelledby="goal-title-label"
          value={title}
          maxLength={200}
          onChange={(e) => {
            setTitle(e.target.value);
            if (titleError) setTitleError(null);
          }}
          aria-invalid={titleError ? true : undefined}
          aria-describedby={titleError ? "goal-title-error" : undefined}
        />
        {titleError && (
          <span id="goal-title-error" className="field-error" role="alert">
            {titleError}
          </span>
        )}
      </label>

      <label className="field">
        <span>Descrição</span>
        <textarea
          name="description"
          value={description}
          rows={2}
          onChange={(e) => setDescription(e.target.value)}
        />
      </label>

      {serverError && (
        <p className="form-error" role="alert">
          {serverError}
        </p>
      )}

      <button type="submit" className="btn-primary" disabled={isSubmitting}>
        {isSubmitting ? "Salvando…" : "Adicionar meta"}
      </button>
    </form>
  );
}
