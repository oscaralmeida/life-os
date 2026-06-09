import { useState, type FormEvent } from "react";
import type { Goal, Priority, Task } from "../domain/types";
import { GoalSelector } from "./GoalSelector";

const PRIORITY_OPTIONS: { value: Priority; label: string }[] = [
  { value: "high", label: "Alta" },
  { value: "medium", label: "Média" },
  { value: "low", label: "Baixa" },
];

export interface TaskEditFormProps {
  task: Task;
  goals?: Goal[];
  onSubmit: (data: {
    title: string;
    description: string;
    priority: Priority;
    due_date: string | null;
    goal_id: string | null;
  }) => void;
  onCancel: () => void;
  isSubmitting?: boolean;
  serverError?: string | null;
}

export function TaskEditForm({
  task,
  goals = [],
  onSubmit,
  onCancel,
  isSubmitting = false,
  serverError,
}: TaskEditFormProps) {
  const [title, setTitle] = useState(task.title);
  const [description, setDescription] = useState(task.description ?? "");
  const [priority, setPriority] = useState<Priority>(task.priority);
  const [dueDate, setDueDate] = useState(task.due_date ?? "");
  const [goalId, setGoalId] = useState(task.goal_id ?? "");
  const [titleError, setTitleError] = useState<string | null>(null);

  function handleSubmit(event: FormEvent) {
    event.preventDefault();
    const trimmed = title.trim();
    if (!trimmed) {
      setTitleError("Título é obrigatório");
      return;
    }
    setTitleError(null);
    onSubmit({
      title: trimmed,
      description: description.trim(),
      priority,
      due_date: dueDate.trim() ? dueDate : null,
      goal_id: goalId || null,
    });
  }

  return (
    <form className="task-form task-edit-form" onSubmit={handleSubmit} noValidate>
      <h3 className="task-form-title">Editar tarefa</h3>

      <label className="field">
        <span id="edit-title-label">Título *</span>
        <input
          type="text"
          name="title"
          aria-labelledby="edit-title-label"
          value={title}
          maxLength={200}
          onChange={(e) => {
            setTitle(e.target.value);
            if (titleError) setTitleError(null);
          }}
          aria-invalid={titleError ? true : undefined}
          aria-describedby={titleError ? "edit-title-error" : undefined}
        />
        {titleError && (
          <span id="edit-title-error" className="field-error" role="alert">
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

      <label className="field">
        <span id="edit-priority-label">Prioridade</span>
        <select
          name="priority"
          aria-labelledby="edit-priority-label"
          value={priority}
          onChange={(e) => setPriority(e.target.value as Priority)}
        >
          {PRIORITY_OPTIONS.map((opt) => (
            <option key={opt.value} value={opt.value}>
              {opt.label}
            </option>
          ))}
        </select>
      </label>

      <label className="field">
        <span id="edit-due-date-label">Vencimento</span>
        <input
          type="date"
          name="due_date"
          aria-labelledby="edit-due-date-label"
          value={dueDate}
          onChange={(e) => setDueDate(e.target.value)}
        />
      </label>

      {goals.length > 0 && (
        <GoalSelector goals={goals} value={goalId} onChange={setGoalId} id="edit-goal-label" />
      )}

      {serverError && (
        <p className="form-error" role="alert">
          {serverError}
        </p>
      )}

      <div className="form-actions">
        <button type="button" className="btn-secondary" onClick={onCancel} disabled={isSubmitting}>
          Cancelar
        </button>
        <button type="submit" className="btn-primary" disabled={isSubmitting}>
          {isSubmitting ? "Salvando…" : "Salvar alterações"}
        </button>
      </div>
    </form>
  );
}
