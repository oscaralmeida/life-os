import { useState } from "react";
import type { Subtask } from "../domain/types";

export interface SubtaskListProps {
  subtasks: Subtask[];
  onAdd: (title: string) => void;
  onToggleComplete: (subtask: Subtask) => void;
  onDelete: (subtaskId: string) => void;
  isAdding?: boolean;
  togglingId?: string | null;
  deletingId?: string | null;
}

export function SubtaskList({
  subtasks,
  onAdd,
  onToggleComplete,
  onDelete,
  isAdding = false,
  togglingId = null,
  deletingId = null,
}: SubtaskListProps) {
  const [title, setTitle] = useState("");

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    const trimmed = title.trim();
    if (!trimmed) return;
    onAdd(trimmed);
    setTitle("");
  }

  return (
    <div className="subtask-list">
      <h4 className="subtask-list-title">Subtarefas</h4>
      <form className="subtask-add-form" onSubmit={handleSubmit}>
        <input
          type="text"
          placeholder="Nova subtarefa"
          maxLength={200}
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          aria-label="Título da subtarefa"
        />
        <button type="submit" disabled={isAdding || !title.trim()}>
          {isAdding ? "Adicionando…" : "Adicionar"}
        </button>
      </form>
      {subtasks.length === 0 ? (
        <p className="subtask-list-empty">Nenhuma subtarefa ainda.</p>
      ) : (
        <ul>
          {subtasks.map((subtask) => (
            <li
              key={subtask.id}
              className={subtask.status === "completed" ? "subtask-completed" : ""}
            >
              <label>
                <input
                  type="checkbox"
                  checked={subtask.status === "completed"}
                  disabled={togglingId === subtask.id}
                  onChange={() => onToggleComplete(subtask)}
                  aria-label={`Concluir subtarefa: ${subtask.title}`}
                />
                <span>{subtask.title}</span>
              </label>
              <button
                type="button"
                className="btn-link"
                disabled={deletingId === subtask.id}
                onClick={() => onDelete(subtask.id)}
                aria-label={`Excluir subtarefa: ${subtask.title}`}
              >
                Excluir
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
