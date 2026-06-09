import type { Task } from "../domain/types";

const PRIORITY_LABELS: Record<Task["priority"], string> = {
  high: "Alta",
  medium: "Média",
  low: "Baixa",
};

function formatDueDate(isoDate: string): string {
  const [year, month, day] = isoDate.split("-");
  return `${day}/${month}/${year}`;
}

export interface TaskItemProps {
  task: Task;
  onComplete?: (taskId: string) => void;
  onUncomplete?: (taskId: string) => void;
  onEdit?: (taskId: string) => void;
  isCompleting?: boolean;
  isUncompleting?: boolean;
  showCompleted?: boolean;
}

export function TaskItem({
  task,
  onComplete,
  onUncomplete,
  onEdit,
  isCompleting = false,
  isUncompleting = false,
  showCompleted = false,
}: TaskItemProps) {
  const isCompleted = task.status === "completed";

  return (
    <li className={`task-item priority-${task.priority}${isCompleted ? " task-item-completed" : ""}`}>
      <div className="task-item-header">
        {!showCompleted && onComplete && (
          <label className="task-item-check">
            <input
              type="checkbox"
              checked={false}
              disabled={isCompleting}
              onChange={() => onComplete(task.id)}
              aria-label={`Concluir tarefa: ${task.title}`}
            />
            <span className="task-item-title">{task.title}</span>
          </label>
        )}
        {(showCompleted || !onComplete) && (
          <span className="task-item-title">{task.title}</span>
        )}
        <div className="task-item-actions">
          {onEdit && (
            <button
              type="button"
              className="btn-link"
              onClick={() => onEdit(task.id)}
              aria-label={`Editar tarefa: ${task.title}`}
            >
              Editar
            </button>
          )}
          {showCompleted && onUncomplete && (
            <button
              type="button"
              className="btn-link"
              disabled={isUncompleting}
              onClick={() => onUncomplete(task.id)}
              aria-label={`Reabrir tarefa: ${task.title}`}
            >
              {isUncompleting ? "Reabrindo…" : "Reabrir"}
            </button>
          )}
        </div>
      </div>

      <div className="task-item-meta">
        <span
          className={`task-priority priority-${task.priority}`}
          aria-label={`Prioridade ${PRIORITY_LABELS[task.priority]}`}
        >
          {PRIORITY_LABELS[task.priority]}
        </span>
        {task.due_date && (
          <span className="task-due-date" aria-label={`Vencimento ${formatDueDate(task.due_date)}`}>
            Vence em {formatDueDate(task.due_date)}
          </span>
        )}
        {showCompleted && task.completed_at && (
          <span className="task-completed-at">
            Concluída em {new Date(task.completed_at).toLocaleDateString("pt-BR")}
          </span>
        )}
      </div>

      {task.description && <p className="task-item-description">{task.description}</p>}

      {task.tags && task.tags.length > 0 && (
        <div className="task-item-tags">
          {task.tags.map((tag) => (
            <span key={tag.id} className="task-tag">
              {tag.name}
            </span>
          ))}
        </div>
      )}

      {task.subtask_summary && task.subtask_summary.total > 0 && (
        <p className="task-item-subtasks">
          Subtarefas: {task.subtask_summary.completed}/{task.subtask_summary.total}
        </p>
      )}
    </li>
  );
}
