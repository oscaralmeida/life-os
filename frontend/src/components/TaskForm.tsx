import { useState, type FormEvent } from "react";
import type { Goal, Priority, Tag } from "../domain/types";
import { GoalSelector } from "./GoalSelector";
import { TagSelector } from "./TagSelector";

const PRIORITY_OPTIONS: { value: Priority; label: string }[] = [
  { value: "high", label: "Alta" },
  { value: "medium", label: "Média" },
  { value: "low", label: "Baixa" },
];

export interface TaskFormProps {
  goals?: Goal[];
  tags?: Tag[];
  selectedTagIds?: string[];
  onTagIdsChange?: (tagIds: string[]) => void;
  onCreateTag?: (name: string) => void;
  isCreatingTag?: boolean;
  initialDueDate?: string | null;
  onSubmit: (data: {
    title: string;
    description: string;
    priority: Priority;
    due_date?: string | null;
    goal_id?: string | null;
  }) => void;
  isSubmitting?: boolean;
  serverError?: string | null;
}

export function TaskForm({
  goals = [],
  tags = [],
  selectedTagIds = [],
  onTagIdsChange,
  onCreateTag,
  isCreatingTag = false,
  initialDueDate,
  onSubmit,
  isSubmitting = false,
  serverError,
}: TaskFormProps) {
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [priority, setPriority] = useState<Priority>("medium");
  const [dueDate, setDueDate] = useState(initialDueDate ?? "");
  const [goalId, setGoalId] = useState("");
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
    setTitle("");
    setDescription("");
    setPriority("medium");
    setDueDate(initialDueDate ?? "");
    setGoalId("");
    onTagIdsChange?.([]);
  }

  return (
    <form className="task-form" onSubmit={handleSubmit} noValidate>
      <h3 className="task-form-title">Nova tarefa</h3>

      <label className="field">
        <span id="title-label">Título *</span>
        <input
          type="text"
          name="title"
          aria-labelledby="title-label"
          value={title}
          maxLength={200}
          onChange={(e) => {
            setTitle(e.target.value);
            if (titleError) setTitleError(null);
          }}
          aria-invalid={titleError ? true : undefined}
          aria-describedby={titleError ? "title-error" : undefined}
        />
        {titleError && (
          <span id="title-error" className="field-error" role="alert">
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
        <span id="priority-label">Prioridade</span>
        <select
          name="priority"
          aria-labelledby="priority-label"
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
        <span id="due-date-label">Vencimento</span>
        <input
          type="date"
          name="due_date"
          aria-labelledby="due-date-label"
          value={dueDate}
          onChange={(e) => setDueDate(e.target.value)}
        />
      </label>

      {onTagIdsChange && (
        <TagSelector
          tags={tags}
          selectedIds={selectedTagIds}
          onChange={onTagIdsChange}
          onCreateTag={onCreateTag}
          isCreating={isCreatingTag}
        />
      )}

      {goals.length > 0 && (
        <GoalSelector goals={goals} value={goalId} onChange={setGoalId} id="create-goal-label" />
      )}

      {serverError && (
        <p className="form-error" role="alert">
          {serverError}
        </p>
      )}

      <button type="submit" className="btn-primary" disabled={isSubmitting}>
        {isSubmitting ? "Salvando…" : "Adicionar tarefa"}
      </button>
    </form>
  );
}
